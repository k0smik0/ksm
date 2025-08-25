package net.iubris.ksm.renderer.service;

import net.iubris.ksm.common.streams.TopologyStreamsBucket;
import net.iubris.ksm.renderer.dto.RenderingMetrics;
import net.iubris.ksm.renderer.streams.KSMRendererStreamsConfigurer;

import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StatusService {

	@Autowired
	private TopologyStreamsBucket topologyStreamsBucket;

	public String getCurrentProcessingStatus(final String sessionId) {
		try {
			final KafkaStreams kafkaStreams = topologyStreamsBucket.getKafkaStreams();
			if (kafkaStreams == null || kafkaStreams.state() != KafkaStreams.State.RUNNING) {
				return "STREAMS_NOT_RUNNING";
			}

			final ReadOnlyKeyValueStore<String, RenderingMetrics> metricsStore = kafkaStreams.store(
					StoreQueryParameters.fromNameAndType(KSMRendererStreamsConfigurer.AGGREGATING_STORE, QueryableStoreTypes.keyValueStore()));

			final RenderingMetrics currentMetrics = metricsStore.get(sessionId);
			if (currentMetrics == null) {
				return "NO_ACTIVE_SESSION";
			}

			if (currentMetrics.isComplete()) {
				return "COMPLETED - Received: %d pixels, Rendering took: %dms, Offset: %dms".formatted(currentMetrics.getTotalPixelsReceived(),
						currentMetrics.getRenderingDuration(), currentMetrics.getRenderingOffset());
			}
			if (currentMetrics.getTotalPixelsReceived() > 0) {
				return "PROCESSING - Received: %d pixels".formatted(currentMetrics.getTotalPixelsReceived());
			}

			return "IDLE";
		} catch (final Exception e) {
			return "ERROR: " + e.getMessage();
		}
	}

}
