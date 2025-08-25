package net.iubris.ksm.renderer.streams;

import java.time.Duration;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.dto.GenerationData;
import net.iubris.ksm.common.dto.GenerationStartMessage;
import net.iubris.ksm.common.dto.MandelbrotResult;
import net.iubris.ksm.common.streams.KSMStreamsConfigurer;
import net.iubris.ksm.renderer.dto.MandelbrotActivity;
import net.iubris.ksm.renderer.dto.RenderingCompletionMessage;
import net.iubris.ksm.renderer.service.UpdaterService;

import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.Initializer;
import org.apache.kafka.streams.kstream.KGroupedStream;
import org.apache.kafka.streams.kstream.KTable;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Named;
import org.apache.kafka.streams.kstream.Predicate;
import org.apache.kafka.streams.state.KeyValueStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;

@Log4j2
@Configuration
public class KSMRendererStreamsConfigurer extends KSMStreamsConfigurer {

	public static final String COMPLETION_STORE = "completion-store";
	public static final String COMPLETION = "completion";

	public static final String AGGREGATING_STORE = "aggregating-store";

	@Autowired
	private UpdaterService updaterService;

	@Override
	public Topology buildTopology() {

		final StreamsBuilder streamsBuilder = new StreamsBuilder();

		// 1) Control topic stream for 'start' messages - aggregate and enrich MandelbrotActivity
		final Serde<GenerationStartMessage> serdeForGenerationStartMessage = Serdes.serdeFrom(
				new JsonSerializer<>(),
				new JsonDeserializer<>(GenerationStartMessage.class));
		final KGroupedStream<String, GenerationStartMessage> startControlStream = streamsBuilder
			.stream(ksmConfigurationProperties.getKafka().getTopics().getStartGeneration(),
					Consumed.with(serdeForString, serdeForGenerationStartMessage))
			.groupByKey(Grouped.with(serdeForString, serdeForGenerationStartMessage));

		// 2) Data topic stream - aggregate and enrich MandelbrotActivity by incrementing counter
		final Serde<MandelbrotResult> serdeForMandelbrotResult = Serdes.serdeFrom(
				new JsonSerializer<>(),
				new JsonDeserializer<>(MandelbrotResult.class));
		final KGroupedStream<String, MandelbrotResult> dataStream = streamsBuilder
			.stream(ksmConfigurationProperties.getKafka().getTopics().getMandelbrotCalculated(),
					Consumed.with(serdeForString, serdeForMandelbrotResult))
			.groupByKey(Grouped.with(serdeForString, serdeForMandelbrotResult));

		// 3) Control topic stream for 'completed generation' messages - aggregate and enrich MandelbrotActivity
		final Serde<GenerationData> serdeForGenerationCompletionMessage = Serdes.serdeFrom(
				new JsonSerializer<>(),
				new JsonDeserializer<>(GenerationData.class));
		final KGroupedStream<String, GenerationData> completionControlStream = streamsBuilder
			.stream(ksmConfigurationProperties.getKafka().getTopics().getCompletion(),
					Consumed.with(serdeForString, serdeForGenerationCompletionMessage))
			.groupByKey(Grouped.with(serdeForString, serdeForGenerationCompletionMessage));

		// 4) Rendering complete messages (sent by renderer to itself) - aggregate and mark as completed
		final Serde<RenderingCompletionMessage> serdeRenderingCompletionMessage = Serdes.serdeFrom(
				new JsonSerializer<>(),
				new JsonDeserializer<>(RenderingCompletionMessage.class));
		final KGroupedStream<String, RenderingCompletionMessage> renderingCompleteStream = streamsBuilder
			.stream(ksmConfigurationProperties.getKafka().getTopics().getRenderingComplete(),
					Consumed.with(serdeForString, serdeRenderingCompletionMessage))
			.groupByKey(Grouped.with(serdeForString, serdeRenderingCompletionMessage));

		final RendererAggregator rendererAggregator = new RendererAggregator(updaterService);

		// Use cogroup to combine all streams with shared aggregation
		final KTable<String, MandelbrotActivity> activityTable = startControlStream
			.cogroup(rendererAggregator::applyForStart)
			.cogroup(dataStream, rendererAggregator::applyForData)
			.cogroup(completionControlStream, rendererAggregator::applyForCompletion)
			.cogroup(renderingCompleteStream, rendererAggregator::applyForRenderingComplete)
			.aggregate(activityInitializer,
//					Named.as(AGGREGATING_STORE),
//					Materialized.with(serdeForString, serdeForMandelbrotActivity)
					buildStateStore(AGGREGATING_STORE));

		// Filter for completed activities and trigger rendering complete message
		activityTable.toStream()
			.filter(IS_COMPLETED,
					Named.as(COMPLETION)
//					buildStateStore(COMPLETION_STORE)
			)
			.mapValues(activity -> {
				updaterService.sendRenderingCompleteWithTiming(activity.getSessionId());
				return activity;
			});

		final Topology topology = streamsBuilder.build();
		return topology;
	}

	final Serde<String> serdeForString = Serdes.String();

	// Serde for MandelbrotActivity
	final Serde<MandelbrotActivity> serdeForMandelbrotActivity = Serdes.serdeFrom(
			new JsonSerializer<>(),
			new JsonDeserializer<>(MandelbrotActivity.class));

	// Aggregation logic for MandelbrotActivity
	private static final Initializer<MandelbrotActivity> activityInitializer = MandelbrotActivity::new;
	private final Predicate<? super String, ? super MandelbrotActivity> IS_COMPLETED = (sessionId, activity) -> activity.getStatus() == MandelbrotActivity.ActivityStatus.COMPLETED;

	final Duration stateRetention = Duration.ofDays(1);

	final Materialized<String, MandelbrotActivity, KeyValueStore<Bytes, byte[]>> store = Materialized
		.<String, MandelbrotActivity, KeyValueStore<Bytes, byte[]>>as("ksm-renderer-activity-store")
		.withRetention(stateRetention)
		.withKeySerde(serdeForString)
		.withValueSerde(serdeForMandelbrotActivity)
		.withCachingEnabled();

	private Materialized<String, MandelbrotActivity, KeyValueStore<Bytes, byte[]>> buildStateStore(final String name) {
		return Materialized
			.<String, MandelbrotActivity, KeyValueStore<Bytes, byte[]>>as(name)
			.withRetention(stateRetention)
			.withKeySerde(serdeForString)
			.withValueSerde(serdeForMandelbrotActivity)
			.withCachingEnabled();
	}

}
