package com.cookiebuild.cookiedough.lobby;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;

import com.cookiebuild.cookiedough.utils.LocaleManager;

/** Shared, compact presentation metadata for lobby selectors and player menus. */
public record GamePresentation(
        String gameName,
        Material icon,
        String bedrockTexture,
        EntityType npcType,
        String descriptionKey,
        ReleaseStage releaseStage) {
    public enum ReleaseStage {
        STABLE,
        BETA,
        COMING_SOON
    }

    private static final List<GamePresentation> GAMES = List.of(
            new GamePresentation("MicroBattles", Material.RED_CONCRETE, "modes/microbattles", EntityType.IRON_GOLEM,
                    "game.description.microbattles", ReleaseStage.STABLE),
            new GamePresentation("Pitchout", Material.SLIME_BALL, "modes/pitchout", EntityType.SLIME,
                    "game.description.pitchout", ReleaseStage.STABLE),
            new GamePresentation("SkyWars", Material.ENDER_EYE, "modes/skywars", EntityType.ALLAY,
                    "game.description.skywars", ReleaseStage.STABLE),
            new GamePresentation("BuildBattles", Material.CRAFTING_TABLE, "modes/buildbattles", EntityType.VILLAGER,
                    "game.description.buildbattles", ReleaseStage.STABLE),
            new GamePresentation("TurfWars", Material.BOW, "modes/turfwars", EntityType.SHEEP,
                    "game.description.turfwars", ReleaseStage.STABLE),
            new GamePresentation("BedWars", Material.RED_BED, "modes/bedwars", EntityType.FOX,
                    "game.description.bedwars", ReleaseStage.BETA),
            new GamePresentation("Skyblock", Material.GRASS_BLOCK, "modes/skyblock", EntityType.BEE,
                    "game.description.skyblock", ReleaseStage.BETA),
            new GamePresentation("NomadWars", Material.COMPASS, "modes/nomadwars", EntityType.CAMEL,
                    "game.description.nomadwars", ReleaseStage.BETA),
            new GamePresentation("FatKing", Material.GOLDEN_HELMET, "modes/fatking", EntityType.PIGLIN,
                    "game.description.fatking", ReleaseStage.BETA));

    /** Modes whose lobby selector is disabled; replaced as a whole at startup. */
    private static volatile Set<String> pausedGames = Set.of();

    /** Every known mode, paused or not: names and statistics must keep resolving. */
    public static List<GamePresentation> games() {
        return GAMES;
    }

    /** Modes offered to players in menus, i.e. every mode that is not paused. */
    public static List<GamePresentation> listedGames() {
        return GAMES.stream().filter(game -> !isPaused(game.gameName())).toList();
    }

    public static boolean isPaused(String gameName) {
        return gameName != null && pausedGames.contains(gameName);
    }

    public static void setPausedGames(Set<String> gameNames) {
        Set<String> paused = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        paused.addAll(gameNames);
        pausedGames = java.util.Collections.unmodifiableSet(paused);
    }

    /** A mode is paused when its {@code lobby.game-selectors} entry has {@code enabled: false}. */
    public static Set<String> pausedGames(ConfigurationSection selectors) {
        Set<String> paused = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (selectors == null) return paused;
        for (String key : selectors.getKeys(false)) {
            ConfigurationSection selector = selectors.getConfigurationSection(key);
            if (selector == null || selector.getBoolean("enabled", true)) continue;
            String gameName = selector.getString("game");
            paused.add(gameName == null || gameName.isBlank() ? key : gameName);
        }
        return paused;
    }

    public static GamePresentation forGame(String gameName) {
        return find(gameName)
                .orElse(new GamePresentation(gameName, Material.NETHER_STAR, "modes/unknown",
                        EntityType.VILLAGER, "game.description.unknown", ReleaseStage.STABLE));
    }

    public static java.util.Optional<GamePresentation> find(String gameName) {
        if (gameName == null || gameName.isBlank()) return java.util.Optional.empty();
        return GAMES.stream()
                .filter(game -> game.gameName().equalsIgnoreCase(gameName))
                .findFirst();
    }

    public String description(Locale locale) {
        return LocaleManager.getMessage(descriptionKey, locale);
    }

    /** Readable localized mode name (e.g. "Build Battle"), never the internal id. */
    public String readableName(Locale locale) {
        String key = nameKey();
        String value = LocaleManager.getMessage(key, locale);
        return value.equals(key) ? gameName : value;
    }

    public String displayName(Locale locale) {
        String name = readableName(locale);
        return switch (releaseStage) {
            case BETA -> name + " [" + LocaleManager.getMessage("game.stage.beta", locale) + "]";
            case COMING_SOON -> name + " ["
                    + LocaleManager.getMessage("game.stage.coming_soon", locale) + "]";
            case STABLE -> name;
        };
    }

    /** Readable name for any internal game id, falling back to the id for unknown modes. */
    public static String readableName(String gameName, Locale locale) {
        if (gameName == null || gameName.isBlank()) return "";
        return find(gameName).map(game -> game.readableName(locale)).orElse(gameName);
    }

    /** Localization key of the readable mode name. */
    public String nameKey() {
        return "game.name." + gameName.toLowerCase(Locale.ROOT);
    }

    /** The fixed featured mode shown first in every selector. */
    public boolean featured() {
        return com.cookiebuild.cookiedough.game.GameSelectionPolicy.isFeatured(gameName);
    }

    public String statusHint(Locale locale) {
        return switch (releaseStage) {
            case BETA -> LocaleManager.getMessage("game.stage.beta_hint", locale);
            case COMING_SOON -> LocaleManager.getMessage("game.stage.coming_soon_hint", locale);
            case STABLE -> LocaleManager.getMessage("game.stage.stable_hint", locale);
        };
    }

    public String rules(Locale locale) {
        return LocaleManager.getMessage("game.rules." + gameName.toLowerCase(Locale.ROOT), locale);
    }

    public boolean persistent() {
        return "Skyblock".equalsIgnoreCase(gameName);
    }
}
