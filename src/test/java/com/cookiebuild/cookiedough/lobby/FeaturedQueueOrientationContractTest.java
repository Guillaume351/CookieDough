package com.cookiebuild.cookiedough.lobby;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

/** A lone player is queued into the featured mode, never sent away to a solo beta mode. */
class FeaturedQueueOrientationContractTest {
    @Test
    void namedDestinationsKeepTheirOwnActionAcrossPopulationChanges() {
        var featured = PlayerHubMenu.destination(GamePresentation.forGame("BuildBattles"), "Build Battle", "Solo");
        var ready = PlayerHubMenu.destination(GamePresentation.forGame("Pitchout"), "Pitchout", "1/2");
        assertEquals("game:join:Pitchout", ready.action());
        assertEquals("game:join:BuildBattles", featured.action());
        assertEquals(Material.CRAFTING_TABLE, featured.icon());
        assertEquals("modes/buildbattles", featured.bedrockTexture());
    }

    @Test
    void aSoloStartFeaturedModeNeverPromisesASecondPlayer() {
        for (java.util.Locale locale : java.util.List.of(java.util.Locale.ENGLISH, java.util.Locale.FRENCH,
                java.util.Locale.GERMAN, java.util.Locale.ITALIAN, java.util.Locale.of("bg"),
                java.util.Locale.of("es"), java.util.Locale.of("hi"), java.util.Locale.of("pt", "BR"))) {
            for (String key : java.util.List.of("hub.onboarding.featured_lore_solo", "lobby.solo.featured_solo",
                    "lobby.solo.featured_solo.bedrock", "hub.games.solo_start", "rally.call.game.launched_solo")) {
                String text = com.cookiebuild.cookiedough.utils.LocaleManager.getMessage(key, locale, "Build Battle");
                for (String secondPlayer : java.util.List.of("2e", "2nd", "2.", "2º", "2°", "2-ри", "दूसरा")) {
                    assertFalse(text.contains(secondPlayer), key + " " + locale + ": " + text);
                }
            }
        }
    }

    @Test
    void quickPlayQueuesFirstThenOffersWaitingActivities() throws Exception {
        String lobby = Files.readString(Path.of(
                "src/main/java/com/cookiebuild/cookiedough/lobby/LobbyManager.java"));
        assertFalse(lobby.contains("shouldSuggestSolo"));
        assertFalse(lobby.contains("openSoloSuggestion"));
        assertTrue(lobby.indexOf("game.addPlayerToAvailableTeam(player)")
                < lobby.indexOf("offerWhileWaiting(player.getPlayer()"));
        assertTrue(lobby.contains("GameManager.registerQueueIntent(cookiePlayer, target)"));

        assertTrue(LobbyManager.shouldOfferWhileWaiting(1, 2, false, false));
        assertFalse(LobbyManager.shouldOfferWhileWaiting(2, 2, false, false));
        assertFalse(LobbyManager.shouldOfferWhileWaiting(1, 2, true, false));
        assertFalse(LobbyManager.shouldOfferWhileWaiting(0, 2, false, false));
        // A solo-start mode (e.g. Build Battle after 15 s) starts by itself: no offer to leave.
        assertFalse(LobbyManager.shouldOfferWhileWaiting(1, 2, false, true));
    }
    @Test
    void sixPlayingAreNotSixWaitingAndDoNotOutrankAnImmediateSoloGame() {
        var open = com.cookiebuild.cookiedough.game.GameState.OPEN;
        var active = new ModePopulationService.Snapshot(6, open, true, false, 2, false, 0, 6, 0);
        var ready = new ModePopulationService.Snapshot(1, open, true, false, 2, false, 1, 0, 0);
        var solo = new ModePopulationService.Snapshot(0, open, true, false, 2, true, 0, 0, 0);
        assertFalse(active.closeToStart());
        assertTrue(ready.closeToStart());
        assertTrue(ready.priority() < solo.priority() && solo.priority() < active.priority());
        assertEquals("0 en file · 6 en jeu", HubGameMenuModel.compactStatus(active, java.util.Locale.FRENCH));
    }
}
