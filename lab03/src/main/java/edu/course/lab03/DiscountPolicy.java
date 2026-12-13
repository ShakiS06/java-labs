package edu.course.lab03;

public interface DiscountPolicy {
    double apply(double price);

    static void checkPrice(double price) {
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Цена должна быть конечной и неотрицательной");
        }
    }
}
