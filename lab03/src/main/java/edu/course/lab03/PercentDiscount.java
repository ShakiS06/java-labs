package edu.course.lab03;

public final class PercentDiscount implements DiscountPolicy {
    private final double percent;

    public PercentDiscount(double percent) {
        if (!Double.isFinite(percent) || percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Процент должен находиться в диапазоне от 0 до 100");
        }
        this.percent = percent;
    }

    @Override
    public double apply(double price) {
        DiscountPolicy.checkPrice(price);
        return price * ((100 - percent) / 100);
    }
}
