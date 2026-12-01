package com.petsalud.backendpetsalud.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Autenticación HTTP Basic (usuario y contraseña) y autorización por rol.
 * API sin estado: no se usan sesiones ni CSRF (no hay cookies de sesión que proteger).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable())
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.POST, "/api/citas").hasAnyRole("CLIENTE", "ADMINISTRADOR")
						.requestMatchers(HttpMethod.PUT, "/api/citas/*/cancelar")
						.hasAnyRole("CLIENTE", "ADMINISTRADOR")
						.requestMatchers(HttpMethod.PUT, "/api/citas/*/completar")
						.hasAnyRole("VETERINARIO", "ADMINISTRADOR")
						.requestMatchers("/api/expedientes/**").hasAnyRole("VETERINARIO", "ADMINISTRADOR")
						.requestMatchers(HttpMethod.POST, "/api/ventas").hasAnyRole("CLIENTE", "ADMINISTRADOR")
						.anyRequest().authenticated())
				.httpBasic(Customizer.withDefaults());
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
