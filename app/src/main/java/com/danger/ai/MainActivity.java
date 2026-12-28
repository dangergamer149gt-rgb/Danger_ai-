package com.danger.ai;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.camera2.CameraManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends Activity {
    TextView screen;
    EditText keyBox;
    TextToSpeech tts;
    SpeechRecognizer mic;
    SharedPreferences prefs;
    Map<String, String> apps = new HashMap<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("danger", MODE_PRIVATE);
        apps.put("instagram", "com.instagram.android");
        apps.put("insta", "com.instagram.android");
        apps.put("whatsapp", "com.whatsapp");
        apps.put("youtube", "com.google.android.youtube");
        apps.put("facebook", "com.facebook.katana");
        apps.put("telegram", "org.telegram.messenger");
        apps.put("snapchat", "com.snapchat.android");
        apps.put("chrome", "com.android.chrome");
        apps.put("play store", "com.android.vending");
        apps.put("camera", "com.android.camera2");
        apps.put("gallery", "com.google.android.apps.photos");
        apps.put("settings", "com.android.settings");
        apps.put("free fire", "com.dts.freefiremax");
        apps.put("bgmi", "com.pubg.imobile");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 40, 40, 40);

        TextView title = new TextView(this);
        title.setText("DANGER AI");
        title.setTextSize(32);
        root.addView(title);

        screen = new TextView(this);
        screen.setText("Hello sir, gola dabao aur bolo");
        screen.setTextSize(18);
        root.addView(screen);

        keyBox = new EditText(this);
        keyBox.setHint("Gemini API key yaha dalo");
        keyBox.setText(prefs.getString("key", ""));
        root.addView(keyBox);

        Button save = new Button(this);
        save.setText("Key Save Karo");
        save.setOnClickListener(v -> {
            prefs.edit().putString("key", keyBox.getText().toString().trim()).apply();
            bolo("Key save ho gayi sir");
        });
        root.addView(save);

        Button gola = new Button(this);
        gola.setText("🎤 BOLO");
        gola.setTextSize(24);
        gola.setOnClickListener(v -> suno());
        root.addView(gola);

        setContentView(root);
        requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 1);
        tts = new TextToSpeech(this, s -> tts.setLanguage(new Locale("hi", "IN")));
    }

    void bolo(String t) {
        runOnUiThread(() -> screen.setText("Danger: " + t));
        if (tts != null) tts.speak(t, TextToSpeech.QUEUE_FLUSH, null, "d");
    }

    void suno() {
        screen.setText("Sun raha hu sir...");
        if (mic != null) mic.destroy();
        mic = SpeechRecognizer.createSpeechRecognizer(this);
        mic.setRecognitionListener(new RecognitionListener() {
            public void onResults(Bundle r) {
                ArrayList<String> list = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) samjho(list.get(0).toLowerCase());
            }
            public void onError(int e) { bolo("Sunai nahi diya sir, phir bolo"); }
            public void onReadyForSpeech(Bundle p) {}
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float v) {}
            public void onBufferReceived(byte[] buf) {}
            public void onEndOfSpeech() {}
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        mic.startListening(i);
    }

    void samjho(String baat) {
        screen.setText("Tumne bola: " + baat);
        for (Map.Entry<String, String> e : apps.entrySet()) {
            if (baat.contains(e.getKey()) && (baat.contains("kholo") || baat.contains("open"))) {
                bolo(e.getKey() + " khol raha hun sir");
                Intent launch = getPackageManager().getLaunchIntentForPackage(e.getValue());
                if (launch != null) startActivity(launch);
                else bolo("Sir, ye app nahi mila");
                return;
            }
        }
        if (baat.contains("time") || baat.contains("baje")) {
            bolo("Abhi time hai " + new SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(new Date()));
        } else if (baat.contains("torch")) {
            boolean on = !(baat.contains("band") || baat.contains("off"));
            try {
                CameraManager cm = (CameraManager) getSystemService(CAMERA_SERVICE);
                cm.setTorchMode(cm.getCameraIdList()[0], on);
                bolo(on ? "Torch on kar di sir" : "Torch band kar di sir");
            } catch (Exception ex) { bolo("Torch nahi chali sir"); }
        } else if (baat.contains("hello") || baat.contains("hi")) {
            bolo("Hello sir, kaise hain aap");
        } else {
            dimaag(baat);
        }
    }

    void dimaag(String sawal) {
        String key = prefs.getString("key", "");
        if (key.isEmpty()) { bolo("Sir, pehle upar Gemini key dalke save karo"); return; }
        screen.setText("Soch raha hu...");
        new Thread(() -> {
            try {
                JSONObject part = new JSONObject().put("text",
                    "Tu Danger AI hai. Sir bolke Hindi Roman me 1-2 chhoti line me jawab de: " + sawal);
                JSONObject content = new JSONObject().put("parts", new JSONArray().put(part));
                JSONObject body = new JSONObject().put("contents", new JSONArray().put(content));
                URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.6-flash:generateContent");
                HttpURLConnection c = (HttpURLConnection) url.openConnection();
                c.setRequestMethod("POST");
                c.setRequestProperty("Content-Type", "application/json");
                c.setRequestProperty("x-goog-api-key", key);
                c.setConnectTimeout(30000);
                c.setReadTimeout(60000);
                c.setDoOutput(true);
                OutputStream os = c.getOutputStream();
                os.write(body.toString().getBytes("UTF-8"));
                os.close();
                BufferedReader br = new BufferedReader(new InputStreamReader(
                    c.getResponseCode() == 200 ? c.getInputStream() : c.getErrorStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                if (c.getResponseCode() != 200) { bolo("Sir, Google ne mana kiya, code " + c.getResponseCode()); return; }
                String jawab = new JSONObject(sb.toString())
                    .getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts")
                    .getJSONObject(0).getString("text");
                bolo(jawab.trim());
            } catch (Exception ex) {
                bolo("Sir, net slow hai, jawab nahi aaya");
            }
        }).start();
    }
}
