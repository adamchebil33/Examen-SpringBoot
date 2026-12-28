package com.app.notification.listener;

import com.app.notification.config.RabbitConfig;
import com.app.notification.event.ReparationEvent;
import com.app.notification.service.IServiceNotification;
import lombok.AllArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consommateur : cette méthode est exécutée à chaque message reçu dans la file d'attente.
 */
@Component
@AllArgsConstructor
public class ReparationNotificationListener {

    private final IServiceNotification iServiceNotification;

    @RabbitListener(queues = RabbitConfig.REPARATION_TERMINEE_QUEUE)
    public void handleReparationTerminee(ReparationEvent event) {
        iServiceNotification.addNotification(event);
    }
}
