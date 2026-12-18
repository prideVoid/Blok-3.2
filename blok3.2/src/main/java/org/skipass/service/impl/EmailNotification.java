package org.skipass.service.impl;
import org.skipass.exception.InvalidEmailException;
import org.skipass.service.NotificationService;

public class EmailNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient == null || !recipient.contains("@")) throw new InvalidEmailException("Некорректный email");
        System.out.println("[EMAIL] " + recipient + " -> " + message);
    }
}