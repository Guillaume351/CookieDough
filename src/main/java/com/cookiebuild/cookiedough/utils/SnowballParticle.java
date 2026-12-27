package com.cookiebuild.cookiedough.utils;

import org.bukkit.Particle;

/** Minecraft 26.4 removed ITEM_SNOWBALL. Use item fragments on newer servers. */
public final class SnowballParticle {
    public static final Particle TYPE = resolve();

    private SnowballParticle() {
    }

    private static Particle resolve() {
        try {
            return Particle.valueOf("ITEM_SNOWBALL");
        } catch (IllegalArgumentException removed) {
            return Particle.ITEM;
        }
    }
}
