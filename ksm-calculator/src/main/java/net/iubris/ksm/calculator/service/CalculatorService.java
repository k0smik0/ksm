package net.iubris.ksm.calculator.service;

import java.awt.Color;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.calculator.color.PaletteGenerator;
import net.iubris.ksm.common.dtos.MandelbrotGenerationData;
import net.iubris.ksm.common.dtos.MandelbrotResult;
import net.iubris.ksm.common.dtos.PaletteType;

import org.springframework.stereotype.Service;

/**
 * @author massimiliano.leone@iubris.net
 *         20 ago 2025
 */
@Log4j2
@Service
public class CalculatorService {

//	private static final int MAX_ITERATIONS = 256;

	private final PaletteGenerator paletteGenerator = new PaletteGenerator();

	public MandelbrotResult calculateMandelbrot(final MandelbrotGenerationData data) {

		final IterationResult iterationResult = computeEscape(data);

		final int color = getColor(iterationResult.iterations, data.getMaxIterations(), iterationResult.finalReal, iterationResult.finalImag, data.getPaletteType());

		// Return result with final z values for continuous coloring
		final MandelbrotResult result = new MandelbrotResult(
				data.getSessionId(),
				data.getX(),
				data.getY(),
				iterationResult.iterations,
				iterationResult.finalReal,
				iterationResult.finalImag,
				color);
		return result;
	}

	// Use viewport bounds from data for custom zoom
	private IterationResult computeEscape(final MandelbrotGenerationData data) {
//		final double real = minReal + (x / width) * (maxReal - minReal)
		/*-
		final BigDecimal real = data.getMinReal().add(
				BigDecimal.valueOf(data.getX())
					.divide(BigDecimal.valueOf(data.getWidth()), 10, RoundingMode.HALF_UP)
					.multiply(data.getMaxReal().subtract(data.getMinReal())));
		*/
		final double real = data.getMinReal() + ((double)data.getX() / data.getWidth()) * (data.getMaxReal() - data.getMinReal());

		// minImag + (y / height) * (maxImag - minImag)
		/*-
		final BigDecimal imag = data.getMinImag().add(
				BigDecimal.valueOf(data.getY())
					.divide(BigDecimal.valueOf(data.getHeight()), 10, RoundingMode.HALF_UP)
					.multiply(data.getMaxImag().subtract(data.getMinImag())));
		*/
		final double imag = data.getMinImag() + ((double)data.getY() / data.getHeight()) * (data.getMaxImag() - data.getMinImag());

		/*-
		BigDecimal zReal = BigDecimal.ZERO;
		BigDecimal zImag = BigDecimal.ZERO;
		*/
		double zReal = 0;
		double zImag = 0;

		int iteration = 0;

		// Mandelbrot iteration
		final int maxIterations = data.getMaxIterations();
		while (iteration < maxIterations) {
			// magnitudeSquared = zReal^2 + zImag^2
//			final BigDecimal magnitudeSquared = zReal.multiply(zReal).add(zImag.multiply(zImag));
			final double magnitudeSquared = zReal * zReal + zImag * zImag;
//			if (magnitudeSquared.compareTo(BigDecimal.valueOf(4.0)) > 0) {
			if (magnitudeSquared > 4) {
				break;
			}

			// z = z^2 + c
			/*-
			final BigDecimal nextReal = zReal.multiply(zReal)
				.subtract(zImag.multiply(zImag))
				.add(real);
			*/
			final double nextReal = zReal * zReal - zImag * zImag + real;

			// zImag = 2 * zReal * zImag + imag
			/*-
			zImag = BigDecimal.valueOf(2.0)
				.multiply(zReal)
				.multiply(zImag)
				.add(imag);
			*/
			zImag = 2.0 * zReal * zImag + imag;

			zReal = nextReal;

			iteration++;
		}

		// Point didn't escape - it's in the Mandelbrot set
		return new IterationResult(iteration, zReal, zImag);
	}

	private int getColor(final int iteration, final int maxIterations, final double finalReal, final double finalImag, final PaletteType paletteType) {
		// Use PaletteGenerator with continuous coloring for multicolor gradient
		final int[] rgb = paletteGenerator.computeColor(iteration, maxIterations, finalReal, finalImag, paletteType);
		return new Color(rgb[0], rgb[1], rgb[2]).getRGB();
	}

	public static class IterationResult {
		/**
		 * Number of iterations before escape, or max iterations if point is in the set.
		 */
		public final int iterations;

		/**
		 * Real component of z at the time of escape or end of iterations.
		 */
		public final double finalReal;

		/**
		 * Imaginary component of z at the time of escape or end of iterations.
		 */
		public final double finalImag;

		/**
		 * Constructs an iteration result.
		 *
		 * @param iterations the number of iterations performed
		 * @param finalReal  the final real component of z
		 * @param finalImag  the final imaginary component of z
		 */
		public IterationResult(final int iterations, final double finalReal, final double finalImag) {
			this.iterations = iterations;
			this.finalReal = finalReal;
			this.finalImag = finalImag;
		}
	}

}
