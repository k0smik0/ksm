package net.iubris.ksm.renderer.controller;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ExecutionException;
import java.util.stream.IntStream;

import javax.imageio.ImageIO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.config.KSMConfigurationProperties;
import net.iubris.ksm.common.dtos.MandelbrotRequest;
import net.iubris.ksm.common.dtos.Pair;
import net.iubris.ksm.common.utils.SessionIdGenerator;
import net.iubris.ksm.renderer.dto.MandelbrotActivity;
import net.iubris.ksm.renderer.dto.MandelbrotActivity.ActivityStatus;
import net.iubris.ksm.renderer.service.StateService;
import net.iubris.ksm.renderer.service.StateService.ImageData;
import net.iubris.ksm.renderer.service.StatusService;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @author massimiliano.leone@iubris.net
 *         20 ago 2025
 */
@Log4j2
@Controller
public class KSMRendererController {

	private static final String HYPHEN = "-";

	@Autowired
	private KafkaTemplate<String, Object> kafkaTemplate;

	@Autowired
	private StatusService statusService;

	@Autowired
	private StateService stateService;

	@Autowired
	private KSMConfigurationProperties ksmConfigurationProperties;

	/*-
	@GetMapping("/")
	public String index() {
		return "index";
	}
	*/

	@PostMapping("/start")
	@ResponseBody
	public ResponseEntity<StartResponse> start(@RequestBody(required = false) final MandelbrotRequest request) {
//		clearImage();

		final String sessionId = "sid_" + SessionIdGenerator.generate();

		// Log received configuration
		if (request != null) {
			request.setSessionId(sessionId);
			log.info(
					"sessionId:{} - starting new session with custom config: focusReal={}, focusImag={}, mag={}, leftSpan={}, rightSpan={}, verticalSpan={}, escapeThresholdAsMaxIterations={}, palette={}",
					sessionId, request.getFocusPointReal(), request.getFocusPointImag(), request.getMagnification(),
					request.getLeftSpan(), request.getRightSpan(), request.getVerticalSpan(),
					request.getEscapeThresholdAsMaxIterations(), request.getPaletteType());
		} else {
			log.info("sessionId:{} - starting new session with default config", sessionId);
		}

//		final GenerationStartMessage startMessage = new GenerationStartMessage(sessionId, 800, 600);
		log.info("sessionId:{} - starting new session", sessionId);
		final SendResult<String, Object> sendResult;
		try {
			sendResult = kafkaTemplate.send(ksmConfigurationProperties.getKafka().getTopics().getStartGeneration(), request)
				.get();
		} catch (InterruptedException | ExecutionException e) {
			log.error("sessionId:{} failed to send start message", sessionId, e);
			return ResponseEntity.status(500).body(StartResponse.builder().error("Failed to start session: " + e.getMessage()).build());
		}

//		stateService.getImageStateMap().put(sessionId, new byte[0]);

		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		final BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
		try {
			ImageIO.write(image, "png", baos);
		} catch (final IOException e) {
			log.error("sessionId:" + sessionId + " failed to generate initial image", e);
			return ResponseEntity.status(500).body(StartResponse.builder().error("Failed to generate image for session: " + sessionId).build());
		}
//		final byte[] byteArray = baos.toByteArray();
		stateService.getImageStateMap().put(sessionId, ImageData.builder()
			.image(image)
			.build());

		final RecordMetadata recordMetadata = sendResult.getRecordMetadata();
		log.info("sessionId: {} - starting message successfully sent; partition:{}, offset:{}",
				sessionId,
				recordMetadata.partition(),
				recordMetadata.offset());

		return ResponseEntity.ok(StartResponse.builder().sessionId(sessionId).build());
	}

	@Data
	@Builder
	@AllArgsConstructor
	@NoArgsConstructor
	public static class StartResponse {
		private String sessionId;
		private String error;
	}

	@GetMapping("/image")
	@ResponseBody
	public byte[] getImage(final String sessionId) throws IOException {
		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		final ImageData imageData = stateService.getImageStateMap().get(sessionId);
		if (imageData == null) {
			return new byte[0];
		}
		final BufferedImage image = imageData.getImage();
		if (image == null) {
//			log.warn("No image found for sessionId: {}", sessionId);
			return new byte[0];
		}
		ImageIO.write(image, "png", baos);
		final byte[] byteArray = baos.toByteArray();
		return byteArray;
	}

