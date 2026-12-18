package org.skipass.model;

import lombok.Builder;

public class UserSubscription extends SkiPass {
    @Builder
    public UserSubscription(String ownerName, String name, double basePrice, String tariff) {
        super(ownerName, name, basePrice, tariff);
    }
    @Override
    public double calculateBillingPrice() {
        return round2(applyPromos(getBasePrice() * getTariffCoefficient() + calculateInstructorsCost()));
    }
}