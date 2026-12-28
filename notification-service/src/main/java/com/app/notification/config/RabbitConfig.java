package com.app.notification.config;

import com.app.notification.event.ReparationEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Configuration du consommateur : exchange -> binding (clé de routage) -> file d'attente.
 */
@Configuration
public class RabbitConfig {

    public static final String REPARATIONS_EXCHANGE = "reparations.exchange";
    public static final String REPARATION_TERMINEE_QUEUE = "reparation.terminee.notification.queue";
    public static final String ROUTING_KEY_REPARATION_TERMINEE = "reparation.terminee";

    // reçoit les messages de reparation-service et les oriente selon leur clé de routage
    @Bean
    public TopicExchange reparationsExchange() {
        return new TopicExchange(REPARATIONS_EXCHANGE);
    }

    // durable : la file d'attente est conservée si RabbitMQ redémarre
    @Bean
    public Queue reparationTermineeQueue() {
        return QueueBuilder.durable(REPARATION_TERMINEE_QUEUE).build();
    }

    // relie la file d'attente à l'exchange avec la clé de routage
    @Bean
    public Binding reparationTermineeBinding(Queue reparationTermineeQueue, TopicExchange reparationsExchange) {
        return BindingBuilder.bind(reparationTermineeQueue).to(reparationsExchange).with(ROUTING_KEY_REPARATION_TERMINEE);
    }

    // convertit le JSON reçu en objet : la classe du producteur est associée à celle de ce microservice
    @Bean
    public MessageConverter jsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        DefaultClassMapper classMapper = new DefaultClassMapper();
        classMapper.setTrustedPackages("com.app.reparation.event");
        classMapper.setIdClassMapping(
                Map.of("com.app.reparation.event.ReparationEvent", ReparationEvent.class)
        );
        converter.setClassMapper(classMapper);
        return converter;
    }
}
