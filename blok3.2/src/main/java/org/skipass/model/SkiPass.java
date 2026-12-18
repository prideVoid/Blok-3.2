package org.skipass.model;

import lombok.Getter;
import lombok.ToString;
import org.skipass.exception.InsufficientFundsException;
import org.skipass.exception.InvalidSubscriptionException;
import org.skipass.exception.PromoCodeExpiredException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@ToString
public abstract class SkiPass {
    private final String ownerName;
    private String name;
    private double basePrice;
    private final String tariff;
    private double balance = 0.0;

    private final List<InstructorBooking> instructorBookings = new ArrayList<>();
    private final List<PromoCode> appliedPromos = new ArrayList<>();

    public SkiPass(String ownerName, String name, double basePrice, String tariff) {
        if (ownerName == null || ownerName.isBlank()) throw new InvalidSubscriptionException("Имя владельца не может быть пустым");
        this.ownerName = ownerName;
        setName(name);
        setBasePrice(basePrice);
        if (tariff == null || tariff.isBlank()) throw new InvalidSubscriptionException("Тариф не может быть пустым");
        if (!tariff.equals("1day") && !tariff.equals("3days") && !tariff.equals("morning")) throw new InvalidSubscriptionException("Неизвестный тариф");
        this.tariff = tariff;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new InvalidSubscriptionException("Название не может быть пустым");
        this.name = name;
    }
    public void setBasePrice(double basePrice) {
        if (basePrice <= 0) throw new InvalidSubscriptionException("Цена должна быть > 0");
        this.basePrice = basePrice;
    }

    public List<InstructorBooking> getInstructorBookings() { return Collections.unmodifiableList(instructorBookings); }
    public List<PromoCode> getAppliedPromos() { return Collections.unmodifiableList(appliedPromos); }

    public void addPromo(PromoCode promo) throws PromoCodeExpiredException {
        if (promo == null) throw new IllegalArgumentException("Промокод null");
        promo.checkNotExpired();
        appliedPromos.add(promo);
    }
    public double hireInstructor(Instructor instructor) { return hireInstructor(instructor, 1); }
    public double hireInstructor(Instructor instructor, int hours) {
        instructorBookings.add(new InstructorBooking(instructor, hours));
        return calculateBillingPrice();
    }
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Сумма > 0");
        balance += amount;
    }
    public void charge(double amount) throws InsufficientFundsException {
        if (amount > balance) throw new InsufficientFundsException("Недостаточно средств");
        balance -= amount;
    }

    public abstract double calculateBillingPrice();

    protected double getTariffCoefficient() {
        return switch (tariff) {
            case "1day" -> 1.0;
            case "3days" -> 2.4;
            case "morning" -> 0.8;
            default -> throw new InvalidSubscriptionException("Неизвестный тариф");
        };
    }
    protected double calculateInstructorsCost() {
        double sum = 0.0;
        for (InstructorBooking b : instructorBookings) sum += b.getTotalCost();
        return sum;
    }
    protected double applyPromos(double amount) {
        double result = amount;
        for (PromoCode promo : appliedPromos) result = result * (1 - promo.getDiscountPercent() / 100.0);
        return result;
    }
    protected static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}