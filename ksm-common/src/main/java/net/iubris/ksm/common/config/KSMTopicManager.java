package net.iubris.ksm.common.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;

import jakarta.annotation.PostConstruct;

import lombok.extern.log4j.Log4j2;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.KafkaFuture;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         21 ago 2025
 *
 */
@Log4j2
@Service
public class KSMTopicManager {

	@Autowired
	private KSMConfigurationProperties ksmConfigurationProperties;
	@Autowired
	private AdminClient adminClient;

	@PostConstruct
	public void doStuff() {
		checkAndCreate(ksmConfigurationProperties.getKafka().getStreams().getThreads(), (short) 1);
	}

	public List<String> getAllTopicNames() {
		final KSMConfigurationProperties.Kafka.Topics topics = ksmConfigurationProperties.getKafka().getTopics();
		final List<String> topicNames = new ArrayList<>();
		topicNames.add(topics.getStartGeneration());
		topicNames.add(topics.getMandelbrotData());
		topicNames.add(topics.getMandelbrotCalculated());
		topicNames.add(topics.getCompletion());
		topicNames.add(topics.getRenderingComplete());
		return topicNames;
	}

	public void checkAndCreate(final int numPartitions, final short replicationFactor) {
		log.info("Checking and creating Kafka topics if needed, with {} partitions...", () -> numPartitions);
		final List<String> requiredTopics = getAllTopicNames();
		final Set<String> existingTopics;
		try {
			existingTopics = adminClient.listTopics(new ListTopicsOptions().listInternal(false)).names().get();
		} catch (InterruptedException | ExecutionException e) {
			log.error("Failed to list topics", e);
			return;
		}
		final Map<String, NewTopic> topicsToCreate = new ConcurrentHashMap<>();
		requiredTopics.stream()
			.parallel()
			.filter(topic -> !existingTopics.contains(topic))
			.forEach(topic -> {
				log.info("Topic '{}' does not exist. Creating...", topic);
				final NewTopic newTopic = new NewTopic(topic, numPartitions, replicationFactor);
				topicsToCreate.put(topic, newTopic);
			});
		if (!topicsToCreate.isEmpty()) {
			final CreateTopicsResult result = adminClient.createTopics(topicsToCreate.values());
			try {
				KafkaFuture.allOf(result.values().values().toArray(new KafkaFuture[0])).get();
				log.info("Created topics: {}", topicsToCreate);
			} catch (InterruptedException | ExecutionException e) {
				log.error("Failed to create topics", e);
			}
		} else {
			log.info("All required topics already exist.");
		}
	}
}
