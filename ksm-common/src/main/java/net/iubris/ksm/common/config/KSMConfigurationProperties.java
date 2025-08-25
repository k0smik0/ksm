package net.iubris.ksm.common.config;

import lombok.Data;
import lombok.extern.log4j.Log4j2;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@Log4j2
@Data
@ConfigurationProperties(prefix = "ksm")
@Component
public class KSMConfigurationProperties {

	private Endpoints endpoints;
	private Kafka kafka;

	@Data
	public static class Endpoints {
		private String kafka;
	}

	@Data
	public static class Kafka {
		private Streams streams;
		private Topics topics;

		@Data
		public static class Streams {
			private int threads; // 1
		}

		@Data
		public static class Topics {
			private String prefix;
			private String startGeneration; // "ksm-start-generation";
			private String mandelbrotData; // "ksm-mandelbrot-data";
			private String mandelbrotCalculated; // "ksm-mandelbrot-calculated";
			private String completion; // "ksm-completion";
			private String renderingComplete; // "ksm-rendering-complete";
		}
	}

}
