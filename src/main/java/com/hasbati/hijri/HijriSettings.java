package com.hasbati.hijri;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;

@Service(Service.Level.APP)
@State(name = "HasbatiHijriDateSettings", storages = @Storage("hasbati-hijri-date.xml"))
public final class HijriSettings implements PersistentStateComponent<HijriSettings.Data> {

    public static final class Data {
        public String language = "en";
        public String digits = "latin";
        public String defaultFormat = "hijriFull";
        public int dayOffset = 0;
        public String statusBarFormat = "dayMonthYear";
        public String statusBarClick = "menu";
        public boolean ramadanCountdown = true;
        public String convertFormat = "numericWithText";
        public String convertMode = "replace";
    }

    private Data data = new Data();

    public static HijriSettings getInstance() {
        return ApplicationManager.getApplication().getService(HijriSettings.class);
    }

    public static Data get() {
        return getInstance().data;
    }

    public int dayOffset() {
        return Math.max(-2, Math.min(2, data.dayOffset));
    }

    @Override
    public @NotNull Data getState() {
        return data;
    }

    @Override
    public void loadState(@NotNull Data state) {
        data = state;
    }
}
