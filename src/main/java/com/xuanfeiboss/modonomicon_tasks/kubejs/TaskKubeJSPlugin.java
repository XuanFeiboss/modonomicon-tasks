package com.xuanfeiboss.modonomicon_tasks.kubejs;

import com.xuanfeiboss.modonomicon_tasks.bookscript.BaseEditor;
import com.xuanfeiboss.modonomicon_tasks.bookscript.BookApi;
import com.xuanfeiboss.modonomicon_tasks.bookscript.BookEditor;
import com.xuanfeiboss.modonomicon_tasks.bookscript.BookScriptService;
import com.xuanfeiboss.modonomicon_tasks.bookscript.BookView;
import com.xuanfeiboss.modonomicon_tasks.bookscript.CategoryEditor;
import com.xuanfeiboss.modonomicon_tasks.bookscript.CategoryView;
import com.xuanfeiboss.modonomicon_tasks.bookscript.EntryEditor;
import com.xuanfeiboss.modonomicon_tasks.bookscript.EntryView;
import com.xuanfeiboss.modonomicon_tasks.bookscript.PageEditor;
import com.xuanfeiboss.modonomicon_tasks.script.ConditionContext;
import com.xuanfeiboss.modonomicon_tasks.script.TaskApi;
import com.xuanfeiboss.modonomicon_tasks.script.TaskEditor;
import com.xuanfeiboss.modonomicon_tasks.script.TaskScriptService;
import com.xuanfeiboss.modonomicon_tasks.script.TaskView;
import dev.latvian.mods.kubejs.plugin.ClassFilter;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptManager;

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
        filter.allow(BookApi.class);
        filter.allow(BookView.class);
        filter.allow(CategoryView.class);
        filter.allow(EntryView.class);
        filter.allow(BaseEditor.class);
        filter.allow(BookEditor.class);
        filter.allow(CategoryEditor.class);
        filter.allow(EntryEditor.class);
        filter.allow(PageEditor.class);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        if (bindings.type().isServer()) {
            bindings.add("ModonomiconTasks", TaskApi.class);
            // Two aliases for the runtime book scripting API; scripts can use either one.
            bindings.add("ModonomiconBooks", BookApi.class);
            bindings.add("Modonomicon", BookApi.class);
        }
    }

    @Override
    public void beforeScriptsLoaded(ScriptManager manager) {
        if (manager.scriptType.isServer()) {
            TaskScriptService.onScriptsReloadStart();
            BookScriptService.onScriptsReloadStart();
        }
    }

    @Override
    public void afterScriptsLoaded(ScriptManager manager) {
        if (manager.scriptType.isServer()) {
            BookScriptService.onScriptsReloadEnd();
            TaskScriptService.onScriptsReloadEnd();
        }
    }
}
