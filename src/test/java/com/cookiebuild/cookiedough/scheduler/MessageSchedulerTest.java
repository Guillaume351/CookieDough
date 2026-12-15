package com.cookiebuild.cookiedough.scheduler;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import org.bukkit.event.inventory.InventoryType;
import org.junit.jupiter.api.Test;

import com.cookiebuild.cookiedough.player.PlayerState;

class MessageSchedulerTest {
    private static final Date LOGIN = new Date(500);
    private static final long READY = 120_500;
    private static final InventoryType FREE = InventoryType.CRAFTING;

    @Test
    void serverUptimeNeverOverridesTheNewcomerWindow() {
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY - 1, true, false, FREE));
        assertTrue(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY, true, false, FREE));
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, null, READY, true, false, FREE));
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY, false, false, FREE));
    }

    @Test
    void leaveMenusQueuesAndGamesUndisturbed() {
        for (var state : PlayerState.values()) {
            if (state != PlayerState.LOBBY)
                assertFalse(MessageScheduler.acceptsNotice(state, LOGIN, READY, true, false, FREE), state.name());
        }
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY, true, true, FREE));
        assertFalse(MessageScheduler.acceptsNotice(PlayerState.LOBBY, LOGIN, READY, true, false, InventoryType.CHEST));
    }
}
