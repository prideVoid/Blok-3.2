package org.skipass.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.skipass.exception.InvalidSubscriptionException;

@Getter
@ToString(callSuper = true)
public class CorporateSubscription extends SkiPass {
    private final int activeLicensesCount;

    @Builder
    public CorporateSubscription(String ownerName, String name, double basePrice, String tariff, int activeLicensesCount) {
        super(ownerName, name, basePrice, tariff);
        if (activeLicensesCount < 1) throw new InvalidSubscriptionException("Лицензий должно быть >= 1");
        this.activeLicensesCount = activeLicensesCount;
    }
    @Override
    public void addPromo(PromoCode promo) { throw new UnsupportedOperationException("Корпоративным клиентам промокоды не применяются"); }
    @Override
    public double calculateBillingPrice() {
        return round2(getBasePrice() * getTariffCoefficient() * activeLicensesCount + calculateInstructorsCost());
    }
}