package com.mythic3011.itp4501_assignment;

import android.media.MediaPlayer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

/** Owns one player for the activity lifetime and pauses it while backgrounded. */
public final class BackgroundMusic implements DefaultLifecycleObserver {
    public static final float DEFAULT_VOLUME = 1f;
    public static final float QUIET_VOLUME = 0.3f;
    private final AppCompatActivity activity;
    private final int resource;
    private final float volume;
    private MediaPlayer player;
    private boolean paused;

    public BackgroundMusic(AppCompatActivity activity, int resource, float volume) {
        this.activity = activity;
        this.resource = resource;
        this.volume = volume;
        activity.getLifecycle().addObserver(this);
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
        update();
    }

    private void update() {
        boolean play = !paused && AppSettings.audioEnabled(activity)
                && activity.getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED);
        if (play) {
            if (player == null) {
                player = MediaPlayer.create(activity, resource);
                if (player == null) {
                    throw new IllegalStateException("Cannot create background music player");
                }
                player.setLooping(true);
                player.setVolume(volume, volume);
            }
            player.start();
        } else if (player != null && player.isPlaying()) {
            player.pause();
        }
    }

    @Override
    public void onResume(@NonNull LifecycleOwner owner) {
        update();
    }

    @Override
    public void onPause(@NonNull LifecycleOwner owner) {
        if (player != null && player.isPlaying()) {
            player.pause();
        }
    }

    @Override
    public void onDestroy(@NonNull LifecycleOwner owner) {
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
