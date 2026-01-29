package net.iubris.ksm.generator.service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.IntStream;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.config.Constants;
import net.iubris.ksm.common.config.KSMConfigurationProperties;
import net.iubris.ksm.common.dtos.GenerationStatus;
import net.iubris.ksm.common.dtos.MandelbrotGenerationData;
import net.iubris.ksm.common.dtos.MandelbrotRequest;
import net.iubris.ksm.common.dtos.Pair;
import net.iubris.ksm.common.dtos.PaletteType;
import net.iubris.ksm.common.dtos.SessionGenerationData;
import net.iubris.ksm.common.exceptions.KSMException;
import net.iubris.ksm.generator.dtos.MandelbrotBoundary;

@Log4j2
	@RequiredArgsConstructor
	@Service
	public class GeneratorServiceImpl implements GeneratorService {

		private final KSMConfigurationProperties ksmConfigurationProperties;

		private final KafkaTemplate<String, Object> kafkaTemplate;

		@Override
		public void generate(final MandelbrotRequest mandelbrotRequest) throws KSMException {
			try {
				CompletableFuture.runAsync(buildRunnable(mandelbrotRequest)).get(Constants.MAX_TASK_TIMEOUT_IN_MINUTES, TimeUnit.MINUTES);
			} catch (InterruptedException | ExecutionException | TimeoutException e) {
				throw new KSMException("Error during Mandelbrot generation for sessionId: " + mandelbrotRequest.getSessionId() + ": too much time to complete generation", e);
			}
		}

		private Runnable buildRunnable(final MandelbrotRequest mandelbrotRequest) {
			return () -> {

//		log.info("Starting Mandelbrot generation with request: {} for {}x{}", sessionId, width, height);

				final MandelbrotBoundary mandelbrotConfig = MandelbrotBoundary.builder()
					.focusPointReal(mandelbrotRequest.getFocusPointReal())
					.focusPointImag(mandelbrotRequest.getFocusPointImag())
					.leftSpan(mandelbrotRequest.getLeftSpan())
					.rightSpan(mandelbrotRequest.getRightSpan())
					.verticalSpan(mandelbrotRequest.getVerticalSpan())
					.magnification(mandelbrotRequest.getMagnification())
					.build();

				// Get viewport bounds from MandelbrotConfig for custom zoom
				final double minReal = mandelbrotConfig.getMinReal();
				final double maxReal = mandelbrotConfig.getMaxReal();
				final double minImag = mandelbrotConfig.getMinImag();
				final double maxImag = mandelbrotConfig.getMaxImag();

				log.info("Viewport bounds: real=[{}, {}], imag=[{}, {}]", minReal, maxReal, minImag, maxImag);

				final String sessionId = mandelbrotRequest.getSessionId();
				final int width = mandelbrotRequest.getWidth();
				final int height = mandelbrotRequest.getHeight();
				final int escapeThresholdAsMaxIterations = mandelbrotRequest.getEscapeThresholdAsMaxIterations();

				final SessionGenerationData generationData = new SessionGenerationData(
						sessionId,
						GenerationStatus.STARTED);
				generationData.setStartTime(System.currentTimeMillis());
				kafkaTemplate.send(ksmConfigurationProperties.getKafka().getTopics().getCompletion(), sessionId, generationData);

				final PaletteType paletteType = PaletteType.valueOf(mandelbrotRequest.getPaletteType());

				IntStream.range(0, width)
					.parallel()
					.boxed()
					.flatMap(x -> IntStream.range(0, height)
						.boxed()
						.parallel()
						.map(y -> new Pair<>(x, y)))
					.map(p -> {
						final Integer x = p.first();
						final Integer y = p.second();
						final MandelbrotGenerationData data = new MandelbrotGenerationData(
								sessionId, x, y,
								width, height,
								minReal, maxReal, minImag, maxImag,
								escapeThresholdAsMaxIterations,
								paletteType);
						return data;
					})
					.forEach(data -> kafkaTemplate.send(ksmConfigurationProperties.getKafka().getTopics().getMandelbrotData(), data.getSessionId(), data));

				final int totalPointsGenerated = width * height;
				log.info("Sent {} data points for sessionId: {}", totalPointsGenerated, sessionId);

				final SessionGenerationData completionMessage = new SessionGenerationData(
						sessionId,
						GenerationStatus.COMPLETED);
				completionMessage.setCompletionTime(System.currentTimeMillis());
				completionMessage.setTotalPointsGenerated(totalPointsGenerated);
				kafkaTemplate.send(ksmConfigurationProperties.getKafka().getTopics().getCompletion(), sessionId, completionMessage);
				log.info("Generation completed for sessionId: {}", sessionId);
			};
		}
	}