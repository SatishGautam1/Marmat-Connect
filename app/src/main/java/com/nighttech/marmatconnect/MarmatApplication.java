package com.nighttech.marmatconnect;

import android.app.Application;

public class MarmatApplication extends Application {

    private static MarmatApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static MarmatApplication getInstance() {
        return instance;
    }
}