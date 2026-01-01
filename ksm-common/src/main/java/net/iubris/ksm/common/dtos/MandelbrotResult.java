package net.iubris.ksm.common.dtos;

import java.math.BigDecimal;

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
public class MandelbrotResult extends AbstractCommonMandelbrotData {

	private int iteration;
	// Final z values for continuous coloring algorithm
	private double finalReal;
	private double finalImag;

	private int color;

	public MandelbrotResult(final String sessionId, final int x, final int y,
			final int iteration, final double finalReal, final double finalImag, final int color) {
		super(sessionId, x, y);
		this.iteration = iteration;
		this.finalReal = finalReal;
		this.finalImag = finalImag;
		this.color = color;
	}

}
