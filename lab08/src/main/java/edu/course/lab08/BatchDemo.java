package edu.course.lab08;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class BatchDemo {
    private BatchDemo() {
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println("Подготовительная часть — " + ExecutorBasics.runThreeTasks());
        List<int[]> parts = List.of(
                new int[]{2, 4, 6},
                new int[]{},
                new int[]{-3, 4},
                new int[]{10, 20, 30}
        );
        BatchProcessor<int[], PartStats> processor = new BatchProcessor<>();

        System.out.println("Последовательно");
        printResults(processor.processSequentially(parts, PartStats::calculate));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            System.out.println("Конкурентно, два рабочих потока");
            printResults(processor.processConcurrently(parts, PartStats::calculate, executor));
        } finally {
            executor.shutdown();
        }
    }

    private static void printResults(List<TaskResult<PartStats>> results) {
        for (TaskResult<PartStats> result : results) {
            System.out.print("Часть " + result.index() + " — ");
            if (result.isSuccess()) {
                PartStats stats = result.value();
                System.out.println("сумма " + stats.sum() + ", среднее " + stats.average());
            } else {
                System.out.println("ошибка: " + result.error().getMessage());
            }
        }
    }
}
