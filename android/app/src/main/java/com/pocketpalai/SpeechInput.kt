package com.pocketpal

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import com.facebook.react.ReactPackage
import com.facebook.react.bridge.ActivityEventListener
import com.facebook.react.bridge.NativeModule
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.uimanager.ViewManager

private const val SPEECH_REQUEST = 7421

class SpeechInputModule(context: ReactApplicationContext) :
    ReactContextBaseJavaModule(context), ActivityEventListener {

  private var pending: Promise? = null

  init {
    context.addActivityEventListener(this)
  }

  override fun getName() = "SpeechInput"

  @ReactMethod
  fun listen(language: String, promise: Promise) {
    val activity = reactApplicationContext.currentActivity
    if (activity == null || pending != null) {
      promise.resolve("")
      return
    }
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        .putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
    try {
      pending = promise
      activity.startActivityForResult(intent, SPEECH_REQUEST)
    } catch (e: Exception) {
      pending = null
      promise.reject("speech_unavailable", e)
    }
  }

  override fun onActivityResult(
      activity: Activity,
      requestCode: Int,
      resultCode: Int,
      data: Intent?
  ) {
    if (requestCode != SPEECH_REQUEST) return
    val text = data
        ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        ?.firstOrNull() ?: ""
    pending?.resolve(if (resultCode == Activity.RESULT_OK) text else "")
    pending = null
  }

  override fun onNewIntent(intent: Intent) {}
}

class SpeechInputPackage : ReactPackage {
  override fun createNativeModules(
      reactContext: ReactApplicationContext
  ): List<NativeModule> = listOf(SpeechInputModule(reactContext))

  override fun createViewManagers(
      reactContext: ReactApplicationContext
  ): List<ViewManager<*, *>> = emptyList()
}
