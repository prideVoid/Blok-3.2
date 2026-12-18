package org.skipass.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.skipass.exception.InvalidPromoCodeException;
import org.skipass.exception.InvalidSubscriptionException;
import org.skipass.exception.PromoCodeExpiredException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SubscriptionPriceTest {

    private static final double DELTA = 0.001;

    @Test
    @DisplayName("Цена: тариф 3days + 2 инструктора + промокод 10%")
    void calculatePriceWithTariffOptionsAndPromo() throws PromoCodeExpiredException {
        // Arrange
        UserSubscription sub = UserSubscription.builder()
                .ownerName("Ivan").name("3 Days").basePrice(3000.0).tariff("3days").build();
        sub.hireInstructor(new Instructor("Pasha", 1000.0), 2);   // 2000
        sub.hireInstructor(new Instructor("Anna", 500.0), 1);     // 500
        sub.addPromo(new PromoCode("WINTER10", 10, LocalDate.now().plusDays(5)));

        // Act
        double price = sub.calculateBillingPrice();

        // Assert: (3000 * 2.4 + 2000 + 500) * 0.9 = 8730
        assertEquals(8730.0, price, DELTA);
    }

    @Test
    @DisplayName("Исключение: отрицательная цена подписки")
    void negativePriceThrowsInvalidSubscriptionException() {
        // Arrange
        double badPrice = -500.0;

        // Act + Assert
        assertThrows(InvalidSubscriptionException.class, () ->
                UserSubscription.builder().ownerName("Ivan").name("Bad").basePrice(badPrice).tariff("1day").build());
    }

    @Test
    @DisplayName("Корпоративная цена: тариф * лицензии + инструктор")
    void corporatePriceDependsOnLicensesCount() {
        // Arrange
        CorporateSubscription corp = CorporateSubscription.builder()
                .ownerName("Company").name("Corp").basePrice(3000.0).tariff("3days").activeLicensesCount(5).build();
        corp.hireInstructor(new Instructor("Pasha", 1000.0));

        // Act
        double price = corp.calculateBillingPrice();

        // Assert: 3000 * 2.4 * 5 + 1000 = 37000
        assertEquals(37000.0, price, DELTA);
    }

    @Test
    @DisplayName("Исключение: просроченный промокод")
    void expiredPromoThrowsPromoCodeExpiredException() {
        // Arrange
        UserSubscription sub = UserSubscription.builder()
                .ownerName("Ivan").name("Day").basePrice(1000.0).tariff("1day").build();
        PromoCode oldPromo = new PromoCode("OLD", 10, LocalDate.now().minusDays(1));

        // Act + Assert
        assertThrows(PromoCodeExpiredException.class, () -> sub.addPromo(oldPromo));
    }

    @Test
    @DisplayName("Исключение: промокод с пробелом и скидкой больше 100%")
    void invalidPromoCodeThrowsInvalidPromoCodeException() {
        // Arrange
        LocalDate future = LocalDate.now().plusDays(1);

        // Act + Assert
        assertThrows(InvalidPromoCodeException.class, () -> new PromoCode("BAD CODE", 10, future));
        assertThrows(InvalidPromoCodeException.class, () -> new PromoCode("OK", 150, future));
    }

    @Test
    @DisplayName("Корпоративным клиентам промокоды не применяются")
    void corporateSubscriptionRejectsPromo() {
        // Arrange
        CorporateSubscription corp = CorporateSubscription.builder()
                .ownerName("Company").name("Corp").basePrice(1000.0).tariff("1day").activeLicensesCount(1).build();
        PromoCode promo = new PromoCode("SKI10", 10, LocalDate.now().plusDays(1));

        // Act + Assert
        assertThrows(UnsupportedOperationException.class, () -> corp.addPromo(promo));
    }
}
