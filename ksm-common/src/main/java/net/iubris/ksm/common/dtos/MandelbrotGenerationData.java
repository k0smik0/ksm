package net.iubris.ksm.common.dtos;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author massimiliano.leone@iubris.net
 *         20 ago 2025
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class MandelbrotGenerationData extends AbstractCommonMandelbrotData {

	private int width;
	private int height;

	// Viewport bounds for custom zoom and asymmetric view
	private double minReal;
	private double maxReal;
	private double minImag;
	private double maxImag;

	private int maxIterations;
	private PaletteType paletteType;

	public MandelbrotGenerationData(final String sessionId, final int x, final int y,
			final int width, final int height,
			final double minReal, final double maxReal, final double minImag, final double maxImag,
			final int maxIterations, final PaletteType paletteType) {
		super(sessionId, x, y);
		this.width = width;
		this.height = height;
		this.minReal = minReal;
		this.maxReal = maxReal;
		this.minImag = minImag;
		this.maxImag = maxImag;
		this.maxIterations = maxIterations;
		this.paletteType = paletteType;
	}
}
