package com.lethinhyennhi.talent_k24411;

import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.lethinhyennhi.adapter.CategoryAdapter;
import com.lethinhyennhi.models.Category;
import com.lethinhyennhi.models.FakeAPI;

import java.util.ArrayList;

public class CategoryActivity extends AppCompatActivity {

    ListView lvCategory;
    ArrayList<Category>categories;
    CategoryAdapter categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_category);
        addViews();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addViews() {
        lvCategory=findViewById(R.id.lvCategory);
        categories= FakeAPI.genCategories();
        categoryAdapter=new CategoryAdapter(this,R.layout.category_item);
        categoryAdapter.addAll(categories);
        lvCategory.setAdapter(categoryAdapter);
    }
}