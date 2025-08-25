package net.iubris.ksm.generator.streams;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.dto.GenerationStartMessage;
import net.iubris.ksm.common.streams.KSMStreamsConfigurer;
import net.iubris.ksm.generator.service.GeneratorService;

import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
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
public class KSMGeneratorStreamsConfigurer extends KSMStreamsConfigurer {

	@Autowired
	private GeneratorService generatorService;

	@Override
	protected Topology buildTopology() {
		log.info("Initializing Kafka Streams for Mandelbrot calculation");

		final StreamsBuilder streamsBuilder = new StreamsBuilder();

		final Serde<GenerationStartMessage> generateDataSerde = Serdes
			.serdeFrom(
					new JsonSerializer<>(),
					new JsonDeserializer<>(GenerationStartMessage.class));
		final KStream<String, GenerationStartMessage> generateDataStream = streamsBuilder
			.stream(ksmConfigurationProperties.getKafka().getTopics().getStartGeneration(),
					Consumed.with(Serdes.String(), generateDataSerde));

		generateDataStream
			.foreach((k, startMessage) -> generatorService.generate(startMessage.getSessionId(), startMessage.getWidth(), startMessage.getHeight()));

		final Topology topology = streamsBuilder.build();
		return topology;
	}

}
