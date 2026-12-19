package com.xuanfeiboss.modonomicon_tasks.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.xuanfeiboss.modonomicon_tasks.book.TaskDefinition;
import com.xuanfeiboss.modonomicon_tasks.task.TaskCatalog;
import com.xuanfeiboss.modonomicon_tasks.task.TaskClientState;
import com.xuanfeiboss.modonomicon_tasks.task.TaskManager;
import com.xuanfeiboss.modonomicon_tasks.editor.TaskEditorService;
import com.xuanfeiboss.modonomicon_tasks.task.TaskSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Map;

/**
 * Operator tools for the "add / remove / adjust" task operations.
 */
public final class TaskCommands {
    private static final SuggestionProvider<CommandSourceStack> TASK_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(
                    TaskCatalog.getFor(context.getSource().getServer().overworld()).all().stream()
                            .map(definition -> definition.id().toString()).toList(),
                    builder);

    private TaskCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("modonomicon_tasks")
                .then(Commands.literal("list")
                        .executes(context -> listTasks(context.getSource())))
                .then(Commands.literal("status")
                        .executes(context -> status(context.getSource(), context.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(source -> source.hasPermission(2))
                                .executes(context -> status(context.getSource(), EntityArgument.getPlayer(context, "player")))))
                .then(Commands.literal("complete")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("task", ResourceLocationArgument.id())
                                        .suggests(TASK_SUGGESTIONS)
                                        .executes(context -> complete(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                ResourceLocationArgument.getId(context, "task"))))))
                .then(Commands.literal("reset")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("task", ResourceLocationArgument.id())
                                        .suggests(TASK_SUGGESTIONS)
                                        .executes(context -> reset(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                ResourceLocationArgument.getId(context, "task"))))))
                .then(Commands.literal("progress")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("task", ResourceLocationArgument.id())
                                        .suggests(TASK_SUGGESTIONS)
                                        .then(Commands.literal("set")
                                                .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                                        .executes(context -> setProgress(context.getSource(),
                                                                EntityArgument.getPlayer(context, "player"),
                                                                ResourceLocationArgument.getId(context, "task"),
                                                                IntegerArgumentType.getInteger(context, "value")))))
                                        .then(Commands.literal("add")
                                                .then(Commands.argument("value", IntegerArgumentType.integer(1))
                                                        .executes(context -> addProgress(context.getSource(),
                                                                EntityArgument.getPlayer(context, "player"),
                                                                ResourceLocationArgument.getId(context, "task"),
                                                                IntegerArgumentType.getInteger(context, "value")))))
                                        .then(Commands.literal("remove")
                                                .then(Commands.argument("value", IntegerArgumentType.integer(1))
                                                        .executes(context -> removeProgress(context.getSource(),
                                                                EntityArgument.getPlayer(context, "player"),
                                                                ResourceLocationArgument.getId(context, "task"),
                                                                IntegerArgumentType.getInteger(context, "value"))))))))
                .then(Commands.literal("editor")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            TaskEditorService.sendEditorData(player);
                            context.getSource().sendSuccess(() -> Component.translatable("command.modonomicon_tasks.editor_opened"), false);
                            return 1;
                        }))
                .then(Commands.literal("sync")
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(source -> source.hasPermission(2))
                                .executes(context -> {
                                    ServerPlayer target = EntityArgument.getPlayer(context, "player");
                                    TaskManager.evaluatePlayer(target, true);
                                    context.getSource().sendSuccess(() -> Component.translatable("command.modonomicon_tasks.synced", target.getDisplayName()), false);
                                    return 1;
                                }))));
    }

    private static int listTasks(CommandSourceStack source) {
        var catalog = TaskCatalog.getFor(source.getServer().overworld());
        source.sendSuccess(() -> Component.translatable("command.modonomicon_tasks.list.header", catalog.size())
                .withStyle(ChatFormatting.GOLD), false);
        for (TaskDefinition definition : catalog.all()) {
            String requirement = definition.submit() != null
                    ? " | " + Component.translatable("command.modonomicon_tasks.list.submit", definition.submit().describe()).getString()
                    : (definition.hasAutoCompletion() ? " | auto" : "");
            source.sendSuccess(() -> Component.literal(definition.id() + " - " + definition.displayTitle().getString() + requirement), false);
        }
        return catalog.size();
    }

    private static int status(CommandSourceStack source, ServerPlayer player) {
        TaskSavedData.PlayerTaskState state = TaskSavedData.get(player.getServer()).getPlayerState(player.getUUID());
        Map<ResourceLocation, TaskClientState> snapshot = TaskManager.buildSnapshot(player);
        source.sendSuccess(() -> Component.translatable("command.modonomicon_tasks.status.header", player.getDisplayName())
                .withStyle(ChatFormatting.GOLD), false);
        int count = 0;
        for (TaskDefinition definition : TaskCatalog.getFor(source.getServer().overworld()).all()) {
            TaskClientState entry = snapshot.get(definition.id());
            boolean completed = state.isCompleted(definition.id());
            boolean available = entry != null && entry.available();
            int submitted = state.getSubmitted(definition.id());
            int required = definition.submit() != null ? definition.submit().count() : 0;
            String line = definition.id() + " - " + definition.displayTitle().getString()
                    + " | " + (completed ? "completed" : (available ? "available" : "locked"));
            if (definition.submit() != null) {
                line += " | " + submitted + "/" + required;
            }
            final String finalLine = line;
            source.sendSuccess(() -> Component.literal(finalLine), false);
            count++;
        }
        return count;
    }

    private static int complete(CommandSourceStack source, ServerPlayer target, ResourceLocation taskId) {
        if (TaskCatalog.getFor(source.getServer().overworld()).get(taskId) == null) {
            source.sendFailure(Component.translatable("command.modonomicon_tasks.unknown_task", taskId.toString()));
            return 0;
        }
        boolean changed = TaskManager.complete(target, taskId, true);
        if (!changed) {
            source.sendFailure(Component.translatable("command.modonomicon_tasks.already_completed", target.getDisplayName(), taskId.toString()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("command.modonomicon_tasks.completed", taskId.toString(), target.getDisplayName()), true);
        return 1;
    }

    private static int reset(CommandSourceStack source, ServerPlayer target, ResourceLocation taskId) {
        if (TaskCatalog.getFor(source.getServer().overworld()).get(taskId) == null) {
            source.sendFailure(Component.translatable("command.modonomicon_tasks.unknown_task", taskId.toString()));
            return 0;
        }
        TaskManager.reset(target, taskId);
        source.sendSuccess(() -> Component.translatable("command.modonomicon_tasks.reset", taskId.toString(), target.getDisplayName()), true);
        return 1;
    }

    private static int setProgress(CommandSourceStack source, ServerPlayer target, ResourceLocation taskId, int value) {
        TaskDefinition definition = TaskCatalog.getFor(source.getServer().overworld()).get(taskId);
        if (definition == null) {
            source.sendFailure(Component.translatable("command.modonomicon_tasks.unknown_task", taskId.toString()));
            return 0;
        }
        if (definition.submit() == null) {
            source.sendFailure(Component.translatable("command.modonomicon_tasks.no_progress", taskId.toString()));
            return 0;
        }
        TaskManager.setProgress(target, taskId, value, true);
        source.sendSuccess(() -> Component.translatable("command.modonomicon_tasks.progress_set", taskId.toString(), value, target.getDisplayName()), true);
        return 1;
    }

    private static int addProgress(CommandSourceStack source, ServerPlayer target, ResourceLocation taskId, int delta) {
        TaskDefinition definition = TaskCatalog.getFor(source.getServer().overworld()).get(taskId);
        if (definition == null) {
            source.sendFailure(Component.translatable("command.modonomicon_tasks.unknown_task", taskId.toString()));
            return 0;
        }
        if (definition.submit() == null) {
            source.sendFailure(Component.translatable("command.modonomicon_tasks.no_progress", taskId.toString()));
            return 0;
        }
        TaskManager.addProgress(target, taskId, delta, true);
        source.sendSuccess(() -> Component.translatable("command.modonomicon_tasks.progress_added", delta, taskId.toString(), target.getDisplayName()), true);
        return 1;
    }

    private static int removeProgress(CommandSourceStack source, ServerPlayer target, ResourceLocation taskId, int delta) {
        TaskDefinition definition = TaskCatalog.getFor(source.getServer().overworld()).get(taskId);
        if (definition == null) {
            source.sendFailure(Component.translatable("command.modonomicon_tasks.unknown_task", taskId.toString()));
            return 0;
        }
        if (definition.submit() == null) {
            source.sendFailure(Component.translatable("command.modonomicon_tasks.no_progress", taskId.toString()));
            return 0;
        }
        TaskManager.addProgress(target, taskId, -delta, true);
        source.sendSuccess(() -> Component.translatable("command.modonomicon_tasks.progress_removed", delta, taskId.toString(), target.getDisplayName()), true);
        return 1;
    }
}