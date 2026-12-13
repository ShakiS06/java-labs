package edu.course.lab03;

// Общие операции для числовых векторов внутри пакета lab03.
final class FeatureMath {
    private FeatureMath() {
    }

    static void check(double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Нужен непустой массив признаков");
        }
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Каждый признак должен быть конечным числом");
            }
        }
    }

    // Вычитание общей константы не меняет ни отклонений, ни z-оценок.
    // Середина диапазона позволяет сохранить малую разность близких чисел.
    static double[] shiftedCopy(double[] values) {
        double min = values[0];
        double max = values[0];
        for (double value : values) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        double middle = min / 2 + max / 2;
        double[] result = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i] - middle;
        }
        return result;
    }

    static double mean(double[] values) {
        double sum = 0;
        for (double value : values) {
            sum += value;
        }
        if (Double.isFinite(sum)) {
            return sum / values.length;
        }
        // Если сумма переполнилась, сначала уменьшаем слагаемые.
        double scaledSum = 0;
        for (double value : values) {
            scaledSum += value / Double.MAX_VALUE;
        }
        return (scaledSum / values.length) * Double.MAX_VALUE;
    }
}
