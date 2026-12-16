/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.effect;

import id.xzeelarcadia.liminalia.config.ParticleStyle;
import id.xzeelarcadia.liminalia.config.TitleSettings;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public final class AccentParticleHandler {
    private static final float DRAG = 0.12F;
    private static final int MIN_LIFETIME = 22;
    private static final int MAX_LIFETIME = 38;

    @FunctionalInterface
    public interface Drawer {
        void draw(float x, float y, float alpha, int rgb, ParticleStyle style);
    }

    private static final class Particle {
        private final float originX;
        private final float originY;
        private final float velocityX;
        private final float velocityY;
        private final int lifetime;
        private final int rgb;
        private final ParticleStyle style;
        private int age;

        private Particle(float originX, float originY, float velocityX, float velocityY,
                         int lifetime, int rgb, ParticleStyle style) {
            this.originX = originX;
            this.originY = originY;
            this.velocityX = velocityX;
            this.velocityY = velocityY;
            this.lifetime = lifetime;
            this.rgb = rgb;
            this.style = style;
        }

        private float travel(float time) {
            return style == ParticleStyle.EMBER ? time : (1.0F - (float) Math.exp(-DRAG * time)) / DRAG;
        }
    }

    private final RandomGenerator random;
    private final List<Particle> particles = new ArrayList<>();

    public AccentParticleHandler(RandomGenerator random) {
        this.random = random;
    }

    public void burst(float centerX, float centerY, float halfWidth, float halfHeight,
                      int rgb, int count, ParticleStyle style) {
        int amount = Math.clamp(count, 0, TitleSettings.MAX_PARTICLES);
        for (int index = 0; index < amount; index++) {
            float x = centerX + (random.nextFloat() * 2.0F - 1.0F) * halfWidth;
            float y = centerY + (random.nextFloat() * 2.0F - 1.0F) * halfHeight;
            float angle = random.nextFloat() * (float) (Math.PI * 2.0);
            float speed = 0.5F + random.nextFloat() * 1.6F;
            float velocityX = (float) Math.cos(angle) * speed;
            float velocityY = (float) Math.sin(angle) * speed;
            if (style == ParticleStyle.EMBER) {
                velocityX *= 0.15F;
                velocityY = -(0.25F + random.nextFloat() * 0.45F);
            }
            int lifetime = MIN_LIFETIME + random.nextInt(MAX_LIFETIME - MIN_LIFETIME + 1);
            particles.add(new Particle(x, y, velocityX, velocityY, lifetime, rgb, style));
        }
    }

    public void tick() {
        particles.removeIf(particle -> ++particle.age >= particle.lifetime);
    }

    public void clear() {
        particles.clear();
    }

    public int size() {
        return particles.size();
    }

    public void forEachVisible(float partialTick, Drawer drawer) {
        for (Particle particle : particles) {
            float time = particle.age + partialTick;
            float progress = Math.clamp(time / particle.lifetime, 0.0F, 1.0F);
            float travel = particle.travel(time);
            float alpha = 1.0F - progress * progress;
            drawer.draw(particle.originX + particle.velocityX * travel,
                    particle.originY + particle.velocityY * travel, alpha, particle.rgb, particle.style);
        }
    }
}
