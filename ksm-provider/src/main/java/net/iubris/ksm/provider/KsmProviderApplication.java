package net.iubris.ksm.provider;

import lombok.extern.log4j.Log4j2;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.config.server.EnableConfigServer;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import de.codecentric.boot.admin.server.config.EnableAdminServer;

@SpringBootApplication
@EnableConfigServer
@EnableEurekaServer
@EnableDiscoveryClient
@EnableAdminServer
@Log4j2
public class KsmProviderApplication {

	public static void main(final String[] args) {
		log.info("Starting KSM Provider Application...");
		SpringApplication.run(KsmProviderApplication.class, args);
		log.info("KSM Provider Application started successfully");
	}

	/*-
	@Bean
	public WebSecurityCustomizer webSecurityCustomizer() {
		return web -> web.ignoring()
			.requestMatchers(new AntPathRequestMatcher("/**"));
	}
	*/

	@Bean
	protected SecurityFilterChain filterChain(final HttpSecurity http) throws Exception {
		return http.csrf(c -> c.ignoringRequestMatchers("/**")).build();
	}

	@Bean
	CommandLineRunner commandLineRunner() {
		return args -> log.info("Hello! {} started successfully, {}", () -> KsmProviderApplication.class.getSimpleName());
	}
}
