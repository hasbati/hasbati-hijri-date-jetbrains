package com.hasbati.hijri;

import com.intellij.openapi.options.Configurable;
import com.intellij.util.ui.FormBuilder;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.util.Objects;

public final class HijriSettingsConfigurable implements Configurable {

    private record Option(String value, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    private JComboBox<Option> language;
    private JComboBox<Option> digits;
    private JComboBox<Option> defaultFormat;
    private JSpinner dayOffset;
    private JComboBox<Option> statusBarFormat;
    private JComboBox<Option> statusBarClick;
    private JCheckBox ramadanCountdown;
    private JComboBox<Option> convertFormat;
    private JComboBox<Option> convertMode;

    @Override
    public @Nls String getDisplayName() {
        return "Hasbati Hijri Date";
    }

    private static JComboBox<Option> combo(Option... options) {
        return new JComboBox<>(options);
    }

    private static String value(JComboBox<Option> box) {
        Option o = (Option) box.getSelectedItem();
        return o == null ? null : o.value();
    }

    private static void select(JComboBox<Option> box, String value) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).value().equals(value)) {
                box.setSelectedIndex(i);
                return;
            }
        }
        box.setSelectedIndex(0);
    }

    @Override
    public @Nullable JComponent createComponent() {
        language = combo(new Option("en", "English"), new Option("ar", "العربية"));
        digits = combo(new Option("latin", "Latin: 28 جمادى الآخرة 1448 هـ"), new Option("arabic", "Arabic-Indic: ٢٨ جمادى الآخرة ١٤٤٨ هـ"));
        defaultFormat = combo(
                new Option("hijriFull", "الثلاثاء، 28 جمادى الآخرة 1448 هـ"),
                new Option("hijriLong", "28 جمادى الآخرة 1448 هـ"),
                new Option("hijriNumeric", "1448-06-28"),
                new Option("hijriSlash", "28/06/1448 هـ"),
                new Option("hijriWithGregorian", "الثلاثاء، 28 جمادى الآخرة 1448 هـ — الموافق 8 ديسمبر 2026 م"),
                new Option("hijriEnglish", "Tuesday, 28 Jumada II 1448 AH"));
        dayOffset = new JSpinner(new SpinnerNumberModel(0, -2, 2, 1));
        statusBarFormat = combo(
                new Option("dayMonthYear", "28 جمادى الآخرة 1448 هـ"),
                new Option("full", "الثلاثاء، 28 جمادى الآخرة 1448 هـ"),
                new Option("dayMonth", "28 جمادى الآخرة"),
                new Option("numeric", "1448-06-28"));
        statusBarClick = combo(
                new Option("menu", "Open the format menu"),
                new Option("insert", "Insert today's date (default format)"),
                new Option("copy", "Copy today's date (default format)"));
        ramadanCountdown = new JCheckBox("Show the Ramadan countdown in the status bar tooltip");
        convertFormat = combo(
                new Option("numericWithText", "1448-06-28 (الثلاثاء، 28 جمادى الآخرة 1448 هـ)"),
                new Option("numeric", "1448-06-28"),
                new Option("text", "الثلاثاء، 28 جمادى الآخرة 1448 هـ"));
        convertMode = combo(
                new Option("replace", "Replace the date"),
                new Option("append", "Keep the date and append the result: 2026-12-08 = 1448-06-28"));

        reset();

        return FormBuilder.createFormBuilder()
                .addLabeledComponent("Interface language:", language)
                .addLabeledComponent("Digits:", digits)
                .addLabeledComponent("Default format:", defaultFormat)
                .addLabeledComponent("Moon-sighting offset (days):", dayOffset)
                .addSeparator(8)
                .addLabeledComponent("Status bar format:", statusBarFormat)
                .addLabeledComponent("Status bar click:", statusBarClick)
                .addComponent(ramadanCountdown)
                .addSeparator(8)
                .addLabeledComponent("Convert date output:", convertFormat)
                .addLabeledComponent("Convert date mode:", convertMode)
                .addComponentFillVertically(new JPanel(), 0)
                .getPanel();
    }

    @Override
    public boolean isModified() {
        HijriSettings.Data s = HijriSettings.get();
        return !Objects.equals(value(language), s.language)
                || !Objects.equals(value(digits), s.digits)
                || !Objects.equals(value(defaultFormat), s.defaultFormat)
                || (Integer) dayOffset.getValue() != s.dayOffset
                || !Objects.equals(value(statusBarFormat), s.statusBarFormat)
                || !Objects.equals(value(statusBarClick), s.statusBarClick)
                || ramadanCountdown.isSelected() != s.ramadanCountdown
                || !Objects.equals(value(convertFormat), s.convertFormat)
                || !Objects.equals(value(convertMode), s.convertMode);
    }

    @Override
    public void apply() {
        HijriSettings.Data s = HijriSettings.get();
        s.language = value(language);
        s.digits = value(digits);
        s.defaultFormat = value(defaultFormat);
        s.dayOffset = (Integer) dayOffset.getValue();
        s.statusBarFormat = value(statusBarFormat);
        s.statusBarClick = value(statusBarClick);
        s.ramadanCountdown = ramadanCountdown.isSelected();
        s.convertFormat = value(convertFormat);
        s.convertMode = value(convertMode);
        HijriUi.refreshStatusBars();
    }

    @Override
    public void reset() {
        if (language == null) return;
        HijriSettings.Data s = HijriSettings.get();
        select(language, s.language);
        select(digits, s.digits);
        select(defaultFormat, s.defaultFormat);
        dayOffset.setValue(Math.max(-2, Math.min(2, s.dayOffset)));
        select(statusBarFormat, s.statusBarFormat);
        select(statusBarClick, s.statusBarClick);
        ramadanCountdown.setSelected(s.ramadanCountdown);
        select(convertFormat, s.convertFormat);
        select(convertMode, s.convertMode);
    }

    @Override
    public void disposeUIResources() {
        language = null;
    }
}
