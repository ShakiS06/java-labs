package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Обрабатывает независимые элементы и сохраняет порядок входа. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        List<TaskResult<R>> results = new ArrayList<>();
        for (T input : inputs) {
            int index = results.size();
            try {
                R value = function.apply(input);
                results.add(TaskResult.success(index, value));
            } catch (InterruptedException interrupted) {
                // У этого метода нет throws InterruptedException в заданном контракте.
                Thread.currentThread().interrupt();
                CancellationException cancelled = new CancellationException("Обработка прервана");
                cancelled.initCause(interrupted);
                throw cancelled;
            } catch (Exception error) {
                results.add(TaskResult.failure(index, error));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        List<Future<R>> futures = new ArrayList<>();
        List<TaskResult<R>> results = new ArrayList<>();
        try {
            // Сначала отправляем все задачи. Ожидание в этом цикле лишило бы их независимости.
            for (T input : inputs) {
                if (Thread.interrupted()) {
                    throw new InterruptedException();
                }
                Callable<R> task = () -> function.apply(input);
                futures.add(executor.submit(task));
            }

            // Общий список результатов заполняет только вызывающий поток.
            for (int i = 0; i < futures.size(); i++) {
                try {
                    R value = futures.get(i).get();
                    results.add(TaskResult.success(i, value));
                } catch (ExecutionException failed) {
                    // Future оборачивает исключение задачи. Сохраняем исходную причину.
                    if (failed.getCause() instanceof Exception error) {
                        results.add(TaskResult.failure(i, error));
                    } else {
                        throw new IllegalStateException("Сбой выполнения задачи", failed.getCause());
                    }
                } catch (CancellationException cancelled) {
                    results.add(TaskResult.failure(i, cancelled));
                }
            }
            return results;
        } catch (InterruptedException | RuntimeException error) {
            // Отменяем только задачи этой партии. Сам пул принадлежит вызывающему коду.
            for (Future<R> future : futures) {
                if (!future.isDone()) {
                    future.cancel(true);
                }
            }
            throw error;
        }
    }
}
