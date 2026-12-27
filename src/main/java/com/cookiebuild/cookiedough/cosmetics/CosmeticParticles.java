package com.cookiebuild.cookiedough.cosmetics;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Particle;

import com.cookiebuild.cookiedough.utils.SnowballParticle;

/**
 * Particle recipes of every visual cosmetic, kept free of Bukkit runtime state
 * so they can be reviewed and tested. Positions are relative to the player's
 * feet. Sounds are vanilla sound keys so no registry is needed here.
 */
final class CosmeticParticles {
    /**
     * Particles whose Java id has a native Bedrock mapping in Geyser's
     * {@code mappings/particles.json} (a vanilla {@code bedrockId} or a level
     * event, never an optional {@code geyseropt:} resource-pack particle), so
     * Bedrock players see the same cosmetic as Java players. {@code WITCH}
     * maps to the {@code WITCH_SPELL} level event and {@code SOUL} to
     * {@code minecraft:soul_particle} (Halloween cosmetics). {@code SNOWFLAKE}
     * maps to the {@code SNOWFLAKE} level event and {@code ITEM_SNOWBALL} to
     * the {@code SNOWBALL_POOF} level event (Christmas cosmetics).
     */
    static final Set<Particle> BEDROCK_MAPPED = EnumSet.of(
            Particle.END_ROD, Particle.FALLING_HONEY, Particle.CRIT, Particle.NOTE, Particle.HEART,
            Particle.FIREWORK, Particle.DUST, Particle.CHERRY_LEAVES, Particle.SOUL_FIRE_FLAME,
            Particle.HAPPY_VILLAGER, Particle.ITEM, Particle.TOTEM_OF_UNDYING, Particle.WITCH, Particle.SOUL,
            Particle.SNOWFLAKE, SnowballParticle.TYPE);

    /**
     * One {@code spawnParticle} call.
     *
     * @param data null, a {@link Particle.DustOptions} for DUST, or a
     *        {@link Material} that the runtime turns into an item stack for ITEM
     */
    record Burst(Particle particle, int count, double x, double y, double z,
            double spreadXZ, double spreadY, double speed, Object data) {
        Burst {
            if (particle == null || count < 1 || count > 64) {
                throw new IllegalArgumentException("A particle and a bounded count are required");
            }
        }

        static Burst at(Particle particle, int count, double height, double spreadXZ, double spreadY,
                double speed) {
            return new Burst(particle, count, 0, height, 0, spreadXZ, spreadY, speed, null);
        }

        static Burst snowball(int count, double height, double spreadXZ, double spreadY) {
            Burst burst = at(SnowballParticle.TYPE, count, height, spreadXZ, spreadY, 0.0);
            return burst.particle() == Particle.ITEM ? burst.with(Material.SNOWBALL) : burst;
        }

        Burst with(Object value) {
            return new Burst(particle, count, x, y, z, spreadXZ, spreadY, speed, value);
        }
    }

    /** A step of a victory animation, played {@code delayTicks} after the win. */
    record Frame(int delayTicks, List<Burst> bursts, String sound, float volume, float pitch) {
        Frame {
            bursts = List.copyOf(bursts);
        }
    }

    private static final Color CHOCOLATE = Color.fromRGB(92, 51, 23);
    private static final Color CREAM = Color.fromRGB(243, 217, 164);
    private static final Color PUMPKIN_ORANGE = Color.fromRGB(255, 117, 24);
    private static final Color PUMPKIN_BLACK = Color.fromRGB(28, 20, 30);
    private static final Color WISP_CYAN = Color.fromRGB(120, 220, 255);
    private static final Color SPELL_PURPLE = Color.fromRGB(130, 40, 200);
    private static final Color SPELL_GREEN = Color.fromRGB(60, 200, 60);
    private static final Color SNOW_WHITE = Color.fromRGB(240, 248, 255);
    private static final Color CANDY_RED = Color.fromRGB(220, 20, 40);
    private static final Color CANDY_WHITE = Color.fromRGB(255, 255, 255);
    private static final Color HOLLY_GREEN = Color.fromRGB(20, 140, 60);
    /** Steps for one full turn of the candy cane twist. */
    private static final int CANDY_CANE_STEPS = 8;
    private static final List<Color> RAINBOW = List.of(
            Color.fromRGB(255, 59, 48), Color.fromRGB(255, 149, 0), Color.fromRGB(255, 214, 10),
            Color.fromRGB(52, 199, 89), Color.fromRGB(10, 132, 255), Color.fromRGB(94, 92, 230),
            Color.fromRGB(191, 90, 242));

