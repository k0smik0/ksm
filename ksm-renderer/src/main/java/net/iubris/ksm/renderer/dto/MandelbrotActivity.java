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
    private long generationCompletedTime;
    private long renderingCompletedTime;
    private int dataReceivedCount = 0;
    private int totalPixelsRendered = 0;
    private int width;
    private int height;
    private int totalPointsGenerated;

    public MandelbrotActivity(String sessionId) {
        this.sessionId = sessionId;
        this.status = ActivityStatus.CREATED;
    }

    public void markGenerationStarted(int width, int height) {
        this.status = ActivityStatus.GENERATION_STARTED;
        this.startTime = System.currentTimeMillis();
        this.width = width;
        this.height = height;
    }

    public void incrementDataReceived() {
        this.dataReceivedCount++;
        if (this.status == ActivityStatus.GENERATION_STARTED) {
            this.status = ActivityStatus.RENDERING_IN_PROGRESS;
        }
    }

    public void markGenerationCompleted(int totalPointsGenerated) {
        this.status = ActivityStatus.GENERATION_COMPLETED;
        this.generationCompletedTime = System.currentTimeMillis();
        this.totalPointsGenerated = totalPointsGenerated;
    }

    public void markRenderingCompleted(int totalPixelsRendered) {
        this.status = ActivityStatus.COMPLETED;
        this.renderingCompletedTime = System.currentTimeMillis();
        this.totalPixelsRendered = totalPixelsRendered;
    }

    public long getTotalDurationMs() {
        if (renderingCompletedTime > 0 && startTime > 0) {
            return renderingCompletedTime - startTime;
        }
        return 0;
    }

    public long getGenerationDurationMs() {
        if (generationCompletedTime > 0 && startTime > 0) {
            return generationCompletedTime - startTime;
        }
        return 0;
    }

    public long getRenderingDurationMs() {
        if (renderingCompletedTime > 0 && generationCompletedTime > 0) {
            return renderingCompletedTime - generationCompletedTime;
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
