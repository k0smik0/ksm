package net.iubris.ksm.common.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class MandelbrotResult extends AbstractCommonMandelbrotData {

	private int iteration;

	public MandelbrotResult(final String sessionId, final int x, final int y,
			final int iteration) {
		super(sessionId, x, y);
		this.iteration = iteration;
	}

}
