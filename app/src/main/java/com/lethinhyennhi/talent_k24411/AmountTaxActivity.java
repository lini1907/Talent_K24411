package com.lethinhyennhi.talent_k24411;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class AmountTaxActivity extends AppCompatActivity {

    EditText edtSalary;
    TextView txtNetSalary;
    TextView txtAmountTax;

    Button btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_amount_tax);
        addViews();
        addEvents();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addEvents() {
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processCloseActivity();
            }
        });
    }

    private void processCloseActivity() {
        AlertDialog.Builder builder=new AlertDialog.Builder(this);
        builder.setMessage(getResources().getText(R.string.str_ask_for_close));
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
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        AlertDialog dialog=builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void addViews() {
        edtSalary=findViewById(R.id.edtSalary);
        txtNetSalary=findViewById(R.id.txtNetSalary);
        txtAmountTax=findViewById(R.id.txtTaxAmount);
        btnClose=findViewById(R.id.btnClose);
    }

    public void doTaxSimple(View view) {
        String salaryStr = edtSalary.getText().toString().trim();
        if (salaryStr.isEmpty()) return;
        try {
            int salary = Integer.parseInt(salaryStr);
            int tax = getAmountTaxSimple(salary);
            int salaryVnd = (salary > 0 && salary < 1000) ? salary * 1_000_000 : salary;
            int netSalary = salaryVnd - tax;

            txtAmountTax.setText(String.format(java.util.Locale.US, "%,d VNĐ", tax));
            txtNetSalary.setText(String.format(java.util.Locale.US, "%,d VNĐ", netSalary));
        } catch (NumberFormatException e) {
            txtAmountTax.setText("0 VNĐ");
            txtNetSalary.setText("0 VNĐ");
        }
    }

    /**
     * Tính thuế thu nhập cá nhân đơn giản theo biểu thuế lũy tiến từng phần của Việt Nam.
     * Không trừ gia cảnh hay bảo hiểm.
     * Các bậc thuế (thu nhập/tháng):
     * - Bậc 1: Đến 5 triệu đồng: 5%
     * - Bậc 2: Trên 5 triệu đến 10 triệu đồng: 10%
     * - Bậc 3: Trên 10 triệu đến 18 triệu đồng: 15%
     * - Bậc 4: Trên 18 triệu đến 32 triệu đồng: 20%
     * - Bậc 5: Trên 32 triệu đến 52 triệu đồng: 25%
     * - Bậc 6: Trên 52 triệu đến 80 triệu đồng: 30%
     * - Bậc 7: Trên 80 triệu đồng: 35%
     */
    int getAmountTaxSimple(int salary) {
        if (salary <= 0) {
            return 0;
        }

        // Hỗ trợ tự động chuyển đổi nếu người dùng nhập số triệu (VD: 80 triệu thay vì 80.000.000)
        double sal = (salary < 1000) ? (double) salary * 1_000_000 : (double) salary;

        double tax;
        if (sal <= 5_000_000) {
            tax = sal * 0.05;
        } else if (sal <= 10_000_000) {
            tax = sal * 0.10 - 250_000;
        } else if (sal <= 18_000_000) {
            tax = sal * 0.15 - 750_000;
        } else if (sal <= 32_000_000) {
            tax = sal * 0.20 - 1_650_000;
        } else if (sal <= 52_000_000) {
            tax = sal * 0.25 - 3_250_000;
        } else if (sal <= 80_000_000) {
            tax = sal * 0.30 - 5_850_000;
        } else {
            tax = sal * 0.35 - 9_850_000;
        }

        return (int) Math.round(tax);
    }
}