package org.skipass;

import org.skipass.billing.Billing;
import org.skipass.exception.*;
import org.skipass.model.UserSubscription;
import org.skipass.service.SubscriptionGenerator;
import org.skipass.service.impl.EmailNotification;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Billing billing = new Billing(new EmailNotification());

        System.out.println("=== Генерация 50 пользователей (Datafaker) ===");
        int skipped = new SubscriptionGenerator().generate(billing, 50);
        System.out.println("В базе подписок: " + billing.getRegisteredCount() + " (пропущено email: " + skipped + ")");

        System.out.println("\n=== Оплата первых 5 пользователей ===");
        List<String> firstFive = billing.getEmails().stream().limit(5).toList();
        for (String email : firstFive) {
            try {
                billing.processPaymentByEmail(email);
            } catch (SubscriptionNotFoundException | InsufficientFundsException e) {
                System.out.println("Ошибка оплаты: " + e.getMessage());
            }
        }

        System.out.println("\n=== Аналитика (Stream API) ===");
        double threshold = 20000.0;
        var vipClients = billing.findVipClients(threshold);
        System.out.println("VIP-клиентов (дороже " + threshold + "): " + vipClients.size());

        System.out.printf("Потенциальная выручка: %.2f руб.%n", billing.calculateTotalRevenue());
        System.out.println("Подписок с тарифом 3days: " + billing.countByTariff("3days"));

        System.out.println("\n=== Проверка исключений ===");
        try {
            billing.processPaymentByEmail("fake@mail.com");
        } catch (SubscriptionNotFoundException | InsufficientFundsException e) {
            System.out.println("Перехвачено: " + e.getMessage());
        }
        try {
            UserSubscription.builder().ownerName("Test").name("Bad").basePrice(-500.0).tariff("1day").build();
        } catch (InvalidSubscriptionException e) {
            System.out.println("Перехвачено InvalidSubscriptionException: " + e.getMessage());
        }

        billing.printStats();
    }
}