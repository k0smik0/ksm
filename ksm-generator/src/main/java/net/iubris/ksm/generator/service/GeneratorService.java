package net.iubris.ksm.generator.service;

import java.util.stream.IntStream;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.config.KSMConfigurationProperties;
import net.iubris.ksm.common.dto.GenerationData;
import net.iubris.ksm.common.dto.GenerationStatus;
import net.iubris.ksm.common.dto.MandelbrotGeneratedData;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@Log4j2
@Configuration
public class GeneratorService {

	@Autowired
	private KSMConfigurationProperties ksmConfigurationProperties;

	@Autowired
	private KafkaTemplate<String, Object> kafkaTemplate;

	public void generate(final String sessionId, final int width, final int height) {
		log.info("Starting Mandelbrot generation with sessionId: {} for {}x{}", sessionId, width, height);
		final GenerationData startedMessage = new GenerationData(
				sessionId,
				GenerationStatus.STARTED);
		startedMessage.setStartTime(System.currentTimeMillis());
		kafkaTemplate.send(ksmConfigurationProperties.getKafka().getTopics().getCompletion(), sessionId, startedMessage);

		final int w = width;
		final int h = height;
		IntStream.range(0, w)
			.parallel()
			.boxed()
			.flatMap(x -> IntStream.range(0, h)
				.boxed()
				.map(y -> new Pair<>(x, y)))
			.map(p -> {
				final MandelbrotGeneratedData data = new MandelbrotGeneratedData(sessionId, p.first, p.second, width, height);
				return data;
			})
			.forEach(data -> kafkaTemplate.send(ksmConfigurationProperties.getKafka().getTopics().getMandelbrotData(), data.getSessionId(), data));

		final int totalPointsGenerated = width * height;
		log.info("Sent {} data points for sessionId: {}", totalPointsGenerated, sessionId);

		final GenerationData completionMessage = new GenerationData(
				sessionId,
				GenerationStatus.COMPLETED);
		completionMessage.setCompletionTime(System.currentTimeMillis());
		completionMessage.setTotalPointsGenerated(totalPointsGenerated);
		kafkaTemplate.send(ksmConfigurationProperties.getKafka().getTopics().getCompletion(), sessionId, completionMessage);
		log.info("Generation completed for sessionId: {}", sessionId);
	}

	private static record Pair<T, U>(T first, U second) {
	}

}
