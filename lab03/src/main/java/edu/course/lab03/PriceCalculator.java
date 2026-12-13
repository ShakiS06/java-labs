package edu.course.lab03;

public final class PriceCalculator {
    private final DiscountPolicy policy;

    public PriceCalculator(DiscountPolicy policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Выберите правило расчёта скидки");
        }
        this.policy = policy;
    }

    public double calculate(double price) {
        DiscountPolicy.checkPrice(price);
        return policy.apply(price);
    }
}
