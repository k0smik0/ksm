package net.iubris.ksm.common.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.streams.TopologyStreamsBucket;

/**
 * @author massimiliano.leone@iubris.net
 *
 *         - 2 gen 2026
 *
 */
@Log4j2
public abstract class AbstractKSMApplication {

	@Autowired
	protected TopologyStreamsBucket topologyStreamsBucket;

	@Bean
	CommandLineRunner commandLineRunner() {
		return args -> {
			log.info("Hello! {} started successfully, {}", () -> getClass().getSimpleName());
			topologyStreamsBucket.getKafkaStreams().start();
		};
	}
}