    private static final Map<String, List<Burst>> TRAILS = Map.ofEntries(
            Map.entry(CosmeticCatalog.COOKIE_CRUMB_TRAIL,
                    List.of(Burst.at(Particle.FALLING_HONEY, 2, 0.3, 0.12, 0.02, 0.0))),
            Map.entry(CosmeticCatalog.COOKIE_SPARKLE_TRAIL,
                    List.of(Burst.at(Particle.END_ROD, 2, 0.25, 0.15, 0.05, 0.01))),
            Map.entry(CosmeticCatalog.STARTER_SPARK_TRAIL,
                    List.of(Burst.at(Particle.CRIT, 3, 0.2, 0.15, 0.05, 0.02))),
            Map.entry(CosmeticCatalog.NOTE_TRAIL,
                    List.of(Burst.at(Particle.NOTE, 1, 0.45, 0.2, 0.05, 1.0))),
            Map.entry(CosmeticCatalog.HEART_TRAIL,
                    List.of(Burst.at(Particle.HEART, 1, 0.45, 0.15, 0.05, 0.0))),
            Map.entry(CosmeticCatalog.STREAK_STAR_TRAIL,
                    List.of(Burst.at(Particle.FIREWORK, 1, 0.2, 0.08, 0.03, 0.01))),
            Map.entry(CosmeticCatalog.CHOCOLATE_CHIP_TRAIL, List.of(
                    Burst.at(Particle.DUST, 3, 0.15, 0.15, 0.04, 0.0)
                            .with(new Particle.DustOptions(CHOCOLATE, 1.1f)),
                    Burst.at(Particle.DUST, 1, 0.15, 0.15, 0.04, 0.0)
                            .with(new Particle.DustOptions(CREAM, 0.9f)))),
            Map.entry(CosmeticCatalog.CHERRY_PETAL_TRAIL,
                    List.of(Burst.at(Particle.CHERRY_LEAVES, 2, 0.9, 0.25, 0.1, 0.0))),
            Map.entry(CosmeticCatalog.SOUL_FLAME_TRAIL,
                    List.of(Burst.at(Particle.SOUL_FIRE_FLAME, 2, 0.1, 0.12, 0.02, 0.005))),
            Map.entry(CosmeticCatalog.LUCKY_CLOVER_TRAIL,
                    List.of(Burst.at(Particle.HAPPY_VILLAGER, 2, 0.25, 0.2, 0.05, 0.0))),
            // Halloween: orange and black embers at the ankles plus a jack o'lantern fragment.
            Map.entry(CosmeticCatalog.PUMPKIN_TRAIL, List.of(
                    Burst.at(Particle.DUST, 2, 0.2, 0.18, 0.05, 0.0)
                            .with(new Particle.DustOptions(PUMPKIN_ORANGE, 1.2f)),
                    Burst.at(Particle.DUST, 1, 0.2, 0.18, 0.05, 0.0)
                            .with(new Particle.DustOptions(PUMPKIN_BLACK, 1.0f)),
                    Burst.at(Particle.ITEM, 1, 0.35, 0.1, 0.05, 0.03).with(Material.JACK_O_LANTERN))),
            // Floating pale souls around the body, unlike Blue Flames which stay at the feet.
            Map.entry(CosmeticCatalog.WILL_O_WISP_TRAIL, List.of(
                    Burst.at(Particle.SOUL, 1, 1.1, 0.4, 0.3, 0.01),
                    Burst.at(Particle.DUST, 2, 1.2, 0.45, 0.35, 0.0)
                            .with(new Particle.DustOptions(WISP_CYAN, 0.8f)))),
            // Christmas: snowflakes drift down from shoulder height, a little powder at the feet.
            Map.entry(CosmeticCatalog.SNOWFLAKE_TRAIL, List.of(
                    Burst.at(Particle.SNOWFLAKE, 2, 1.3, 0.35, 0.15, 0.0),
                    Burst.at(Particle.DUST, 1, 0.15, 0.2, 0.04, 0.0)
                            .with(new Particle.DustOptions(SNOW_WHITE, 0.8f)))));

