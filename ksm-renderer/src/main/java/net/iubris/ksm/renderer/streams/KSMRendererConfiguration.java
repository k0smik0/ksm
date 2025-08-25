package net.iubris.ksm.renderer.streams;

import java.util.HashMap;
import java.util.Map;

import net.iubris.ksm.common.config.KSMConfigurationProperties;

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
public class KSMRendererConfiguration {

	@Bean
	public KafkaTemplate<String, Object> kafkaTemplate(final KSMConfigurationProperties ksmConfigurationProperties) {
		final Map<String, Object> configProps = new HashMap<>();
		configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, ksmConfigurationProperties.getEndpoints().getKafka());
		configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
		configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
		final DefaultKafkaProducerFactory<String, Object> kafkaProducerFactory = new DefaultKafkaProducerFactory<>(configProps);
		return new KafkaTemplate<>(kafkaProducerFactory);
	}

	/*-
	@Bean
	public KafkaTemplate<String, GenerationStartMessage> kafkaTemplateForGenerationStart(final KSMConfigurationProperties ksmConfigurationProperties) {
		final Map<String, Object> configProps = new HashMap<>();
		configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, ksmConfigurationProperties.getEndpoints().getKafka());
		configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
		configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
		final DefaultKafkaProducerFactory<String, GenerationStartMessage> kafkaProducerFactory = new DefaultKafkaProducerFactory<>(configProps);
		return new KafkaTemplate<>(kafkaProducerFactory);
	}
	
	@Bean
	public KafkaTemplate<String, RenderingCompletionMessage> kafkaTemplateForRenderingCompletionMessage(final KSMConfigurationProperties ksmConfigurationProperties) {
		final Map<String, Object> configProps = new HashMap<>();
		configProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, ksmConfigurationProperties.getEndpoints().getKafka());
		configProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
		configProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
		final DefaultKafkaProducerFactory<String, RenderingCompletionMessage> kafkaProducerFactory = new DefaultKafkaProducerFactory<>(configProps);
		return new KafkaTemplate<>(kafkaProducerFactory);
	}
	*/
}
