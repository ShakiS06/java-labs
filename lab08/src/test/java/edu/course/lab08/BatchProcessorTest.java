package edu.course.lab08;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class BatchProcessorTest {
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @AfterEach
    void closeOwnedPool() {
        executor.shutdownNow();
    }

    @Test
    void emptyBatchGivesEmptyListInBothModes() throws InterruptedException {
        assertTrue(processor.processSequentially(List.of(), x -> x).isEmpty());
        assertTrue(processor.processConcurrently(List.of(), x -> x, executor).isEmpty());
    }

    @Test
    void sequentiallyReturnsIndexAndValueForEachInput() {
        List<TaskResult<Integer>> results = processor.processSequentially(
                List.of(3, 1, 3), x -> x * x);
        assertEquals(3, results.size());
        assertSuccess(results.get(0), 0, 9);
        assertSuccess(results.get(1), 1, 1);
        assertSuccess(results.get(2), 2, 9);
    }

    @Test
    void concurrentResultsKeepDuplicatesAndOrder() throws InterruptedException {
        List<TaskResult<Integer>> results = processor.processConcurrently(
                List.of(4, 2, 4), x -> x * 2, executor);
        assertEquals(3, results.size());
        assertSuccess(results.get(0), 0, 8);
        assertSuccess(results.get(1), 1, 4);
        assertSuccess(results.get(2), 2, 8);
    }

    @Test
    void secondTaskFinishesBeforeFirstButResultsKeepInputOrder() throws InterruptedException {
        CountDownLatch thirdStarted = new CountDownLatch(1);
        // В пуле два потока. Пока первая задача ждёт, третья может начаться
        // только после завершения второй. Задержки и измерение времени не нужны.
        List<TaskResult<Integer>> results = processor.processConcurrently(
                List.of(1, 2, 3), number -> {
                    if (number == 1) {
                        thirdStarted.await();
                    } else if (number == 3) {
                        thirdStarted.countDown();
                    }
                    return number * 10;
                }, executor);
        assertSuccess(results.get(0), 0, 10);
        assertSuccess(results.get(1), 1, 20);
        assertSuccess(results.get(2), 2, 30);
    }

    @Test
    void preservesCheckedExceptionAndOtherValuesInBothModes() throws InterruptedException {
        IOException problem = new IOException("Некорректная запись");
        TaskFunction<Integer, Integer> function = number -> {
            if (number == 0) {
                throw problem;
            }
            return 10 / number;
        };
        List<Integer> input = List.of(2, 0, 5);
        checkPartialFailure(processor.processSequentially(input, function), problem);
        checkPartialFailure(processor.processConcurrently(input, function, executor), problem);
    }

    @Test
    void everyTaskCanFailIndependently() throws InterruptedException {
        List<TaskResult<Integer>> results = processor.processConcurrently(
                List.of(0, 0), x -> 1 / x, executor);
        assertEquals(2, results.size());
        for (int i = 0; i < results.size(); i++) {
            assertEquals(i, results.get(i).index());
            assertInstanceOf(ArithmeticException.class, results.get(i).error());
        }
    }

    @Test
    void nullReturnValueIsStillSuccess() throws InterruptedException {
        TaskResult<Integer> result = processor.processConcurrently(
                List.of(1), x -> null, executor).getFirst();
        assertTrue(result.isSuccess());
        assertNull(result.value());
        assertNull(result.error());
    }

    @Test
    void preservesMutableListAndItsArraysInBothModes() throws InterruptedException {
        BatchProcessor<int[], PartStats> stats = new BatchProcessor<>();
        int[] first = {9, 1};
        int[] second = {-3, 4};
        List<int[]> inputs = new ArrayList<>(List.of(first, second));
        List<int[]> before = new ArrayList<>(inputs);
        stats.processSequentially(inputs, PartStats::calculate);
        assertEquals(before, inputs);
        assertArrayEquals(new int[]{9, 1}, first);
        assertArrayEquals(new int[]{-3, 4}, second);
        stats.processConcurrently(inputs, PartStats::calculate, executor);
        assertEquals(before, inputs);
        assertArrayEquals(new int[]{9, 1}, first);
        assertArrayEquals(new int[]{-3, 4}, second);
    }

    @Test
    void bothModesKeepValidPartsAroundInvalidOnes() throws InterruptedException {
        List<int[]> inputs = Arrays.asList(new int[]{2, 4, 6}, new int[]{}, null, new int[]{-3, 4});
        BatchProcessor<int[], PartStats> stats = new BatchProcessor<>();
        checkParts(stats.processSequentially(inputs, PartStats::calculate));
        checkParts(stats.processConcurrently(inputs, PartStats::calculate, executor));
    }

    @Test
    void onlyOwnerShutsDownExecutor() throws Exception {
        ExecutorService owned = Executors.newSingleThreadExecutor();
        try {
            processor.processConcurrently(List.of(1, 0), x -> 1 / x, owned);
            assertFalse(owned.isShutdown());
            assertEquals(42, owned.submit(() -> 42).get());
        } finally {
            owned.shutdown();
        }
        assertTrue(owned.isShutdown());
        owned.close();
        assertTrue(owned.isTerminated());
    }

    @Test
    void sequentialInterruptionRestoresFlagAndStops() {
        InterruptedException stop = new InterruptedException("Стоп");
        try {
            CancellationException cancelled = assertThrows(CancellationException.class,
                    () -> processor.processSequentially(List.of(1, 2), x -> {
                        if (x == 1) {
                            throw stop;
                        }
                        return fail("Вторая задача не должна запуститься");
                    }));
            assertSame(stop, cancelled.getCause());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void interruptedWaitCancelsUnfinishedTaskAndLeavesPoolOpen() throws Exception {
        Thread caller = Thread.currentThread();
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch workerInterrupted = new CountDownLatch(1);
        try {
            assertThrows(InterruptedException.class, () ->
                    processor.processConcurrently(List.of(1), x -> {
                        caller.interrupt();
                        try {
                            release.await();
                        } catch (InterruptedException stopped) {
                            workerInterrupted.countDown();
                            throw stopped;
                        }
                        return x;
                    }, executor));
            workerInterrupted.await();
            assertFalse(executor.isShutdown());
            assertEquals(7, executor.submit(() -> 7).get());
        } finally {
            release.countDown();
        }
    }

    private static void assertSuccess(TaskResult<Integer> result, int index, int value) {
        assertTrue(result.isSuccess());
        assertEquals(index, result.index());
        assertEquals(value, result.value());
        assertNull(result.error());
    }

    private static void checkPartialFailure(List<TaskResult<Integer>> results, Exception problem) {
        assertEquals(3, results.size());
        assertSuccess(results.get(0), 0, 5);
        assertFalse(results.get(1).isSuccess());
        assertEquals(1, results.get(1).index());
        assertNull(results.get(1).value());
        assertSame(problem, results.get(1).error());
        assertSuccess(results.get(2), 2, 2);
    }

    private static void checkParts(List<TaskResult<PartStats>> results) {
        assertEquals(4, results.size());
        assertEquals(new PartStats(12, 4.0), results.get(0).value());
        assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
        assertInstanceOf(IllegalArgumentException.class, results.get(2).error());
        assertEquals(new PartStats(1, 0.5), results.get(3).value());
    }
}
