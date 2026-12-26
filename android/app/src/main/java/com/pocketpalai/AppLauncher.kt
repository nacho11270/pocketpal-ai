package com.pocketpal

import android.content.Intent
import com.facebook.react.ReactPackage
import com.facebook.react.bridge.NativeModule
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.uimanager.ViewManager
import java.text.Normalizer

class AppLauncherModule(context: ReactApplicationContext) :
    ReactContextBaseJavaModule(context) {

  override fun getName() = "AppLauncher"

  private fun clean(text: String) =
      Normalizer.normalize(text, Normalizer.Form.NFD)
          .lowercase()
          .filter { it.isLetterOrDigit() }

  private fun launcherIntent() =
      Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

  @ReactMethod
  fun open(name: String, exactOnly: Boolean, promise: Promise) {
    try {
      val pm = reactApplicationContext.packageManager
      val wanted = clean(name)
      val apps = pm.queryIntentActivities(launcherIntent(), 0)
          .map { Pair(it.loadLabel(pm).toString(), it.activityInfo) }
      var found = apps.filter { clean(it.first) == wanted }
      if (found.isEmpty() && !exactOnly && wanted.isNotEmpty()) {
        found = apps.filter { clean(it.first).contains(wanted) }
      }
      when {
        found.isEmpty() -> promise.resolve("none")
        found.size > 1 ->
            promise.resolve("many:" + found.joinToString(", ") { it.first })
        else -> {
          val info = found[0].second
          reactApplicationContext.startActivity(
              launcherIntent()
                  .setClassName(info.packageName, info.name)
                  .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
          promise.resolve("ok:" + found[0].first)
        }
      }
    } catch (e: Exception) {
      promise.reject("open_failed", e)
    }
  }
}

class AppLauncherPackage : ReactPackage {
  override fun createNativeModules(
      reactContext: ReactApplicationContext
  ): List<NativeModule> = listOf(AppLauncherModule(reactContext))

  override fun createViewManagers(
      reactContext: ReactApplicationContext
  ): List<ViewManager<*, *>> = emptyList()
}
