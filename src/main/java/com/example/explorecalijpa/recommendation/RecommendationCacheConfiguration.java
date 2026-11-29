package com.example.explorecalijpa.recommendation;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration(proxyBeanMethods = false)
@EnableCaching
@EnableScheduling
class RecommendationCacheConfiguration {
}
