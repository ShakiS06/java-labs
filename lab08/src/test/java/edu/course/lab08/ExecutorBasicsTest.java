package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExecutorBasicsTest {
    @Test
    void returnsValuesInSubmissionOrder() throws Exception {
        assertEquals(List.of(10, 20, 30), ExecutorBasics.runThreeTasks());
    }
}
