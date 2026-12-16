/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.compat.GameCompat;
import id.xzeelarcadia.liminalia.config.LiminaliaConfig;
import id.xzeelarcadia.liminalia.effect.AccentParticleHandler;
import id.xzeelarcadia.liminalia.suppression.SmartSuppression;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;

import java.util.function.Supplier;

public final class TitleCoordinator {
    private final Supplier<LiminaliaConfig> config;
    private final TitleManager titles;
    private final AccentParticleHandler particles;
    private final BiomeTitleHandler biomes;
    private final DimensionTitleHandler dimensions;
    private final SmartSuppression suppression;
    private long tickCount;

    public TitleCoordinator(Supplier<LiminaliaConfig> config, TitleManager titles, AccentParticleHandler particles,
                            BiomeTitleHandler biomes, DimensionTitleHandler dimensions, SmartSuppression suppression) {
        this.config = config;
        this.titles = titles;
        this.particles = particles;
        this.biomes = biomes;
        this.dimensions = dimensions;
        this.suppression = suppression;
    }

    public void tick(Minecraft client) {
        ClientLevel level = client.level;
        LocalPlayer player = client.player;
        if (level == null || player == null) {
            reset();
            return;
        }
        if (client.isPaused()) {
            return;
        }
        tickCount++;
        suppression.update(new SmartSuppression.Snapshot(GameCompat.isScreenOpen(client),
                player.getHealth(), player.getMaxHealth()), tickCount);
        titles.tick();
        particles.tick();
        if (!config.get().general.enabled) {
            return;
        }
        BlockPos position = player.blockPosition();
        dimensions.tick(level, position, tickCount);
        biomes.tick(level, position, tickCount);
    }

    public void reset() {
        titles.clear();
        particles.clear();
        suppression.reset();
        dimensions.reset();
        biomes.reset(true);
    }
}
