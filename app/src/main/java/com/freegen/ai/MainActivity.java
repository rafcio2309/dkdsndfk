package com.freegen.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private EditText promptInput;
    private EditText keyInput;
    private Button imageButton;
    private Button videoButton;
    private Button generateButton;
    private WebView resultView;
    private boolean videoMode = false;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("freegen", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.rgb(12, 12, 14));

        TextView title = new TextView(this);
        title.setText("FreeGen AI");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Generator zdjęć i filmów na Androida");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setPadding(0, 4, 0, 18);
        root.addView(subtitle);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        imageButton = new Button(this);
        imageButton.setText("Zdjęcie");
        videoButton = new Button(this);
        videoButton.setText("Film");
        tabs.addView(imageButton, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        tabs.addView(videoButton, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        root.addView(tabs);

        promptInput = new EditText(this);
        promptInput.setHint("Opisz, co chcesz wygenerować...");
        promptInput.setHintTextColor(Color.GRAY);
        promptInput.setTextColor(Color.WHITE);
        promptInput.setMinLines(4);
        promptInput.setGravity(android.view.Gravity.TOP);
        root.addView(promptInput, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        keyInput = new EditText(this);
        keyInput.setHint("Klucz API Pollinations");
        keyInput.setHintTextColor(Color.GRAY);
        keyInput.setTextColor(Color.WHITE);
        keyInput.setText(prefs.getString("pollinations_key", ""));
        keyInput.setSingleLine(true);
        keyInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        root.addView(keyInput, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView info = new TextView(this);
        info.setText("Aplikacja jest darmowa. Zewnętrzny generator może mieć własne darmowe limity lub kredyty.");
        info.setTextColor(Color.GRAY);
        info.setTextSize(12);
        info.setPadding(0, 8, 0, 8);
        root.addView(info);

        generateButton = new Button(this);
        generateButton.setText("Generuj zdjęcie");
        root.addView(generateButton, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        resultView = new WebView(this);
        WebSettings settings = resultView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        resultView.setWebViewClient(new WebViewClient());
        resultView.setWebChromeClient(new WebChromeClient());
        resultView.setBackgroundColor(Color.BLACK);
        root.addView(resultView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);

        imageButton.setOnClickListener(v -> setMode(false));
        videoButton.setOnClickListener(v -> setMode(true));
        generateButton.setOnClickListener(v -> generate());
        setMode(false);
    }

    private void setMode(boolean video) {
        videoMode = video;
        generateButton.setText(video ? "Generuj film" : "Generuj zdjęcie");
        imageButton.setEnabled(video);
        videoButton.setEnabled(!video);
    }

    private void generate() {
        String prompt = promptInput.getText().toString().trim();
        String key = keyInput.getText().toString().trim();
        if (prompt.isEmpty()) {
            Toast.makeText(this, "Wpisz opis.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (key.isEmpty()) {
            Toast.makeText(this, "Wpisz klucz API Pollinations.", Toast.LENGTH_LONG).show();
            return;
        }
        prefs.edit().putString("pollinations_key", key).apply();

        String encoded = Uri.encode(prompt);
        String url;
        if (videoMode) {
            url = "https://gen.pollinations.ai/video/" + encoded + "?model=wan-fast&duration=4&aspectRatio=9:16&key=" + Uri.encode(key);
        } else {
            url = "https://gen.pollinations.ai/image/" + encoded + "?model=flux&width=768&height=1024&key=" + Uri.encode(key);
        }
        resultView.loadUrl(url);
    }
}
