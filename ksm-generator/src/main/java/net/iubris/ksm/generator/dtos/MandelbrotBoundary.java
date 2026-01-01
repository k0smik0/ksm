package net.iubris.ksm.generator.dtos;

import lombok.Builder;
import lombok.RequiredArgsConstructor;

/**
 * Configuration for Mandelbrot set generation with custom zoom and viewport settings.
 *
 * @author massimiliano.leone@iubris.net
 *         30 dic 2025
 */
@Builder
@RequiredArgsConstructor
public class MandelbrotBoundary {

//	private static final int SCALE = 31;

	/**
	 * Real component of the focus point in the complex plane.
	 * The viewport will be centered around this point on the real axis.
	 * Default: -0.5 (interesting region near the main cardioid)
	 */
	private final double focusPointReal;

	/**
	 * Imaginary component of the focus point in the complex plane.
	 * The viewport will be centered around this point on the imaginary axis.
	 * Default: 0.0 (on the real axis)
	 */
	private final double focusPointImag;

	/**
	 * Magnification factor for zooming into the Mandelbrot set.
	 * Higher values provide more zoom. Default: 1.5x zoom
	 */
	private final double magnification;

	/**
	 * Span from focus point towards the left (negative real direction).
	 * This creates an asymmetric viewport to reduce empty space on the right.
	 * Default: 2.5 units
	 */
	private final double leftSpan;

	/**
	 * Span from focus point towards the right (positive real direction).
	 * Smaller than leftSpan to reduce padding on the right side.
	 * Default: 1.0 unit
	 */
	private final double rightSpan;

	/**
	 * Vertical span (both up and down from focus point).
	 * Default: 1.5 units
	 */
	private final double verticalSpan;

	/**
	 * Maximum number of iterations before considering a point as part of the Mandelbrot set.
	 * Higher values provide more detail but slower computation.
	 * Default: 256 iterations
	 */
//	@Getter
//	private final int escapeThreshold;

	/**
	 * Calculates the minimum real coordinate of the viewport.
	 * Takes into account the focus point, left span, and magnification.
	 *
	 * @return minimum real value for the complex plane viewport
	 */
	public double getMinReal() {
		// return focusPointReal.subtract(leftSpan.divide(magnification, SCALE, RoundingMode.HALF_UP));
		return focusPointReal - leftSpan / magnification;
	}

	/**
	 * Calculates the maximum real coordinate of the viewport.
	 * Takes into account the focus point, right span, and magnification.
	 *
	 * @return maximum real value for the complex plane viewport
	 */
	public double getMaxReal() {
		// return focusPointReal.add(rightSpan.divide(magnification, SCALE, RoundingMode.HALF_UP));
		return focusPointReal + rightSpan / magnification;
	}

	/**
	 * Calculates the minimum imaginary coordinate of the viewport.
	 * Takes into account the focus point, vertical span, and magnification.
	 *
	 * @return minimum imaginary value for the complex plane viewport
	 */
	public double getMinImag() {
		// return focusPointImag.subtract(verticalSpan.divide(magnification, SCALE, RoundingMode.HALF_UP));
		return focusPointImag - verticalSpan / magnification;
	}

	/**
	 * Calculates the maximum imaginary coordinate of the viewport.
	 * Takes into account the focus point, vertical span, and magnification.
	 *
	 * @return maximum imaginary value for the complex plane viewport
	 */
	public double getMaxImag() {
		// return focusPointImag.add(verticalSpan.divide(magnification, SCALE, RoundingMode.HALF_UP));
		return focusPointImag + verticalSpan / magnification;
	}

	/**
	 * Gets the maximum number of iterations for escape computation.
	 *
	 * @return the escape threshold value
	 */
//	public int getMaxIterations() {
//		return escapeThreshold;
//	}

	/**
	 * Computes the escape time for a given point in the complex plane using the Mandelbrot iteration.
	 * The iteration formula is: z(n+1) = z(n)² + c, where c is the complex number (real + imag*i)
	 * and z starts at 0.
	 * A point escapes if |z| > 2 (magnitude squared > 4).
	 * If the point doesn't escape within the threshold, it's considered part of the Mandelbrot set.
	 *
	 * @param real the real component of the complex number c
	 * @param imag the imaginary component of the complex number c
	 * @return an IterationResult containing the number of iterations and final z values
	 */
	/*-
	public IterationResult computeEscape(final BigDecimal real, final BigDecimal imag) {
		BigDecimal zReal = BigDecimal.ZERO; // Real part of z, starts at 0
		BigDecimal zImag = BigDecimal.ZERO; // Imaginary part of z, starts at 0
		int count = 0;

		while (count < escapeThreshold) {
			// Compute |z|² = zReal² + zImag²
			final BigDecimal magnitudeSquared = (zReal.multiply(zReal)).add((zImag.multiply(zImag)));
			// Check if point has escaped (|z|² > 4)
			// magnitudeSquared > 4
			if (magnitudeSquared.compareTo(BigDecimal.valueOf(4)) > 0) {
				return new IterationResult(count, zReal, zImag);
			}

			// Compute z² + c using (a+bi)² = (a²-b²) + (2ab)i
			final BigDecimal nextReal = ((zReal.multiply(zReal)).subtract((zImag.multiply(zImag)))).add(real);
			zImag = (BigDecimal.valueOf(2).multiply(zReal).multiply(zImag)).add(imag);
			zReal = nextReal;
			count++;
		}

		// Point didn't escape - it's in the Mandelbrot set
		return new IterationResult(count, zReal, zImag);
	}
	*/

	/**
	 * Result of a Mandelbrot escape computation.
	 * Contains the iteration count at which the point escaped (or max iterations if it didn't escape)
	 * and the final values of the iterated complex number z.
	 * The final z values are useful for continuous coloring algorithms that smooth color gradients.
	 */
	/*-
	public static class IterationResult {
	
		public final int iterations;

		public final BigDecimal finalReal;

		public final BigDecimal finalImag;
	
		public IterationResult(final int iterations, final BigDecimal finalReal, final BigDecimal finalImag) {
			this.iterations = iterations;
			this.finalReal = finalReal;
			this.finalImag = finalImag;
		}
	}
	*/
}
