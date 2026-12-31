package com.lethinhyennhi.talent_k24411;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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

public class LoginActivity extends AppCompatActivity {

    private View headerBackground;
    private TextView tvWelcome;
    private CardView cardViewLogin;
    private TextInputEditText edtUsername;
    private TextInputEditText edtPassword;
    private Button btnLogin;
    private Button btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize UI components
        headerBackground = findViewById(R.id.headerBackground);
        tvWelcome = findViewById(R.id.tvWelcome);
        cardViewLogin = findViewById(R.id.cardViewLogin);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnClose = findViewById(R.id.btnClose);

        // Apply Entrance Animations
        setupAnimations();

        // Button Listeners
        btnLogin.setOnClickListener(v -> {
            String user = edtUsername.getText() != null ? edtUsername.getText().toString().trim() : "";
            String pass = edtPassword.getText() != null ? edtPassword.getText().toString().trim() : "";

            // Simple mock login check
            if (user.equals("nhilty") && pass.equals("1234")) {
                Toast.makeText(LoginActivity.this, R.string.str_login_success, Toast.LENGTH_SHORT).show();
                // Navigate to MainActivity
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Close LoginActivity
            } else {
                Toast.makeText(LoginActivity.this, R.string.str_login_invalid, Toast.LENGTH_SHORT).show();
            }
        });

        btnClose.setOnClickListener(v -> finish());
    }

    private void setupAnimations() {
        // Prepare initial state (hidden and pushed down/up)
        headerBackground.setTranslationY(-300f);
        headerBackground.setAlpha(0f);

        tvWelcome.setTranslationX(-100f);
        tvWelcome.setAlpha(0f);

        cardViewLogin.setTranslationY(200f);
        cardViewLogin.setAlpha(0f);

        // Start animating with staggering delays
        headerBackground.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(100)
                .start();

        tvWelcome.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(600)
                .setStartDelay(300)
                .start();

        cardViewLogin.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(700)
                .setStartDelay(500)
                .start();
    }
}
