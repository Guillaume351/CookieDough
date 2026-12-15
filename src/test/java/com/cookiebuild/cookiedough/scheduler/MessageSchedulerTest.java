package com.cookiebuild.cookiedough.scheduler;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import org.junit.jupiter.api.Test;

import com.cookiebuild.cookiedough.player.PlayerState;

class MessageSchedulerTest {
    private static final Date LOGIN = new Date(500);
    private static final long READY = 120_500;

    @Test
    void serverUptimeNeverOverridesTheNewcomerWindow() {
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY - 1, true, false, false));
        assertTrue(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY, true, false, false));
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, null, READY, true, false, false));
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY, false, false, false));
    }

    @Test
    void leaveMenusQueuesAndGamesUndisturbed() {
        for (var state : PlayerState.values()) {
            if (state != PlayerState.LOBBY)
                assertFalse(MessageScheduler.acceptsNotice(state, LOGIN, READY, true, false, false), state.name());
        }
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY, true, true, false));
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY, true, false, true));
    }
}
