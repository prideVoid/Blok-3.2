package org.skipass.billing;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.skipass.exception.*;
import org.skipass.model.SkiPass;
import org.skipass.service.NotificationService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class Billing {
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+'-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";

    @NonNull
    private final NotificationService notificationService;

    // База данных в памяти для 3.2!
    private final Map<String, SkiPass> database = new HashMap<>();

    @Getter
    private int paidSubscribersCount = 0;
    @Getter
    private double paidRevenue = 0.0;

    public void registerSubscription(String email, SkiPass sub) throws DuplicateSubscriptionException {
        if (email == null || !email.matches(EMAIL_REGEX)) throw new InvalidEmailException("Некорректный email");
        if (database.containsKey(email)) throw new DuplicateSubscriptionException("Email уже есть!");
        database.put(email, sub);
    }

    public void processPaymentByEmail(String email) throws SubscriptionNotFoundException, InsufficientFundsException {
        SkiPass sub = database.get(email);
        if (sub == null) throw new SubscriptionNotFoundException("Пользователь не найден!");
        double price = sub.calculateBillingPrice();
        sub.charge(price);
        paidSubscribersCount++;
        paidRevenue += price;
        notificationService.sendNotification("Чек на " + price + " руб.", email);
    }

    public int getRegisteredCount() { return database.size(); }
    public List<String> getEmails() { return database.keySet().stream().sorted().toList(); }

    // Stream API
    public List<SkiPass> findVipClients(double minPrice) {
        return database.values().stream().filter(sub -> sub.calculateBillingPrice() > minPrice).toList();
    }
    public double calculateTotalRevenue() {
        return database.values().stream().mapToDouble(SkiPass::calculateBillingPrice).sum();
    }
    public long countByTariff(String tariff) {
        return database.values().stream().filter(sub -> sub.getTariff().equals(tariff)).count();
    }
    public Map<String, Long> groupByTariff() {
        return database.values().stream().collect(Collectors.groupingBy(SkiPass::getTariff, TreeMap::new, Collectors.counting()));
    }

    public void printStats() {
        System.out.println("\n           ОТЧЁТ СИСТЕМЫ");
        System.out.println("Зарегистрировано подписок: " + database.size());
        System.out.println("Оплачено подписок: " + paidSubscribersCount);
        System.out.printf("Фактическая выручка: %.2f руб.%n", paidRevenue);
        System.out.printf("Потенциальная выручка: %.2f руб.%n", calculateTotalRevenue());
        groupByTariff().forEach((t, c) -> System.out.println("  " + t + ": " + c));
    }
}