package net.iubris.ksm.renderer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionControl {

    private String sessionId;
    private ControlType type; // START or END
    private int totalPixels; // Expected total pixels for the session (only for START)
    private long timestamp;

    public enum ControlType {
        START, END
    }
}
