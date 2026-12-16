/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.title;

import id.xzeelarcadia.liminalia.config.SuppressionAction;
import id.xzeelarcadia.liminalia.suppression.SmartSuppression;

import java.util.function.Consumer;

public final class TitleManager {
    private record Waiting(Title title, long since) {
    }

    private final Consumer<Title> onShown;
    private final SmartSuppression suppression;
    private Title current;
    private Title last;
    private Waiting waitingDimension;
    private Waiting waitingBiome;
    private int age;
    private long clock;

    public TitleManager(Consumer<Title> onShown, SmartSuppression suppression) {
        this.onShown = onShown;
        this.suppression = suppression;
    }

    public void submit(Title title) {
        if (suppression.reason() != SmartSuppression.Reason.NONE) {
            if (suppression.action() == SuppressionAction.QUEUE) {
                hold(title);
            }
            return;
        }
        admit(title);
    }

    public void preview(Title title) {
        waitingDimension = null;
        waitingBiome = null;
        start(title);
    }

    public boolean replay() {
        if (last == null) {
            return false;
        }
        preview(last.replayed());
        return true;
    }

    public void tick() {
        clock++;
        if (current != null) {
            age++;
            if (age >= current.animation().totalTicks()) {
                current = null;
            }
        }
        expireWaiting();
        if (current == null && suppression.reason() == SmartSuppression.Reason.NONE) {
            startWaiting();
        }
    }

    public void clear() {
        current = null;
        waitingDimension = null;
        waitingBiome = null;
        age = 0;
    }

    public Title current() {
        return current;
    }

    public int age() {
        return age;
    }

    private void admit(Title title) {
        if (title.type() == TitleType.BIOME && current != null && current.type() == TitleType.DIMENSION) {
            waitingBiome = new Waiting(title, clock);
            return;
        }
        start(title);
    }

    private void hold(Title title) {
        Waiting entry = new Waiting(title, clock);
        if (title.type() == TitleType.DIMENSION) {
            waitingDimension = entry;
            waitingBiome = null;
        } else {
            waitingBiome = entry;
        }
    }

    private void expireWaiting() {
        long limit = suppression.queueTimeoutTicks();
        if (waitingDimension != null && clock - waitingDimension.since() > limit) {
            waitingDimension = null;
        }
        if (waitingBiome != null && clock - waitingBiome.since() > limit) {
            waitingBiome = null;
        }
    }

    private void startWaiting() {
        if (waitingDimension != null) {
            Title next = waitingDimension.title();
            waitingDimension = null;
            start(next);
        } else if (waitingBiome != null) {
            Title next = waitingBiome.title();
            waitingBiome = null;
            start(next);
        }
    }

    private void start(Title title) {
        if (title.animation().totalTicks() <= 0) {
            return;
        }
        current = title;
        last = title;
        age = 0;
        onShown.accept(title);
    }
}
