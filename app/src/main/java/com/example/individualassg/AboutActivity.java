package com.example.individualassg;

import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        TextView tvGithubUrl = findViewById(R.id.tvGithubUrl);
        Button btnBackMain = findViewById(R.id.btnBackMain);

        // Underline the URL to look like a clickable link
        tvGithubUrl.setPaintFlags(tvGithubUrl.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        tvGithubUrl.setOnClickListener(v -> {
            String url = tvGithubUrl.getText().toString().trim();
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        });

        btnBackMain.setOnClickListener(v -> finish());
    }
}