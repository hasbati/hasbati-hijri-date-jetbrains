package com.hasbati.hijri;

import com.intellij.codeInsight.intention.IntentionAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.SelectionModel;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

public final class ConvertDateIntention implements IntentionAction, DumbAware {

    private String text = "Convert date (Gregorian ⇄ Hijri)";

    @Override
    public @NotNull String getText() {
        return text;
    }

    @Override
    public @NotNull String getFamilyName() {
        return "Convert date (Gregorian ⇄ Hijri)";
    }

    private static int[] targetRange(Editor editor) {
        SelectionModel selection = editor.getSelectionModel();
        if (selection.hasSelection()) return new int[]{selection.getSelectionStart(), selection.getSelectionEnd()};
        return HijriActions.dateAround(editor.getDocument(), editor.getCaretModel().getOffset());
    }

    @Override
    public boolean isAvailable(@NotNull Project project, Editor editor, PsiFile file) {
        if (editor == null || !editor.getDocument().isWritable()) return false;
        int[] range = targetRange(editor);
        if (range == null || range[1] - range[0] > 40) return false;
        HijriCore.Parsed parsed = HijriCore.parse(editor.getDocument().getText(new TextRange(range[0], range[1])));
        if (parsed == null || !parsed.ok()) return false;
        HijriSettings.Data s = HijriSettings.get();
        String result = HijriCore.converted(parsed, "numericWithText", s.digits);
        text = Msg.get(parsed.calendar() == HijriCore.Calendar.GREGORIAN ? "toHijri" : "toGregorian", result);
        return true;
    }

    @Override
    public void invoke(@NotNull Project project, Editor editor, PsiFile file) {
        if (editor == null) return;
        int[] range = targetRange(editor);
        if (range == null) return;
        Document document = editor.getDocument();
        String original = document.getText(new TextRange(range[0], range[1]));
        HijriCore.Parsed parsed = HijriCore.parse(original);
        if (parsed == null || !parsed.ok()) return;
        HijriSettings.Data s = HijriSettings.get();
        document.replaceString(range[0], range[1], HijriCore.conversionText(parsed, original, s.convertFormat, s.convertMode, s.digits));
    }

    @Override
    public boolean startInWriteAction() {
        return true;
    }
}
