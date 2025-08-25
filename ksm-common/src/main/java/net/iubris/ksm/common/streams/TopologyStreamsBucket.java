package net.iubris.ksm.common.streams;

import lombok.Data;

import org.apache.kafka.streams.KafkaStreams;
import org.springframework.stereotype.Component;

/**
 * @author massimiliano.leone@iubris.net
 *
 *         23 ago 2025
 *
 */
@Data
@Component
public class TopologyStreamsBucket {

	private KafkaStreams kafkaStreams;

}
