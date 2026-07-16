package imss.msplaca.reportes.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import imss.msplaca.reportes.exceptions.CorrelationIdFilter;
import imss.msplaca.reportes.exceptions.CustomAuthenticationEntryPoint;
import imss.msplaca.reportes.filters.JwtAuthFilter;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtAuthFilter jwtAuthFilter;
	private final CorrelationIdFilter correlationIdFilter;

	private final CustomAuthenticationEntryPoint authenticationEntryPoint;

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		return http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable())

				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

				.exceptionHandling(ex -> ex.authenticationEntryPoint(authenticationEntryPoint))

				.authorizeHttpRequests(
						auth -> auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html")
								.permitAll().requestMatchers("/actuator/**").permitAll().anyRequest().authenticated())

				.addFilterBefore(correlationIdFilter, UsernamePasswordAuthenticationFilter.class)

				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

				.build();
	}
}