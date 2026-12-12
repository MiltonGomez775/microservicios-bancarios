package com.banco.clientes.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class KafkaConfig {

    static final String TOPIC = "clientes.eventos";

    @Bean
    NewTopic topicClientes() {
        return TopicBuilder.name(TOPIC).partitions(3).replicas(1).build();
    }
}
