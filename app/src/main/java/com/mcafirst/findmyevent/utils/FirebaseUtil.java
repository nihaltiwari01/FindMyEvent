package com.mcafirst.findmyevent.utils;

import android.content.Context;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;

public class FirebaseUtil {
    private static FirebaseAuth auth;
    private static FirebaseDatabase db;
    private static FirebaseStorage storage;

    public static void init(Context ctx) {
        FirebaseApp.initializeApp(ctx);
        auth = FirebaseAuth.getInstance();
        db = FirebaseDatabase.getInstance();
        storage = FirebaseStorage.getInstance();
    }

    public static FirebaseAuth getAuth() { return auth; }
    public static FirebaseDatabase getDb() { return db; }
    public static FirebaseStorage getStorage() { return storage; }
}
