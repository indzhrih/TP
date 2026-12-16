package ru.lab8.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

public class HelpActivity extends Activity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        View swipeArea = findViewById(R.id.swipeBack);
        swipeArea.setOnClickListener(v -> finish());
        swipeArea.setOnTouchListener(new SwipeListener(swipeArea, null, this::finish));
    }
}
