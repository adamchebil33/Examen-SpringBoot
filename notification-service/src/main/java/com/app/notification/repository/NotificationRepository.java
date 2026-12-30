package com.app.notification.repository;

import com.app.notification.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    // notifications d'un client, de la plus récente à la plus ancienne
    List<Notification> findAllByClientIdOrderByIdDesc(int clientId);

    List<Notification> findAllByEmailClientOrderByIdDesc(String emailClient);
}
