/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import java.util.ArrayList;
import java.util.List;

public record TitleEcho(int layers, float offset) {
    private static final float BASE_ALPHA = 0.45F;
    private static final float SCALE_GROWTH = 0.03F;

    public record Layer(float offsetX, float offsetY, float scale, float alpha) {
    }

    public List<Layer> layersAt(TitleAnimation animation, float age) {
        float start = (float) animation.fadeInTicks() + animation.displayTicks();
        if (animation.fadeOutTicks() <= 0 || age <= start || age >= animation.totalTicks()) {
            return List.of();
        }
        float progress = (age - start) / animation.fadeOutTicks();
        List<Layer> result = new ArrayList<>(layers);
        for (int index = 1; index <= layers; index++) {
            result.add(new Layer(0.0F, -offset * index * progress,
                    1.0F + SCALE_GROWTH * index * progress, BASE_ALPHA / index * (1.0F - progress)));
        }
        return result;
    }
}
