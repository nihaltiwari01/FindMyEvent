package com.mcafirst.findmyevent;

import android.app.Application;
import com.mcafirst.findmyevent.utils.FirebaseUtil;

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseUtil.init(this);
    }
}
