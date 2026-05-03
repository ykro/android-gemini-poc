package com.curso.android.module5.aichef

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.initialize

class AiChefApp : Application() {
  override fun onCreate() {
    super.onCreate()
    Firebase.initialize(this)
    val factory =
      if (BuildConfig.DEBUG) DebugAppCheckProviderFactory.getInstance()
      else PlayIntegrityAppCheckProviderFactory.getInstance()
    Firebase.appCheck.installAppCheckProviderFactory(factory)
  }
}
