package com.hasbati.hijri;

import java.util.Map;

public final class Msg {

    private static final Map<String, String> EN = Map.ofEntries(
            Map.entry("popupTitle", "Today's Hijri date (Umm al-Qura)"),
            Map.entry("copyGroup", "Copy"),
            Map.entry("insertInto", "Insert into the editor"),
            Map.entry("copyToClipboard", "Copy to the clipboard"),
            Map.entry("converter", "Hijri ⇄ Gregorian date converter (Hasbati.com)"),
            Map.entry("age", "Age calculator (Hasbati.com)"),
            Map.entry("difference", "Difference between two dates (Hasbati.com)"),
            Map.entry("settings", "Settings…"),
            Map.entry("copied", "Copied: {0}"),
            Map.entry("copiedNoEditor", "No editable file is open — copied to the clipboard: {0}"),
            Map.entry("format", "Select a date such as 2026-12-08, 08/12/2026 or 1448-06-28."),
            Map.entry("noDate", "No date found at the caret. Select a date such as 2026-12-08 or 1448-06-28."),
            Map.entry("invalidGregorian", "This Gregorian date does not exist."),
            Map.entry("invalidHijri", "This Hijri date does not exist in the Umm al-Qura calendar."),
            Map.entry("range", "Supported years: Gregorian 1882–2174, Hijri 1300–1600."),
            Map.entry("partial", "Converted {0} date(s); skipped {1} selection(s) that are not valid dates."),
            Map.entry("gregorian", "Gregorian"),
            Map.entry("adjusted", "Adjusted by {0} day(s) in settings"),
            Map.entry("ramadanIn", "{0} until Ramadan {1} AH"),
            Map.entry("ramadanNow", "Ramadan Mubarak — day {0} of Ramadan"),
            Map.entry("clickHint", "Click to insert or copy the date"),
            Map.entry("toHijri", "Convert to Hijri: {0}"),
            Map.entry("toGregorian", "Convert to Gregorian: {0}"),
            Map.entry("hijriFull", "Hijri — full (Arabic)"),
            Map.entry("hijriLong", "Hijri — day month year"),
            Map.entry("hijriNumeric", "Hijri — YYYY-MM-DD"),
            Map.entry("hijriSlash", "Hijri — DD/MM/YYYY"),
            Map.entry("hijriWithGregorian", "Hijri with Gregorian"),
            Map.entry("hijriEnglish", "Hijri — English")
    );

    private static final Map<String, String> AR = Map.ofEntries(
            Map.entry("popupTitle", "تاريخ اليوم الهجري (أم القرى)"),
            Map.entry("copyGroup", "نسخ"),
            Map.entry("insertInto", "إدراج في المحرر"),
            Map.entry("copyToClipboard", "نسخ إلى الحافظة"),
            Map.entry("converter", "محول التاريخ الهجري والميلادي (حاسبتي)"),
            Map.entry("age", "حساب العمر بالهجري والميلادي (حاسبتي)"),
            Map.entry("difference", "حساب الفرق بين تاريخين (حاسبتي)"),
            Map.entry("settings", "الإعدادات…"),
            Map.entry("copied", "تم النسخ: {0}"),
            Map.entry("copiedNoEditor", "لا يوجد ملف قابل للتعديل — تم النسخ إلى الحافظة: {0}"),
            Map.entry("format", "حدّد تاريخًا مثل 2026-12-08 أو 08/12/2026 أو 1448-06-28."),
            Map.entry("noDate", "لا يوجد تاريخ عند المؤشر. حدّد تاريخًا مثل 2026-12-08 أو 1448-06-28."),
            Map.entry("invalidGregorian", "هذا التاريخ الميلادي غير موجود."),
            Map.entry("invalidHijri", "هذا التاريخ الهجري غير موجود في تقويم أم القرى."),
            Map.entry("range", "السنوات المدعومة: الميلادي 1882–2174، الهجري 1300–1600."),
            Map.entry("partial", "تم تحويل {0} تاريخ، وتم تخطي {1} تحديد لا يحتوي على تاريخ صالح."),
            Map.entry("gregorian", "الميلادي"),
            Map.entry("adjusted", "معدّل بمقدار {0} يوم من الإعدادات"),
            Map.entry("ramadanIn", "باقي {0} على رمضان {1} هـ"),
            Map.entry("ramadanNow", "رمضان كريم — اليوم {0} من رمضان"),
            Map.entry("clickHint", "اضغط لإدراج التاريخ أو نسخه"),
            Map.entry("toHijri", "تحويل إلى هجري: {0}"),
            Map.entry("toGregorian", "تحويل إلى ميلادي: {0}"),
            Map.entry("hijriFull", "هجري — كامل باليوم"),
            Map.entry("hijriLong", "هجري — يوم شهر سنة"),
            Map.entry("hijriNumeric", "هجري — YYYY-MM-DD"),
            Map.entry("hijriSlash", "هجري — يوم/شهر/سنة"),
            Map.entry("hijriWithGregorian", "هجري مع الميلادي"),
            Map.entry("hijriEnglish", "هجري — بالإنجليزية")
    );

    private Msg() {
    }

    public static boolean arabic() {
        return "ar".equals(HijriSettings.get().language);
    }

    public static String get(String key, Object... args) {
        String template = (arabic() ? AR : EN).getOrDefault(key, EN.getOrDefault(key, key));
        for (int i = 0; i < args.length; i++) {
            template = template.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return template;
    }

    public static String days(long n) {
        return arabic() ? HijriCore.pluralDaysArabic(n) : n + (n == 1 ? " day" : " days");
    }
}
