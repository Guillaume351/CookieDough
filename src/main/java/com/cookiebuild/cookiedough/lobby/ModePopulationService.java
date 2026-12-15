package com.cookiebuild.cookiedough.lobby;

import java.util.Comparator;
import java.util.List;

import com.cookiebuild.cookiedough.activity.ActivityRegistry;
import com.cookiebuild.cookiedough.activity.PersistentActivity;
import com.cookiebuild.cookiedough.game.Game;
import com.cookiebuild.cookiedough.game.GameManager;
import com.cookiebuild.cookiedough.game.GameState;

/** One source of truth for population and availability across matches and persistent activities. */
public final class ModePopulationService {
    public record Snapshot(int players, GameState state, boolean available, boolean persistent,
            int minimumPlayers, boolean soloStart, int queued, int playing, int lateSeconds) {
        public Snapshot(int players, GameState state, boolean available, boolean persistent,
                int minimumPlayers, boolean soloStart) {
            this(players, state, available, persistent, minimumPlayers, soloStart,
                    persistent ? 0 : players, persistent ? players : 0, 0);
        }

        public boolean closeToStart() {
            return available && !persistent && queued > 0 && queued + 1 >= minimumPlayers;
        }

        int priority() {
            if (!available) return 5;
            if (closeToStart()) return 0;
            if (soloStart || lateSeconds > 0) return 1;
            if (persistent) return 2;
            if (queued > 0) return 3;
            return 4;
        }

        public Snapshot(int players, GameState state, boolean available, boolean persistent) {
            this(players, state, available, persistent, persistent ? 1 : 2);
        }

        public Snapshot(int players, GameState state, boolean available, boolean persistent, int minimumPlayers) {
            this(players, state, available, persistent, minimumPlayers, false);
        }

        public String stateKey() {
            if (!available) return "hub.games.state.offline";
            if (persistent) return "hub.games.state.open";
            return switch (state) {
                case OPEN -> "hub.games.state.join";
                case STARTING -> "hub.games.state.starting";
                case RUNNING -> "hub.games.state.running";
                case LOADING -> "hub.games.state.loading";
                case FINISHED -> "hub.games.state.ending";
            };
        }
    }

    private ModePopulationService() { }

    public static Snapshot snapshot(String modeName) {
        PersistentActivity activity = ActivityRegistry.find(modeName);
        if (activity != null) {
            return new Snapshot(LobbyModePlayerCounter.forPersistentActivity(modeName), GameState.OPEN,
                    activity.isAvailable(), true, 1);
        }
        List<Game> arenas = GameManager.getGames().stream()
                .filter(game -> game.getGameName().equalsIgnoreCase(modeName))
                .toList();
        GameState state = arenas.stream().map(Game::getState)
                .min(Comparator.comparingInt(ModePopulationService::statePriority))
                .orElse(GameState.LOADING);
        boolean available = arenas.stream().anyMatch(ModePopulationService::canAdmitOne);
        int minimumPlayers = arenas.stream().mapToInt(Game::getMinimumPlayers).filter(value -> value > 0)
                .min().orElse(2);
        int queued = arenas.stream().filter(ModePopulationService::canAdmitOne)
                .mapToInt(g -> g.getQueuePlayerCount() + GameManager.getAdmittableQueueIntentCount(g))
                .max().orElse(0);
        int playing = LobbyModePlayerCounter.playingMinigame(modeName);
        int late = queued > 0 ? 0 : arenas.stream().mapToInt(Game::lateJoinRemainingSeconds).max().orElse(0);
        return new Snapshot(GameManager.getOnlineGamePlayerCount(modeName), state, available, false,
                minimumPlayers, arenas.stream().anyMatch(Game::supportsSoloStart), queued, playing, late);
    }

    public static int totalActivePlayers() {
        return GamePresentation.games().stream().map(GamePresentation::gameName)
                .map(ModePopulationService::snapshot)
                .mapToInt(Snapshot::players)
                .sum();
    }

    public static boolean hasReadyMatchForOneMorePlayer() {
        return hasReadyMatchForOneMorePlayer(GameManager.getGames());
    }

    static boolean hasReadyMatchForOneMorePlayer(List<? extends Game> games) {
        return games != null && games.stream().anyMatch(game -> {
            int queued = GameManager.getAdmittableQueueIntentCount(game);
            return canAdmitOne(game, queued) && canBecomeReadyWithOneMorePlayer(
                    game.getPlayerCount(), queued, game.getMinimumPlayers(), game.getCapacity());
        });
    }

    private static boolean canAdmitOne(Game game) {
        return canAdmitOne(game, GameManager.getAdmittableQueueIntentCount(game));
    }

    private static boolean canAdmitOne(Game game, int validQueueIntents) {
        return game != null && game.getState() == GameState.OPEN && game.isAdmissionsOpen()
                && game.getPlayerCount() + validQueueIntents < game.getCapacity()
                && game.getPartyAdmissionProblem(1) == null;
    }

    static boolean canBecomeReadyWithOneMorePlayer(int admittedPlayers, int validQueueIntents,
            int minimumPlayers, int capacity) {
        return admittedPlayers >= 0 && validQueueIntents >= 0 && minimumPlayers >= 1
                && capacity >= minimumPlayers && admittedPlayers + validQueueIntents < capacity
                && admittedPlayers + validQueueIntents + 1 >= minimumPlayers;
    }

    public static boolean isPersistentActivityAvailable(String activityName) {
        PersistentActivity activity = ActivityRegistry.find(activityName);
        return activity != null && activity.isAvailable();
    }

    private static int statePriority(GameState state) {
        return switch (state) {
            case OPEN -> 0;
            case STARTING -> 1;
            case RUNNING -> 2;
            case LOADING -> 3;
            case FINISHED -> 4;
        };
    }
}
