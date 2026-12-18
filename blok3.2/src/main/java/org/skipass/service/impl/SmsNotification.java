package org.skipass.service.impl;
import org.skipass.service.NotificationService;

public class SmsNotification implements NotificationService {
    @Override
    public void sendNotification(String message, String recipient) {
        if (recipient == null || !recipient.matches("^(\\+7|8)\\d{10}$")) throw new IllegalArgumentException("Некорректный номер");
        System.out.println("[SMS] " + recipient + " -> " + message);
    }
}