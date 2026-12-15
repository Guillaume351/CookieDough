package com.cookiebuild.cookiedough.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class QueueDeadlineTest {
    @Test void passerByCannotExtendSoloOrActiveDeadline() {
        QueueDeadline deadline = new QueueDeadline();
        assertEquals(24, deadline.offer(0, 24));
        assertEquals(20, deadline.offer(4, 40));
        assertEquals(9, deadline.tick(10, 0, 15));
        assertEquals(8, deadline.tick(30, 9, 16));
        assertEquals(7, deadline.tick(10, 8, 17));
        assertEquals(0, deadline.tick(30, 1, 24));
        deadline.reset();
        assertEquals(29, deadline.tick(30, 0, 0));
    }

    @Test void shortDeadlineSurvivesNewArrivalsAndNeverTurnsIntoASecondCountdown() {
        QueueDeadline deadline = new QueueDeadline();
        assertEquals(8, deadline.offer(0, 8));
        int left = 0;
        for (int age = 0; age <= 8; age++) {
            left = deadline.tick(age < 4 ? 10 : 30, left, age);
            assertEquals(8 - age, left);
        }
    }
}
