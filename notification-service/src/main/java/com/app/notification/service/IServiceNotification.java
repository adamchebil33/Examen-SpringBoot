package com.app.notification.service;

import com.app.notification.entities.Notification;
import com.app.notification.event.ReparationEvent;

import java.util.List;

public interface IServiceNotification {
    Notification addNotification(ReparationEvent event);
    List<Notification> getAllNotifications();
    List<Notification> getNotificationsByClient(int clientId);
    Notification marquerLue(int id);
}
