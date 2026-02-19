package com.example.jumprecall.command;

import com.example.jumprecall.JumpRecallMod;
import com.example.jumprecall.data.JumpPosition;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class JumpRecallCommand {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("HH:mm:ss");

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
            CommandManager.literal("jump-recall")
                .requires(source -> {
                    if (JumpRecallMod.getConfig().isRequireOperatorPermissions()) {
                        return source.hasPermissionLevel(2);
                    }
                    return source.isExecutedByPlayer();
                })
                .executes(JumpRecallCommand::listPositions)
                .then(CommandManager.literal("list")
                    .executes(JumpRecallCommand::listPositions))
                .then(CommandManager.literal("last")
                    .executes(JumpRecallCommand::recallLast))
                .then(CommandManager.literal("default")
                    .executes(JumpRecallCommand::recallDefault)
                    .then(CommandManager.argument("index", IntegerArgumentType.integer(1))
                        .executes(JumpRecallCommand::setDefaultRecall)))
                .then(CommandManager.argument("index", IntegerArgumentType.integer(0))
                    .executes(JumpRecallCommand::recallIndex))
                .then(CommandManager.literal("clear")
                    .executes(JumpRecallCommand::clearHistory))
        );
    }

    private static int listPositions(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendError(Text.translatable("message.jump-recall-mod.error.players_only"));
            return 0;
        }

        List<JumpPosition> history = JumpRecallMod.getHistoryManager().getPlayerHistory(player.getUuid());
        
        if (history.isEmpty()) {
            player.sendMessage(Text.translatable("message.jump-recall-mod.list.empty").formatted(Formatting.YELLOW), false);
            return 1;
        }

        player.sendMessage(Text.translatable("message.jump-recall-mod.list.header", history.size()).formatted(Formatting.GOLD), false);
        
        for (int i = 0; i < history.size(); i++) {
            JumpPosition pos = history.get(i);
            String time = DATE_FORMAT.format(new Date(pos.getTimestamp()));
            Text dimensionName = getDimensionName(pos.getDimension());
            player.sendMessage(
                Text.translatable(
                    "message.jump-recall-mod.list.entry",
                    i,
                    pos.getFormattedCoordinates(),
                    dimensionName,
                    time
                )
                    .formatted(Formatting.WHITE), 
                false
            );
        }
        
        player.sendMessage(Text.translatable("message.jump-recall-mod.list.hint").formatted(Formatting.GRAY), false);
        
        return 1;
    }

    private static int recallLast(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendError(Text.translatable("message.jump-recall-mod.error.players_only"));
            return 0;
        }

        JumpPosition pos = JumpRecallMod.getHistoryManager().getRecentJump(player.getUuid(), 0);
        if (pos == null) {
            player.sendMessage(Text.translatable("message.jump-recall-mod.recall.empty").formatted(Formatting.RED), false);
            return 0;
        }

        teleportPlayer(player, pos);
        return 1;
    }

    private static int recallIndex(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendError(Text.translatable("message.jump-recall-mod.error.players_only"));
            return 0;
        }

        int index = IntegerArgumentType.getInteger(context, "index");
        JumpPosition pos = JumpRecallMod.getHistoryManager().getRecentJump(player.getUuid(), index);
        
        if (pos == null) {
            player.sendMessage(Text.translatable("message.jump-recall-mod.recall.invalid_index").formatted(Formatting.RED), false);
            return 0;
        }

        teleportPlayer(player, pos);
        return 1;
    }

    private static int recallDefault(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendError(Text.translatable("message.jump-recall-mod.error.players_only"));
            return 0;
        }

        int offset = JumpRecallMod.getConfig().getDefaultRecallOffset();
        int index = offset - 1;
        JumpPosition pos = JumpRecallMod.getHistoryManager().getRecentJump(player.getUuid(), index);
        if (pos == null) {
            List<JumpPosition> history = JumpRecallMod.getHistoryManager().getPlayerHistory(player.getUuid());
            if (history.isEmpty()) {
                player.sendMessage(Text.translatable("message.jump-recall-mod.recall.empty").formatted(Formatting.RED), false);
            } else {
                player.sendMessage(Text.translatable("message.jump-recall-mod.recall.invalid_index").formatted(Formatting.RED), false);
            }
            return 0;
        }

        teleportPlayer(player, pos);
        return 1;
    }

    private static int setDefaultRecall(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendError(Text.translatable("message.jump-recall-mod.error.players_only"));
            return 0;
        }

        int index = IntegerArgumentType.getInteger(context, "index");
        int max = JumpRecallMod.getConfig().getMaxHistorySize();
        if (index < 1 || index > max) {
            player.sendMessage(Text.translatable("message.jump-recall-mod.default.invalid_range", max)
                .formatted(Formatting.RED), false);
            return 0;
        }

        JumpRecallMod.getConfig().setDefaultRecallOffset(index);
        player.sendMessage(Text.translatable("message.jump-recall-mod.default.set", index)
            .formatted(Formatting.GREEN), false);
        return 1;
    }

    private static int clearHistory(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendError(Text.translatable("message.jump-recall-mod.error.players_only"));
            return 0;
        }

        JumpRecallMod.getHistoryManager().clearPlayerHistory(player.getUuid());
        player.sendMessage(Text.translatable("message.jump-recall-mod.clear.success").formatted(Formatting.GREEN), false);
        return 1;
    }

    private static void teleportPlayer(ServerPlayerEntity player, JumpPosition pos) {
        net.minecraft.server.world.ServerWorld targetWorld = player.getServer().getWorld(pos.getDimension());
        
        if (targetWorld == null) {
            player.sendMessage(Text.translatable("message.jump-recall-mod.recall.dimension_unavailable").formatted(Formatting.RED), false);
            return;
        }

        JumpRecallMod.getHistoryManager().suppressNextJump(player.getUuid());
        player.teleport(
            targetWorld,
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            player.getYaw(),
            player.getPitch()
        );
        
        player.sendMessage(
            Text.translatable("message.jump-recall-mod.recall.success", pos.getFormattedCoordinates())
                .formatted(Formatting.GREEN), 
            false
        );
    }

    private static Text getDimensionName(net.minecraft.registry.RegistryKey<World> dimension) {
        if (dimension == World.OVERWORLD) return Text.translatable("dimension.minecraft.overworld");
        if (dimension == World.NETHER) return Text.translatable("dimension.minecraft.the_nether");
        if (dimension == World.END) return Text.translatable("dimension.minecraft.the_end");
        return Text.literal(dimension.getValue().toString());
    }
}
