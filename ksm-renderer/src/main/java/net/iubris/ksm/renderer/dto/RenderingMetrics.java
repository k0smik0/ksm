package net.iubris.ksm.renderer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenderingMetrics {

	private String sessionId;
	private long startReceivingTime;
	private long endReceivingTime;
	private long startRenderingTime;
	private long endRenderingTime;
	private int totalPixelsReceived;

	/*-
	public RenderingMetrics() {
	//        this.sessionId = sessionId;
		this.totalPixelsReceived = 0;
		this.startReceivingTime = 0;
		this.endReceivingTime = 0;
		this.startRenderingTime = 0;
		this.endRenderingTime = 0;
	}
	*/

	public void recordFirstPixel(final long timestamp) {
		if (this.startReceivingTime == 0) {
			this.startReceivingTime = timestamp;
			this.startRenderingTime = System.currentTimeMillis();
		}
		this.totalPixelsReceived++;
	}

	public void recordLastPixel(final long timestamp) {
		this.endReceivingTime = timestamp;
	}

	public void recordRenderingComplete() {
		this.endRenderingTime = System.currentTimeMillis();
	}

	public long getReceivingDuration() {
		return this.endReceivingTime - this.startReceivingTime;
	}

	public long getRenderingDuration() {
		return this.endRenderingTime - this.startRenderingTime;
	}

	public long getRenderingOffset() {
		return this.endRenderingTime - this.endReceivingTime;
	}

	public boolean isComplete() {
		return this.endRenderingTime > 0;
	}
}
