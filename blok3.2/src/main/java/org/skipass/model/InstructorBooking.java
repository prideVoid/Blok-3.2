package org.skipass.model;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class InstructorBooking {
    private final Instructor instructor;
    private final int hours;

    public InstructorBooking(Instructor instructor, int hours) {
        if (instructor == null) throw new IllegalArgumentException("Инструктор не может быть null");
        if (hours <= 0) throw new IllegalArgumentException("Количество часов должно быть больше 0");
        this.instructor = instructor;
        this.hours = hours;
    }
    public double getTotalCost() { return instructor.getCost() * hours; }
}