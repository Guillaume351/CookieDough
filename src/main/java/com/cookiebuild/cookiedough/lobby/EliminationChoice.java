package com.cookiebuild.cookiedough.lobby;

import java.time.Duration;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.ModalForm;

import com.cookiebuild.cookiedough.CookieDough;
import com.cookiebuild.cookiedough.game.Game;
import com.cookiebuild.cookiedough.game.GameManager;
import com.cookiebuild.cookiedough.game.GameState;
import com.cookiebuild.cookiedough.player.CookiePlayer;
import com.cookiebuild.cookiedough.player.PlayerManager;
import com.cookiebuild.cookiedough.player.PlayerState;
import com.cookiebuild.cookiedough.ui.BedrockFormSupport;
import com.cookiebuild.cookiedough.ui.BedrockMenuSessionRegistry;
import com.cookiebuild.cookiedough.ui.MainThreadPlayerAction;
import com.cookiebuild.cookiedough.utils.LocaleManager;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;

/** Only call after a permanent elimination. Staying or dismissing the prompt changes nothing. */
public final class EliminationChoice {
    private static final BedrockMenuSessionRegistry SESSIONS = new BedrockMenuSessionRegistry();
    private static final Duration LIFETIME = Duration.ofSeconds(60);
    private static final long TITLE_TICKS = 60L;

    private EliminationChoice() {}

    public static void offer(Game game, Player player) {
        CookieDough plugin = CookieDough.getInstance();
        if (plugin == null || !plugin.isEnabled() || game.getState() != GameState.RUNNING) return;
        String scope = game.getGameId().toString();
        UUID owner = player.getUniqueId();
        UUID nonce = SESSIONS.issue(owner, scope);
        Bukkit.getScheduler().runTaskLater(plugin, () -> SESSIONS.invalidate(owner, nonce, scope),
                TITLE_TICKS + LIFETIME.toSeconds() * 20L);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (eligible(player, scope) == null || plugin.getPlayerHubMenu().isBusy(player)) return;
            var copy = copy(player.locale());
            String title = LocaleManager.getMessage("game.now_spectating", player.locale());
            Runnable stay = () -> SESSIONS.invalidate(owner, nonce, scope);
            Runnable replay = () -> MainThreadPlayerAction.dispatch(plugin, player, () -> {
                if (!SESSIONS.consume(owner, nonce, scope)) return;
                CookiePlayer participant = eligible(player, scope);
                if (participant == null) return;
                String name = GameManager.getGameOfPlayer(participant).getGameName();
                if (LobbyManager.teleportPlayerToLobby(participant)) {
                    LobbyManager.getInstance().requestSelectedActivity(player, name);
                }
            });
            if (BedrockFormSupport.isBedrock(player)) {
                if (!NativeForm.send(player, title, copy, replay, stay)) {
                    stay.run();
                    player.sendMessage(Component.text(copy.getString("body") + " · /lobby", NamedTextColor.YELLOW));
                }
                return;
            }
            player.sendMessage(Component.text(copy.getString("body"), NamedTextColor.GRAY));
            player.sendMessage(button(player, copy.getString("replay"), replay, NamedTextColor.GREEN)
                    .append(Component.space()).append(button(player, copy.getString("watch"), stay, NamedTextColor.AQUA)));
        }, TITLE_TICKS);
    }

    private static Component button(Player player, String label, Runnable action, NamedTextColor color) {
        return Component.text("[" + label + "]", color).clickEvent(ClickEvent.callback(
                audience -> { if (audience == player) action.run(); },
                ClickCallback.Options.builder().lifetime(LIFETIME).uses(1).build()));
    }

    static ResourceBundle copy(Locale locale) {
        return ResourceBundle.getBundle("elimination", locale == null ? Locale.ENGLISH : locale,
                EliminationChoice.class.getClassLoader(),
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }

    static CookiePlayer eligible(Player player, String scope) {
        if (!player.isOnline() || player.getGameMode() != GameMode.SPECTATOR) return null;
        CookiePlayer current = PlayerManager.getPlayer(player);
        if (current == null || current.getPlayer() != player || current.getState() != PlayerState.SPECTATING) return null;
        Game owner = GameManager.getGameOfPlayer(current);
        if (owner == null || owner.getState() != GameState.RUNNING || owner.isExternalSpectator(player.getUniqueId())
                || !owner.getGameId().toString().equals(scope)) return null;
        return current;
    }

    private static final class NativeForm {
        private static boolean send(Player p, String title, ResourceBundle copy, Runnable replay, Runnable stay) {
            ModalForm.Builder form = ModalForm.builder().title(title).content(copy.getString("body"))
                    .button1(copy.getString("replay")).button2(copy.getString("watch"))
                    .validResultHandler(result -> {
                        if (result.clickedFirst()) replay.run();
                        else stay.run();
                    })
                    .closedOrInvalidResultHandler(stay);
            return BedrockFormSupport.send(p, form.build());
        }
    }
}
