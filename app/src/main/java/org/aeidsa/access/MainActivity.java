package org.aeidsa.access;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import java.util.Locale;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceError;
import android.view.View;
import android.widget.Toast;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final int LOCATION_REQUEST = 41, MICROPHONE_REQUEST = 42, VOICE_RESULT = 43;
    private WebView webView;
    private TextToSpeech textToSpeech;
    private boolean ttsReady = false;
    private String queuedSpeech = null, queuedSpeechLanguage = "es-ES";
    private GeolocationPermissions.Callback pendingGeoCallback;
    private String pendingGeoOrigin, pendingVoiceLanguage = "es-ES";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        try {
        textToSpeech = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                ttsReady = true;
                if (queuedSpeech != null) {
                    String text = queuedSpeech, language = queuedSpeechLanguage;
                    queuedSpeech = null;
                    speakNative(text, language);
                } else notifyTtsStatus("Voz preparada.");
            } else notifyTtsStatus("No se pudo iniciar el motor de voz de Android.");
        });
        webView = new WebView(this);
        webView.setVisibility(View.VISIBLE);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        // Use WebView's bounded on-disk cache for page resources and saved language preferences.
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        // Keep target=_blank links inside this WebView so the navigation handler can open them.
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setGeolocationEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        if (Build.VERSION.SDK_INT >= 21) s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        if (Build.VERSION.SDK_INT >= 26) s.setSafeBrowsingEnabled(true);
        webView.addJavascriptInterface(new VoiceBridge(), "AEIDSA");
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    view.loadDataWithBaseURL(null, "<html><meta name='viewport' content='width=device-width,initial-scale=1'><body style='font-family:sans-serif;padding:24px;color:#173b56'><h2>AEIDSA ACCESS</h2><p>No se pudo cargar la pantalla. Comprueba la conexión e inténtalo de nuevo.</p><button onclick='location.reload()'>Reintentar</button></body></html>", "text/html", "UTF-8", null);
                }
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return openExternal(request.getUrl());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return openExternal(Uri.parse(url));
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                if (hasLocationPermission()) callback.invoke(origin, true, false);
                else { pendingGeoOrigin = origin; pendingGeoCallback = callback;
                    if (Build.VERSION.SDK_INT >= 23) requestPermissions(new String[]{Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST);
                    else callback.invoke(origin, false, false);
                }
            }
        });
        setContentView(webView);
        if (state == null || webView.restoreState(state) == null) {
            webView.loadUrl("file:///android_asset/index.html");
        }
        } catch (Exception ex) {
            Toast.makeText(this, "No se pudo iniciar AEIDSA ACCESS. Actualiza Android System WebView.", Toast.LENGTH_LONG).show();
            finish();
        }
    }
    private boolean openExternal(Uri uri) {
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        if ("file".equals(scheme) || "about".equals(scheme)) return false;
        if ("http".equals(scheme) || "https".equals(scheme) || "tel".equals(scheme) || "mailto".equals(scheme) || "geo".equals(scheme)) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
            catch (Exception e) { Toast.makeText(this, "No hay una aplicación disponible para abrir este enlace.", Toast.LENGTH_LONG).show(); }
            return true;
        }
        return true;
    }
    private void notifyTtsStatus(String message) {
        if (webView != null) webView.post(() -> webView.evaluateJavascript(
            "if(window.onNativeTtsStatus)window.onNativeTtsStatus(" + org.json.JSONObject.quote(message) + ")", null));
    }
    private void speakNative(String text, String language) {
        if (textToSpeech == null || !ttsReady) {
            queuedSpeech = text; queuedSpeechLanguage = language;
            notifyTtsStatus("Preparando la voz…"); return;
        }
        int result = textToSpeech.setLanguage(Locale.forLanguageTag(language));
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            notifyTtsStatus("La voz " + language + " no está instalada o no es compatible. Instala sus datos en Ajustes de texto a voz de Android."); return;
        }
        textToSpeech.setSpeechRate(1.0f);
        // Flush the previous utterance so language changes never mix two languages.
        android.os.Bundle utteranceParams = new android.os.Bundle();
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, utteranceParams, "aeidsa-" + System.nanoTime());
        notifyTtsStatus("Leyendo en " + language + ".");
    }
    private class VoiceBridge {
        @JavascriptInterface public void speakText(String text, String language) {
            runOnUiThread(() -> { if (text != null && !text.trim().isEmpty()) speakNative(text, language == null ? "es-ES" : language); });
        }
        @JavascriptInterface public void stopSpeech() {
            runOnUiThread(() -> { if (textToSpeech != null) textToSpeech.stop(); queuedSpeech = null; });
        }
        @JavascriptInterface public void startVoiceRecognition(String language) {
            runOnUiThread(() -> { pendingVoiceLanguage = (language == null || language.trim().isEmpty()) ? "es-ES" : language;
                if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MICROPHONE_REQUEST);
                else launchVoiceRecognition();
            });
        }
    }
    private void launchVoiceRecognition() {
        try {
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, pendingVoiceLanguage);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, pendingVoiceLanguage);
            i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla para dictar");
            startActivityForResult(i, VOICE_RESULT);
        } catch (Exception e) { sendVoiceError("No hay reconocimiento de voz disponible."); }
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_RESULT) {
            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> a = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (a != null && !a.isEmpty()) { webView.evaluateJavascript("window.onNativeVoiceResult(" + org.json.JSONObject.quote(a.get(0)) + ")", null); return; }
            }
            sendVoiceError("No se ha reconocido la frase. Inténtalo de nuevo.");
        }
    }
    private void sendVoiceError(String message) { if (webView != null) webView.evaluateJavascript("document.getElementById('homeStatus').textContent=" + org.json.JSONObject.quote(message), null); }
    private boolean hasLocationPermission() { return Build.VERSION.SDK_INT < 23 || checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED; }
    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(code, permissions, grants);
        if (code == LOCATION_REQUEST && pendingGeoCallback != null) { pendingGeoCallback.invoke(pendingGeoOrigin, hasLocationPermission(), false); pendingGeoCallback = null; pendingGeoOrigin = null; }
        else if (code == MICROPHONE_REQUEST) { if (hasPermission(Manifest.permission.RECORD_AUDIO)) launchVoiceRecognition(); else sendVoiceError("Permiso de micrófono denegado."); }
    }
    private boolean hasPermission(String p) { return Build.VERSION.SDK_INT < 23 || checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED; }
    @Override protected void onSaveInstanceState(Bundle out) { if (webView != null) webView.saveState(out); super.onSaveInstanceState(out); }
    @Override public void onBackPressed() { if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed(); }
    @Override protected void onDestroy() {
        if (textToSpeech != null) { textToSpeech.stop(); textToSpeech.shutdown(); textToSpeech = null; }
        if (webView != null) { webView.stopLoading(); webView.removeJavascriptInterface("AEIDSA"); webView.destroy(); webView = null; }
        super.onDestroy();
    }
}