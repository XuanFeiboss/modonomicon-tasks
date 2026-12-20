package com.xuanfeiboss.modonomicon_tasks.client;

import com.xuanfeiboss.modonomicon_tasks.network.CompleteTaskMessage;
import com.xuanfeiboss.modonomicon_tasks.network.RequestEditorOpenMessage;
import com.xuanfeiboss.modonomicon_tasks.network.RequestTaskStateMessage;
import com.xuanfeiboss.modonomicon_tasks.network.SaveEditorMessage;
import com.xuanfeiboss.modonomicon_tasks.network.SubmitTaskMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ModNetworkClient {
    private ModNetworkClient() {
    }

    public static void requestTaskState() {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(RequestTaskStateMessage.INSTANCE);
        }
    }

    public static void submitTask(ResourceLocation taskId, int quantity) {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new SubmitTaskMessage(taskId, quantity));
        }
    }

    public static void completeTask(ResourceLocation taskId) {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new CompleteTaskMessage(taskId));
        }
    }

    public static void requestEditorOpen() {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(RequestEditorOpenMessage.INSTANCE);
        }
    }

    public static void saveOverrides(String overridesJson, String focusEntryId) {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new SaveEditorMessage(overridesJson, focusEntryId == null ? "" : focusEntryId));
        }
    }
}