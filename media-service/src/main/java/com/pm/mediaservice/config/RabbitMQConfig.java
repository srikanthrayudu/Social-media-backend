package com.pm.mediaservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ Configuration
 * Defines queues, exchanges and bindings for async media processing
 */
@Configuration
public class RabbitMQConfig {

    // Queue names
    public static final String VIDEO_PROCESSING_QUEUE = "media.video.processing";
    public static final String THUMBNAIL_GENERATION_QUEUE = "media.thumbnail.generation";
    public static final String MEDIA_PROCESSED_QUEUE = "media.processed";

    // Exchange names
    public static final String MEDIA_EXCHANGE = "media.exchange";

    // Routing keys
    public static final String VIDEO_PROCESSING_ROUTING_KEY = "media.video.process";
    public static final String THUMBNAIL_ROUTING_KEY = "media.thumbnail.generate";
    public static final String MEDIA_PROCESSED_ROUTING_KEY = "media.processed";

    // ===== Queues =====

    @Bean
    public Queue videoProcessingQueue() {
        return new Queue(VIDEO_PROCESSING_QUEUE, true); // durable
    }

    @Bean
    public Queue thumbnailGenerationQueue() {
        return new Queue(THUMBNAIL_GENERATION_QUEUE, true);
    }

    @Bean
    public Queue mediaProcessedQueue() {
        return new Queue(MEDIA_PROCESSED_QUEUE, true);
    }

    // ===== Exchange =====

    @Bean
    public DirectExchange mediaExchange() {
        return new DirectExchange(MEDIA_EXCHANGE);
    }

    // ===== Bindings =====

    @Bean
    public Binding videoProcessingBinding(Queue videoProcessingQueue, DirectExchange mediaExchange) {
        return BindingBuilder.bind(videoProcessingQueue)
                .to(mediaExchange)
                .with(VIDEO_PROCESSING_ROUTING_KEY);
    }

    @Bean
    public Binding thumbnailBinding(Queue thumbnailGenerationQueue, DirectExchange mediaExchange) {
        return BindingBuilder.bind(thumbnailGenerationQueue)
                .to(mediaExchange)
                .with(THUMBNAIL_ROUTING_KEY);
    }

    @Bean
    public Binding mediaProcessedBinding(Queue mediaProcessedQueue, DirectExchange mediaExchange) {
        return BindingBuilder.bind(mediaProcessedQueue)
                .to(mediaExchange)
                .with(MEDIA_PROCESSED_ROUTING_KEY);
    }

    // ===== Message Converter =====

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setConcurrentConsumers(3);
        factory.setMaxConcurrentConsumers(10);
        return factory;
    }
}

