package dev.merosssany.cinematica.registry.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.merosssany.cinematica.core.Cinematica;
import dev.merosssany.cinematica.core.data.death.DeathScreenSettings;
import dev.merosssany.cinematica.core.data.slideshow.SlideshowSettings;
import dev.merosssany.cinematica.core.data.video.VideoSceneSettings;
import dev.merosssany.cinematica.core.registry.CinematicaRegistries;
import dev.merosssany.cinematica.core.security.ObjectKey;
import dev.merosssany.cinematica.data.SavedDamageTypes;
import dev.merosssany.cinematica.networking.NetworkManager;
import dev.merosssany.cinematica.networking.packet.OpenScenePacket;
import dev.merosssany.cinematica.networking.packet.OpenSlideshowPacket;
import dev.merosssany.cinematica.registry.ModAttachments;
import dev.merosssany.cinematica.registry.command.cinematica.CameraPositionCommand;
import dev.merosssany.cinematica.registry.command.cinematica.MinecraftCommandHandler;
import dev.merosssany.cinematica.registry.command.types.DamageArguments;
import dev.merosssany.cinematica.registry.command.types.DeathScreenCommandType;
import dev.merosssany.cinematica.registry.command.types.SlideshowCommandType;
import dev.merosssany.cinematica.registry.command.types.VideoSceneCommandType;
import dev.merosssany.cinematica.registry.openers.VideoScreenOpener;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

import java.io.IOException;
import java.util.Collection;

