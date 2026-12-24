package com.xuanfeiboss.modonomicon_tasks.editor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.book.TaskSidebar;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * JSON bridge used for network payloads and SavedData persistence of editor overrides.
 */
public final class TaskEditorJson {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Type PAGE_LIST_TYPE = new TypeToken<List<TaskPageData>>() {
    }.getType();

    private TaskEditorJson() {
    }

    public static String toJson(List<TaskPageData> pages) {
        return GSON.toJson(pages == null ? List.of() : pages, PAGE_LIST_TYPE);
    }

    public static List<TaskPageData> fromJson(String json) {
        try {
            return parse(json);
        } catch (Exception e) {
            ModonomiconTasks.LOG.error("Failed to parse task editor JSON", e);
            return new ArrayList<>();
        }
    }

    /**
     * Parses editor JSON and lets malformed payloads throw, so callers can reject bad saves instead of wiping data.
     */
    public static List<TaskPageData> parse(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        List<TaskPageData> parsed = GSON.fromJson(json, PAGE_LIST_TYPE);
        return normalize(parsed);
    }

    public static List<TaskPageData> normalize(List<TaskPageData> input) {
        List<TaskPageData> result = new ArrayList<>();
        if (input == null) {
            return result;
        }
        for (TaskPageData page : input) {
            if (page == null) {
                continue;
            }
            if (page.entryId == null) page.entryId = "";
            if (page.editorId == null) page.editorId = "";
            if (page.anchor == null) page.anchor = "";
            if (page.title == null) page.title = "";
            if (page.text == null) page.text = "";
            if (page.unlockType == null || page.unlockType.isBlank()) page.unlockType = "none";
            if (page.unlockValue == null) page.unlockValue = "";
            if (page.tasks == null) page.tasks = new ArrayList<>();
            for (TaskData task : page.tasks) {
                if (task == null) continue;
                if (task.id == null) task.id = "";
                if (task.title == null) task.title = "";
                if (task.description == null) task.description = "";
                if (task.iconItem == null) task.iconItem = "";
                if (task.submitMode == null || task.submitMode.isBlank()) task.submitMode = "item";
                if (task.submitValue == null) task.submitValue = "";
                if (task.submitCount < 1) task.submitCount = 1;
                if (task.requires == null) task.requires = new ArrayList<>();
                if (task.autoType == null || task.autoType.isBlank()) task.autoType = "none";
                if (task.autoValue == null) task.autoValue = "";
                if (task.rewardItems == null) task.rewardItems = new ArrayList<>();
                if (task.rewardCommand == null) task.rewardCommand = "";
            }
            page.tasks.removeIf(java.util.Objects::isNull);
            if (page.sidebar == null) {
                page.sidebar = new TaskSidebar();
            } else if (page.sidebar.entries == null) {
                page.sidebar.entries = new ArrayList<>();
            }
            page.sidebar.normalize();
            result.add(page);
        }
        return result;
    }
}