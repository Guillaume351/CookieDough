package com.cookiebuild.cookiedough.game;

/** Earliest stated deadline relative to the oldest active queue admission. */
final class QueueDeadline {
    private long latestStart = Long.MAX_VALUE;

    int offer(long age, int remaining) {
        latestStart = Math.min(latestStart, age + remaining);
        return (int) Math.max(0, latestStart - age);
    }

    int tick(int delay, int previousRemaining, long age) {
        int next = Math.max(0, Math.min(delay, previousRemaining > 0 ? previousRemaining : delay) - 1);
        return offer(age, next);
    }

    void reset() {
        latestStart = Long.MAX_VALUE;
    }
}
