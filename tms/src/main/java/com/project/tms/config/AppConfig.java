package com.project.tms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AppConfig {

    // RestClient replaces RestTemplate, which is deprecated for removal since Spring Framework 7.1.
    @Bean
    public RestClient restClient(){
        return RestClient.create();
    }
}
