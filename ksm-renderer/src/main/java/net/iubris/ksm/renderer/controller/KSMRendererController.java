package net.iubris.ksm.renderer.controller;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.ws.rs.core.Response;

import javax.imageio.ImageIO;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.config.KSMConfigurationProperties;
import net.iubris.ksm.common.dto.GenerationStartMessage;
import net.iubris.ksm.common.utils.SessionIdGenerator;
import net.iubris.ksm.renderer.service.StatusService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@Log4j2
@Controller
public class KSMRendererController {

	@Autowired
	private KafkaTemplate<String, Object> kafkaTemplate;

	@Autowired
	private StatusService statusService;

	@Autowired
	private KSMConfigurationProperties ksmConfigurationProperties;

	private final BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
	private final AtomicInteger renderedPixelCount = new AtomicInteger(0);

	@GetMapping("/")
	public String index() {
		return "index";
	}

	@PostMapping("/start")
	@ResponseBody
	public Response start() {
		final String sessionId = SessionIdGenerator.generate();
		final GenerationStartMessage startMessage = new GenerationStartMessage(sessionId, 800, 600);
		log.info("Starting new session with SessionId: {}", sessionId);
		kafkaTemplate.send(ksmConfigurationProperties.getKafka().getTopics().getStartGeneration(), startMessage)
			.whenCompleteAsync((r, t) -> {
				if (t != null) {
					log.error("Failed to send start message for session {}", sessionId, t);
				} else {
					log.info("Start message for session {} sent successfully, partition {}, offset {}",
							sessionId,
							r.getRecordMetadata().partition(),
							r.getRecordMetadata().offset());
				}
			});
		return Response.ok().build();
	}

	@GetMapping("/image")
	@ResponseBody
	public byte[] getImage() throws IOException {
		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);
		return baos.toByteArray();
	}

	@GetMapping("/status")
	@ResponseBody
	public String getStatus(@RequestParam final String sessionId) {
		return statusService.getCurrentProcessingStatus(sessionId);
	}

	public void updatePixel(final int x, final int y, final int color) {
		if (x >= 0 && x < image.getWidth() && y >= 0 && y < image.getHeight()) {
			image.setRGB(x, y, color);
			renderedPixelCount.incrementAndGet();
		}
	}

	public BufferedImage getBufferedImage() {
		return image;
	}

	public int getRenderedPixelCount() {
		return renderedPixelCount.get();
	}

	public void clearImage() {
		renderedPixelCount.set(0);
		for (int x = 0; x < image.getWidth(); x++) {
			for (int y = 0; y < image.getHeight(); y++) {
				image.setRGB(x, y, Color.BLACK.getRGB());
			}
		}
	}

}
