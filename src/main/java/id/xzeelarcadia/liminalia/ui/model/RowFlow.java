/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.ui.model;

import java.util.ArrayList;
import java.util.List;

public final class RowFlow {
    public record Placed(int index, int y, int height) {
    }

    private RowFlow() {
    }

    public static int maxScroll(int[] heights, int available) {
        int start = heights.length;
        int used = 0;
        while (start > 0 && used + heights[start - 1] <= available) {
            start--;
            used += heights[start];
        }
        return Math.clamp(start, 0, Math.max(0, heights.length - 1));
    }

    public static List<Placed> place(int[] heights, int scroll, int top, int available) {
        List<Placed> placed = new ArrayList<>();
        int y = top;
        for (int index = scroll; index < heights.length; index++) {
            if (!placed.isEmpty() && y + heights[index] > top + available) {
                break;
            }
            placed.add(new Placed(index, y, heights[index]));
            y += heights[index];
        }
        return List.copyOf(placed);
    }
}