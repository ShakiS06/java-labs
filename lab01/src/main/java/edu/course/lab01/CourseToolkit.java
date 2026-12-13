package edu.course.lab01;

public final class CourseToolkit {

    private CourseToolkit() {
        // Утилитарный класс не должен иметь экземпляров.
    }

    // Проверка числа на чётность
    public static boolean isEven(int number) {
        return number % 2 == 0;
    }

    // Проверка числа на простоту
    public static boolean isPrime(int number) {

        if (number < 2) {
            return false;
        }

        for (int divisor = 2;
             (long) divisor * divisor <= number;
             divisor++) {

            if (number % divisor == 0) {
                return false;
            }
        }

        return true;
    }

    // Проверка строки на палиндром
    public static boolean isPalindrome(String text) {

        if (text == null) {
            throw new IllegalArgumentException();
        }

        int left = 0;
        int right = text.length() - 1;

        while (left < right) {

            if (text.charAt(left) != text.charAt(right)) {
                return false;
            }

            left++;
            right--;
        }

        return true;
    }

    // Вычисление среднего арифметического
    public static double average(int[] values) {

        if (values == null || values.length == 0) {
            throw new IllegalArgumentException();
        }

        long sum = 0;

        for (int i = 0; i < values.length; i++) {
            sum += values[i];
        }

        return (double) sum / values.length;
    }

    // Поиск минимального элемента массива
    public static int min(int[] values) {

        if (values == null || values.length == 0) {
            throw new IllegalArgumentException();
        }

        int minimum = values[0];

        for (int i = 1; i < values.length; i++) {

            if (values[i] < minimum) {
                minimum = values[i];
            }
        }

        return minimum;
    }

    // Поиск максимального элемента массива
    public static int max(int[] values) {

        if (values == null || values.length == 0) {
            throw new IllegalArgumentException();
        }

        int maximum = values[0];

        for (int i = 1; i < values.length; i++) {

            if (values[i] > maximum) {
                maximum = values[i];
            }
        }

        return maximum;
    }
}
