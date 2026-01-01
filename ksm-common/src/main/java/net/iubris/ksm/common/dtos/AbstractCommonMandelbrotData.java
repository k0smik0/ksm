package net.iubris.ksm.common.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AbstractCommonMandelbrotData {

	private String sessionId;
	private int x;
	private int y;
}
