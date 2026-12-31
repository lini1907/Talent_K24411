package com.lethinhyennhi.talent_k24411;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.lethinhyennhi.utils.TaxCalculator;

/**
 * Two kinds of events are used on this screen:
 * - onClick in XML: doTaxSimple, addDependant, removeDependant, changeInsurance
 * - anonymous listener: Full tax, Details, Clear, Close (see addEvents)
 */
public class AmountTaxActivity extends AppCompatActivity {

    private static final int MAX_DEPENDANTS = 20;

    private static final String KEY_DEPENDANTS = "dependants";
    private static final String KEY_MODE = "mode";

    private static final int MODE_NONE = 0;
    private static final int MODE_SIMPLE = 1;
    private static final int MODE_FULL = 2;

    ScrollView scrollTax;
    EditText edtSalary;
    TextView txtDependants;
    CheckBox chkInsurance;
    TextView txtNetSalary;
    TextView txtAmountTax;
    View tblDetail;
    TextView txtGross, txtSocial, txtHealth, txtUnemployment, txtPersonal, txtDependantDeduction, txtTaxable;

    Button btnTaxFull;
    Button btnDetail;
    Button btnReset;
    Button btnClose;

    int dependants = 0;
    int mode = MODE_NONE;
    TaxCalculator.Result result;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_amount_tax);
        addViews();
        addEvents();
        showDependants();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // ime(): keep the content above the keyboard
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_DEPENDANTS, dependants);
        outState.putInt(KEY_MODE, mode);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        dependants = savedInstanceState.getInt(KEY_DEPENDANTS);
        showDependants();
        calculate(savedInstanceState.getInt(KEY_MODE));
    }

    private void addViews() {
        scrollTax = findViewById(R.id.scrollTax);
        edtSalary = findViewById(R.id.edtSalary);
        txtDependants = findViewById(R.id.txtDependants);
        chkInsurance = findViewById(R.id.chkInsurance);
        txtNetSalary = findViewById(R.id.txtNetSalary);
        txtAmountTax = findViewById(R.id.txtTaxAmount);
        tblDetail = findViewById(R.id.tblDetail);
        txtGross = findViewById(R.id.txtGross);
        txtSocial = findViewById(R.id.txtSocial);
        txtHealth = findViewById(R.id.txtHealth);
        txtUnemployment = findViewById(R.id.txtUnemployment);
        txtPersonal = findViewById(R.id.txtPersonal);
        txtDependantDeduction = findViewById(R.id.txtDependantDeduction);
        txtTaxable = findViewById(R.id.txtTaxable);
        btnTaxFull = findViewById(R.id.btnTaxFullTopping);
        btnDetail = findViewById(R.id.btnDetail);
        btnReset = findViewById(R.id.btnReset);
        btnClose = findViewById(R.id.btnClose);
    }

    // ------------------------------------------------ events: anonymous listener

    private void addEvents() {
        btnTaxFull.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateAndShow(MODE_FULL);
            }
        });
        btnDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showBracketDialog();
            }
        });
        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processReset();
            }
        });
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processCloseActivity();
            }
        });
        edtSalary.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // the old result does not belong to the new salary
                clearResult();
            }
        });
    }

    // ------------------------------------------------------ events: onClick XML

    public void doTaxSimple(View view) {
        calculateAndShow(MODE_SIMPLE);
    }

    public void addDependant(View view) {
        changeDependants(1);
    }

    public void removeDependant(View view) {
        changeDependants(-1);
    }

    public void changeInsurance(View view) {
        refreshFullTax();
    }

    // -------------------------------------------------------------- processing

    private void changeDependants(int step) {
        dependants = Math.max(0, Math.min(MAX_DEPENDANTS, dependants + step));
        showDependants();
        refreshFullTax();
    }

    /** Dependants and insurance only matter to the full tax. */
    private void refreshFullTax() {
        if (mode == MODE_FULL) calculate(MODE_FULL);
    }

    private void calculateAndShow(int newMode) {
        if (!calculate(newMode)) return;
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(edtSalary.getWindowToken(), 0);
        edtSalary.clearFocus();
        scrollTax.post(() -> scrollTax.smoothScrollTo(0, findViewById(R.id.panelResult).getTop()));
    }

    /** Returns false when the salary is missing or not valid. */
    private boolean calculate(int newMode) {
        if (newMode == MODE_NONE) return false;
        long salary = readSalary();
        if (salary <= 0) {
            clearResult();
            edtSalary.setError(getString(R.string.str_salary_invalid));
            edtSalary.requestFocus();
            return false;
        }
        mode = newMode;
        result = newMode == MODE_FULL
                ? TaxCalculator.calculateFull(salary, dependants, chkInsurance.isChecked())
                : TaxCalculator.calculateSimple(salary);
        showResult();
        return true;
    }

    private long readSalary() {
        try {
            return TaxCalculator.toVnd(Long.parseLong(edtSalary.getText().toString().trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ----------------------------------------------------------------- display

    private String money(long amount) {
        return getString(R.string.str_money, amount);
    }

    private void showDependants() {
        txtDependants.setText(String.valueOf(dependants));
        findViewById(R.id.btnRemoveDependant).setEnabled(dependants > 0);
        findViewById(R.id.btnAddDependant).setEnabled(dependants < MAX_DEPENDANTS);
    }

    private void showResult() {
        txtNetSalary.setText(money(result.netSalary));
        txtAmountTax.setText(money(result.tax));
        txtGross.setText(money(result.salary));
        txtSocial.setText(money(-result.socialInsurance));
        txtHealth.setText(money(-result.healthInsurance));
        txtUnemployment.setText(money(-result.unemploymentInsurance));
        txtPersonal.setText(money(-result.personalDeduction));
        txtDependantDeduction.setText(money(-result.dependantDeduction));
        txtTaxable.setText(money(result.taxableIncome));
        tblDetail.setVisibility(mode == MODE_FULL ? View.VISIBLE : View.GONE);
        btnDetail.setVisibility(View.VISIBLE);
    }

    private void clearResult() {
        mode = MODE_NONE;
        result = null;
        txtNetSalary.setText(R.string.str_not_calculated);
        txtAmountTax.setText(R.string.str_not_calculated);
        tblDetail.setVisibility(View.GONE);
        btnDetail.setVisibility(View.GONE);
    }

    // ------------------------------------------------------------- AlertDialog

    private void showBracketDialog() {
        if (result == null) return;
        String[] ranges = getResources().getStringArray(R.array.arr_tax_bracket);
        StringBuilder message = new StringBuilder(getString(R.string.str_taxable_line, result.taxableIncome));
        for (int i = 0; i < ranges.length; i++) {
            if (result.bracketTaxes[i] == 0) continue;
            message.append("\n\n").append(getString(R.string.str_bracket_line,
                    i + 1, ranges[i], TaxCalculator.getBracketRate(i), result.bracketTaxes[i]));
        }
        message.append("\n\n").append(result.tax == 0
                ? getString(R.string.str_no_tax)
                : getString(R.string.str_total_tax_line, result.tax));

        new AlertDialog.Builder(this)
                .setTitle(R.string.str_tax_detail)
                .setMessage(message)
                .setPositiveButton(R.string.str_ok, null)
                .show();
    }

    private void processReset() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.str_reset);
        builder.setMessage(R.string.str_ask_for_reset);
        builder.setPositiveButton(R.string.str_say_yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                edtSalary.setText("");
                edtSalary.setError(null);
                chkInsurance.setChecked(true);
                dependants = 0;
                showDependants();
                clearResult();
                edtSalary.requestFocus();
            }
        });
        builder.setNegativeButton(R.string.str_say_no, null);
        builder.show();
    }

    private void processCloseActivity() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.str_close);
        builder.setMessage(R.string.str_ask_for_close);
        builder.setPositiveButton(R.string.str_say_yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                finish();
            }
        });
        builder.setNegativeButton(R.string.str_say_no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }
}