public class CinematicaCommands {
    private static ObjectKey key;
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, ObjectKey key) {
        registerCinematicaCommands();
        CinematicaCommands.key = key;
        
        dispatcher.register(
                Commands.literal("cinematica")
                        .then(
                                Commands.literal("open").then(
                                        Commands.argument("players", EntityArgument.players()).executes(CinematicaCommands::open)
                                                .requires(src -> src.hasPermission(2))
                                                .then(
                                                        Commands.literal("slideshow").then(
                                                                Commands.argument("name", new SlideshowCommandType())
                                                                        .executes(CinematicaCommands::openSelf)
                                                        
                                                        )
                                                ).then(
                                                        Commands.literal("video").then(
                                                                Commands.argument("name", new VideoSceneCommandType())
                                                                        .executes(CinematicaCommands::openVideo)
                                                        )
                                                )
                                )
                        ).then(
                                Commands.literal("attach")
                                        .requires(src -> src.hasPermission(2))
                                        .then(
                                                Commands.argument("entities", EntityArgument.entities()).then(
                                                        Commands.argument("deathscreen", new DeathScreenCommandType())
                                                                .executes(CinematicaCommands::attach)
                                                )
                                        ).then(
                                                Commands.literal("damage").then(
                                                        Commands.argument("type", DamageArguments.damageType(context)).then(
                                                                Commands.argument("deathscreen", new DeathScreenCommandType())
                                                                        .executes(CinematicaCommands::attachDamage)
                                                        )
                                                
                                                )
                                        ).then(
                                                Commands.literal("all").then(
                                                        Commands.argument("entity", ResourceArgument.resource(context, Registries.ENTITY_TYPE)).then(
                                                                Commands.argument("deathscreen", new DeathScreenCommandType())
                                                                        .executes(CinematicaCommands::attachEntity)
                                                        )
                                                )
                                        )
                        ).then(
                                Commands.literal("get")
                                        .requires(src -> src.hasPermission(2))
                                        .then(
                                                Commands.literal("slideshow").then(
                                                        Commands.argument("name", new SlideshowCommandType())
                                                                .executes(CinematicaCommands::getSlideshow)
                                                )
                                        ).then(
                                                Commands.literal("deathscreen").then(
                                                        Commands.argument("entity", EntityArgument.entity())
                                                                .executes(CinematicaCommands::getDeathScreen)
                                                )
                                        )
                        ).then(
                                Commands.literal("refresh")
                                        .requires(src -> src.hasPermission(2))
                                        .executes(CinematicaCommands::refresh)
                        ).then(
                                Commands.literal("debug")
                                        .executes(CinematicaCommands::debug)
                        )
        );
    }
    
    private static int openVideo(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        VideoSceneSettings settings = context.getArgument("name", VideoSceneSettings.class);
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
        
        for (ServerPlayer player : players) {
            NetworkManager.sendToPlayer(player, new OpenScenePacket(VideoScreenOpener.NAME, settings));
        }
        context.getSource().sendSuccess(() ->
                Component.literal("Successfully opened '")
                        .append(Component.literal(settings.name()).withStyle(ChatFormatting.GRAY))
                        .append("' video to "+players.size()+" players"),
                true
        );
        
        return players.size();
    }
    
    private static int attachEntity(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var entity = ResourceArgument.getEntityType(context, "entity");
        DeathScreenSettings settings = context.getArgument("deathscreen", DeathScreenSettings.class);
        SavedDamageTypes.addEntity(entity.getRegisteredName(), settings.name());
        SavedDamageTypes.update();
        context.getSource().sendSuccess(() -> Component.literal("Every death caused by ").append(entity.value().getDescription()).append(" will play " + settings.name()), false);
        
        return 1;
    }
    
    private static int attachDamage(CommandContext<CommandSourceStack> context) {
        try {
            ResourceKey<DamageType> damage = DamageArguments.getDamageType(context, "type");
            DeathScreenSettings deathScreenId = context.getArgument("deathscreen", DeathScreenSettings.class);
            String damageType = damage.location().toString();
            SavedDamageTypes.add(damageType, deathScreenId.name());
            SavedDamageTypes.update();
            context.getSource().sendSuccess(() -> Component.literal("Every death caused by " + damageType + " will play " + deathScreenId.name()), false);
            
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal(e.getMessage()));
            Cinematica.getLogger().error(e.getMessage(), e);
        }
        return 1;
    }
    
    private static int debug(CommandContext<CommandSourceStack> context) {
        Cinematica.debug = !Cinematica.debug;
        context.getSource().sendSuccess(() -> Component.literal("Cinematica debugging has been " + (Cinematica.debug? "enabled" : "disabled")), false);
        return Command.SINGLE_SUCCESS;
    }
    
    private static int refresh(CommandContext<CommandSourceStack> context) {
        try {
            context.getSource().sendSuccess(() -> Component.literal("Reloading..."), false);
            Cinematica.reloadAll(key);
            
            context.getSource().sendSuccess(() -> Component.literal("Reloaded successfully."), false);
            
        } catch (IOException e) {
            context.getSource().sendFailure(Component.literal("Failed to reload: " + e.getMessage()));
            Cinematica.getLogger().error(e.getMessage(), e);
        }
        
        return Command.SINGLE_SUCCESS;
    }
    
    private static void registerCinematicaCommands() {
        CinematicaRegistries.COMMAND_REGISTRY.register("camera", new CameraPositionCommand());
        CinematicaRegistries.COMMAND_REGISTRY.register("mc", new MinecraftCommandHandler());
    }
    
    private static int getSlideshow(CommandContext<CommandSourceStack> context) {
        SlideshowSettings settings = context.getArgument("name", SlideshowSettings.class);
        
        try {
            Component component = settings.toComponentJson();
            
            context.getSource().sendSuccess(() -> component, false);
        } catch (IOException e) {
            Cinematica.getLogger().error("Failed to convert slideshow to Component", e);
            context.getSource().sendFailure(Component.literal("Failed to read slideshow."));
            return 0;
        }
        
        return Command.SINGLE_SUCCESS;
    }
    
    private static int attach(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<? extends Entity> entities = EntityArgument.getEntities(context, "entities");
        DeathScreenSettings settings = context.getArgument("deathscreen", DeathScreenSettings.class);
        int success = 0;
        
        try {
            for (Entity entity : entities) {
                entity.setData(ModAttachments.CINEMATIC_ID.get(), settings.name());
                success++;
            }
        } catch (Exception e) {
            Cinematica.getLogger().error(e.getMessage(), e);
            throw e;
        }
        
        final int finalSuccess = success;
        context.getSource().sendSuccess(() -> Component.literal("Successfully set " + finalSuccess + " entit" + ((finalSuccess > 1)? "ies" : "y") + " to show " + settings.name()), false);
        
        return Command.SINGLE_SUCCESS;
    }
    
    private static int open(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
        SlideshowSettings settings = context.getArgument("name", SlideshowSettings.class);
        
        for (ServerPlayer player : players) {
            NetworkManager.sendToPlayer(player, new OpenSlideshowPacket(settings));
        }
        
        return Command.SINGLE_SUCCESS;
    }
    
    private static int openSelf(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        SlideshowSettings slideshow = context.getArgument("name", SlideshowSettings.class);
        
        NetworkManager.sendToPlayer(player, new OpenSlideshowPacket(slideshow));
        return Command.SINGLE_SUCCESS;
    }
    
    private static int getDeathScreen(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity entity = EntityArgument.getEntity(context, "entity");
        
        String id = entity.getData(ModAttachments.CINEMATIC_ID.get());
        
        if (id.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Entity has no cinematic ID attached."));
            return 0;
        }
        
        context.getSource().sendSuccess(() -> Component.literal("Entity '")
                .append(entity.getDisplayName())
                .append("' is linked to: ")
                .append(Component.literal(id).withStyle(ChatFormatting.AQUA)), false);
        return Command.SINGLE_SUCCESS;
    }
}