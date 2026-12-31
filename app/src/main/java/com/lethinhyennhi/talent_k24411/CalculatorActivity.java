package com.lethinhyennhi.talent_k24411;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.lethinhyennhi.utils.CalculatorEngine;

public class CalculatorActivity extends AppCompatActivity {

    private static final String KEY_ENGINE = "engine";

    TextView txtFormula;
    TextView txtHistory;
    TextView txtMemory;
    TextView txtMC, txtMR;

    CalculatorEngine engine;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        addViews();
        if (savedInstanceState != null) {
            engine = (CalculatorEngine) savedInstanceState.getSerializable(KEY_ENGINE);
        }
        if (engine == null) {
            engine = new CalculatorEngine();
        }
        showData();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(KEY_ENGINE, engine);
    }

    private void addViews() {
        txtFormula = findViewById(R.id.txtFormula);
        txtHistory = findViewById(R.id.txtHistory);
        txtMemory = findViewById(R.id.txtMemory);
        txtMC = findViewById(R.id.txtMC);
        txtMR = findViewById(R.id.txtMR);
    }

    /** Shows the current state of the engine on the screen. */
    private void showData() {
        txtHistory.setText(engine.getHistory());
        switch (engine.getError()) {
            case DIVIDE_BY_ZERO:
                txtFormula.setText(R.string.str_error_divide_by_zero);
                break;
            case NEGATIVE_ROOT:
                txtFormula.setText(R.string.str_error_negative_root);
                break;
            case OVERFLOW:
                txtFormula.setText(R.string.str_error_overflow);
                break;
            default:
                txtFormula.setText(engine.getDisplay());
        }

        boolean hasMemory = engine.hasMemory();
        txtMemory.setText(hasMemory ? getString(R.string.str_memory_value, engine.getMemoryText()) : "");
        // MC and MR only make sense when a number is remembered
        for (TextView key : new TextView[]{txtMC, txtMR}) {
            key.setEnabled(hasMemory);
            key.setAlpha(hasMemory ? 1f : 0.4f);
        }
    }

    // 0..9
    public void inputData(View view) {
        Button btnClicked = (Button) view;
        engine.inputDigit(btnClicked.getText().charAt(0));
        showData();
    }

    // + - × ÷
    public void inputOperator(View view) {
        Button btnClicked = (Button) view;
        engine.inputOperator(btnClicked.getText().charAt(0));
        showData();
    }

    public void inputDecimal(View view) {
        engine.inputDecimalPoint();
        showData();
    }

    public void processEqual(View view) {
        engine.calculate();
        showData();
    }

    public void clearData(View view) {
        engine.clearAll();
        showData();
    }

    public void clearEntry(View view) {
        engine.clearEntry();
        showData();
    }

    public void backDel(View view) {
        engine.backspace();
        showData();
    }

    // %  1/x  x²  √  +/-
    public void processFunction(View view) {
        int id = view.getId();
        if (id == R.id.btnPercent) engine.percent();
        else if (id == R.id.btn1_x) engine.reciprocal();
        else if (id == R.id.btn_x_2) engine.square();
        else if (id == R.id.btn_sqrt) engine.squareRoot();
        else if (id == R.id.btnSign) engine.toggleSign();
        showData();
    }

    // MC  MR  M+  M-  MS  M
    public void processMemory(View view) {
        int id = view.getId();
        if (id == R.id.txtMC) engine.memoryClear();
        else if (id == R.id.txtMR) engine.memoryRecall();
        else if (id == R.id.txtMPlus) engine.memoryAdd();
        else if (id == R.id.txtMMinus) engine.memorySubtract();
        else if (id == R.id.txtMS) engine.memoryStore();
        else if (id == R.id.txtM) {
            String message = engine.hasMemory()
                    ? getString(R.string.str_memory_value, engine.getMemoryText())
                    : getString(R.string.str_memory_empty);
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
        showData();
    }
}
