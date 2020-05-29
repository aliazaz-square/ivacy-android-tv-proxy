package com.ivacy.common;

import android.content.SharedPreferences;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

/**
 * Created by munib on 3/7/17.
 */



public class DefaultPreference {
    @Inject
    SharedPreferences preferences;

    public DefaultPreference(@NonNull SharedPreferences preferences) {
        this.preferences = preferences;
    }

    @Nullable
    public String getString(@NotNull String key,@Nullable String defaultValue) {
        return preferences.getString(key, defaultValue);
    }

    public int getInt(@NotNull String key,int defaultValue) {
        return preferences.getInt(key, defaultValue);
    }

    public boolean getBoolean(@NotNull String key,boolean defaultValue) {
        return preferences.getBoolean(key, defaultValue);
    }

    public boolean isSet(@NotNull String key) {
        return preferences.contains(key);
    }

    public void setBoolean(@NotNull String key,@Nullable boolean value) {
        preferences.edit().putBoolean(key, value).apply();
    }

    public void setInt(@NotNull String key,@Nullable int value) {
        preferences.edit().putInt(key, value).apply();
    }

    public void setString(@NotNull String key,@Nullable String value) {
        preferences.edit().putString(key, value).apply();
    }

    public void delete(@NotNull String key) {
        preferences.edit().remove(key).apply();
    }

}