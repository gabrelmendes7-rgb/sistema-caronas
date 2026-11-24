package br.umc.caronas.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({CampusProperties.class, MogiAreaProperties.class})
public class CampusConfig {
}
