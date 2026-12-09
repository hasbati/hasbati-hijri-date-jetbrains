# Hasbati Hijri Date — JetBrains plugin

A JetBrains IDE plugin for developers who deal with Hijri dates: payroll and HR systems in the Gulf, Saudi e-government integrations, Islamic finance schedules, or anything planned around Ramadan. It puts the Umm al-Qura date in your status bar and converts dates inside the editor, so you stop switching to a browser tab to look them up.

Runs in IntelliJ IDEA, PyCharm, WebStorm, PhpStorm, GoLand, Rider, CLion, RubyMine, DataGrip and Android Studio, from version 2024.2 onward.

<div dir="rtl">

## ليه الإضافة دي؟

لو شغلك فيه تواريخ هجرية، زي أنظمة الرواتب أو الربط مع الجهات الحكومية أو جداول الأقساط، فأكيد بتحتاج تحوّل تواريخ كتير وانت بتكتب الكود. الإضافة بتخلّي تاريخ اليوم الهجري ظاهر قدامك على طول، وبتحوّل أي تاريخ في الملف بضغطة Alt+Enter من غير ما تسيب البرنامج.

</div>

## Quick start

1. Install **Hasbati Hijri Date** from **Settings → Plugins → Marketplace**. No restart is needed.
2. Look at the bottom-right of the window: today's Hijri date is there.
3. Type or find a date in any file, put the caret on it and press **Alt+Enter**.

## Use cases

**Checking a date in a data file.** A CSV row says `1447-09-01`. Alt+Enter shows `Convert to Gregorian: 2026-02-18 (…)` in the menu, so you can read the answer and press Escape without changing anything.

**Writing test fixtures.** Insert today's date in the shape your code expects: `1448-06-28` for an API payload, `28/06/1448 هـ` for a form value, or the full Arabic form for a UI snapshot.

**Fixing a migration script.** Put a caret on every date, right-click, choose **Convert Date (Gregorian ⇄ Hijri)**, and every date is converted in one undoable step. Set the output to *append* in the settings if you want to keep the original next to the result.

**Planning around Ramadan.** The status bar tooltip counts the days to the next Ramadan, which helps when you schedule releases or freeze periods.

## Settings

Open **Settings → Tools → Hasbati Hijri Date** to choose:

- the interface language (English or Arabic)
- Latin (28) or Arabic-Indic (٢٨) digits
- the default insert format
- a −2 to +2 day offset for local moon sighting
- what the status bar shows and what a click on it does
- how conversions are written: numeric, text, or both, replacing or appending

No shortcut is assigned by default, so nothing clashes with your keymap. Search for "Hijri" under **Settings → Keymap** to add your own.

## FAQ

**Which calendar does it use?** Umm al-Qura, the official calendar of Saudi Arabia, through Java's built-in `HijrahChronology`. It covers 1300–1600 AH (1882–2174 CE).

**My country's date is one day off.** Countries that rely on local moon sighting can differ from Umm al-Qura. Set the offset in the settings.

**Does it send data anywhere?** No. Everything runs locally, and the only network access is when you click a link to Hasbati.com yourself.

**Is there a version for VS Code or Cursor?** Yes: [hasbati/hasbati-hijri-date](https://github.com/hasbati/hasbati-hijri-date).

## Build from source

```bash
./gradlew buildPlugin
```

Every push to `main` is built and checked by GitHub Actions against JetBrains IDEs from 2024.2 to the latest release.

## Related tools on Hasbati.com

- [Gregorian to Hijri converter](https://hasbati.com/gregorian-hijri-converter/?utm_source=github&utm_medium=readme&utm_campaign=hijri_date_jetbrains)
- [Hijri age calculator](https://hasbati.com/age-calculator/?utm_source=github&utm_medium=readme&utm_campaign=hijri_date_jetbrains)
- [Days between two dates](https://hasbati.com/difference-between-two-date/?utm_source=github&utm_medium=readme&utm_campaign=hijri_date_jetbrains)

## License

[MIT](LICENSE) © Hasbati.com
