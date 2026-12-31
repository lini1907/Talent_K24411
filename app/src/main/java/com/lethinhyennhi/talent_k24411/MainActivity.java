package com.lethinhyennhi.talent_k24411;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText edtWeight;
    private TextInputEditText edtHeight;
    private Button btnCalculate;
    private CardView cvResult;
    private TextView tvBmiValue;
    private TextView tvBmiStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        edtWeight = findViewById(R.id.edtWeight);
        edtHeight = findViewById(R.id.edtHeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        cvResult = findViewById(R.id.cvResult);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvBmiStatus = findViewById(R.id.tvBmiStatus);

        // Set up click listener
        btnCalculate.setOnClickListener(v -> {
            hideKeyboard();
            calculateBMI();
        });
    }

    private void calculateBMI() {
        String weightStr = edtWeight.getText() != null ? edtWeight.getText().toString().trim() : "";
        String heightStr = edtHeight.getText() != null ? edtHeight.getText().toString().trim() : "";

        if (weightStr.isEmpty() || heightStr.isEmpty()) {
            Toast.makeText(this, R.string.str_bmi_missing, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double weight = Double.parseDouble(weightStr);
            double heightCm = Double.parseDouble(heightStr);

            if (heightCm <= 0 || weight <= 0) {
                Toast.makeText(this, R.string.str_bmi_positive, Toast.LENGTH_SHORT).show();
                return;
            }

            // BMI Formula: Weight (kg) / (Height (m) * Height (m))
            double heightM = heightCm / 100.0;
            double bmi = weight / (heightM * heightM);

            displayResult(bmi);

        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.str_bmi_invalid, Toast.LENGTH_SHORT).show();
        }
    }

    private void displayResult(double bmi) {
        cvResult.setVisibility(View.VISIBLE);
        tvBmiValue.setText(String.format(java.util.Locale.US, "%.1f", bmi));

        String status;
        int color;

        // BMI Classification according to WHO standards
        if (bmi < 18.5) {
            status = getString(R.string.str_bmi_underweight);
            color = getColor(R.color.bmi_underweight);
        } else if (bmi >= 18.5 && bmi < 25) {
            status = getString(R.string.str_bmi_normal);
            color = getColor(R.color.bmi_normal);
        } else if (bmi >= 25 && bmi < 30) {
            status = getString(R.string.str_bmi_overweight);
            color = getColor(R.color.bmi_overweight);
        } else {
            status = getString(R.string.str_bmi_obese);
            color = getColor(R.color.bmi_obese);
        }

        tvBmiStatus.setText(status);
        tvBmiStatus.setTextColor(color);
        tvBmiValue.setTextColor(color);
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
