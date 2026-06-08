package com.quizarena.api.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic gameStartTopic() {
        return TopicBuilder.name("game.start").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic playerJoinedTopic() {
        return TopicBuilder.name("player.joined").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic answerSubmittedTopic() {
        return TopicBuilder.name("answer.submitted").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic gameEventBroadcastTopic() {
        return TopicBuilder.name("game.event.broadcast").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic scoreUpdatedTopic() {
        return TopicBuilder.name("score.updated").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic gameOverTopic() {
        return TopicBuilder.name("game.over").partitions(1).replicas(1).build();
    }
}
