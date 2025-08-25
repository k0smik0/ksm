package net.iubris.ksm.renderer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Message indicating the status of rendering completion
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenderingCompletionMessage {

    private String sessionId;
    private RenderingStatus status;
    private long completionTime;
    private long renderingDurationMs;
    private int totalPixelsRendered;

    public RenderingCompletionMessage(String sessionId, RenderingStatus status) {
        this.sessionId = sessionId;
        this.status = status;
        this.completionTime = System.currentTimeMillis();
    }
}