    private static final Map<String, List<Frame>> VICTORIES = Map.ofEntries(
            Map.entry(CosmeticCatalog.GOLDEN_COOKIE_BURST, List.of(new Frame(0,
                    List.of(Burst.at(Particle.FIREWORK, 18, 1.0, 0.8, 0.8, 0.04)),
                    "entity.firework_rocket.blast", 0.7f, 1.2f))),
            Map.entry(CosmeticCatalog.COOKIE_RAIN_VICTORY, cookieRain()),
            Map.entry(CosmeticCatalog.TOTEM_VICTORY, List.of(
                    new Frame(0, List.of(Burst.at(Particle.TOTEM_OF_UNDYING, 40, 1.2, 0.6, 0.8, 0.5)),
                            "item.totem.use", 0.35f, 1.3f),
                    new Frame(8, List.of(Burst.at(Particle.TOTEM_OF_UNDYING, 24, 2.0, 0.4, 0.4, 0.35)),
                            "entity.player.levelup", 0.5f, 1.8f))),
            Map.entry(CosmeticCatalog.FIREWORK_VICTORY, fireworkSpiral()),
            Map.entry(CosmeticCatalog.WITCH_SPELL_VICTORY, witchSpell()),
            Map.entry(CosmeticCatalog.SNOWSTORM_VICTORY, snowstorm()));

    /** The candy cane twist, one list per step of a full turn (built once, like the other recipes). */
    private static final List<List<Burst>> CANDY_CANE = java.util.stream.IntStream.range(0, CANDY_CANE_STEPS)
            .mapToObj(CosmeticParticles::candyCane).toList();

    private CosmeticParticles() {
    }

    /** Every cosmetic id that renders as a lobby trail. */
    static Set<String> trailIds() {
        Set<String> ids = new java.util.HashSet<>(TRAILS.keySet());
        ids.add(CosmeticCatalog.RAINBOW_TRAIL);
        ids.add(CosmeticCatalog.CANDY_CANE_TRAIL);
        return Set.copyOf(ids);
    }

    /**
     * Bursts for one trail step. {@code step} only changes colour cycling
     * trails; every other trail is deterministic.
     */
    static List<Burst> trail(String trailId, long step) {
        if (trailId == null) return List.of();
        if (CosmeticCatalog.RAINBOW_TRAIL.equals(trailId)) {
            Color color = RAINBOW.get((int) Math.floorMod(step, (long) RAINBOW.size()));
            return List.of(Burst.at(Particle.DUST, 3, 0.2, 0.15, 0.05, 0.0)
                    .with(new Particle.DustOptions(color, 1.3f)));
        }
        if (CosmeticCatalog.CANDY_CANE_TRAIL.equals(trailId)) {
            return CANDY_CANE.get((int) Math.floorMod(step, (long) CANDY_CANE.size()));
        }
        return TRAILS.getOrDefault(trailId, List.of());
    }

