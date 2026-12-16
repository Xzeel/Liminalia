/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.LiminaliaConfig;
import id.xzeelarcadia.liminalia.util.ColorUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

public final class DimensionTitleHandler {
    private static final long NOT_PENDING = -1L;
    private static final long CHUNK_WAIT_TICKS = 40L;

    private final Supplier<LiminaliaConfig> config;
    private final TitleManager titles;
    private final TitleFactory factory;
    private final BiomeTitleHandler biomes;
    private Identifier currentDimension;
    private Identifier pendingDimension;
    private long pendingSince = NOT_PENDING;

    public DimensionTitleHandler(Supplier<LiminaliaConfig> config, TitleManager titles,
                                 TitleFactory factory, BiomeTitleHandler biomes) {
        this.config = config;
        this.titles = titles;
        this.factory = factory;
        this.biomes = biomes;
    }

    public void preview(Identifier dimension, ClientLevel level, BlockPos position, boolean firstVisit) {
        int rgb = config.get().dimensionTitle.adaptiveColor ? biomes.paletteAt(level, position) : ColorUtil.NO_COLOR;
        titles.preview(factory.create(TitleType.DIMENSION, dimension, rgb,
                firstVisit ? TitleFactory.Visit.PREVIEW_FIRST : TitleFactory.Visit.PREVIEW, 0));
    }

    void reset() {
        currentDimension = null;
        pendingDimension = null;
        pendingSince = NOT_PENDING;
    }

    void tick(ClientLevel level, BlockPos position, long tick) {
        Identifier dimension = level.dimension().identifier();
        if (!dimension.equals(currentDimension)) {
            LiminaliaConfig current = config.get();
            boolean announce = currentDimension != null || current.general.showOnWorldJoin;
            currentDimension = dimension;
            titles.clear();
            biomes.reset(announce);
            boolean show = announce && current.dimensionTitle.enabled
                    && !current.blacklist.dimensions.contains(dimension.toString());
            pendingDimension = show ? dimension : null;
            pendingSince = show ? tick : NOT_PENDING;
        }
        if (pendingDimension != null) {
            submitWhenReady(level, position, tick);
        }
    }

    private void submitWhenReady(ClientLevel level, BlockPos position, long tick) {
        boolean adaptive = config.get().dimensionTitle.adaptiveColor;
        boolean ready = !adaptive || biomes.isLoaded(level, position) || tick - pendingSince >= CHUNK_WAIT_TICKS;
        if (!ready) {
            return;
        }
        int rgb = adaptive ? biomes.paletteAt(level, position) : ColorUtil.NO_COLOR;
        titles.submit(factory.create(TitleType.DIMENSION, pendingDimension, rgb, TitleFactory.Visit.TRACK, 0));
        pendingDimension = null;
        pendingSince = NOT_PENDING;
    }
}
