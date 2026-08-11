package com.uvijekzedni.app

import android.app.Application
import com.google.firebase.FirebaseApp

class UvijekZedniApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
