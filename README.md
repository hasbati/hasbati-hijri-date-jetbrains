# Hasbati Hijri Date for JetBrains IDEs

**Today's Hijri date (Umm al-Qura) in your status bar. Insert it in 6 formats. Convert Gregorian ⇄ Hijri with Alt+Enter.**

Works in IntelliJ IDEA, PyCharm, WebStorm, PhpStorm, GoLand, Rider, CLion, RubyMine, DataGrip, Android Studio and every other JetBrains IDE from 2024.2 onward. Fully offline, no tracking.

Also available for [VS Code, Cursor, Windsurf and VSCodium](https://github.com/hasbati/hasbati-hijri-date).

<div dir="rtl">

## بالعربي

إضافة **حاسبتي للتاريخ الهجري** لبرامج JetBrains: تعرض تاريخ اليوم الهجري حسب **تقويم أم القرى** في شريط الحالة، وتتيح إدراجه بست صيغ، وتحويل أي تاريخ من الميلادي إلى الهجري والعكس بالضغط على Alt+Enter فوق التاريخ. الواجهة متاحة بالعربية من الإعدادات.

</div>

## Features

### Status bar date
Shows today's date, e.g. `28 جمادى الآخرة 1448 هـ`, and refreshes automatically. Hover over it to see the Gregorian date and a **Ramadan countdown**. Click it to open the format menu.

### Insert in 6 formats
Click the status bar date, or use **Edit → Hasbati Hijri Date → Insert Hijri Date…**:

| Format | Example |
|---|---|
| Full (Arabic) | الثلاثاء، 28 جمادى الآخرة 1448 هـ |
| Day month year | 28 جمادى الآخرة 1448 هـ |
| Numeric | 1448-06-28 |
| DD/MM/YYYY | 28/06/1448 هـ |
| Hijri with Gregorian | الثلاثاء، 28 جمادى الآخرة 1448 هـ — الموافق 8 ديسمبر 2026 م |
| English | Tuesday, 28 Jumada II 1448 AH |

The **Copy** submenu copies any format to the clipboard.

### Convert dates with Alt+Enter
Put the caret on a date and press **Alt+Enter**. The menu shows the result before you apply it:

```
2026-12-08   →  1448-06-28 (الثلاثاء، 28 جمادى الآخرة 1448 هـ)
1448-06-28   →  2026-12-08 (الثلاثاء، 8 ديسمبر 2026 م)
```

You can also right-click → **Convert Date (Gregorian ⇄ Hijri)**, which works with multiple carets. Accepted input: `YYYY-MM-DD` or `DD/MM/YYYY` with `-`, `/` or `.`, in Latin, Arabic-Indic (٠-٩) or Persian (۰-۹) digits.

### Settings
**Settings → Tools → Hasbati Hijri Date**: interface language (English or Arabic), digits, default format, moon-sighting offset (±2 days), status bar format and click action, Ramadan countdown, and conversion output.

To assign a keyboard shortcut, open **Settings → Keymap** and search for "Hijri".

## Accuracy

Dates come from the official Umm al-Qura tables built into Java (`HijrahChronology`), covering **1300–1600 AH (1882–2174 CE)**. They match the VS Code extension on every day of that range.

## Building

```bash
./gradlew buildPlugin
```

The plugin ZIP is written to `build/distributions/`. GitHub Actions builds it on every push and attaches it to each GitHub release.

## More date tools

Free online tools on **Hasbati.com — حاسبتي**:

- [Hijri ⇄ Gregorian date converter](https://hasbati.com/date-converter/?utm_source=github&utm_medium=readme&utm_campaign=hijri_date_jetbrains)
- [Age calculator](https://hasbati.com/age-calculator/?utm_source=github&utm_medium=readme&utm_campaign=hijri_date_jetbrains)
- [Difference between two dates](https://hasbati.com/difference-between-two-date/?utm_source=github&utm_medium=readme&utm_campaign=hijri_date_jetbrains)

## License

[MIT](LICENSE) © Hasbati.com
