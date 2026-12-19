/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.ui.model.RowFlow;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RowFlowTest {
    @Test
    void placesRowsThatFullyFit() {
        List<RowFlow.Placed> placed = RowFlow.place(new int[]{26, 26, 26, 26}, 0, 100, 60);
        assertEquals(2, placed.size());
        assertEquals(new RowFlow.Placed(0, 100, 26), placed.getFirst());
        assertEquals(new RowFlow.Placed(1, 126, 26), placed.get(1));
    }

    @Test
    void alwaysPlacesTheFirstRow() {
        List<RowFlow.Placed> placed = RowFlow.place(new int[]{80, 10}, 0, 0, 40);
        assertEquals(1, placed.size());
    }

    @Test
    void maxScrollKeepsLastRowsVisible() {
        assertEquals(2, RowFlow.maxScroll(new int[]{26, 26, 26, 26}, 60));
        assertEquals(0, RowFlow.maxScroll(new int[]{26, 26}, 100));
        assertEquals(1, RowFlow.maxScroll(new int[]{10, 80}, 40));
        assertEquals(0, RowFlow.maxScroll(new int[]{}, 40));
    }

    @Test
    void scrollOffsetsStartTheFlowAtThatRow() {
        List<RowFlow.Placed> placed = RowFlow.place(new int[]{26, 26, 26, 26}, 2, 0, 60);
        assertEquals(2, placed.size());
        assertEquals(2, placed.getFirst().index());
        assertEquals(0, placed.getFirst().y());
    }
}