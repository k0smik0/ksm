package net.iubris.ksm.renderer.streams;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.dtos.MandelbrotRequest;
import net.iubris.ksm.common.dtos.MandelbrotResult;
import net.iubris.ksm.common.dtos.SessionGenerationData;
import net.iubris.ksm.renderer.dto.MandelbrotActivity;
import net.iubris.ksm.renderer.dto.RenderingCompletionMessage;
import net.iubris.ksm.renderer.service.UpdaterService;

@Log4j2
@AllArgsConstructor
public class RendererAggregator
//implements Aggregator<String, MandelbrotActivity, KeyValue<String, MandelbrotActivity>>
{

	private final UpdaterService updaterService;

	public MandelbrotActivity doOnStart(final String sessionId, final MandelbrotRequest mandelbrotRequest, final MandelbrotActivity currentActivity) {
		// Initialize if first time
		if (currentActivity.getSessionId() == null) {
			currentActivity.setSessionId(sessionId);
		}

		currentActivity.markGenerationStarted(mandelbrotRequest.getWidth(), mandelbrotRequest.getHeight());
		updaterService.clearImage(sessionId);
		log.info("Generation started for session: {} - image cleared", sessionId);

		return currentActivity;
	}

	public MandelbrotActivity doOnData(final String sessionId, final MandelbrotResult result, final MandelbrotActivity currentActivity) {
		// Initialize if first time
		if (currentActivity.getSessionId() == null) {
			currentActivity.setSessionId(sessionId);
		}

		// Render the pixel with multicolor gradient using final z values
//		final int color = updaterService.getColor(result.getIteration(), result.getFinalReal(), result.getFinalImag());
		updaterService.updatePixelInImage(sessionId, result.getX(), result.getY(), result.getColor());

		currentActivity.incrementDataReceived();
		log.debug("Rendered pixel at ({}, {}) for session: {}", result.getX(), result.getY(), sessionId);

		return currentActivity;
	}

	public MandelbrotActivity doOnGenerationWithComputationCompletion(final String sessionId, final SessionGenerationData completionMessage, final MandelbrotActivity currentActivity) {
		// Initialize if first time - really ?
		if (currentActivity.getSessionId() == null) {
			currentActivity.setSessionId(sessionId);
		}

		currentActivity.markGenerationWithComputationCompleted(completionMessage.getTotalPointsGenerated());
		log.info("Mandelbrot generation completed for session: {}", sessionId);

		return currentActivity;
	}

	public MandelbrotActivity doOnRenderingCompletion(final String sessionId, final RenderingCompletionMessage renderingMessage, final MandelbrotActivity currentActivity) {
		// Initialize if first time - really ?
		if (currentActivity.getSessionId() == null) {
			currentActivity.setSessionId(sessionId);
		}

		currentActivity.markRenderingCompleted(renderingMessage.getTotalPixelsRendered());
		log.info("Rendering cycle complete for session: {}", sessionId);

		return currentActivity;
	}

}
