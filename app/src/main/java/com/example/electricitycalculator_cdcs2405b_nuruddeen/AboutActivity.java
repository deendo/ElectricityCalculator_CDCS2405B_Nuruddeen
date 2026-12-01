package com.example.electricitycalculator_cdcs2405b_nuruddeen;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setTitle("About & Instructions");

        TextView tvGithubLink = findViewById(R.id.tvGithubLink);
        tvGithubLink.setOnClickListener(v -> {
            String url = "https://github.com/deendo/ElectricityCalculator_CDCS2405B_Nuruddeen";
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        });
    }
}