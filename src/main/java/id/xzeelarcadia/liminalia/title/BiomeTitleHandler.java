/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.GeneralSettings;
import id.xzeelarcadia.liminalia.config.LiminaliaConfig;
import id.xzeelarcadia.liminalia.util.ColorUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

import java.util.function.Supplier;

public final class BiomeTitleHandler {
    private final Supplier<LiminaliaConfig> config;
    private final TitleManager titles;
    private final TitleFactory factory;
    private final BiomeChangeTracker tracker = new BiomeChangeTracker();

    public BiomeTitleHandler(Supplier<LiminaliaConfig> config, TitleManager titles, TitleFactory factory) {
        this.config = config;
        this.titles = titles;
        this.factory = factory;
    }

    public void preview(Identifier biomeId, ClientLevel level, boolean firstVisit) {
        var registry = level.registryAccess().lookupOrThrow(Registries.BIOME);
        Biome biome = registry.getValue(biomeId);
        int rgb = biome == null ? ColorUtil.NO_COLOR : AdaptivePalette.of(biome);
        titles.preview(factory.create(TitleType.BIOME, biomeId, rgb,
                firstVisit ? TitleFactory.Visit.PREVIEW_FIRST : TitleFactory.Visit.PREVIEW, registry.keySet().size()));
    }

    boolean isLoaded(ClientLevel level, BlockPos position) {
        return level.getChunkSource().hasChunk(
                SectionPos.blockToSectionCoord(position.getX()), SectionPos.blockToSectionCoord(position.getZ()));
    }

    int paletteAt(ClientLevel level, BlockPos position) {
        return isLoaded(level, position)
                ? AdaptivePalette.of(level.getBiome(position).value(), level, position)
                : ColorUtil.NO_COLOR;
    }

    void reset(boolean announceFirst) {
        tracker.reset(announceFirst);
    }

    void tick(ClientLevel level, BlockPos position, long tick) {
        if (!isLoaded(level, position)) {
            return;
        }
        Holder<Biome> holder = level.getBiome(position);
        holder.unwrapKey().map(ResourceKey::identifier)
                .ifPresent(biome -> observe(biome, holder, level, position, tick));
    }

    private void observe(Identifier biome, Holder<Biome> holder, ClientLevel level, BlockPos position, long tick) {
        LiminaliaConfig current = config.get();
        GeneralSettings general = current.general;
        BiomeChangeTracker.Timing timing = new BiomeChangeTracker.Timing(
                general.biomeStabilityTicks, general.biomeCooldownTicks, general.biomeRepeatCooldownTicks);
        String name = biome.toString();
        if (!tracker.observe(name, tick, timing) || !current.biomeTitle.enabled
                || current.blacklist.biomes.contains(name)) {
            return;
        }
        int rgb = current.biomeTitle.adaptiveColor
                ? AdaptivePalette.of(holder.value(), level, position)
                : ColorUtil.NO_COLOR;
        int total = level.registryAccess().lookupOrThrow(Registries.BIOME).keySet().size();
        titles.submit(factory.create(TitleType.BIOME, biome, rgb, TitleFactory.Visit.TRACK, total));
    }
}
