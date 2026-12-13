package edu.course.lab03;

public final class NoDiscount implements DiscountPolicy {
    @Override
    public double apply(double price) {
        DiscountPolicy.checkPrice(price);
        return price;
    }
}
