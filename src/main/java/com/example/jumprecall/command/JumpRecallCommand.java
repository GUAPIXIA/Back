package com.example.jumprecall.command;

import com.example.jumprecall.JumpRecallMod;
import com.example.jumprecall.data.JumpPosition;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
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
                .then(CommandManager.literal("tip")
                    .executes(JumpRecallCommand::showTipStatus)
                    .then(CommandManager.argument("enabled", BoolArgumentType.bool())
                        .executes(JumpRecallCommand::setTipMessages)))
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
            sendTip(player, Formatting.YELLOW, "message.jump-recall-mod.list.empty");
            return 1;
        }

        sendTip(player, Formatting.GOLD, "message.jump-recall-mod.list.header", history.size());
        
        for (int i = 0; i < history.size(); i++) {
            JumpPosition pos = history.get(i);
            String time = DATE_FORMAT.format(new Date(pos.getTimestamp()));
            Text dimensionName = getDimensionName(pos.getDimension());
            sendTip(
                player,
                Formatting.WHITE,
                "message.jump-recall-mod.list.entry",
                i,
                pos.getFormattedCoordinates(),
                dimensionName,
                time
            );
        }
        
        sendTip(player, Formatting.GRAY, "message.jump-recall-mod.list.hint");
        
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
            sendTip(player, Formatting.RED, "message.jump-recall-mod.recall.empty");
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
            sendTip(player, Formatting.RED, "message.jump-recall-mod.recall.invalid_index");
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
                sendTip(player, Formatting.RED, "message.jump-recall-mod.recall.empty");
            } else {
                sendTip(player, Formatting.RED, "message.jump-recall-mod.recall.invalid_index");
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
            sendTip(player, Formatting.RED, "message.jump-recall-mod.default.invalid_range", max);
            return 0;
        }

        JumpRecallMod.getConfig().setDefaultRecallOffset(index);
        sendTip(player, Formatting.GREEN, "message.jump-recall-mod.default.set", index);
        return 1;
    }

    private static int showTipStatus(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendError(Text.translatable("message.jump-recall-mod.error.players_only"));
            return 0;
        }

        boolean enabled = JumpRecallMod.getConfig().isTipMessagesEnabled();
        if (enabled) {
            player.sendMessage(Text.translatable("message.jump-recall-mod.tip.status.on").formatted(Formatting.GREEN), false);
        } else {
            player.sendMessage(Text.translatable("message.jump-recall-mod.tip.status.off").formatted(Formatting.YELLOW), false);
        }
        return 1;
    }

    private static int setTipMessages(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendError(Text.translatable("message.jump-recall-mod.error.players_only"));
            return 0;
        }

        boolean enabled = BoolArgumentType.getBool(context, "enabled");
        JumpRecallMod.getConfig().setTipMessagesEnabled(enabled);
        if (enabled) {
            player.sendMessage(Text.translatable("message.jump-recall-mod.tip.set.on").formatted(Formatting.GREEN), false);
        } else {
            player.sendMessage(Text.translatable("message.jump-recall-mod.tip.set.off").formatted(Formatting.YELLOW), false);
        }
        return 1;
    }

    private static int clearHistory(CommandContext<ServerCommandSource> context) {
        ServerPlayerEntity player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendError(Text.translatable("message.jump-recall-mod.error.players_only"));
            return 0;
        }

        JumpRecallMod.getHistoryManager().clearPlayerHistory(player.getUuid());
        sendTip(player, Formatting.GREEN, "message.jump-recall-mod.clear.success");
        return 1;
    }

    private static void teleportPlayer(ServerPlayerEntity player, JumpPosition pos) {
        net.minecraft.server.world.ServerWorld targetWorld = player.getServer().getWorld(pos.getDimension());
        
        if (targetWorld == null) {
            sendTip(player, Formatting.RED, "message.jump-recall-mod.recall.dimension_unavailable");
            return;
        }

        double teleportY = pos.getY();
        if (JumpRecallMod.getConfig().isSafeTeleportEnabled()) {
            teleportY = JumpRecallMod.getHistoryManager().findSafeTeleportY(
                targetWorld, 
                pos.getX(), 
                pos.getY(), 
                pos.getZ()
            );
        }

        JumpRecallMod.getHistoryManager().suppressNextJump(player.getUuid());
        player.teleport(
            targetWorld,
            pos.getX(),
            teleportY,
            pos.getZ(),
            player.getYaw(),
            player.getPitch()
        );
        
        sendTip(player, Formatting.GREEN, "message.jump-recall-mod.recall.success", pos.getFormattedCoordinates());
    }

    private static void sendTip(ServerPlayerEntity player, Formatting formatting, String key, Object... args) {
        if (!JumpRecallMod.getConfig().isTipMessagesEnabled()) {
            return;
        }
        player.sendMessage(Text.translatable(key, args).formatted(formatting), false);
    }

    private static Text getDimensionName(net.minecraft.registry.RegistryKey<World> dimension) {
        if (dimension == World.OVERWORLD) return Text.translatable("dimension.minecraft.overworld");
        if (dimension == World.NETHER) return Text.translatable("dimension.minecraft.the_nether");
        if (dimension == World.END) return Text.translatable("dimension.minecraft.the_end");
        return Text.literal(dimension.getValue().toString());
    }
}
