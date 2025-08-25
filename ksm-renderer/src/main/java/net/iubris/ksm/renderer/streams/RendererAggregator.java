package net.iubris.ksm.renderer.streams;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.dto.GenerationData;
import net.iubris.ksm.common.dto.GenerationStartMessage;
import net.iubris.ksm.common.dto.MandelbrotResult;
import net.iubris.ksm.renderer.dto.MandelbrotActivity;
import net.iubris.ksm.renderer.dto.RenderingCompletionMessage;
import net.iubris.ksm.renderer.service.UpdaterService;

@Log4j2
@AllArgsConstructor
public class RendererAggregator
//implements Aggregator<String, MandelbrotActivity, KeyValue<String, MandelbrotActivity>>
{

	private final UpdaterService updaterService;

	/*-
	@Override
	public KeyValue<String, MandelbrotActivity> apply(final String key, final MandelbrotActivity value, final KeyValue<String, MandelbrotActivity> aggregate) {
		return null;
	}
	*/

	public MandelbrotActivity applyForStart(final String sessionId, final GenerationStartMessage startMessage, final MandelbrotActivity currentActivity) {
		// Initialize if first time
		if (currentActivity.getSessionId() == null) {
			currentActivity.setSessionId(sessionId);
		}

		currentActivity.markGenerationStarted(startMessage.getWidth(), startMessage.getHeight());
		updaterService.clearImage();
		log.info("Generation started for session: {} - image cleared", sessionId);

		return currentActivity;
	}

	public MandelbrotActivity applyForData(final String sessionId, final MandelbrotResult result, final MandelbrotActivity currentActivity) {
		// Initialize if first time
		if (currentActivity.getSessionId() == null) {
			currentActivity.setSessionId(sessionId);
		}

		// Render the pixel as part of processing
		final int color = updaterService.getColor(result.getIteration());
		updaterService.updatePixelInImage(result.getX(), result.getY(), color);

		currentActivity.incrementDataReceived();
		log.debug("Rendered pixel at ({}, {}) for session: {}", result.getX(), result.getY(), sessionId);

		return currentActivity;
	}

	public MandelbrotActivity applyForCompletion(final String sessionId, final GenerationData completionMessage, final MandelbrotActivity currentActivity) {
		// Initialize if first time
		if (currentActivity.getSessionId() == null) {
			currentActivity.setSessionId(sessionId);
		}

		currentActivity.markGenerationCompleted(completionMessage.getTotalPointsGenerated());
		log.info("Mandelbrot generation completed for session: {}", sessionId);

		return currentActivity;
	}

	public MandelbrotActivity applyForRenderingComplete(final String sessionId, final RenderingCompletionMessage renderingMessage, final MandelbrotActivity currentActivity) {
		// Initialize if first time
		if (currentActivity.getSessionId() == null) {
			currentActivity.setSessionId(sessionId);
		}

		currentActivity.markRenderingCompleted(renderingMessage.getTotalPixelsRendered());
		log.info("Rendering cycle complete for session: {}", sessionId);

		return currentActivity;
	}

}
