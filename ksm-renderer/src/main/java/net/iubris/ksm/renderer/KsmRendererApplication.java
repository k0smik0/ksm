package net.iubris.ksm.renderer;

import lombok.extern.log4j.Log4j2;

import net.iubris.ksm.common.application.AbstractKSMApplication;
import net.iubris.ksm.common.config.Constants;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@Log4j2
@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = { Constants.KSM_NAMESPACE })
public class KsmRendererApplication extends AbstractKSMApplication {

	public static void main(final String[] args) {
		log.info("Starting KSM Renderer Application");
		SpringApplication.run(KsmRendererApplication.class, args);
	}

}