	@GetMapping("/status")
	@ResponseBody
	public String getStatus(@RequestParam final String sessionId) {
		return statusService.getCurrentProcessingStatus(sessionId);
	}

	public void updatePixel(final String sessionId, final int x, final int y, final int color) {
		final ImageData imageData = stateService.getImageStateMap().get(sessionId);
		final BufferedImage image = imageData.getImage();
		if (image == null) {
//			log.warn("No image found for sessionId: {}", sessionId);
			return;
		}
		if (x >= 0 && x < image.getWidth() && y >= 0 && y < image.getHeight()) {
			image.setRGB(x, y, color);
			imageData.getRenderedPixelCount().incrementAndGet();
		}
	}

	public int getRenderedPixelCount(final String sessionId) {
		final ImageData imageData = stateService.getImageStateMap().get(sessionId);
		if (imageData == null) {
			return -1;
		}
		return imageData.getRenderedPixelCount().get();
	}

	@GetMapping("/info")
	@ResponseBody
	public String info(@RequestParam final String sessionId) {
		final MandelbrotActivity mandelbrotActivity = statusService.getMandelbrotActivity(sessionId);
		if (mandelbrotActivity == null) {
			return "<p>No activity found for session ID: " + sessionId + "</p>";
		}
		final String r = """
				<tr>
				  <td>%s</td>
				  <td>%s</td>
				  <td>%s</td>
				  <td>%s</td>
				  <td>%s</td>
				</tr>""";

//		final long startTime = mandelbrotActivity.getStartTime();
//		final long generationCompletedTime = mandelbrotActivity.getGenerationCompletedTime();
//		final long generationSpentTime = generationCompletedTime - startTime;
//		final long renderingCompletedTime = mandelbrotActivity.getRenderingCompletedTime();
//		final long renderingSpengTime = renderingCompletedTime - startTime;

		if (mandelbrotActivity.getStatus() != ActivityStatus.COMPLETED) {
			final String formatted = r.formatted(mandelbrotActivity.getSessionId(),
					ksmConfigurationProperties.getKafka().getStreams().getThreads(),
					HYPHEN,
					HYPHEN,
					HYPHEN);
			return formatted;
		}

		final long generationDurationMs = mandelbrotActivity.getGenerationDurationMs();
		final Duration durationForGeneration = Duration.of(generationDurationMs, ChronoUnit.MILLIS);

//		mandelbrotActivity.get

		final long renderingDurationMs = mandelbrotActivity.getRenderingDurationMs();
		final Duration durationForRendering = Duration.of(renderingDurationMs, ChronoUnit.MILLIS);

		final long totalDurationMs = mandelbrotActivity.getTotalDurationMs();
		final Duration durationForTotal = Duration.of(totalDurationMs, ChronoUnit.MILLIS);

		final String formatted = r.formatted(mandelbrotActivity.getSessionId(),
				ksmConfigurationProperties.getKafka().getStreams().getThreads(),
				durationForGeneration,
				//
				durationForRendering,
				durationForTotal);
//		log.info("Info for sessionId: {} - {}", sessionId, formatted);
		return formatted;
	}

	public void clearImage(final String sessionId) {
		final ImageData imageData = stateService.getImageStateMap().get(sessionId);
		if (imageData == null) {
			return;
		}
		imageData.getRenderedPixelCount().set(0);
		/*-
		for (int x = 0; x < image.getWidth(); x++) {
			for (int y = 0; y < image.getHeight(); y++) {
				image.setRGB(x, y, Color.BLACK.getRGB());
			}
		}
		*/
		final BufferedImage image = imageData.getImage();
		IntStream.range(0, image.getWidth())
			.parallel()
			.boxed()
			.flatMap(x -> IntStream.range(0, image.getHeight())
				.boxed()
				.map(y -> new Pair<>(x, y)))
			.map(p -> p)
			.forEach(p -> image.setRGB(p.first(), p.second(), Color.GRAY.getRGB()));
	}

}
