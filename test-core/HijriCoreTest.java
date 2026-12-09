import com.hasbati.hijri.HijriCore;
import com.hasbati.hijri.HijriCore.Parsed;

import java.time.LocalDate;

public class HijriCoreTest {
    private static int passed = 0;

    private static void check(String name, boolean ok, Object detail) {
        if (!ok) throw new AssertionError(name + " → " + detail);
        passed++;
    }

    private static void eq(String name, Object expected, Object actual) {
        check(name, expected == null ? actual == null : expected.equals(actual), "expected [" + expected + "] got [" + actual + "]");
    }

    public static void main(String[] args) {
        LocalDate d = LocalDate.of(2026, 12, 8);

        eq("numeric", "1448-06-28", HijriCore.hijriNumeric(d));
        eq("reverse", d, HijriCore.hijriToGregorian(1448, 6, 28));

        LocalDate start = HijriCore.hijriToGregorian(1300, 1, 1);
        LocalDate end = HijriCore.hijriToGregorian(1600, 12, 29);
        int days = 0;
        for (LocalDate x = start; !x.isAfter(end); x = x.plusDays(1)) {
            int[] p = HijriCore.hijriParts(x);
            LocalDate back = HijriCore.hijriToGregorian(p[0], p[1], p[2]);
            if (!x.equals(back)) throw new AssertionError("round trip " + x);
            days++;
        }
        check("round trip", days > 100000, days);

        eq("full", "الثلاثاء، 28 جمادى الآخرة 1448 هـ", HijriCore.format("hijriFull", d, d, "latin"));
        eq("long", "28 جمادى الآخرة 1448 هـ", HijriCore.format("hijriLong", d, d, "latin"));
        eq("slash", "28/06/1448 هـ", HijriCore.format("hijriSlash", d, d, "latin"));
        eq("slash arabic", "٢٨/٠٦/١٤٤٨ هـ", HijriCore.format("hijriSlash", d, d, "arabic"));
        eq("with gregorian", "الثلاثاء، 28 جمادى الآخرة 1448 هـ — الموافق 8 ديسمبر 2026 م", HijriCore.format("hijriWithGregorian", d, d, "latin"));
        eq("english", "Tuesday, 28 Jumada II 1448 AH", HijriCore.format("hijriEnglish", d, d, "latin"));
        eq("status dayMonth", "28 جمادى الآخرة", HijriCore.statusText("dayMonth", d, "latin"));

        eq("parse iso", d, HijriCore.parse("2026-12-08").date());
        eq("parse dmy", d, HijriCore.parse("08/12/2026").date());
        eq("parse arabic digits", d, HijriCore.parse("١٤٤٨-٠٦-٢٨ هـ").date());
        eq("parse persian", d, HijriCore.parse("۱۴۴۸/۰۶/۲۸").date());
        eq("parse hijri dmy", HijriCore.Calendar.HIJRI, HijriCore.parse("28/6/1448").calendar());
        eq("invalid gregorian", "invalidGregorian", HijriCore.parse("2026-02-30").error());
        eq("invalid hijri", "invalidHijri", HijriCore.parse("1448-13-01").error());
        eq("hijri out of range", "range", HijriCore.parse("1650-01-01").error());
        eq("gregorian out of range", "range", HijriCore.parse("1750-01-01").error());
        eq("not a date", null, HijriCore.parse("1.2.3"));

        Parsed g = HijriCore.parse("2026-12-08");
        Parsed h = HijriCore.parse("1448-06-28");
        eq("convert g", "1448-06-28 (الثلاثاء، 28 جمادى الآخرة 1448 هـ)", HijriCore.conversionText(g, "2026-12-08", "numericWithText", "replace", "latin"));
        eq("convert h", "2026-12-08 (الثلاثاء، 8 ديسمبر 2026 م)", HijriCore.conversionText(h, "1448-06-28", "numericWithText", "replace", "latin"));
        eq("convert append", "1448-06-28 = 2026-12-08", HijriCore.conversionText(h, "1448-06-28", "numeric", "append", "latin"));

        int[] r = HijriCore.findDateAt("due: 2026-12-08 ok", 8);
        check("find date", r != null && r[0] == 5 && r[1] == 15, r);
        check("no date", HijriCore.findDateAt("version 1.2.3", 9) != null && HijriCore.parse("1.2.3") == null, "");

        eq("ramadan days", 62L, HijriCore.daysUntilRamadan(d, 0));
        eq("ramadan year", 1448, HijriCore.ramadanYear(d, 0));
        eq("plural", "يومان", HijriCore.pluralDaysArabic(2));
        check("url", HijriCore.siteUrl("gregorianToHijri", "intention").startsWith("https://hasbati.com/gregorian-hijri-converter/?utm_source=jetbrains"), "");

        System.out.println("All " + passed + " checks passed (" + days + " days round-tripped).");
    }
}
