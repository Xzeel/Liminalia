/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia;

import id.xzeelarcadia.liminalia.command.LiminaliaCommands;
import id.xzeelarcadia.liminalia.config.ConfigManager;
import id.xzeelarcadia.liminalia.discovery.DiscoveryTracker;
import id.xzeelarcadia.liminalia.effect.AccentParticleHandler;
import id.xzeelarcadia.liminalia.effect.ImpactFlashRenderer;
import id.xzeelarcadia.liminalia.effect.LetterboxRenderer;
import id.xzeelarcadia.liminalia.input.LiminaliaKeybinds;
import id.xzeelarcadia.liminalia.sound.CustomSoundManager;
import id.xzeelarcadia.liminalia.suppression.SmartSuppression;
import id.xzeelarcadia.liminalia.title.BiomeTitleHandler;
import id.xzeelarcadia.liminalia.title.DimensionTitleHandler;
import id.xzeelarcadia.liminalia.title.TitleCoordinator;
import id.xzeelarcadia.liminalia.title.TitleFactory;
import id.xzeelarcadia.liminalia.title.TitleManager;
import id.xzeelarcadia.liminalia.title.TitleRenderer;
import id.xzeelarcadia.liminalia.ui.SettingsLauncher;
import id.xzeelarcadia.liminalia.update.UpdateBootstrap;
import id.xzeelarcadia.liminalia.update.UpdateService;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

import java.nio.file.Path;
import java.util.random.RandomGenerator;

public final class LiminaliaClient implements ClientModInitializer {
    public static final String MOD_ID = "liminalia";

    private static SettingsLauncher settings;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static SettingsLauncher settings() {
        return settings;
    }

    private static void setSettings(SettingsLauncher launcher) {
        settings = launcher;
    }

    @Override
    public void onInitializeClient() {
        Path configDir = FabricLoader.getInstance().getConfigDir();
        ConfigManager manager = new ConfigManager(configDir.resolve(MOD_ID + ".json"));
        manager.load();

        DiscoveryTracker discovery = new DiscoveryTracker(configDir.resolve(MOD_ID + "-discovery.json"), DiscoveryTracker.newSaver());
        discovery.load();

        CustomSoundManager sounds = new CustomSoundManager();
        SmartSuppression suppression = new SmartSuppression(() -> manager.config().smartSuppression);
        TitleManager titles = new TitleManager(title -> {
            sounds.play(title);
            discovery.record(title);
        }, suppression);
        AccentParticleHandler particles = new AccentParticleHandler(RandomGenerator.getDefault());
        TitleFactory factory = new TitleFactory(manager::config, discovery, RandomGenerator.getDefault());
        BiomeTitleHandler biomes = new BiomeTitleHandler(manager::config, titles, factory);
        DimensionTitleHandler dimensions = new DimensionTitleHandler(manager::config, titles, factory, biomes);
        TitleCoordinator coordinator = new TitleCoordinator(manager::config, titles, particles, biomes, dimensions, suppression);
        UpdateService updates = UpdateBootstrap.create(() -> manager.config().general.updateCheckerEnabled);
        SettingsLauncher launcher = new SettingsLauncher(manager, titles, updates);
        setSettings(launcher);
        LiminaliaCommands commands = new LiminaliaCommands(manager, biomes, dimensions, discovery, titles, launcher);
        LiminaliaKeybinds keybinds = new LiminaliaKeybinds(titles, launcher);

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("impact_flash"), new ImpactFlashRenderer(titles));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("letterbox"), new LetterboxRenderer(titles));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("title_banner"), new TitleRenderer(titles, particles));
        ClientTickEvents.END_CLIENT_TICK.register(coordinator::tick);
        ClientTickEvents.END_CLIENT_TICK.register(keybinds::tick);
        ClientTickEvents.END_CLIENT_TICK.register(launcher::tick);
        AttackEntityCallback.EVENT.register((_, level, _, entity, _) -> {
            if (level.isClientSide() && entity instanceof LivingEntity) {
                suppression.markCombat();
            }
            return InteractionResult.PASS;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((_, client) -> client.execute(coordinator::reset));
        ClientLifecycleEvents.CLIENT_STARTED.register(_ -> keybinds.clearInvalidBindings());
        ClientLifecycleEvents.CLIENT_STARTED.register(_ -> UpdateBootstrap.startFallback(updates));
        ClientLifecycleEvents.CLIENT_STOPPING.register(_ -> discovery.flush());
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> commands.register(dispatcher));
    }
}
