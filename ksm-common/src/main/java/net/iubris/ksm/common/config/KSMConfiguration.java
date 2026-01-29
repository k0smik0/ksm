package net.iubris.ksm.common.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.admin.AdminClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @author massimiliano.leone@iubris.net
 *
 *         24 ago 2025
 *
 */
@EnableWebSecurity
@Configuration
public class KSMConfiguration {

	@Bean
	public AdminClient adminClient(final KSMConfigurationProperties ksmConfigurationProperties) {
		final Map<String, Object> config = new HashMap<>();
		config.put("bootstrap.servers", ksmConfigurationProperties.getEndpoints().getKafka());
		return AdminClient.create(config);
	}

	@Bean
	protected SecurityFilterChain filterChain(final HttpSecurity http) throws Exception {
		return http.csrf(c -> c.ignoringRequestMatchers("/**")).build();
	}

}
