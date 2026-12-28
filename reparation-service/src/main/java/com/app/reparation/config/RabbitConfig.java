package com.app.reparation.config;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration du producteur. L'exchange et la file d'attente sont créés par notification-service.
 */
@Configuration
public class RabbitConfig {

    public static final String REPARATIONS_EXCHANGE = "reparations.exchange";
    public static final String ROUTING_KEY_REPARATION_TERMINEE = "reparation.terminee";

    // convertit l'objet ReparationEvent en JSON avant l'envoi
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter("com.app.reparation.event");
    }
}
