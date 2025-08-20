package com.travelapp.kata;

import android.app.Application;

import java.io.File;

public class MySuperApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        File dexOutputDir = this.getCodeCacheDir();
        if(dexOutputDir != null){
            dexOutputDir.setReadOnly();
        }

    }
}
