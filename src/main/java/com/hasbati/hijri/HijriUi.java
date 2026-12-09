package com.hasbati.hijri;

import com.intellij.ide.BrowserUtil;
import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.actionSystem.DefaultActionGroup;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.options.ShowSettingsUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.openapi.ui.popup.ListPopup;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.WindowManager;
import com.intellij.ui.awt.RelativePoint;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.Component;
import java.awt.Point;
import java.awt.datatransfer.StringSelection;
import java.time.LocalDate;

final class HijriUi {

    static final String NOTIFICATION_GROUP = "Hasbati Hijri Date";

    private HijriUi() {
    }

    static String todayText(String formatId) {
        HijriSettings.Data s = HijriSettings.get();
        return HijriCore.todayText(formatId, HijriSettings.getInstance().dayOffset(), s.digits);
    }

    static @Nullable Editor resolveEditor(@Nullable Project project, @Nullable Editor editor) {
        if (editor != null) return editor;
        if (project == null || project.isDisposed()) return null;
        return FileEditorManager.getInstance(project).getSelectedTextEditor();
    }

    static void insertOrCopy(@Nullable Project project, @Nullable Editor editor, @NotNull String text) {
        Editor target = resolveEditor(project, editor);
        if (project != null && target != null && !target.isViewer() && target.getDocument().isWritable()) {
            WriteCommandAction.runWriteCommandAction(project, "Insert Hijri Date", null, () ->
                    target.getCaretModel().runForEachCaret(caret -> {
                        int start = caret.getSelectionStart();
                        int end = caret.getSelectionEnd();
                        target.getDocument().replaceString(start, end, text);
                        caret.removeSelection();
                        caret.moveToOffset(start + text.length());
                    }));
            return;
        }
        CopyPasteManager.getInstance().setContents(new StringSelection(text));
        notify(project, Msg.get("copiedNoEditor", text), NotificationType.INFORMATION);
    }

    static void copy(@Nullable Project project, @NotNull String text) {
        CopyPasteManager.getInstance().setContents(new StringSelection(text));
        StatusBar.Info.set(Msg.get("copied", text), project, null);
    }

    static void notify(@Nullable Project project, @NotNull String content, @NotNull NotificationType type) {
        NotificationGroupManager.getInstance()
                .getNotificationGroup(NOTIFICATION_GROUP)
                .createNotification(content, type)
                .notify(project);
    }

    static void openSite(@NotNull String page, @NotNull String source) {
        BrowserUtil.browse(HijriCore.siteUrl(page, source));
    }

    static void refreshStatusBars() {
        for (Project project : ProjectManager.getInstance().getOpenProjects()) {
            StatusBar bar = WindowManager.getInstance().getStatusBar(project);
            if (bar != null) bar.updateWidget(HijriStatusBarWidget.ID);
        }
    }

    static ListPopup createPopup(@Nullable Project project, @Nullable Editor editor, @NotNull DataContext context) {
        DefaultActionGroup group = new DefaultActionGroup();
        DefaultActionGroup copyGroup = new DefaultActionGroup(Msg.get("copyGroup"), true);
        String defaultFormat = HijriSettings.get().defaultFormat;

        for (String id : HijriCore.FORMAT_IDS) {
            String text = todayText(id);
            String label = text + "   —   " + Msg.get(id);
            AnAction insert = new SimpleAction(label, Msg.get("insertInto"), () -> insertOrCopy(project, editor, text));
            AnAction copy = new SimpleAction(label, Msg.get("copyToClipboard"), () -> copy(project, text));
            if (id.equals(defaultFormat)) {
                group.add(insert, com.intellij.openapi.actionSystem.Constraints.FIRST);
            } else {
                group.add(insert);
            }
            copyGroup.add(copy);
        }

        group.addSeparator();
        group.add(copyGroup);
        group.addSeparator();
        group.add(new SimpleAction(Msg.get("converter"), null, () -> openSite("converter", "popup")));
        group.add(new SimpleAction(Msg.get("age"), null, () -> openSite("age", "popup")));
        group.add(new SimpleAction(Msg.get("difference"), null, () -> openSite("difference", "popup")));
        group.addSeparator();
        group.add(new SimpleAction(Msg.get("settings"), null,
                () -> ShowSettingsUtil.getInstance().showSettingsDialog(project, HijriSettingsConfigurable.class)));

        return JBPopupFactory.getInstance().createActionGroupPopup(
                Msg.get("popupTitle"), group, context, JBPopupFactory.ActionSelectionAid.SPEEDSEARCH, true);
    }

    static void showAbove(@NotNull ListPopup popup, @NotNull Component component) {
        int height = popup.getContent().getPreferredSize().height;
        popup.show(new RelativePoint(component, new Point(0, -height)));
    }

    static String tooltip() {
        HijriSettings.Data s = HijriSettings.get();
        int offset = HijriSettings.getInstance().dayOffset();
        LocalDate gregorian = HijriCore.today(0);
        LocalDate hijri = HijriCore.today(offset);

        StringBuilder html = new StringBuilder("<html><b>")
                .append(HijriCore.hijriText(hijri, s.digits, true)).append("</b><br>")
                .append(Msg.get("gregorian")).append(": ").append(HijriCore.gregorianText(gregorian, s.digits, true));
        if (offset != 0) {
            html.append("<br><i>").append(Msg.get("adjusted", offset > 0 ? "+" + offset : String.valueOf(offset))).append("</i>");
        }
        if (s.ramadanCountdown) {
            long days = HijriCore.daysUntilRamadan(gregorian, offset);
            if (days == 0) {
                int day = HijriCore.hijriParts(hijri)[2];
                html.append("<br>").append(Msg.get("ramadanNow", "arabic".equals(s.digits) ? HijriCore.toArabicDigits(String.valueOf(day)) : day));
            } else if (days > 0) {
                html.append("<br>").append(Msg.get("ramadanIn", Msg.days(days), HijriCore.ramadanYear(gregorian, offset)));
            }
        }
        html.append("<br><br><small>").append(Msg.get("clickHint")).append("</small></html>");
        return html.toString();
    }

    static final class SimpleAction extends AnAction {
        private final Runnable runnable;

        SimpleAction(String text, @Nullable String description, Runnable runnable) {
            super(text, description, null);
            this.runnable = runnable;
        }

        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            runnable.run();
        }

        @Override
        public @NotNull ActionUpdateThread getActionUpdateThread() {
            return ActionUpdateThread.BGT;
        }
    }
}
