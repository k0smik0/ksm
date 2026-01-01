package net.iubris.ksm.common.dtos;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MandelbrotRequest {

	private String sessionId;
	private int width;
	private int height;

	private double focusPointReal;
	private double focusPointImag;
	private double magnification;
	private double leftSpan;
	private double rightSpan;
	private double verticalSpan;
	private int escapeThresholdAsMaxIterations;
	private String paletteType;

}
