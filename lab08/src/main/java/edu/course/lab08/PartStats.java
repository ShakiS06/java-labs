package edu.course.lab08;

/** Сумма и среднее одной части набора данных. */
public record PartStats(long sum, double average) {
    public static PartStats calculate(int[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Часть данных отсутствует или пуста");
        }
        long sum = 0;
        for (int value : values) {
            sum += value;
        }
        return new PartStats(sum, (double) sum / values.length);
    }
}
