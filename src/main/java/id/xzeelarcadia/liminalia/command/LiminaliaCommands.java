/*
 * Copyright (c) 2026. XzeelArcadia & Lumistra Labs. All Rights Reserved.
 * Copyright (c) 2026. Liminalia. GPL 3.0 Licensed.
 * Inspired by Traveler's Titles by YUNG-GANG.
 */

package id.xzeelarcadia.liminalia.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import id.xzeelarcadia.liminalia.config.ConfigManager;
import id.xzeelarcadia.liminalia.discovery.DiscoveryTracker;
import id.xzeelarcadia.liminalia.title.BiomeTitleHandler;
import id.xzeelarcadia.liminalia.title.DimensionTitleHandler;
import id.xzeelarcadia.liminalia.title.TitleManager;
import id.xzeelarcadia.liminalia.ui.SettingsLauncher;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.permissions.Permissions;

import java.util.function.Function;
import java.util.stream.Stream;

public final class LiminaliaCommands {
    private static final String ID_ARGUMENT = "id";

    @FunctionalInterface
    private interface PreviewAction {
        void run(FabricClientCommandSource source, Identifier id, boolean firstVisit);
    }

    private final ConfigManager configManager;
    private final BiomeTitleHandler biomes;
    private final DimensionTitleHandler dimensions;
    private final DiscoveryTracker discovery;
    private final TitleManager titles;
    private final SettingsLauncher settings;

    public LiminaliaCommands(ConfigManager configManager, BiomeTitleHandler biomes,
                             DimensionTitleHandler dimensions, DiscoveryTracker discovery, TitleManager titles,
                             SettingsLauncher settings) {
        this.configManager = configManager;
        this.biomes = biomes;
        this.dimensions = dimensions;
        this.discovery = discovery;
        this.titles = titles;
        this.settings = settings;
    }

    public void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(ClientCommands.literal("liminalia")
                .then(preview("biomepreview", "liminalia.command.preview.biome",
                        (source, id, first) -> biomes.preview(id, source.getLevel(), first),
                        source -> source.registryAccess().lookupOrThrow(Registries.BIOME).keySet().stream()))
                .then(preview("dimensionpreview", "liminalia.command.preview.dimension",
                        (source, id, first) -> dimensions.preview(id, source.getLevel(), source.getPlayer().blockPosition(), first),
                        source -> source.levels().stream().map(ResourceKey::identifier)))
                .then(ClientCommands.literal("reload").executes(this::reload))
                .then(ClientCommands.literal("replay").executes(this::replay))
                .then(ClientCommands.literal("settings").executes(this::openSettings))
                .then(ClientCommands.literal("config").executes(this::openSettings))
                .then(ClientCommands.literal("discovery")
                        .then(ClientCommands.literal("reset").executes(this::resetDiscovery))));
    }

    private LiteralArgumentBuilder<FabricClientCommandSource> preview(
            String name, String messageKey, PreviewAction action,
            Function<FabricClientCommandSource, Stream<Identifier>> suggestions) {
        return ClientCommands.literal(name)
                .then(ClientCommands.argument(ID_ARGUMENT, IdentifierArgument.id())
                        .suggests((context, builder) ->
                                SharedSuggestionProvider.suggestResource(suggestions.apply(context.getSource()), builder))
                        .executes(context -> runPreview(context, messageKey, action, false))
                        .then(ClientCommands.literal("discovery")
                                .executes(context -> runPreview(context, messageKey, action, true))));
    }

    private int runPreview(CommandContext<FabricClientCommandSource> context, String messageKey,
                           PreviewAction action, boolean firstVisit) {
        FabricClientCommandSource source = context.getSource();
        if (isDenied(source)) {
            return 0;
        }
        Identifier id = context.getArgument(ID_ARGUMENT, Identifier.class);
        action.run(source, id, firstVisit);
        source.sendFeedback(ChatPrefix.info(messageKey, ChatPrefix.highlight(id.toString())));
        return Command.SINGLE_SUCCESS;
    }

    private int reload(CommandContext<FabricClientCommandSource> context) {
        FabricClientCommandSource source = context.getSource();
        if (isDenied(source)) {
            return 0;
        }
        if (configManager.reload()) {
            source.sendFeedback(ChatPrefix.info("liminalia.command.reload.success"));
            return Command.SINGLE_SUCCESS;
        }
        source.sendError(ChatPrefix.error("liminalia.command.reload.failure"));
        return 0;
    }

    private int replay(CommandContext<FabricClientCommandSource> context) {
        FabricClientCommandSource source = context.getSource();
        if (titles.replay()) {
            source.sendFeedback(ChatPrefix.info("liminalia.command.replay.success"));
            return Command.SINGLE_SUCCESS;
        }
        source.sendError(ChatPrefix.error("liminalia.command.replay.none"));
        return 0;
    }

    private int openSettings(CommandContext<FabricClientCommandSource> context) {
        settings.requestOpen();
        return Command.SINGLE_SUCCESS;
    }

    private int resetDiscovery(CommandContext<FabricClientCommandSource> context) {
        FabricClientCommandSource source = context.getSource();
        if (isDenied(source)) {
            return 0;
        }
        discovery.reset();
        source.sendFeedback(ChatPrefix.info("liminalia.command.discovery.reset"));
        return Command.SINGLE_SUCCESS;
    }

    private static boolean isDenied(FabricClientCommandSource source) {
        if (source.getClient().hasSingleplayerServer()
                || source.getPlayer().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            return false;
        }
        source.sendError(ChatPrefix.error("liminalia.command.no_permission"));
        return true;
    }
}
