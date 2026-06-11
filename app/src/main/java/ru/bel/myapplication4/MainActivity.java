package ru.bel.myapplication4;

import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.media.MediaMetadataRetriever;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends AppCompatActivity {

    private TextView tvTitle, tvArtist, tvDuration;
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient()); // чтобы ссылки открывались внутри WebView
        webView.loadUrl("https://rus.hitmoz.org/");

        Button btnStart = findViewById(R.id.btn_start);
        Button btnStop = findViewById(R.id.btn_stop);
        tvTitle = findViewById(R.id.tv_title);
        tvArtist = findViewById(R.id.tv_artist);
        tvDuration = findViewById(R.id.tv_duration);

        btnStart.setOnClickListener(v -> {
            showMetadata();
            Intent serviceIntent = new Intent(MainActivity.this, MusicService.class);
            serviceIntent.setAction(MusicService.ACTION_PLAY);
            ContextCompat.startForegroundService(this, serviceIntent);
        });

        btnStop.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(MainActivity.this, MusicService.class);
            serviceIntent.setAction(MusicService.ACTION_STOP);
            startService(serviceIntent); // для остановки можно обычный
        });
    }

    private void showMetadata() {
        try (MediaMetadataRetriever mmr = new MediaMetadataRetriever()) {
            AssetFileDescriptor afd = getResources().openRawResourceFd(R.raw.sample);
            mmr.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();

            String title = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE);
            String artist = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);
            String durationStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);

            tvTitle.setText("Название: " + (title != null ? title : "Неизвестно"));
            tvArtist.setText("Исполнитель: " + (artist != null ? artist : "Неизвестно"));
            if (durationStr != null) {
                int durationMs = Integer.parseInt(durationStr);
                tvDuration.setText("Длительность: " + formatTime(durationMs));
            } else {
                tvDuration.setText("Длительность: --:--");
            }
        } catch (Exception e) {
            tvTitle.setText("Название: ошибка чтения");
            tvArtist.setText("Исполнитель: —");
            tvDuration.setText("Длительность: --:--");
        }
    }

    private String formatTime(int millis) {
        int seconds = millis / 1000;
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}