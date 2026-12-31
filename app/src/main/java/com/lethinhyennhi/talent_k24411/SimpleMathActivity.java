package com.lethinhyennhi.talent_k24411;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.lethinhyennhi.utils.MyUtils;

public class SimpleMathActivity extends AppCompatActivity {

    EditText edtA,edtB;
    Button btnPlus,btnSubtract,btnMult,btnDiv;
    TextView txtResult;

    View.OnClickListener myClickListener;//a variable can be turned to an Event Listener
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_simple_math);
        addViews();//initialViews()
        addEvents();//initialEvent()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addEvents() {
        myClickListener=new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(view.equals(btnPlus))
                {
                    processSimpleMath("+");
                }
                else if(view.equals(btnSubtract))
                {
                    processSimpleMath("-");
                }
                else if(view.equals(btnMult))
                {
                    processSimpleMath("*");
                }
                else if(view.equals(btnDiv))
                {
                    processSimpleMath("/");
                }
            }
        };
        //cuz myClickListerner is sharing events:
        btnPlus.setOnClickListener(myClickListener);
        btnSubtract.setOnClickListener(myClickListener);
        btnMult.setOnClickListener(myClickListener);
        btnDiv.setOnClickListener(myClickListener);
    }
    public void processSimpleMath(String op)
    {
        double a=Double.parseDouble(edtA.getText().toString());
        double b=Double.parseDouble(edtB.getText().toString());
        double result= MyUtils.doSimpleMath(a,b,op);
        txtResult.setText(result+"");//you have to concat numeric to string
    }
    private void addViews() {
        btnPlus=findViewById(R.id.btnPlus);
        btnSubtract=findViewById(R.id.btnSubtract);
        btnMult=findViewById(R.id.btnMult);//btnMult
        btnDiv=findViewById(R.id.btnDiv);
        txtResult=findViewById(R.id.txtResult);
        edtA=findViewById(R.id.edtA);
        edtB=findViewById(R.id.edtB);
    }
}