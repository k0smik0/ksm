package net.iubris.ksm.calculator.color;

import java.math.BigDecimal;
import java.math.MathContext;

import net.iubris.ksm.common.dtos.PaletteType;

/**
 * Generates color palettes for Mandelbrot set visualization with smooth gradients.
 * Supports multi-color gradients with interpolation between color stops.
 *
 * @author massimiliano.leone@iubris.net
 *         30 dic 2025
 */
public class PaletteGenerator {

	private static class ColorStop {
		double position;
		int red;
		int green;
		int blue;

		ColorStop(final double pos, final int r, final int g, final int b) {
			this.position = pos;
			this.red = r;
			this.green = g;
			this.blue = b;
		}
	}

	private static final int SCALE_FOR_DECIMAL128 = 34;

	// High-precision mathematical constants
	private static final BigDecimal PI = BigDecimalUtils.PI_WITH_DECIMAL_31;
	private static final BigDecimal TWO_PI = PI.multiply(BigDecimal.valueOf(2));
	// Phase shifts: 120° = 2π/3, 240° = 4π/3
	private static final BigDecimal PHASE_SHIFT_120 = TWO_PI.divide(BigDecimal.valueOf(3), MathContext.DECIMAL128);
	private static final BigDecimal PHASE_SHIFT_240 = TWO_PI.multiply(BigDecimal.valueOf(2)).divide(BigDecimal.valueOf(3), MathContext.DECIMAL128);

	// Define custom color gradient stops
	private final ColorStop[] spectrum = {
			new ColorStop(0.0, 0, 0, 255), // Deep blue
			new ColorStop(0.16, 0, 255, 255), // Cyan
			new ColorStop(0.33, 0, 255, 0), // Green
			new ColorStop(0.5, 255, 255, 0), // Yellow
			new ColorStop(0.67, 255, 128, 0), // Orange
			new ColorStop(0.84, 255, 0, 128), // Pink
			new ColorStop(1.0, 128, 0, 255) // Purple
	};

	public int[] computeColor(final int iterations, final int maxIter, final double escapeReal, final double escapeImag, final PaletteType paletteType) {
		if (iterations >= maxIter) {
			return new int[] { 0, 0, 0 }; // Interior is black
		}

		// Continuous coloring technique

		// sqrt(re^2 + im^2)
		/*-
		final BigDecimal magnitudeSquared = escapeReal.multiply(escapeReal).add(escapeImag.multiply(escapeImag));
		final BigDecimal magnitude = magnitudeSquared.sqrt(MathContext.DECIMAL128);
		*/
		final double magnitude = Math.sqrt(escapeReal * escapeReal + escapeImag * escapeImag);

		// ln(ln(magnitude)) / ln(2)
		/*-
		final BigDecimal smoothing = BigDecimalUtils.ln(BigDecimalUtils.ln(magnitude, SCALE_FOR_DECIMAL128), SCALE_FOR_DECIMAL128)
			.divide(BigDecimalUtils.ln(BigDecimal.valueOf(2.0), SCALE_FOR_DECIMAL128),
					MathContext.DECIMAL128);
		*/
		final double smoothing = Math.log(Math.log(magnitude)) / Math.log(2.0);

		// final BigDecimal continuousIndex = BigDecimal.valueOf(iterations + 1).subtract(smoothing);
		final double continuousIndex = iterations + 1 - smoothing;

		// Normalize to [0, 1]
		// final BigDecimal normalizedPosition =
		// (continuousIndex.divide(BigDecimal.valueOf(maxIter))).divide(BigDecimal.valueOf(100)).multiply(BigDecimal.ONE);
		final double normalizedPosition = (continuousIndex / maxIter) % 1.0;

		return switch (paletteType) {
			case SPECTRUM_INTERPOLATION -> computeColorBySpectrumInterpolation(normalizedPosition);
			case PHASE_SHIFTED_SINE_WAVES -> computeColorByPhaseShiftedSineWaves(normalizedPosition);
			default -> throw new IllegalArgumentException("Unsupported palette type");
		};
	}

	private int[] computeColorBySpectrumInterpolation(final double position) {
		// Find surrounding color stops
		ColorStop lower = spectrum[0];
		ColorStop upper = spectrum[spectrum.length - 1];

		for (int i = 0; i < spectrum.length - 1; i++) {
			if (position >= spectrum[i].position && position <= spectrum[i + 1].position) {
				lower = spectrum[i];
				upper = spectrum[i + 1];
				break;
			}
		}

		// Linear interpolation between stops
		final double range = upper.position - lower.position;
		final double localPosition = (position - lower.position) / range;

		final int red = (int) (lower.red + (upper.red - lower.red) * localPosition);
		final int green = (int) (lower.green + (upper.green - lower.green) * localPosition);
		final int blue = (int) (lower.blue + (upper.blue - lower.blue) * localPosition);

		return new int[] {
				Math.min(255, Math.max(0, red)),
				Math.min(255, Math.max(0, green)),
				Math.min(255, Math.max(0, blue))
		};
	}

