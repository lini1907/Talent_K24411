package com.lethinhyennhi.talent_k24411;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class SimpleProductActivity extends AppCompatActivity {

    EditText edtProductName;
    Button btnInsertProduct;

    ListView lvProduct;
    ArrayAdapter<String>productAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_simple_product);
        addViews();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addViews() {
        edtProductName=findViewById(R.id.edtProductName);
        btnInsertProduct=findViewById(R.id.btnInsertProduct);

        lvProduct=findViewById(R.id.lvProduct);

        productAdapter=new ArrayAdapter<>(
                SimpleProductActivity.this,
                R.layout.product_item);
        String []arrDataset=getResources().getStringArray(R.array.arr_product);

        productAdapter.addAll(arrDataset);

        lvProduct.setAdapter(productAdapter);
    }
}