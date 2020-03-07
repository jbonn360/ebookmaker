package com.nomadbooks.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.nomadbooks.utils.Utils;

@Configuration
public class AppConfig {
	@Bean
	public Utils util() {
		return new Utils();
	}
}
