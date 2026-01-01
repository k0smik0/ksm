package net.iubris.ksm.common.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Message to start Mandelbrot generation for a specific session
 * @author massimiliano.leone@iubris.net
 *         20 ago 2025
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenerationStartMessage_DELETE {

	private String sessionId;
	private int width = 800;
	private int height = 600;
	private int maxIterations = 256;

	public GenerationStartMessage_DELETE(final String sessionId) {
		this.sessionId = sessionId;
	}

}
