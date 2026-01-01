package net.iubris.ksm.renderer.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import net.iubris.ksm.common.dtos.MandelbrotResult;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionState {

	private String sessionId;
	private boolean active;
	private int totalExpectedPixels;
	private int completedPixels;
	private List<MandelbrotResult> results;
	private long startTime;
	private long endTime;

	public SessionState(final String sessionId) {
		this.sessionId = sessionId;
		this.active = false;
		this.totalExpectedPixels = 0;
		this.completedPixels = 0;
		this.results = new ArrayList<>();
		this.startTime = 0;
		this.endTime = 0;
	}

	public void startSession(final int totalPixels, final long timestamp) {
		this.active = true;
		this.totalExpectedPixels = totalPixels;
		this.completedPixels = 0;
		this.results.clear();
		this.startTime = timestamp;
		this.endTime = 0;
	}

	public void endSession(final long timestamp) {
		this.active = false;
		this.endTime = timestamp;
	}

	public void addResult(final MandelbrotResult result) {
		if (this.active) {
			this.results.add(result);
			this.completedPixels++;
		}
	}

	public double getCompletionPercentage() {
		if (totalExpectedPixels == 0) {
			return 0.0;
		}
		return (double) completedPixels / totalExpectedPixels * 100.0;
	}

	public boolean isComplete() {
		return totalExpectedPixels > 0 && completedPixels >= totalExpectedPixels;
	}
}
