package net.iubris.ksm.renderer.service;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.streams.TopologyStreamsBucket;
import net.iubris.ksm.renderer.dto.MandelbrotActivity;
import net.iubris.ksm.renderer.dto.RenderingMetrics;
import net.iubris.ksm.renderer.streams.KSMRendererStreamsConfigurer;

import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.QueryableStoreType;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Log4j2
@Service
public class StatusService {

	@Autowired
	private TopologyStreamsBucket topologyStreamsBucket;

	private static final QueryableStoreType<ReadOnlyKeyValueStore<String, MandelbrotActivity>> KEY_VALUE_STORE__MANDELBROT_ACTIVITY = QueryableStoreTypes.keyValueStore();
	private static final StoreQueryParameters<ReadOnlyKeyValueStore<String, MandelbrotActivity>> STORE_QUERY_PARAMETERS__MANDELBROT_ACTIVITY = StoreQueryParameters
		.fromNameAndType(KSMRendererStreamsConfigurer.AGGREGATING_STORE, KEY_VALUE_STORE__MANDELBROT_ACTIVITY);

	private static final QueryableStoreType<ReadOnlyKeyValueStore<String, RenderingMetrics>> KEY_VALUE_STORE__RENDERING_METRICS = QueryableStoreTypes.keyValueStore();
	private static final StoreQueryParameters<ReadOnlyKeyValueStore<String, RenderingMetrics>> STORE_QUERY_PARAMETERS__RENDERING_METRICS = StoreQueryParameters
		.fromNameAndType(KSMRendererStreamsConfigurer.AGGREGATING_STORE, KEY_VALUE_STORE__RENDERING_METRICS);

	public MandelbrotActivity getMandelbrotActivity(final String sessionId) {
		final KafkaStreams kafkaStreams = topologyStreamsBucket.getKafkaStreams();
//		log.warn("KafkaStreams:{},  state:{}",
//				() -> kafkaStreams,
//				() -> kafkaStreams == null ? "NULL" : kafkaStreams.state());
		if (kafkaStreams == null || kafkaStreams.state() != KafkaStreams.State.RUNNING) {
			return null;
		}
		final ReadOnlyKeyValueStore<String, MandelbrotActivity> mandelbrotActivityStore = kafkaStreams.store(STORE_QUERY_PARAMETERS__MANDELBROT_ACTIVITY);
		final MandelbrotActivity mandelbrotActivity = mandelbrotActivityStore.get(sessionId);
		return mandelbrotActivity;
	}

	public String getCurrentProcessingStatus(final String sessionId) {
		try {
			final KafkaStreams kafkaStreams = topologyStreamsBucket.getKafkaStreams();
			if (kafkaStreams == null || kafkaStreams.state() != KafkaStreams.State.RUNNING) {
				return "STREAMS_NOT_RUNNING";
			}

			final ReadOnlyKeyValueStore<String, RenderingMetrics> renderingMetricsStore = kafkaStreams.store(STORE_QUERY_PARAMETERS__RENDERING_METRICS);

			final RenderingMetrics currentMetrics = renderingMetricsStore.get(sessionId);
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
