package net.iubris.ksm.common.dtos;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Message indicating the status of generation completion
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionGenerationData implements Serializable {

	private static final long serialVersionUID = -2388761831976206970L;

	private String sessionId;
	private GenerationStatus status;
	private long startTime;
	private long completionTime;
	private int totalPointsGenerated;

	public SessionGenerationData(final String sessionId, final GenerationStatus status) {
		this.sessionId = sessionId;
		this.status = status;
//		this.completionTime = System.currentTimeMillis();
	}
}
