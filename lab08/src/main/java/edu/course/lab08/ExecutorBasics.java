package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class ExecutorBasics {
    private ExecutorBasics() {
    }

    public static List<Integer> runThreeTasks() throws InterruptedException, ExecutionException {
        List<Callable<Integer>> tasks = List.of(() -> 10, () -> 20, () -> 30);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }
            List<Integer> values = new ArrayList<>();
            for (Future<Integer> future : futures) {
                values.add(future.get());
            }
            return values;
        } finally {
            executor.shutdown();
        }
    }
}
