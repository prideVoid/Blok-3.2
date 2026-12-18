package org.skipass.service;

import net.datafaker.Faker;
import org.skipass.billing.Billing;
import org.skipass.exception.DuplicateSubscriptionException;
import org.skipass.exception.InvalidEmailException;
import org.skipass.exception.PromoCodeExpiredException;
import org.skipass.model.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

public class SubscriptionGenerator {
    private static final List<String> TARIFFS = List.of("1day", "3days", "morning");
    private static final List<Instructor> INSTRUCTORS = List.of(
            new Instructor("Pasha", 1000.0), new Instructor("Anna", 800.0),
            new Instructor("Max", 1200.0), new Instructor("Olga", 900.0));

    private final Faker faker = new Faker();
    private final Random random = new Random();

    public int generate(Billing billing, int targetCount) {
        int skipped = 0;
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("| %-30s | %-20s | %-8s | %-6s | %-12s |%n", "EMAIL", "ВЛАДЕЛЕЦ", "ТАРИФ", "ОПЦИЙ", "ИТОГО ЦЕНА");
        System.out.println("-----------------------------------------------------------------------------------------");

        while (billing.getRegisteredCount() < targetCount) {
            String email = faker.internet().emailAddress();
            try {
                SkiPass sub = createRandomSubscription();
                billing.registerSubscription(email, sub);
                System.out.printf("| %-30s | %-20s | %-8s | %-6d | %-12.2f |%n",
                        email, sub.getOwnerName(), sub.getTariff(), sub.getInstructorBookings().size(), sub.calculateBillingPrice());
            } catch (DuplicateSubscriptionException | InvalidEmailException e) {
                skipped++;
            }
        }
        System.out.println("-----------------------------------------------------------------------------------------");
        return skipped;
    }

    private SkiPass createRandomSubscription() {
        String owner = faker.name().fullName();
        String tariff = TARIFFS.get(random.nextInt(TARIFFS.size()));
        double basePrice = 1000.0 + random.nextInt(9) * 500.0;

        SkiPass sub;
        if (random.nextInt(5) == 0) {
            sub = CorporateSubscription.builder().ownerName(owner).name("Corporate " + tariff)
                    .basePrice(basePrice).tariff(tariff).activeLicensesCount(1 + random.nextInt(10)).build();
        } else {
            sub = UserSubscription.builder().ownerName(owner).name("Pass " + tariff)
                    .basePrice(basePrice).tariff(tariff).build();
            if (!random.nextBoolean()) {
                try {
                    double d = 5.0 + random.nextInt(4) * 5.0;
                    sub.addPromo(new PromoCode("SKI" + (int) d, d, LocalDate.now().plusDays(30)));
                } catch (PromoCodeExpiredException ignored) {}
            }
        }
        int optionsCount = random.nextInt(4);
        for (int i = 0; i < optionsCount; i++) {
            sub.hireInstructor(INSTRUCTORS.get(random.nextInt(INSTRUCTORS.size())), 1 + random.nextInt(3));
        }
        sub.deposit(1_000_000.0);
        return sub;
    }
}