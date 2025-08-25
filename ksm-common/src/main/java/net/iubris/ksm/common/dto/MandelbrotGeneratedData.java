package net.iubris.ksm.common.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class MandelbrotGeneratedData extends AbstractCommonMandelbrotData {

	private int width;
	private int height;

	public MandelbrotGeneratedData(final String sessionId, final int x, final int y,
			final int width, final int height) {
		super(sessionId, x, y);
		this.width = width;
		this.height = height;
	}
}
