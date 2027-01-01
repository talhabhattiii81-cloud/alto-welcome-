package com.talha.welcome;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.webkit.WebView;

public class MainActivity extends Activity {
  private TextToSpeech tts;
  private final Handler h = new Handler();
  private void speak() {
    tts = new TextToSpeech(this, status -> {
      if (status != TextToSpeech.SUCCESS) return;
      tts.setLanguage(java.util.Locale.US);
      tts.setSpeechRate(0.9f);
      h.postDelayed(() -> tts.speak("Welcome to Suzuki Airlines, Captain Talha",
          TextToSpeech.QUEUE_FLUSH, null), 2000);
    });
  }
  private final Runnable goHome = () -> {
    startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    finish();
  };
  @Override protected void onResume() {
    super.onResume();
    h.postDelayed(goHome, 12000);
  }
  @Override protected void onPause() {
    h.removeCallbacks(goHome);
    super.onPause();
  }
  @Override protected void onDestroy() {
    h.removeCallbacksAndMessages(null);
    if (tts != null) tts.shutdown();
    super.onDestroy();
  }
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    WebView w = new WebView(this);
    w.setBackgroundColor(0xFF000000);
    w.loadUrl("file:///android_asset/index.html");
    setContentView(w);
    speak();
    if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)
        && !getPreferences(0).getBoolean("asked", false)) {
      getPreferences(0).edit().putBoolean("asked", true).apply();
      try {
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:" + getPackageName())));
      } catch (Exception e) { }
    }
  }
  @Override public void onWindowFocusChanged(boolean f) {
    super.onWindowFocusChanged(f);
    if (f) getWindow().getDecorView().setSystemUiVisibility(
        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
  }
}
