package com.hasbati.hijri;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.chrono.HijrahChronology;
import java.time.chrono.HijrahDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class HijriCore {

    public static final int HIJRI_MIN_YEAR = 1300;
    public static final int HIJRI_MAX_YEAR = 1600;
    public static final int GREGORIAN_MIN_YEAR = 1882;
    public static final int GREGORIAN_MAX_YEAR = 2174;

    public static final List<String> FORMAT_IDS = List.of(
            "hijriFull", "hijriLong", "hijriNumeric", "hijriSlash", "hijriWithGregorian", "hijriEnglish");

    private static final HijrahChronology UMM_AL_QURA = HijrahChronology.INSTANCE;
    private static final Locale ARABIC = Locale.forLanguageTag("ar");
    private static final String SITE_BASE = "https://hasbati.com";

    private static final DateTimeFormatter HIJRI_FULL =
            DateTimeFormatter.ofPattern("EEEE، d MMMM y G", ARABIC).withChronology(UMM_AL_QURA);
    private static final DateTimeFormatter HIJRI_LONG =
            DateTimeFormatter.ofPattern("d MMMM y G", ARABIC).withChronology(UMM_AL_QURA);
    private static final DateTimeFormatter HIJRI_DAY_MONTH =
            DateTimeFormatter.ofPattern("d MMMM", ARABIC).withChronology(UMM_AL_QURA);
    private static final DateTimeFormatter HIJRI_ENGLISH =
            DateTimeFormatter.ofPattern("EEEE, d MMMM y G", Locale.ENGLISH).withChronology(UMM_AL_QURA);
    private static final DateTimeFormatter GREGORIAN_FULL = DateTimeFormatter.ofPattern("EEEE، d MMMM y", ARABIC);
    private static final DateTimeFormatter GREGORIAN_LONG = DateTimeFormatter.ofPattern("d MMMM y", ARABIC);

    private static final String DIGIT = "[0-9٠-٩۰-۹]";
    public static final Pattern DATE_IN_TEXT =
            Pattern.compile(DIGIT + "{1,4}[-/.]" + DIGIT + "{1,2}[-/.]" + DIGIT + "{1,4}");
    private static final Pattern YMD = Pattern.compile("^(\\d{4})[-/.](\\d{1,2})[-/.](\\d{1,2})$");
    private static final Pattern DMY = Pattern.compile("^(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{4})$");
    private static final Pattern SUFFIX = Pattern.compile("\\s*(هـ|ه|م|AH|A\\.H\\.|CE|AD)\\.?$", Pattern.CASE_INSENSITIVE);

    private HijriCore() {
    }

    public enum Calendar { GREGORIAN, HIJRI }

    public record Parsed(Calendar calendar, LocalDate date, String error) {
        public boolean ok() {
            return error == null;
        }
    }

    public static LocalDate today(int offsetDays) {
        return LocalDate.now().plusDays(offsetDays);
    }

    public static HijrahDate toHijri(LocalDate date) {
        return HijrahDate.from(date);
    }

    public static LocalDate hijriToGregorian(int year, int month, int day) {
        if (year < HIJRI_MIN_YEAR || year > HIJRI_MAX_YEAR) return null;
        try {
            return LocalDate.from(UMM_AL_QURA.date(year, month, day));
        } catch (DateTimeException e) {
            return null;
        }
    }

    public static int[] hijriParts(LocalDate date) {
        HijrahDate h = toHijri(date);
        return new int[]{h.get(ChronoField.YEAR), h.get(ChronoField.MONTH_OF_YEAR), h.get(ChronoField.DAY_OF_MONTH)};
    }

    public static String toArabicDigits(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            sb.append(c >= '0' && c <= '9' ? (char) ('٠' + (c - '0')) : c);
        }
        return sb.toString();
    }

    public static String normalizeDigits(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            if (c >= '٠' && c <= '٩') sb.append((char) ('0' + (c - '٠')));
            else if (c >= '۰' && c <= '۹') sb.append((char) ('0' + (c - '۰')));
            else sb.append(c);
        }
        return sb.toString();
    }

    private static String digits(String s, String digits) {
        return "arabic".equals(digits) ? toArabicDigits(s) : s;
    }

    public static String hijriText(LocalDate date, String digits, boolean withWeekday) {
        HijrahDate h = toHijri(date);
        return digits((withWeekday ? HIJRI_FULL : HIJRI_LONG).format(h), digits);
    }

    public static String gregorianText(LocalDate date, String digits, boolean withWeekday) {
        return digits((withWeekday ? GREGORIAN_FULL : GREGORIAN_LONG).format(date), digits) + " م";
    }

    public static String hijriNumeric(LocalDate date) {
        int[] p = hijriParts(date);
        return String.format(Locale.ROOT, "%d-%02d-%02d", p[0], p[1], p[2]);
    }

    public static String gregorianNumeric(LocalDate date) {
        return date.toString();
    }

    public static String format(String id, LocalDate hijriDay, LocalDate gregorianDay, String digits) {
        switch (id) {
            case "hijriLong":
                return hijriText(hijriDay, digits, false);
            case "hijriNumeric":
                return hijriNumeric(hijriDay);
            case "hijriSlash": {
                int[] p = hijriParts(hijriDay);
                return digits(String.format(Locale.ROOT, "%02d/%02d/%d هـ", p[2], p[1], p[0]), digits);
            }
            case "hijriWithGregorian":
                return hijriText(hijriDay, digits, true) + " — الموافق " + gregorianText(gregorianDay, digits, false);
            case "hijriEnglish":
                return HIJRI_ENGLISH.format(toHijri(hijriDay));
            case "hijriFull":
            default:
                return hijriText(hijriDay, digits, true);
        }
    }

    public static String todayText(String id, int dayOffset, String digits) {
        return format(id, today(dayOffset), today(0), digits);
    }

    public static String statusText(String statusFormat, LocalDate hijriDay, String digits) {
        switch (statusFormat) {
            case "full":
                return hijriText(hijriDay, digits, true);
            case "dayMonth":
                return digits(HIJRI_DAY_MONTH.format(toHijri(hijriDay)), digits);
            case "numeric":
                return hijriNumeric(hijriDay);
            case "dayMonthYear":
            default:
                return hijriText(hijriDay, digits, false);
        }
    }

    public static Parsed parse(String raw) {
        String s = normalizeDigits(raw.trim());
        s = s.replaceAll("^[(\\[]|[)\\]]$", "");
        s = SUFFIX.matcher(s).replaceAll("").trim();

        int y, m, d;
        Matcher match = YMD.matcher(s);
        if (match.matches()) {
            y = Integer.parseInt(match.group(1));
            m = Integer.parseInt(match.group(2));
            d = Integer.parseInt(match.group(3));
        } else if ((match = DMY.matcher(s)).matches()) {
            d = Integer.parseInt(match.group(1));
            m = Integer.parseInt(match.group(2));
            y = Integer.parseInt(match.group(3));
        } else {
            return null;
        }

        if (y >= 1700) {
            LocalDate date;
            try {
                date = LocalDate.of(y, m, d);
            } catch (DateTimeException e) {
                return new Parsed(null, null, "invalidGregorian");
            }
            try {
                toHijri(date);
            } catch (DateTimeException e) {
                return new Parsed(null, null, "range");
            }
            return new Parsed(Calendar.GREGORIAN, date, null);
        }
        if (y >= HIJRI_MIN_YEAR && y <= HIJRI_MAX_YEAR) {
            LocalDate date = hijriToGregorian(y, m, d);
            return date != null ? new Parsed(Calendar.HIJRI, date, null) : new Parsed(null, null, "invalidHijri");
        }
        return new Parsed(null, null, "range");
    }

    public static String converted(Parsed parsed, String convertFormat, String digits) {
        boolean toHijri = parsed.calendar() == Calendar.GREGORIAN;
        String numeric = toHijri ? hijriNumeric(parsed.date()) : gregorianNumeric(parsed.date());
        String text = toHijri ? hijriText(parsed.date(), digits, true) : gregorianText(parsed.date(), digits, true);
        switch (convertFormat) {
            case "numeric":
                return numeric;
            case "text":
                return text;
            default:
                return numeric + " (" + text + ")";
        }
    }

    public static String conversionText(Parsed parsed, String original, String convertFormat, String convertMode, String digits) {
        String converted = converted(parsed, convertFormat, digits);
        return "append".equals(convertMode) ? original.trim() + " = " + converted : converted;
    }

    public static int[] findDateAt(String line, int column) {
        Matcher m = DATE_IN_TEXT.matcher(line);
        while (m.find()) {
            if (column >= m.start() && column <= m.end()) return new int[]{m.start(), m.end()};
            if (m.start() > column) break;
        }
        return null;
    }

    public static long daysUntilRamadan(LocalDate today, int dayOffset) {
        int[] p = hijriParts(today.plusDays(dayOffset));
        if (p[1] == 9) return 0;
        int year = p[1] < 9 ? p[0] : p[0] + 1;
        LocalDate start = hijriToGregorian(year, 9, 1);
        if (start == null) return -1;
        return ChronoUnit.DAYS.between(today, start.minusDays(dayOffset));
    }

    public static int ramadanYear(LocalDate today, int dayOffset) {
        int[] p = hijriParts(today.plusDays(dayOffset));
        return p[1] <= 9 ? p[0] : p[0] + 1;
    }

    public static String pluralDaysArabic(long n) {
        if (n == 1) return "يوم واحد";
        if (n == 2) return "يومان";
        if (n >= 3 && n <= 10) return n + " أيام";
        return n + " يومًا";
    }

    public static String siteUrl(String page, String content) {
        String path;
        switch (page) {
            case "hijriToGregorian": path = "/hijri-gregorian-converter/"; break;
            case "gregorianToHijri": path = "/gregorian-hijri-converter/"; break;
            case "age": path = "/age-calculator/"; break;
            case "difference": path = "/difference-between-two-date/"; break;
            default: path = "/date-converter/";
        }
        return SITE_BASE + path + "?utm_source=jetbrains&utm_medium=plugin&utm_campaign=hijri_date&utm_content=" + content;
    }
}
