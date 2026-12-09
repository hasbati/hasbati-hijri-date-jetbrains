package com.hasbati.hijri;

import com.intellij.notification.NotificationType;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Caret;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.popup.ListPopup;
import com.intellij.openapi.util.TextRange;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class HijriActions {

    private HijriActions() {
    }

    private abstract static class Base extends AnAction implements DumbAware {
        @Override
        public @NotNull ActionUpdateThread getActionUpdateThread() {
            return ActionUpdateThread.BGT;
        }
    }

    public static final class InsertMenu extends Base {
        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            Project project = e.getProject();
            Editor editor = e.getData(CommonDataKeys.EDITOR);
            ListPopup popup = HijriUi.createPopup(project, editor, e.getDataContext());
            if (editor != null) {
                popup.showInBestPositionFor(editor);
            } else if (project != null) {
                popup.showCenteredInCurrentWindow(project);
            } else {
                popup.showInBestPositionFor(e.getDataContext());
            }
        }
    }

    public static final class InsertToday extends Base {
        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            HijriUi.insertOrCopy(e.getProject(), e.getData(CommonDataKeys.EDITOR), HijriUi.todayText(HijriSettings.get().defaultFormat));
        }
    }

    public static final class InsertNumeric extends Base {
        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            HijriUi.insertOrCopy(e.getProject(), e.getData(CommonDataKeys.EDITOR), HijriUi.todayText("hijriNumeric"));
        }
    }

    public static final class CopyToday extends Base {
        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            HijriUi.copy(e.getProject(), HijriUi.todayText(HijriSettings.get().defaultFormat));
        }
    }

    public static final class OpenConverter extends Base {
        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            HijriUi.openSite("converter", "action");
        }
    }

    public static final class ConvertDate extends Base {
        @Override
        public void update(@NotNull AnActionEvent e) {
            Editor editor = e.getData(CommonDataKeys.EDITOR);
            e.getPresentation().setEnabledAndVisible(editor != null && editor.getDocument().isWritable() && !editor.isViewer());
        }

        @Override
        public void actionPerformed(@NotNull AnActionEvent e) {
            Project project = e.getProject();
            Editor editor = e.getData(CommonDataKeys.EDITOR);
            if (project == null || editor == null) return;

            HijriSettings.Data settings = HijriSettings.get();
            Document document = editor.getDocument();
            List<int[]> ranges = new ArrayList<>();
            List<String> replacements = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            int skipped = 0;
            String lastError = "format";

            for (Caret caret : editor.getCaretModel().getAllCarets()) {
                int[] range;
                if (caret.hasSelection()) {
                    range = new int[]{caret.getSelectionStart(), caret.getSelectionEnd()};
                } else {
                    range = dateAround(document, caret.getOffset());
                    if (range == null) {
                        skipped++;
                        lastError = "noDate";
                        continue;
                    }
                }
                if (!seen.add(range[0] + ":" + range[1])) continue;

                String original = document.getText(new TextRange(range[0], range[1]));
                HijriCore.Parsed parsed = HijriCore.parse(original);
                if (parsed == null || !parsed.ok()) {
                    skipped++;
                    lastError = parsed == null ? "format" : parsed.error();
                    continue;
                }
                ranges.add(range);
                replacements.add(HijriCore.conversionText(parsed, original, settings.convertFormat, settings.convertMode, settings.digits));
            }

            if (!ranges.isEmpty()) {
                List<Integer> order = new ArrayList<>();
                for (int i = 0; i < ranges.size(); i++) order.add(i);
                order.sort(Comparator.comparingInt((Integer i) -> ranges.get(i)[0]).reversed());
                WriteCommandAction.runWriteCommandAction(project, "Convert Date (Gregorian ⇄ Hijri)", null, () -> {
                    for (int i : order) document.replaceString(ranges.get(i)[0], ranges.get(i)[1], replacements.get(i));
                });
            }

            if (ranges.isEmpty()) {
                HijriUi.notify(project, Msg.get(lastError), NotificationType.WARNING);
            } else if (skipped > 0) {
                HijriUi.notify(project, Msg.get("partial", ranges.size(), skipped), NotificationType.WARNING);
            }
        }
    }

    static int[] dateAround(Document document, int offset) {
        int line = document.getLineNumber(offset);
        int lineStart = document.getLineStartOffset(line);
        int lineEnd = document.getLineEndOffset(line);
        String text = document.getText(new TextRange(lineStart, lineEnd));
        int[] local = HijriCore.findDateAt(text, offset - lineStart);
        return local == null ? null : new int[]{lineStart + local[0], lineStart + local[1]};
    }
}
