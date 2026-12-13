package com.bizmanager.app.di;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.bizmanager.app.utils.constants.AppConstants;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

/**
 * Provides application-wide utilities such as Gson and UI-only SharedPreferences.
 */
@Module
@InstallIn(SingletonComponent.class)
public final class AppModule {

    @Provides
    @Singleton
    @NonNull
    public Gson provideGson() {
        return new GsonBuilder().create();
    }

    @Provides
    @Singleton
    @NonNull
    public SharedPreferences provideUiPreferences(@ApplicationContext @NonNull Context context) {
        return context.getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE);
    }
}
