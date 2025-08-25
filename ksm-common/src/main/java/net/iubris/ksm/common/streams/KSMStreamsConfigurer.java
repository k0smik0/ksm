package net.iubris.ksm.common.streams;

import java.util.HashMap;
import java.util.Map;

import jakarta.annotation.PostConstruct;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.config.KSMConfigurationProperties;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.errors.DeserializationExceptionHandler;
import org.apache.kafka.streams.errors.ErrorHandlerContext;
import org.apache.kafka.streams.errors.LogAndContinueExceptionHandler;
import org.apache.kafka.streams.errors.ProcessingExceptionHandler;
import org.apache.kafka.streams.errors.ProductionExceptionHandler;
import org.apache.kafka.streams.errors.StreamsUncaughtExceptionHandler.StreamThreadExceptionResponse;
import org.apache.kafka.streams.processor.ProcessorContext;
import org.apache.kafka.streams.processor.api.Record;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.config.KafkaStreamsConfiguration;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@Log4j2
public abstract class KSMStreamsConfigurer {

	@Value("${spring.application.name}")
	private String applicationName;

	@Autowired
	protected KSMConfigurationProperties ksmConfigurationProperties;

	@Autowired
	private TopologyStreamsBucket topologyStreamsBucket;

	@PostConstruct
	private void init() {
		start();
	}

	private void start() {
		final Topology topology = buildTopology();
		log.info("topology: begin");
		log.info(topology.describe().toString());
		log.info("topology: end");

		final KafkaStreamsConfiguration kafkaStreamsConfiguration = KSMStreamsConfigurer.buildKafkaStreamsConfiguration(ksmConfigurationProperties, applicationName);

		final StreamsConfig streamsConfig = new StreamsConfig(kafkaStreamsConfiguration.asProperties());
		final KafkaStreams kafkaStreams = new KafkaStreams(topology, streamsConfig);
		topologyStreamsBucket.setKafkaStreams(kafkaStreams);
		kafkaStreams.setUncaughtExceptionHandler(exception -> StreamThreadExceptionResponse.REPLACE_THREAD);
		kafkaStreams.start();
	}

	protected abstract Topology buildTopology();

	public static KafkaStreamsConfiguration buildKafkaStreamsConfiguration(
			final KSMConfigurationProperties ksmConfigurationProperties,
			final String applicationName) {
		final Map<String, Object> properties = new HashMap<>();
		properties.put(StreamsConfig.APPLICATION_ID_CONFIG, applicationName);
		properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, ksmConfigurationProperties.getEndpoints().getKafka());
//		props.put(StreamsConfig.STATE_DIR_CONFIG, stateDir);
		properties.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
		properties.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass());

		properties.put(StreamsConfig.DESERIALIZATION_EXCEPTION_HANDLER_CLASS_CONFIG, LogAndContinueExceptionHandler.class.getName());
		properties.put(StreamsConfig.NUM_STREAM_THREADS_CONFIG, ksmConfigurationProperties.getKafka().getStreams().getThreads());

		properties.put(StreamsConfig.PROCESSING_GUARANTEE_CONFIG, StreamsConfig.EXACTLY_ONCE_V2);
//		props.put(StreamsConfig.CACHE_MAX_BYTES_BUFFERING_CONFIG, 10 * 1024 * 1024L);

		properties.put(StreamsConfig.DESERIALIZATION_EXCEPTION_HANDLER_CLASS_CONFIG, StreamsDeserializationErrorHandlerLogAndContinue.class.getName());
//		properties.put(StreamsConfig.PROCESSING_EXCEPTION_HANDLER_CLASS_CONFIG, StreamsProcessingErrorHandlerLogAndContinue.class.getName());
		properties.put(StreamsConfig.PRODUCTION_EXCEPTION_HANDLER_CLASS_CONFIG, StreamsProductionErrorHandlerLogAndContinue.class.getName());

		return new KafkaStreamsConfiguration(properties);
	}

	@Log4j2
	public static class StreamsDeserializationErrorHandlerLogAndContinue implements DeserializationExceptionHandler {
		@Override
		public void configure(final Map<String, ?> configs) {}

		@Override
		public DeserializationHandlerResponse handle(final ProcessorContext context, final ConsumerRecord<byte[], byte[]> record, final Exception exception) {
			log.error("Error deserializing record with key {} and value {} in topic-partition-offset {}-{}-{}",
					record.key(),
					record.value(),
					record.topic(),
					record.partition(),
					record.offset(),
					exception);
			return DeserializationHandlerResponse.CONTINUE;
		}
	}

	@Log4j2
	public static class StreamsProcessingErrorHandlerLogAndContinue implements ProcessingExceptionHandler {
		@Override
		public void configure(final Map<String, ?> configs) {}

		@Override
		public ProcessingHandlerResponse handle(final ErrorHandlerContext context, final Record<?, ?> record, final Exception exception) {
			log.error("Error processing record with key {} and value {} in topic-partition-offset {}-{}-{}",
					record.key(),
					record.value(),
					context.topic(),
					context.partition(),
					context.offset(),
					exception);
			return ProcessingHandlerResponse.CONTINUE;
		}
	}

	@Log4j2
	public static class StreamsProductionErrorHandlerLogAndContinue implements ProductionExceptionHandler {
		@Override
		public void configure(final Map<String, ?> configs) {}

		@Override
		public ProductionExceptionHandlerResponse handle(final ProducerRecord<byte[], byte[]> record, final Exception exception) {
			log.error("Error producing record with key {} and value {} to topic-partition {}-{}",
					record.key(),
					record.value(),
					record.topic(),
					record.partition(),
					exception);
			return ProductionExceptionHandlerResponse.CONTINUE;
		}
	}

}
