package com.mythic3011.itp4501_assignment;

import android.content.Context;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/** Applies persisted appearance settings before any screen is inflated. */
public abstract class BaseActivity extends AppCompatActivity {
    private String appearance;

    @Override
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(AppSettings.localizedContext(context));
    }

    @Override
    protected void onCreate(Bundle state) {
        AppSettings.applyTheme(this);
        super.onCreate(state);
        appearance = AppSettings.appearanceToken(this);
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (!appearance.equals(AppSettings.appearanceToken(this))) {
            recreate();
        }
    }
}
