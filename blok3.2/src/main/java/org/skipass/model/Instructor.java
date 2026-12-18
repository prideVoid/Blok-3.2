package org.skipass.model;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class Instructor {
    private final String name;
    private double cost;

    public Instructor(String name, double cost) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Имя инструктора не может быть пустым");
        this.name = name;
        setCost(cost);
    }
    public void setCost(double cost) {
        if (cost < 0) throw new IllegalArgumentException("Стоимость не может быть отрицательной");
        this.cost = cost;
    }
}