    /**
     * A red and white double helix at the ankles, like a candy cane stripe: two
     * levels of opposite red/white dots that turn a little more at each step.
     */
    private static List<Burst> candyCane(int step) {
        double angle = step * 2 * Math.PI / CANDY_CANE_STEPS;
        List<Burst> bursts = new ArrayList<>(4);
        for (int level = 0; level < 2; level++) {
            double turn = angle + level * Math.PI / 2;
            double x = Math.cos(turn) * 0.3;
            double z = Math.sin(turn) * 0.3;
            double y = 0.2 + level * 0.25;
            bursts.add(new Burst(Particle.DUST, 1, x, y, z, 0.02, 0.02, 0.0,
                    new Particle.DustOptions(CANDY_RED, 1.1f)));
            bursts.add(new Burst(Particle.DUST, 1, -x, y, -z, 0.02, 0.02, 0.0,
                    new Particle.DustOptions(CANDY_WHITE, 1.1f)));
        }
        return List.copyOf(bursts);
    }

    /** The main particle of a trail, or null for an unknown id. */
    static Particle primaryTrailParticle(String trailId) {
        List<Burst> bursts = trail(trailId, 0);
        return bursts.isEmpty() ? null : bursts.getFirst().particle();
    }

    static boolean hasVictoryEffect(String cosmeticId) {
        return cosmeticId != null && VICTORIES.containsKey(cosmeticId);
    }

    static List<Frame> victory(String cosmeticId) {
        return cosmeticId == null ? List.of() : VICTORIES.getOrDefault(cosmeticId, List.of());
    }

    static Set<String> victoryIds() {
        return VICTORIES.keySet();
    }

    private static List<Frame> cookieRain() {
        List<Frame> frames = new ArrayList<>();
        frames.add(new Frame(0, List.of(Burst.at(Particle.HAPPY_VILLAGER, 12, 1.2, 0.8, 0.6, 0.0)),
                "entity.player.levelup", 0.6f, 1.6f));
        for (int step = 0; step < 4; step++) {
            frames.add(new Frame(step * 5, List.of(Burst.at(Particle.ITEM, 10, 2.6, 1.2, 0.3, 0.02)
                    .with(Material.COOKIE)), step == 2 ? "entity.item.pickup" : null, 0.5f, 0.8f));
        }
        return List.copyOf(frames);
    }

    /**
     * A witch's cackle and a spell cloud, then purple and green sparks spiralling
     * up around the winner, and a burst of souls above the head.
     */
    private static List<Frame> witchSpell() {
        List<Frame> frames = new ArrayList<>();
        frames.add(new Frame(0, List.of(
                Burst.at(Particle.WITCH, 16, 1.0, 0.6, 0.7, 0.1),
                Burst.at(Particle.DUST, 4, 0.6, 0.6, 0.4, 0.0).with(new Particle.DustOptions(SPELL_PURPLE, 1.4f))),
                "entity.witch.celebrate", 0.8f, 1.0f));
        int points = 8;
        for (int index = 0; index < points; index++) {
            double angle = index * Math.PI / 3.0;
            double y = 0.3 + index * 0.25;
            double x = Math.cos(angle) * 0.9;
            double z = Math.sin(angle) * 0.9;
            frames.add(new Frame(3 + index * 2, List.of(
                    new Burst(Particle.DUST, 1, x, y, z, 0.05, 0.05, 0.0,
                            new Particle.DustOptions(SPELL_PURPLE, 1.3f)),
                    new Burst(Particle.DUST, 1, -x, y, -z, 0.05, 0.05, 0.0,
                            new Particle.DustOptions(SPELL_GREEN, 1.3f)),
                    new Burst(Particle.WITCH, 1, x, y, z, 0.05, 0.05, 0.0, null)),
                    null, 0.0f, 1.0f));
        }
        frames.add(new Frame(3 + points * 2 + 2, List.of(
                Burst.at(Particle.SOUL, 14, 2.4, 0.5, 0.3, 0.06),
                Burst.at(Particle.DUST, 6, 2.4, 0.6, 0.3, 0.0).with(new Particle.DustOptions(SPELL_PURPLE, 1.5f)),
                Burst.at(Particle.DUST, 6, 2.4, 0.6, 0.3, 0.0).with(new Particle.DustOptions(SPELL_GREEN, 1.5f))),
                "block.enchantment_table.use", 0.8f, 0.8f));
        frames.add(new Frame(3 + points * 2 + 8, List.of(Burst.at(Particle.WITCH, 10, 2.8, 0.5, 0.3, 0.1)),
                null, 0.0f, 1.0f));
        return List.copyOf(frames);
    }

