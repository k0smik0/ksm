package net.iubris.ksm.renderer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Aggregated state object that tracks the complete lifecycle of a Mandelbrot rendering session
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MandelbrotActivity {

	private String sessionId;
	private ActivityStatus status = ActivityStatus.CREATED;
	private long startTime;
	private long renderingStartTime;
	private long generationWithComputationCompletedTime;
	private long renderingCompletedTime;
	private int dataReceivedCount = 0;
	private int width;
	private int height;
	private int totalPointsGeneratedWithComputed;
	private int totalPixelsRendered;

	public MandelbrotActivity(final String sessionId) {
		this.sessionId = sessionId;
		this.status = ActivityStatus.CREATED;
	}

	public void markGenerationStarted(final int width, final int height) {
		this.status = ActivityStatus.GENERATION_STARTED;
		this.startTime = System.currentTimeMillis();
		this.width = width;
		this.height = height;
	}

	public void incrementDataReceived() {
		this.dataReceivedCount++;
		if (this.status == ActivityStatus.GENERATION_STARTED) {
			this.status = ActivityStatus.RENDERING_IN_PROGRESS;
			this.renderingStartTime = System.currentTimeMillis();
		}
	}

	public void markGenerationWithComputationCompleted(final int totalPointsGenerated) {
		this.status = ActivityStatus.GENERATION_COMPLETED;
		this.generationWithComputationCompletedTime = System.currentTimeMillis();
		this.totalPointsGeneratedWithComputed = totalPointsGenerated;
	}

	public void markRenderingCompleted(final int totalPixelsRendered) {
		this.status = ActivityStatus.COMPLETED;
		this.renderingCompletedTime = System.currentTimeMillis();
		this.totalPixelsRendered = totalPixelsRendered;
	}

	public long getGenerationDurationMs() {
		if (generationWithComputationCompletedTime > 0 && startTime > 0) {
			final long generationDurationMs = generationWithComputationCompletedTime - startTime;
			return generationDurationMs;
		}
		return 0;
	}

	public long getTotalDurationMs() {
		if (renderingCompletedTime > 0 && startTime > 0) {
			final long totalDuration = renderingCompletedTime - startTime;
			return totalDuration;
		}
		return 0;
	}

	public long getRenderingDurationMs() {
		if (renderingCompletedTime > 0 && renderingStartTime > 0) {
			final long renderingDurationMs = renderingCompletedTime - renderingStartTime;
			return renderingDurationMs;
		}
		return 0;
	}

	public enum ActivityStatus {
		CREATED,
		GENERATION_STARTED,
		RENDERING_IN_PROGRESS,
		GENERATION_COMPLETED,
		COMPLETED
	}
}
