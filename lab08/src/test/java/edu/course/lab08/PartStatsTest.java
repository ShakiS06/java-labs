package edu.course.lab08;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PartStatsTest {
    @Test
    void returnsSumAndAverage() {
        assertEquals(new PartStats(12, 4.0), PartStats.calculate(new int[]{2, 4, 6}));
    }

    @Test
    void keepsFractionalAverage() {
        assertEquals(new PartStats(1, 0.5), PartStats.calculate(new int[]{-3, 4}));
    }

    @Test
    void handlesSingleNegativeValue() {
        assertEquals(new PartStats(-5, -5.0), PartStats.calculate(new int[]{-5}));
    }

    @Test
    void handlesZeroSum() {
        assertEquals(new PartStats(0, 0.0), PartStats.calculate(new int[]{-3, 0, 3}));
    }

    @Test
    void sumCanExceedIntegerLimit() {
        int[] values = {Integer.MAX_VALUE, Integer.MAX_VALUE};
        assertEquals(new PartStats(4294967294L, 2147483647.0), PartStats.calculate(values));
    }

    @Test
    void rejectsEmptyPart() {
        assertThrows(IllegalArgumentException.class, () -> PartStats.calculate(new int[]{}));
    }

    @Test
    void rejectsMissingPart() {
        assertThrows(IllegalArgumentException.class, () -> PartStats.calculate(null));
    }
}
