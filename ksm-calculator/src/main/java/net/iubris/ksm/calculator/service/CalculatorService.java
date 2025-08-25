package net.iubris.ksm.calculator.service;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.dto.MandelbrotGeneratedData;
import net.iubris.ksm.common.dto.MandelbrotResult;

import org.springframework.stereotype.Service;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@Log4j2
@Service
public class CalculatorService {

	private static final int MAX_ITERATIONS = 1000;

	public MandelbrotResult calculateMandelbrot(final MandelbrotGeneratedData data) {
		final double x0 = (data.getX() - data.getWidth() / 2.0) * 4.0 / data.getWidth();
		final double y0 = (data.getY() - data.getHeight() / 2.0) * 4.0 / data.getHeight();

		double x = 0.0;
		double y = 0.0;

		int iteration = 0;
		while (x * x + y * y <= 4 && iteration < MAX_ITERATIONS) {
			final double xtemp = x * x - y * y + x0;
			y = 2 * x * y + y0;
			x = xtemp;
			iteration++;
		}

		final MandelbrotResult result = new MandelbrotResult(
				data.getSessionId(),
				data.getX(),
				data.getY(),
				iteration);
		return result;
	}
}
