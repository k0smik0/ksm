package net.iubris.ksm.renderer.service;

import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.springframework.stereotype.Service;

/**
 * @author massimiliano.leone@capgemini.com
 *         - 29 dic 2025
 */
@Service
public class StateService {

	@Getter
	private final Map<String, States> sessionStateMap = new ConcurrentHashMap<>();

	@Getter
	private final Map<String, ImageData> imageStateMap = new ConcurrentHashMap<>();

	public enum States {
		STARTED,
	}

	@Data
	@Builder
	@AllArgsConstructor
	@NoArgsConstructor
	public static class ImageData {
		private BufferedImage image;
		@Default
		private final AtomicInteger renderedPixelCount = new AtomicInteger(0);
	}

}
