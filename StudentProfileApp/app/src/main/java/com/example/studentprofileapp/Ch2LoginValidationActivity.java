package com.example.studentprofileapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Ch2LoginValidationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ch2_login_validation);

        EditText txtUsername = findViewById(R.id.txtUsername);
        EditText txtPassword = findViewById(R.id.txtPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String user = txtUsername.getText().toString();
                String pass = txtPassword.getText().toString();
                if (user.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(
                            Ch2LoginValidationActivity.this,
                            "Please enter all fields",
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(
                            Ch2LoginValidationActivity.this,
                            "Login information submitted",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });
    }
}
