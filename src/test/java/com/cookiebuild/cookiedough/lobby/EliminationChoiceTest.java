package com.cookiebuild.cookiedough.lobby;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import com.cookiebuild.cookiedough.game.Game;
import com.cookiebuild.cookiedough.game.GameManager;
import com.cookiebuild.cookiedough.game.GameState;
import com.cookiebuild.cookiedough.player.CookiePlayer;
import com.cookiebuild.cookiedough.player.PlayerManager;
import com.cookiebuild.cookiedough.player.PlayerState;

class EliminationChoiceTest {
    @Test void onlyAPermanentEliminationInTheSameRunningGameCanReplay() {
        var player = mock(Player.class);
        var owner = mock(Game.class);
        var member = mock(CookiePlayer.class);
        var id = UUID.randomUUID();
        var round = UUID.randomUUID();
        when(player.isOnline()).thenReturn(true);
        when(player.getUniqueId()).thenReturn(id);
        when(player.getGameMode()).thenReturn(GameMode.SPECTATOR);
        when(member.getPlayer()).thenReturn(player);
        when(member.getState()).thenReturn(PlayerState.IN_GAME);
        when(owner.getGameId()).thenReturn(round);
        when(owner.getState()).thenReturn(GameState.RUNNING);
        try (var players = mockStatic(PlayerManager.class); var games = mockStatic(GameManager.class)) {
            players.when(() -> PlayerManager.getPlayer(player)).thenReturn(member);
            games.when(() -> GameManager.getGameOfPlayer(member)).thenReturn(owner);
            String key = round.toString();
            assertNull(EliminationChoice.eligible(player, key), "waiting for respawn");
            when(member.getState()).thenReturn(PlayerState.SPECTATING);
            assertSame(member, EliminationChoice.eligible(player, key));
            assertNull(EliminationChoice.eligible(player, UUID.randomUUID().toString()), "outdated form");
            when(owner.isExternalSpectator(id)).thenReturn(true);
            assertNull(EliminationChoice.eligible(player, key));
            when(owner.isExternalSpectator(id)).thenReturn(false);
            when(owner.getState()).thenReturn(GameState.FINISHED);
            assertNull(EliminationChoice.eligible(player, key));
            when(owner.getState()).thenReturn(GameState.RUNNING);
            when(player.isOnline()).thenReturn(false);
            assertNull(EliminationChoice.eligible(player, key));
        }
    }

    @Test void allLanguagesDistinguishTheChoicesAndExplainParticipation() {
        for (String tag : List.of("en", "fr", "es", "de", "bg", "hi", "pt-BR", "it", "pa")) {
            var copy = EliminationChoice.copy(Locale.forLanguageTag(tag));
            assertNotEquals(copy.getString("watch"), copy.getString("replay"));
            assertFalse(copy.getString("body").isBlank());
            if (!tag.equals("en")) assertNotEquals(Locale.ROOT, copy.getLocale());
        }
    }
}
