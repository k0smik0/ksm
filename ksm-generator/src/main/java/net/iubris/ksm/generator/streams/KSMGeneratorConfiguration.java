package net.iubris.ksm.generator.streams;

import java.util.HashMap;
import java.util.Map;

import net.iubris.ksm.common.config.KSMConfigurationProperties;
import net.iubris.ksm.common.dto.GenerationData;
import net.iubris.ksm.common.dto.MandelbrotGeneratedData;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonSerializer;

/**
 * @author massimiliano.leone@iubris.net
 *
 *         24 ago 2025
 *
 */
@Configuration
public class KSMGeneratorConfiguration {

	@Bean
	public KafkaTemplate<String, Object> kafkaTemplate(final KSMConfigurationProperties ksmConfigurationProperties) {
		final Map<String, Object> configProps = new HashMap<>();
		configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, ksmConfigurationProperties.getEndpoints().getKafka());
		configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
		configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
		final DefaultKafkaProducerFactory<String, Object> kafkaProducerFactory = new DefaultKafkaProducerFactory<>(configProps);
		return new KafkaTemplate<>(kafkaProducerFactory);
	}

	@Bean
	public KafkaTemplate<String, MandelbrotGeneratedData> kafkaTemplateForMandelbrotData(final KSMConfigurationProperties ksmConfigurationProperties) {
		final Map<String, Object> configProps = new HashMap<>();
		configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, ksmConfigurationProperties.getEndpoints().getKafka());
		configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
		configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
		final DefaultKafkaProducerFactory<String, MandelbrotGeneratedData> kafkaProducerFactory = new DefaultKafkaProducerFactory<>(configProps);
		return new KafkaTemplate<>(kafkaProducerFactory);
	}

	@Bean
	public KafkaTemplate<String, GenerationData> kafkaTemplateForGenerationCompletion(final KSMConfigurationProperties ksmConfigurationProperties) {
		final Map<String, Object> configProps = new HashMap<>();
		configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, ksmConfigurationProperties.getEndpoints().getKafka());
		configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
		configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, GenerationData.class);
		final DefaultKafkaProducerFactory<String, GenerationData> kafkaProducerFactory = new DefaultKafkaProducerFactory<>(configProps);
		final KafkaTemplate<String, GenerationData> kafkaTemplate = new KafkaTemplate<>(kafkaProducerFactory);
		return kafkaTemplate;
	}
}
