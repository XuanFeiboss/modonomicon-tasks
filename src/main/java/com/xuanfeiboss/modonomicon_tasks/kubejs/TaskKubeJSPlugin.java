package com.xuanfeiboss.modonomicon_tasks.kubejs;

import com.xuanfeiboss.modonomicon_tasks.script.ConditionContext;
import com.xuanfeiboss.modonomicon_tasks.script.TaskApi;
import com.xuanfeiboss.modonomicon_tasks.script.TaskEditor;
import com.xuanfeiboss.modonomicon_tasks.script.TaskScriptService;
import com.xuanfeiboss.modonomicon_tasks.script.TaskView;
import dev.latvian.mods.kubejs.plugin.ClassFilter;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.kubejs.script.ScriptType;

/**
 * KubeJS plugin entrypoint, discovered through {@code kubejs.plugins.txt}. KubeJS-only classes
 * live in this package so the base mod loads normally without KubeJS installed.
 */
public final class TaskKubeJSPlugin implements KubeJSPlugin {
    @Override
    public void registerClasses(ClassFilter filter) {
        // Allow script references and ProbeJS discovery for our public API types.
        filter.allow(TaskApi.class);
        filter.allow(TaskView.class);
        filter.allow(TaskEditor.class);
        filter.allow(ConditionContext.class);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        if (bindings.type().isServer()) {
            bindings.add("ModonomiconTasks", TaskApi.class);
        }
    }

    @Override
    public void beforeScriptsLoaded(ScriptManager manager) {
        if (manager.scriptType.isServer()) {
            TaskScriptService.onScriptsReloadStart();
        }
    }

    @Override
    public void afterScriptsLoaded(ScriptManager manager) {
        if (manager.scriptType.isServer()) {
            TaskScriptService.onScriptsReloadEnd();
        }
    }
}
