package net.iubris.ksm.renderer.service;

import java.awt.Color;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.config.KSMConfigurationProperties;
import net.iubris.ksm.renderer.controller.KSMRendererController;
import net.iubris.ksm.renderer.dto.RenderingCompletionMessage;
import net.iubris.ksm.renderer.dto.RenderingStatus;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * @author massimiliano.leone@iubris.net
 *
 *         21 ago 2025
 *
 */
@Log4j2
@Service
public class UpdaterService {

	@Autowired
	private KafkaTemplate<String, Object> kafkaTemplate;

	@Autowired
	private KSMConfigurationProperties ksmConfigurationProperties;

	@Autowired
	private KSMRendererController webController;

	public int getColor(final int iteration) {
		if (iteration == 1000) {
			return Color.BLACK.getRGB();
		}
		final float hue = (float) iteration / 1000;
		return Color.HSBtoRGB(hue, 1, 1);
	}

	public void updatePixelInImage(final int x, final int y, final int color) {
		webController.updatePixel(x, y, color);
	}

	public void clearImage() {
		webController.clearImage();
	}

	public int getRenderedPixelCount() {
		return webController.getRenderedPixelCount();
	}

	public void sendRenderingCompleteWithTiming(final String sessionId) {
		final long renderingCompleteTime = System.currentTimeMillis();
		// Get pixel count from web controller if available, or use default
		final int totalPixelsRendered = getRenderedPixelCount();

		final RenderingCompletionMessage message = new RenderingCompletionMessage(
				sessionId,
				RenderingStatus.COMPLETED,
				renderingCompleteTime,
				0L, // Duration will be calculated by the activity aggregator
				totalPixelsRendered);
		kafkaTemplate.send(ksmConfigurationProperties.getKafka().getTopics().getRenderingComplete(), sessionId, message);
		log.info("Sent rendering complete message for session: {} at: {} with {} pixels",
				sessionId, renderingCompleteTime, totalPixelsRendered);
	}

}
