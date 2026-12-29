package com.mythic3011.itp4501_assignment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowMediaPlayer;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class SettingsLifecycleTest {
    private Context context;
    private SharedPreferences preferences;

    @Before public void setup() {
        context = RuntimeEnvironment.getApplication();
        preferences = PreferenceManager.getDefaultSharedPreferences(context);
        preferences.edit().clear().commit();
        ShadowMediaPlayer.setMediaInfoProvider(source -> new ShadowMediaPlayer.MediaInfo());
    }

    @Test public void coldStartReadsDefaultsWithoutWritingPreferences() {
        Context localized = AppSettings.localizedContext(context);
        assertTrue(AppSettings.audioEnabled(localized));
        assertTrue(AppSettings.vibrationEnabled(localized));
        assertTrue(AppSettings.notificationsEnabled(localized));
        assertTrue(preferences.getAll().isEmpty());
    }

    @Test public void preferenceControlsUseTheSameKeysAsTheRuntime() {
        preferences.edit().putBoolean(context.getString(R.string.preference_sound), false)
                .putBoolean(context.getString(R.string.preference_vibration), false)
                .putBoolean(context.getString(R.string.preference_notifications), false).commit();
        assertFalse(AppSettings.audioEnabled(context));
        assertFalse(AppSettings.vibrationEnabled(context));
        assertFalse(AppSettings.notificationsEnabled(context));
    }

    @Test public void localeAndNightModeComeFromPersistedSettings() {
        preferences.edit().putString(context.getString(R.string.preference_language), "zh-TW")
                .putString(context.getString(R.string.preference_theme), "dark").commit();
        assertEquals("zh-TW", AppSettings.localizedContext(context).getResources()
                .getConfiguration().getLocales().get(0).toLanguageTag());
        try (ActivityController<TestActivity> activity = Robolectric.buildActivity(TestActivity.class)) {
            activity.setup();
            assertEquals(AppCompatDelegate.MODE_NIGHT_YES, activity.get().getDelegate().getLocalNightMode());
        }
    }

    @Test public void backgroundMusicCanResumeAfterActivityPause() {
        List<ShadowMediaPlayer> players = new ArrayList<>();
        ShadowMediaPlayer.setCreateListener((player, shadow) -> players.add(shadow));
        try (ActivityController<TestActivity> activity = Robolectric.buildActivity(TestActivity.class)) {
            activity.setup();
            assertEquals(1, players.size());
            players.get(0).setInvalidStateBehavior(ShadowMediaPlayer.InvalidStateBehavior.ASSERT);
            activity.pause().stop().start().resume();
            // Previously this sequence called start() on a released MediaPlayer.
            activity.get().music.setPaused(true);
            activity.get().music.setPaused(false);
            assertEquals(ShadowMediaPlayer.State.STARTED, players.get(0).getState());
        }
        assertEquals(ShadowMediaPlayer.State.END, players.get(0).getState());
    }

    public static class TestActivity extends BaseActivity {
        BackgroundMusic music;
        @Override protected void onCreate(Bundle state) {
            super.onCreate(state);
            music = new BackgroundMusic(this, R.raw.song_about, 0.3f);
        }
    }
}
