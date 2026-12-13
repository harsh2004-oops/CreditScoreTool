package com.creditscore.datacollection.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    /** 3 partitions, keyed by userId: load is spread across consumers while each user's events stay ordered. */
    @Bean
    public NewTopic financialDataTopic(@Value("${app.kafka.topic:financial-data-events}") String topic) {
        return TopicBuilder.name(topic).partitions(3).replicas(1).build();
    }
}
