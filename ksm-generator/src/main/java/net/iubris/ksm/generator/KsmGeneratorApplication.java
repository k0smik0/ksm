package net.iubris.ksm.generator;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.application.AbstractKSMApplication;
import net.iubris.ksm.common.config.Constants;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
@Log4j2
@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = { Constants.KSM_NAMESPACE })
public class KsmGeneratorApplication extends AbstractKSMApplication {

	public static void main(final String[] args) {
		log.info("Starting KSM Generator Application");
		SpringApplication.run(KsmGeneratorApplication.class, args);
	}

}
