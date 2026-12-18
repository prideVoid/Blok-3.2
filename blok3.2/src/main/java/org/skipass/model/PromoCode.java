package org.skipass.model;

import lombok.Getter;
import lombok.ToString;
import org.skipass.exception.InvalidPromoCodeException;
import org.skipass.exception.PromoCodeExpiredException;
import java.time.LocalDate;

@Getter
@ToString
public class PromoCode {
    private static final String CODE_REGEX = "^[A-Za-z0-9_-]+$";
    private final String code;
    private final double discountPercent;
    private final LocalDate expirationDate;

    public PromoCode(String code, double discountPercent, LocalDate expirationDate) {
        if (code == null || code.isEmpty()) throw new InvalidPromoCodeException("Код промокода не может быть пустым");
        if (!code.matches(CODE_REGEX)) throw new InvalidPromoCodeException("Промокод содержит недопустимые символы");
        if (discountPercent <= 0 || discountPercent > 100) throw new InvalidPromoCodeException("Скидка должна быть в (0;100]");
        if (expirationDate == null) throw new InvalidPromoCodeException("Срок действия не указан");
        this.code = code;
        this.discountPercent = discountPercent;
        this.expirationDate = expirationDate;
    }
    public boolean isExpired() { return expirationDate.isBefore(LocalDate.now()); }
    public void checkNotExpired() throws PromoCodeExpiredException {
        if (isExpired()) throw new PromoCodeExpiredException("Срок действия промокода " + code + " истёк");
    }
}