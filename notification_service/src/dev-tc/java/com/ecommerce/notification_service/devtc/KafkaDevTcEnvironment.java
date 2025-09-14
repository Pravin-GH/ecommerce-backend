package com.ecommerce.notification_service.devtc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.HashMap;
import java.util.Map;

// Maven profile "dev-tc" (setup in pom.xml), for Kafka Testcontainers broker and spring.kafka.bootstrap-servers injection.

 public class KafkaDevTcEnvironment implements EnvironmentPostProcessor, Ordered {
    private static final Logger log = LoggerFactory.getLogger(KafkaDevTcEnvironment.class);
    private static final String PROP_KEY = "spring.kafka.bootstrap-servers";

    private static KafkaContainer container;

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (container != null && container.isRunning()) {
            return;
        }
        try {
            DockerImageName image = DockerImageName.parse("confluentinc/cp-kafka:7.6.1");
            container = new KafkaContainer(image);
            container.start();

            String bootstrap = container.getBootstrapServers();
            Map<String, Object> props = new HashMap<>();
            props.put(PROP_KEY, bootstrap);
            environment.getPropertySources().addFirst(new MapPropertySource("dev-tc-kafka", props));

            log.info("[dev-tc] Kafka started at {} (Spring Boot {}), property {} injected", bootstrap, SpringBootVersion.getVersion(), PROP_KEY);
        } catch (Throwable t) {
            log.error("[dev-tc] Failed to start Kafka Testcontainer. Is Docker running?", t);
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 10;
    }
}

