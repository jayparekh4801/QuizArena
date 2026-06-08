package com.quizarena.leaderboard.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic scoreUpdatedTopic() {
        return TopicBuilder.name("score.updated").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic gameOverTopic() {
        return TopicBuilder.name("game.over").partitions(1).replicas(1).build();
    }
}