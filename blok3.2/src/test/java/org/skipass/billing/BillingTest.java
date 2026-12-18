package org.skipass.billing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.skipass.exception.DuplicateSubscriptionException;
import org.skipass.exception.InsufficientFundsException;
import org.skipass.exception.SubscriptionNotFoundException;
import org.skipass.model.SkiPass;
import org.skipass.model.UserSubscription;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BillingTest {

    private static final double DELTA = 0.001;

    private Billing billing;

    @BeforeEach
    void setUp() {
        // уведомления в тестах не нужны — подставляем пустую лямбду
        billing = new Billing((message, recipient) -> { });
    }

    private UserSubscription sub(String owner, double price, String tariff) {
        UserSubscription sub = UserSubscription.builder()
                .ownerName(owner).name("Pass").basePrice(price).tariff(tariff).build();
        sub.deposit(100000.0);
        return sub;
    }

    @Test
    @DisplayName("Stream: findVipClients возвращает только подписки дороже порога")
    void findVipClientsReturnsOnlyMoreExpensiveThanThreshold() throws DuplicateSubscriptionException {
        // Arrange
        billing.registerSubscription("a@mail.com", sub("A", 1000.0, "1day"));
        billing.registerSubscription("b@mail.com", sub("B", 3000.0, "1day"));
        billing.registerSubscription("c@mail.com", sub("C", 5000.0, "1day"));

        // Act
        List<SkiPass> vip = billing.findVipClients(2000.0);

        // Assert
        assertEquals(2, vip.size());
        assertTrue(vip.stream().allMatch(s -> s.calculateBillingPrice() > 2000.0));
    }

    @Test
    @DisplayName("Stream: calculateTotalRevenue суммирует цены всех подписок")
    void calculateTotalRevenueSumsAllSubscriptions() throws DuplicateSubscriptionException {
        // Arrange
        billing.registerSubscription("a@mail.com", sub("A", 1000.0, "1day"));    // 1000
        billing.registerSubscription("b@mail.com", sub("B", 2000.0, "morning")); // 1600
        billing.registerSubscription("c@mail.com", sub("C", 1000.0, "3days"));   // 2400

        // Act
        double total = billing.calculateTotalRevenue();

        // Assert
        assertEquals(5000.0, total, DELTA);
    }

    @Test
    @DisplayName("Исключение: оплата несуществующего email")
    void paymentForUnknownEmailThrowsSubscriptionNotFoundException() {
        // Arrange
        String unknownEmail = "fake@mail.com";

        // Act + Assert
        assertThrows(SubscriptionNotFoundException.class, () -> billing.processPaymentByEmail(unknownEmail));
    }

    @Test
    @DisplayName("Исключение: повторная регистрация того же email")
    void duplicateEmailThrowsDuplicateSubscriptionException() throws DuplicateSubscriptionException {
        // Arrange
        billing.registerSubscription("a@mail.com", sub("A", 1000.0, "1day"));

        // Act + Assert
        assertThrows(DuplicateSubscriptionException.class,
                () -> billing.registerSubscription("a@mail.com", sub("A2", 2000.0, "1day")));
    }

    @Test
    @DisplayName("Исключение: на балансе не хватает денег")
    void paymentWithoutMoneyThrowsInsufficientFundsException() throws DuplicateSubscriptionException {
        // Arrange
        UserSubscription poor = UserSubscription.builder()
                .ownerName("Poor").name("Pass").basePrice(1000.0).tariff("1day").build();
        billing.registerSubscription("poor@mail.com", poor);

        // Act + Assert
        assertThrows(InsufficientFundsException.class, () -> billing.processPaymentByEmail("poor@mail.com"));
    }

    @Test
    @DisplayName("Успешная оплата списывает баланс и увеличивает выручку")
    void successfulPaymentChargesBalanceAndIncreasesRevenue()
            throws DuplicateSubscriptionException, SubscriptionNotFoundException, InsufficientFundsException {
        // Arrange
        UserSubscription user = sub("A", 1000.0, "1day"); // баланс 100000
        billing.registerSubscription("a@mail.com", user);

        // Act
        billing.processPaymentByEmail("a@mail.com");

        // Assert
        assertEquals(99000.0, user.getBalance(), DELTA);
        assertEquals(1000.0, billing.getPaidRevenue(), DELTA);
        assertEquals(1, billing.getPaidSubscribersCount());
    }

    @Test
    @DisplayName("Stream: countByTariff и groupByTariff")
    void countAndGroupByTariff() throws DuplicateSubscriptionException {
        // Arrange
        billing.registerSubscription("a@mail.com", sub("A", 1000.0, "3days"));
        billing.registerSubscription("b@mail.com", sub("B", 1000.0, "3days"));
        billing.registerSubscription("c@mail.com", sub("C", 1000.0, "morning"));

        // Act
        long threeDays = billing.countByTariff("3days");
        Map<String, Long> grouped = billing.groupByTariff();

        // Assert
        assertEquals(2, threeDays);
        assertEquals(Map.of("3days", 2L, "morning", 1L), grouped);
    }
}
