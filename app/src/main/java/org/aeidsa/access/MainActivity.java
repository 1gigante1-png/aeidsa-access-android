package org.aeidsa.access;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int LOCATION_REQUEST = 41;
    private static final int MICROPHONE_REQUEST = 42;
    private static final int VOICE_RESULT = 43;
    private WebView webView;
    private GeolocationPermissions.Callback pendingGeoCallback;
    private String pendingGeoOrigin;
    private String pendingVoiceLanguage = "es-ES";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setGeolocationEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webView.addJavascriptInterface(new VoiceBridge(), "AEIDSA");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onGeolocationPermissionsShowPrompt(String origin,
                    GeolocationPermissions.Callback callback) {
                requestLocationForWeb(origin, callback);
            }
        });
        setContentView(webView);
        if (state == null || webView.restoreState(state) == null)
            webView.loadUrl("file:///android_asset/index.html");
    }

    private class VoiceBridge {
        @JavascriptInterface public void startVoiceRecognition(String language) {
            runOnUiThread(() -> {
                pendingVoiceLanguage = (language == null || language.trim().isEmpty())
                        ? "es-ES" : language;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                        && checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MICROPHONE_REQUEST);
                } else launchVoiceRecognition();
            });
        }
    }

    private void launchVoiceRecognition() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, pendingVoiceLanguage);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, pendingVoiceLanguage);
            intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false);
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla para dictar tu búsqueda o consulta");
            startActivityForResult(intent, VOICE_RESULT);
        } catch (Exception e) {
            sendVoiceError("No hay un servicio de reconocimiento de voz disponible en este dispositivo.");
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != VOICE_RESULT) return;
        if (resultCode == RESULT_OK && data != null) {
            ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (matches != null && !matches.isEmpty()) {
                String spoken = matches.get(0);
                webView.evaluateJavascript("window.onNativeVoiceResult(" +
                        org.json.JSONObject.quote(spoken) + ")", null);
                return;
            }
        }
        sendVoiceError("No se ha reconocido ninguna frase. Puedes intentarlo de nuevo.");
    }

    private void sendVoiceError(String message) {
        if (webView != null) webView.evaluateJavascript(
                "document.getElementById('status').textContent=" +
                org.json.JSONObject.quote(message), null);
    }

    private void requestLocationForWeb(String origin, GeolocationPermissions.Callback callback) {
        if (hasLocationPermission()) { callback.invoke(origin, true, false); return; }
        pendingGeoOrigin = origin;
        pendingGeoCallback = callback;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(new String[] { Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION }, LOCATION_REQUEST);
        } else { callback.invoke(origin, false, false); clearPendingLocationRequest(); }
    }

    private boolean hasLocationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true;
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST && pendingGeoCallback != null) {
            boolean granted = hasLocationPermission();
            pendingGeoCallback.invoke(pendingGeoOrigin, granted, false);
            clearPendingLocationRequest();
            if (!granted) Toast.makeText(this, "Ubicación no autorizada. Puedes activarla en Ajustes.",
                    Toast.LENGTH_LONG).show();
        } else if (requestCode == MICROPHONE_REQUEST) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                    || checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
                launchVoiceRecognition();
            else sendVoiceError("Permiso de micrófono denegado. Puedes dictar con el teclado de Android.");
        }
    }

    private void clearPendingLocationRequest() { pendingGeoCallback = null; pendingGeoOrigin = null; }
    @Override protected void onSaveInstanceState(Bundle outState) {
        if (webView != null) webView.saveState(outState);
        super.onSaveInstanceState(outState);
    }
    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed();
    }
    @Override protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading(); webView.removeJavascriptInterface("AEIDSA");
            webView.setWebChromeClient(null); webView.setWebViewClient(null);
            webView.destroy(); webView = null;
        }
        super.onDestroy();
    }
}