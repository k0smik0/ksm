package net.iubris.ksm.calculator.streams;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.calculator.service.CalculatorService;
import net.iubris.ksm.common.dtos.MandelbrotGenerationData;
import net.iubris.ksm.common.dtos.MandelbrotResult;
import net.iubris.ksm.common.streams.AbstractKSMStreamsConfigurer;

import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@Log4j2
@Configuration
public class KSMCalculatorStreamsConfigurer extends AbstractKSMStreamsConfigurer {

	@Autowired
	private CalculatorService calculatorService;

	@Override
	protected Topology buildTopology() {
		log.info("Initializing Kafka Streams for Mandelbrot calculation");

		final StreamsBuilder streamsBuilder = new StreamsBuilder();

		final Serde<MandelbrotGenerationData> mandelbrotDataSerde = Serdes
			.serdeFrom(
					new JsonSerializer<>(),
					new JsonDeserializer<>(MandelbrotGenerationData.class));
		final KStream<String, MandelbrotGenerationData> generateDataSstream = streamsBuilder
			.stream(ksmConfigurationProperties.getKafka().getTopics().getMandelbrotData(),
					Consumed.with(Serdes.String(), mandelbrotDataSerde));

		final KStream<String, MandelbrotResult> resultStream = generateDataSstream
			.map((k, data) -> {
				final MandelbrotResult result = calculatorService.calculateMandelbrot(data);
				if (log.isDebugEnabled()) {
					log.debug("Calculated point ({},{}) for sessionId: {} with {} iterations",
							data.getX(), data.getY(), data.getSessionId(), result.getIteration());
				}
				return new KeyValue<>(result.getSessionId(), result);
			});

		final Serde<MandelbrotResult> mandelbrotResultSerde = Serdes
			.serdeFrom(
					new JsonSerializer<>(),
					new JsonDeserializer<>(MandelbrotResult.class));
		resultStream
			.to(ksmConfigurationProperties.getKafka().getTopics().getMandelbrotCalculated(),
					Produced.with(Serdes.String(), mandelbrotResultSerde));
		log.info("Kafka Streams topology created for topics: {} -> {}",
				ksmConfigurationProperties.getKafka().getTopics().getMandelbrotData(),
				ksmConfigurationProperties.getKafka().getTopics().getMandelbrotCalculated());

		final Topology topology = streamsBuilder.build();
		return topology;
	}
}
