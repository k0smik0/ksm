package net.iubris.ksm.generator.streams;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.dtos.MandelbrotRequest;
import net.iubris.ksm.common.exceptions.KSMException;
import net.iubris.ksm.common.streams.AbstractKSMStreamsConfigurer;
import net.iubris.ksm.generator.service.GeneratorService;

import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

/**
 * @author massimiliano.leone@iubris.net
 *         20 ago 2025
 */
@Log4j2
@RequiredArgsConstructor
@Configuration
public class KSMGeneratorStreamsConfigurer extends AbstractKSMStreamsConfigurer {

	private final GeneratorService generatorService;

	@Override
	protected Topology buildTopology() {
		log.info("Initializing Kafka Streams for Mandelbrot calculation");

		final StreamsBuilder streamsBuilder = new StreamsBuilder();

		final Serde<MandelbrotRequest> generateDataSerde = Serdes
			.serdeFrom(
					new JsonSerializer<>(),
					new JsonDeserializer<>(MandelbrotRequest.class));
		final KStream<String, MandelbrotRequest> generateDataStream = streamsBuilder
			.stream(ksmConfigurationProperties.getKafka().getTopics().getStartGeneration(),
					Consumed.with(Serdes.String(), generateDataSerde));

		generateDataStream
			.peek((k, v) -> log.info("Processing Mandelbrot generation request:{}", v))
			.foreach((k, mandelbrotRequest) -> {
				try {
					generatorService.generate(mandelbrotRequest);
				} catch (final KSMException e) {
					log.error("Error during Mandelbrot generation for request:" + mandelbrotRequest, e);
				}
			});

		final Topology topology = streamsBuilder.build();
		return topology;
	}

}
