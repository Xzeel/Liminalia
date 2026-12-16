/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.compat.GameCompat;
import id.xzeelarcadia.liminalia.util.ColorUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.level.biome.Biome;

final class AdaptivePalette {
    private AdaptivePalette() {
    }

    static int of(Biome biome) {
        EnvironmentAttributeMap attributes = biome.getAttributes();
        int fog = GameCompat.fogColor(attributes);
        return fog != ColorUtil.NO_COLOR ? fog : GameCompat.skyColor(attributes);
    }

    static int of(Biome biome, ClientLevel level, BlockPos position) {
        int color = of(biome);
        return color != ColorUtil.NO_COLOR ? color : level.getBlockTint(position, BiomeColors.GRASS_COLOR_RESOLVER) & 0xFFFFFF;
    }
}