    /**
     * A sleigh bell and a gust of snow, then red, green and white flakes whirling
     * up around the winner like a snow globe, and a final snowburst with a chime.
     */
    private static List<Frame> snowstorm() {
        List<Frame> frames = new ArrayList<>();
        frames.add(new Frame(0, List.of(
                Burst.at(Particle.SNOWFLAKE, 16, 1.0, 0.9, 0.6, 0.02),
                Burst.snowball(6, 0.4, 0.6, 0.2)),
                "block.bell.use", 0.6f, 1.6f));
        List<Color> colours = List.of(CANDY_RED, HOLLY_GREEN, SNOW_WHITE);
        int points = 9;
        for (int index = 0; index < points; index++) {
            double angle = index * Math.PI / 3.0;
            double y = 0.3 + index * 0.25;
            double x = Math.cos(angle) * 1.0;
            double z = Math.sin(angle) * 1.0;
            frames.add(new Frame(3 + index * 2, List.of(
                    new Burst(Particle.DUST, 1, x, y, z, 0.05, 0.05, 0.0,
                            new Particle.DustOptions(colours.get(index % colours.size()), 1.3f)),
                    new Burst(Particle.DUST, 1, -x, y, -z, 0.05, 0.05, 0.0,
                            new Particle.DustOptions(colours.get((index + 1) % colours.size()), 1.3f)),
                    new Burst(Particle.SNOWFLAKE, 1, x, y, z, 0.1, 0.1, 0.0, null)),
                    index % 3 == 0 ? "block.note_block.bell" : null, 0.5f, 1.2f + index * 0.1f));
        }
        frames.add(new Frame(3 + points * 2 + 2, List.of(
                Burst.at(Particle.SNOWFLAKE, 20, 2.8, 1.0, 0.4, 0.03),
                Burst.snowball(8, 2.6, 0.5, 0.3),
                Burst.at(Particle.DUST, 5, 2.6, 0.7, 0.3, 0.0).with(new Particle.DustOptions(CANDY_RED, 1.4f)),
                Burst.at(Particle.DUST, 5, 2.6, 0.7, 0.3, 0.0).with(new Particle.DustOptions(HOLLY_GREEN, 1.4f))),
                "block.note_block.chime", 0.8f, 1.5f));
        return List.copyOf(frames);
    }

    /** Sparklers climbing a helix around the winner, then a burst above the head. */
    private static List<Frame> fireworkSpiral() {
        List<Frame> frames = new ArrayList<>();
        int points = 12;
        for (int index = 0; index < points; index++) {
            double angle = index * Math.PI / 3.0;
            double x = Math.cos(angle) * 0.8;
            double z = Math.sin(angle) * 0.8;
            double y = 0.2 + index * 0.25;
            frames.add(new Frame(index * 2, List.of(
                    new Burst(Particle.FIREWORK, 2, x, y, z, 0.05, 0.05, 0.0, null),
                    new Burst(Particle.END_ROD, 1, x, y, z, 0.02, 0.02, 0.0, null)),
                    index == 0 ? "entity.firework_rocket.launch" : null, 0.7f, 1.0f));
        }
        frames.add(new Frame(points * 2 + 2, List.of(Burst.at(Particle.FIREWORK, 24, 3.4, 0.7, 0.7, 0.08)),
                "entity.firework_rocket.large_blast", 0.7f, 1.0f));
        frames.add(new Frame(points * 2 + 6, List.of(), "entity.firework_rocket.twinkle", 0.6f, 1.0f));
        return List.copyOf(frames);
    }
}