	/**
	 * BigDecimal version of spectrum interpolation for high-precision color computation.
	 *
	 * @param position normalized position between 0 and 1 as BigDecimal
	 * @return RGB color array
	 */
	private int[] computeColorBySpectrumInterpolation(final BigDecimal position) {
		// Find surrounding color stops using BigDecimal comparisons to maintain precision
		ColorStop lower = spectrum[0];
		ColorStop upper = spectrum[spectrum.length - 1];

		for (int i = 0; i < spectrum.length - 1; i++) {
			final BigDecimal currentPos = BigDecimal.valueOf(spectrum[i].position);
			final BigDecimal nextPos = BigDecimal.valueOf(spectrum[i + 1].position);

			if (position.compareTo(currentPos) >= 0 && position.compareTo(nextPos) <= 0) {
				lower = spectrum[i];
				upper = spectrum[i + 1];
				break;
			}
		}

		// Linear interpolation between stops using BigDecimal
		final BigDecimal lowerPos = BigDecimal.valueOf(lower.position);
		final BigDecimal upperPos = BigDecimal.valueOf(upper.position);
		final BigDecimal range = upperPos.subtract(lowerPos);
		final BigDecimal localPosition = position.subtract(lowerPos)
			.divide(range, MathContext.DECIMAL128);

		// Calculate color components with BigDecimal precision
		final BigDecimal redDiff = BigDecimal.valueOf(upper.red - lower.red);
		final BigDecimal greenDiff = BigDecimal.valueOf(upper.green - lower.green);
		final BigDecimal blueDiff = BigDecimal.valueOf(upper.blue - lower.blue);

		final int red = lower.red + localPosition.multiply(redDiff).intValue();
		final int green = lower.green + localPosition.multiply(greenDiff).intValue();
		final int blue = lower.blue + localPosition.multiply(blueDiff).intValue();

		return new int[] {
				Math.min(255, Math.max(0, red)),
				Math.min(255, Math.max(0, green)),
				Math.min(255, Math.max(0, blue))
		};
	}

	/**
	 * Alternative: Parametric color wave function using phase-shifted sine waves.
	 *
	 * @param normalizedValue value between 0 and 1
	 * @return RGB color array
	 */
	private int[] computeColorByPhaseShiftedSineWaves(final double normalizedValue) {
		final double frequency = 2.0 * Math.PI;

		final int red = (int) (128 + 127 * Math.sin(frequency * normalizedValue));
		final int green = (int) (128 + 127 * Math.sin(frequency * normalizedValue + 2.094)); // 120° phase
		final int blue = (int) (128 + 127 * Math.sin(frequency * normalizedValue + 4.189)); // 240° phase

		return new int[] { red, green, blue };
	}

	/**
	 * BigDecimal version: Parametric color wave function using phase-shifted sine waves.
	 * Uses high-precision arithmetic for smooth color transitions.
	 *
	 * @param normalizedValue value between 0 and 1 as BigDecimal
	 * @return RGB color array
	 */
	private int[] computeColorByPhaseShiftedSineWaves(final BigDecimal normalizedValue) {
		// Calculate frequency * normalizedValue (frequency = 2π)
		final BigDecimal freqTimesValue = TWO_PI.multiply(normalizedValue);

		// Calculate sine values with phase shifts (0°, 120°, 240°)
		final BigDecimal sinRed = BigDecimalUtils.sin(freqTimesValue, SCALE_FOR_DECIMAL128);
		final BigDecimal sinGreen = BigDecimalUtils.sin(freqTimesValue.add(PHASE_SHIFT_120), SCALE_FOR_DECIMAL128);
		final BigDecimal sinBlue = BigDecimalUtils.sin(freqTimesValue.add(PHASE_SHIFT_240), SCALE_FOR_DECIMAL128);

		// Calculate color components: 128 + 127 * sin(x)
		final BigDecimal base = BigDecimal.valueOf(128);
		final BigDecimal amplitude = BigDecimal.valueOf(127);

		final int red = base.add(amplitude.multiply(sinRed)).intValue();
		final int green = base.add(amplitude.multiply(sinGreen)).intValue();
		final int blue = base.add(amplitude.multiply(sinBlue)).intValue();

		return new int[] {
				Math.min(255, Math.max(0, red)),
				Math.min(255, Math.max(0, green)),
				Math.min(255, Math.max(0, blue))
		};
	}
}
