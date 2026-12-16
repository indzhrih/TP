package ru.lab8.calculator;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ScrollView;
import android.widget.Toast;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity {
    private static final Locale RU = Locale.forLanguageTag("ru-RU");
    private static final int NORMAL = Color.rgb(22, 55, 83);
    private static final int ERROR = Color.rgb(176, 40, 40);
    private static final String EMPTY = "Введите числа и нажмите «Вычислить».";

    private EditText inputA, inputB, inputC, inputD;
    private CheckBox positiveOnly, showSteps;
    private Spinner precision;
    private TextView resultText, stepsText;
    private Calculator.Result lastResult;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        inputA = findViewById(R.id.inputA);
        inputB = findViewById(R.id.inputB);
        inputC = findViewById(R.id.inputC);
        inputD = findViewById(R.id.inputD);
        positiveOnly = findViewById(R.id.positiveOnly);
        showSteps = findViewById(R.id.showSteps);
        precision = findViewById(R.id.precision);
        resultText = findViewById(R.id.resultText);
        stepsText = findViewById(R.id.stepsText);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.precision_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        precision.setAdapter(adapter);
        precision.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (lastResult != null) showResult(false);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        showSteps.setOnCheckedChangeListener((button, checked) -> {
            if (lastResult != null) showResult(false);
        });
        positiveOnly.setOnCheckedChangeListener((button, checked) -> {
            if (lastResult != null) calculate(false);
            else resetResult();
        });

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                resetResult();
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        for (EditText field : new EditText[]{inputA, inputB, inputC, inputD}) {
            field.addTextChangedListener(watcher);
        }

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate(true));
        findViewById(R.id.btnClear).setOnClickListener(v -> clear());
        findViewById(R.id.btnExample).setOnClickListener(v -> fillExample());
        findViewById(R.id.btnHelp).setOnClickListener(v -> openHelp());
        inputD.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calculate(true);
                return true;
            }
            return false;
        });
        View swipeArea = findViewById(R.id.swipeArea);
        swipeArea.setOnClickListener(v -> openHelp());
        swipeArea.setOnTouchListener(new SwipeListener(swipeArea, this::openHelp, null));
    }

    private double read(EditText field, String name) {
        try {
            return Calculator.parse(field.getText().toString(), name);
        } catch (IllegalArgumentException ex) {
            field.setError(ex.getMessage());
            field.requestFocus();
            throw ex;
        }
    }

    private void calculate(boolean animate) {
        resetResult();
        for (EditText field : new EditText[]{inputA, inputB, inputC, inputD}) {
            field.setError(null);
        }
        try {
            double a = read(inputA, "a");
            double b = read(inputB, "b");
            double c = read(inputC, "c");
            double d = read(inputD, "d");
            lastResult = Calculator.calculate(a, b, c, d, positiveOnly.isChecked());
            showResult(animate);
            if (animate) {
                hideKeyboard();
                ScrollView scroll = findViewById(R.id.mainScroll);
                View card = findViewById(R.id.resultCard);
                scroll.post(() -> scroll.smoothScrollTo(0, card.getTop()));
            }
        } catch (IllegalArgumentException ex) {
            resultText.setTextColor(ERROR);
            resultText.setTextSize(16);
            resultText.setText("Ошибка: " + ex.getMessage());
            if (animate) {
                animateResult();
                Toast.makeText(this, ex.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private int decimals() {
        return 2 + 2 * precision.getSelectedItemPosition();
    }

    private String format(double value) {
        if (value != 0 && Math.abs(value) < 0.5 * Math.pow(10, -decimals())) {
            return String.format(RU, "%." + decimals() + "e", value);
        }
        if (Math.abs(value) >= 1e12) {
            return String.format(RU, "%." + decimals() + "e", value);
        }
        return String.format(RU, "%." + decimals() + "f", value == 0 ? 0.0 : value);
    }

    private void showResult(boolean animate) {
        resultText.setTextColor(NORMAL);
        resultText.setTextSize(26);
        resultText.setText("Y = " + format(lastResult.y));
        if (showSteps.isChecked()) {
            stepsText.setText("3c + b/a = " + format(lastResult.numerator)
                    + "\nc × d / (b − d) = " + format(lastResult.denominator)
                    + "\nY = " + format(lastResult.y));
            stepsText.setVisibility(View.VISIBLE);
        } else {
            stepsText.setVisibility(View.GONE);
        }
        if (animate) animateResult();
    }

    private void animateResult() {
        View card = findViewById(R.id.resultCard);
        card.animate().cancel();
        card.setAlpha(0.25f);
        card.setTranslationY(12 * getResources().getDisplayMetrics().density);
        card.animate().alpha(1f).translationY(0f).setDuration(300).start();
    }

    private void resetResult() {
        lastResult = null;
        View card = findViewById(R.id.resultCard);
        card.animate().cancel();
        card.setAlpha(1f);
        card.setTranslationY(0f);
        resultText.setTextColor(NORMAL);
        resultText.setTextSize(18);
        resultText.setText(EMPTY);
        stepsText.setText("");
        stepsText.setVisibility(View.GONE);
    }

    private void clear() {
        for (EditText field : new EditText[]{inputA, inputB, inputC, inputD}) {
            field.setText("");
            field.setError(null);
            field.clearFocus();
        }
        resetResult();
        hideKeyboard();
    }

    private void fillExample() {
        inputA.setText("2");
        inputB.setText("6");
        inputC.setText("3");
        inputD.setText("2");
        for (EditText field : new EditText[]{inputA, inputB, inputC, inputD}) field.setError(null);
        hideKeyboard();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(inputA.getWindowToken(), 0);
    }

    private void openHelp() {
        hideKeyboard();
        startActivity(new Intent(this, HelpActivity.class));
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean("hasResult", lastResult != null);
        outState.putBoolean("hasError", resultText.getCurrentTextColor() == ERROR);
        outState.putString("resultMessage", resultText.getText().toString());
        super.onSaveInstanceState(outState);
    }

    @Override protected void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        if (state.getBoolean("hasResult")) {
            calculate(false);
        } else if (state.getBoolean("hasError")) {
            resultText.setTextColor(ERROR);
            resultText.setTextSize(16);
            resultText.setText(state.getString("resultMessage", EMPTY));
        } else {
            resetResult();
        }
    }
}
