package com.hasbati.hijri;

import com.intellij.ide.DataManager;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.popup.ListPopup;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.StatusBarWidget;
import com.intellij.util.Consumer;
import com.intellij.util.concurrency.AppExecutorUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.Component;
import java.awt.event.MouseEvent;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

final class HijriStatusBarWidget implements StatusBarWidget, StatusBarWidget.TextPresentation {

    static final String ID = "HasbatiHijriDate";

    private final Project project;
    private StatusBar statusBar;
    private ScheduledFuture<?> ticker;
    private volatile String lastText = "";

    HijriStatusBarWidget(@NotNull Project project) {
        this.project = project;
    }

    @Override
    public @NotNull String ID() {
        return ID;
    }

    @Override
    public @Nullable WidgetPresentation getPresentation() {
        return this;
    }

    @Override
    public void install(@NotNull StatusBar statusBar) {
        this.statusBar = statusBar;
        ticker = AppExecutorUtil.getAppScheduledExecutorService()
                .scheduleWithFixedDelay(this::refreshIfChanged, 1, 1, TimeUnit.MINUTES);
    }

    private void refreshIfChanged() {
        if (project.isDisposed() || statusBar == null) return;
        if (!computeText().equals(lastText)) {
            ApplicationManager.getApplication().invokeLater(() -> {
                if (!project.isDisposed() && statusBar != null) statusBar.updateWidget(ID);
            });
        }
    }

    private String computeText() {
        HijriSettings.Data s = HijriSettings.get();
        return HijriCore.statusText(s.statusBarFormat, HijriCore.today(HijriSettings.getInstance().dayOffset()), s.digits);
    }

    @Override
    public @NotNull String getText() {
        lastText = computeText();
        return lastText;
    }

    @Override
    public float getAlignment() {
        return Component.CENTER_ALIGNMENT;
    }

    @Override
    public @Nullable String getTooltipText() {
        return HijriUi.tooltip();
    }

    @Override
    public @Nullable Consumer<MouseEvent> getClickConsumer() {
        return event -> {
            HijriSettings.Data s = HijriSettings.get();
            if ("insert".equals(s.statusBarClick)) {
                HijriUi.insertOrCopy(project, null, HijriUi.todayText(s.defaultFormat));
            } else if ("copy".equals(s.statusBarClick)) {
                HijriUi.copy(project, HijriUi.todayText(s.defaultFormat));
            } else {
                Component component = event.getComponent();
                ListPopup popup = HijriUi.createPopup(project, null, DataManager.getInstance().getDataContext(component));
                HijriUi.showAbove(popup, component);
            }
        };
    }

    @Override
    public void dispose() {
        if (ticker != null) ticker.cancel(false);
        statusBar = null;
    }
}
