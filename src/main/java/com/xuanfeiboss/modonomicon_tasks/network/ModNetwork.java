package com.xuanfeiboss.modonomicon_tasks.network;

import com.xuanfeiboss.modonomicon_tasks.editor.TaskEditorService;
import com.xuanfeiboss.modonomicon_tasks.task.TaskManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private ModNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(SubmitTaskMessage.TYPE, SubmitTaskMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> handleSubmit(payload, context)));

        registrar.playToServer(CompleteTaskMessage.TYPE, CompleteTaskMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        TaskManager.completeManual(player, payload.taskId());
                    }
                }));

        registrar.playToServer(RequestTaskStateMessage.TYPE, RequestTaskStateMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> handleRequest(payload, context)));

        registrar.playToClient(TaskStateSyncMessage.TYPE, TaskStateSyncMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.xuanfeiboss.modonomicon_tasks.client.TaskClientPacketHandler.handle(payload)));

        registrar.playToClient(SidebarDataSyncMessage.TYPE, SidebarDataSyncMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.xuanfeiboss.modonomicon_tasks.client.SidebarClientData.update(payload.values())));

        registrar.playToServer(RequestEditorOpenMessage.TYPE, RequestEditorOpenMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        TaskEditorService.handleOpenRequest(player);
                    }
                }));

        registrar.playToServer(SaveEditorMessage.TYPE, SaveEditorMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        TaskEditorService.saveOverrides(player, payload);
                    }
                }));

        registrar.playToClient(TaskEditorOpenMessage.TYPE, TaskEditorOpenMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.xuanfeiboss.modonomicon_tasks.client.editor.EditorClientPacketHandler.handleOpen(payload)));

        registrar.playToClient(TaskEditorClientRefreshMessage.TYPE, TaskEditorClientRefreshMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(com.xuanfeiboss.modonomicon_tasks.client.editor.EditorClientPacketHandler::handleRefresh));

        registrar.playToClient(TaskEditorResultMessage.TYPE, TaskEditorResultMessage.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> com.xuanfeiboss.modonomicon_tasks.client.editor.EditorClientPacketHandler.handleResult(payload)));
    }

    private static void handleSubmit(SubmitTaskMessage payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            TaskManager.submit(player, payload.taskId(), payload.quantity());
        }
    }

    private static void handleRequest(RequestTaskStateMessage payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            TaskManager.evaluatePlayer(player, true);
        }
    }

    public static void sendToPlayer(ServerPlayer player, TaskStateSyncMessage message) {
        PacketDistributor.sendToPlayer(player, message);
    }

    public static void sendToPlayer(ServerPlayer player, SidebarDataSyncMessage message) {
        PacketDistributor.sendToPlayer(player, message);
    }

    public static void sendToPlayer(ServerPlayer player, TaskEditorOpenMessage message) {
        PacketDistributor.sendToPlayer(player, message);
    }

    public static void sendToPlayer(ServerPlayer player, TaskEditorResultMessage message) {
        PacketDistributor.sendToPlayer(player, message);
    }

    public static void sendToPlayer(ServerPlayer player, TaskEditorClientRefreshMessage message) {
        PacketDistributor.sendToPlayer(player, message);
    }
}