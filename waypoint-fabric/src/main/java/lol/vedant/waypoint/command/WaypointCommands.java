package lol.vedant.waypoint.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import lol.vedant.waypoint.Waypoint;
import lol.vedant.waypoint.network.Networking;
import lol.vedant.waypoint.storage.SimpleWaypoint;
import lol.vedant.waypoint.waypoint.FabricLocation;
import lol.vedant.waypoint.waypoint.FabricPlayer;
import lol.vedant.waypoint.waypoint.FabricWaypoint;
import lol.vedant.waypoint.waypoint.FabricWaypointManager;
import lol.vedant.waypoint.waypoint.FabricWorld;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;

public final class WaypointCommands {

    private WaypointCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(root("waypoint"));
        dispatcher.register(root("waypoints"));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> root(String name) {
        return Commands.literal(name)
                .executes(WaypointCommands::home)
                .then(Commands.literal("start")
                        .then(Commands.argument("x", IntegerArgumentType.integer())
                                .then(Commands.argument("y", IntegerArgumentType.integer())
                                        .then(Commands.argument("z", IntegerArgumentType.integer())
                                                .executes(WaypointCommands::start)))))
                .then(Commands.literal("stop")
                        .executes(WaypointCommands::stop))
                .then(Commands.literal("create")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(context -> create(context, null))
                                .then(Commands.argument("name", StringArgumentType.greedyString())
                                        .executes(context -> create(context, StringArgumentType.getString(context, "name"))))))
                .then(Commands.literal("createglobal")
                        .requires(WaypointCommands::isOperator)
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(context -> createGlobal(context, null))
                                .then(Commands.argument("name", StringArgumentType.greedyString())
                                        .executes(context -> createGlobal(context, StringArgumentType.getString(context, "name"))))))
                .then(Commands.literal("delete")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(WaypointCommands::delete)))
                .then(Commands.literal("deleteglobal")
                        .requires(WaypointCommands::isOperator)
                        .then(Commands.argument("id", StringArgumentType.word())
                                .executes(WaypointCommands::deleteGlobal)));
    }

    private static boolean isOperator(CommandSourceStack source) {
        return source.permissions().hasPermission(new Permission.HasCommandLevel(PermissionLevel.GAMEMASTERS));
    }

    private static int home(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendSuccess(() -> Component.literal("Running Waypoint for Fabric."), false);
            return Command.SINGLE_SUCCESS;
        }
        Networking.openBrowser(player, false);
        return Command.SINGLE_SUCCESS;
    }

    private static int start(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = player(context.getSource());
        if (player == null) return 0;

        FabricWaypoint waypoint = new FabricWaypoint(
                "waypoint",
                "Waypoint",
                new FabricLocation(new FabricWorld(player.level()), IntegerArgumentType.getInteger(context, "x"), IntegerArgumentType.getInteger(context, "y"), IntegerArgumentType.getInteger(context, "z"), 0, 0),
                new FabricPlayer(player)
        );
        Waypoint.getWaypointManager().startWaypoint(player, waypoint);
        player.sendSystemMessage(Component.literal("Waypoint started!").withStyle(ChatFormatting.GREEN));
        return Command.SINGLE_SUCCESS;
    }

    private static int stop(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = player(context.getSource());
        if (player == null) return 0;

        FabricWaypointManager manager = Waypoint.getWaypointManager();
        if (manager.hasActiveWaypoint(player)) {
            manager.stopWaypoint(player);
            player.sendSystemMessage(Component.literal("Your active waypoint has been stopped.").withStyle(ChatFormatting.RED));
        } else {
            player.sendSystemMessage(Component.literal("You don't have an active waypoint.").withStyle(ChatFormatting.RED));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int create(CommandContext<CommandSourceStack> context, String name) {
        ServerPlayer player = player(context.getSource());
        if (player == null) return 0;

        String id = StringArgumentType.getString(context, "id");
        String waypointName = name == null ? id : name;

        if (Waypoint.getDatabase().getPlayerWaypoint(player.getUUID(), id) != null) {
            player.sendSystemMessage(Component.literal("The waypoint with the " + id + " ID already exists!").withStyle(ChatFormatting.RED));
            return 0;
        }

        Waypoint.getDatabase().createPlayerWaypoint(player.getUUID(), new SimpleWaypoint(id, waypointName, null, new FabricLocation(player)));
        player.sendSystemMessage(Component.literal("Waypoint " + waypointName + " created!").withStyle(ChatFormatting.GREEN));
        return Command.SINGLE_SUCCESS;
    }

    private static int createGlobal(CommandContext<CommandSourceStack> context, String name) {
        ServerPlayer player = player(context.getSource());
        if (player == null) return 0;

        String id = StringArgumentType.getString(context, "id");
        String waypointName = name == null ? id : name;

        if (Waypoint.getDatabase().getWaypoint(id) != null) {
            player.sendSystemMessage(Component.literal("The waypoint with the " + id + " ID already exists!").withStyle(ChatFormatting.RED));
            return 0;
        }

        Waypoint.getDatabase().createWaypoint(new SimpleWaypoint(id, waypointName, null, new FabricLocation(player)));
        player.sendSystemMessage(Component.literal("Global waypoint " + waypointName + " created!").withStyle(ChatFormatting.AQUA));
        return Command.SINGLE_SUCCESS;
    }

    private static int delete(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = player(context.getSource());
        if (player == null) return 0;

        String id = StringArgumentType.getString(context, "id");
        if (Waypoint.getDatabase().getPlayerWaypoint(player.getUUID(), id) == null) {
            player.sendSystemMessage(Component.literal("Waypoint not found!").withStyle(ChatFormatting.RED));
            return 0;
        }

        Waypoint.getDatabase().deletePlayerWaypoint(player.getUUID(), id);
        player.sendSystemMessage(Component.literal("Waypoint " + id + " deleted!").withStyle(ChatFormatting.GREEN));
        return Command.SINGLE_SUCCESS;
    }

    private static int deleteGlobal(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = player(context.getSource());
        if (player == null) return 0;

        String id = StringArgumentType.getString(context, "id");
        if (Waypoint.getDatabase().getWaypoint(id) == null) {
            player.sendSystemMessage(Component.literal("Waypoint not found!").withStyle(ChatFormatting.RED));
            return 0;
        }

        Waypoint.getDatabase().deleteWaypoint(id);
        player.sendSystemMessage(Component.literal("Global waypoint " + id + " deleted!").withStyle(ChatFormatting.GREEN));
        return Command.SINGLE_SUCCESS;
    }

    private static ServerPlayer player(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("Only players can use this command.").withStyle(ChatFormatting.RED));
        }
        return player;
    }
}
