package com.example.miniprojects;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class Project1TipSplitterActivity extends AppCompatActivity {

    private EditText etBillAmount;
    private SeekBar seekBarTip;
    private RadioGroup rgPeople;
    private TextView tvTipPercent;
    private TextView tvTipAmount;
    private TextView tvTotalBill;
    private TextView tvPerPerson;
    private TextView tvBillError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_project1_tip_splitter);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etBillAmount = findViewById(R.id.etBillAmount);
        seekBarTip = findViewById(R.id.seekBarTip);
        rgPeople = findViewById(R.id.rgPeople);
        tvTipPercent = findViewById(R.id.tvTipPercent);
        tvTipAmount = findViewById(R.id.tvTipAmount);
        tvTotalBill = findViewById(R.id.tvTotalBill);
        tvPerPerson = findViewById(R.id.tvPerPerson);
        tvBillError = findViewById(R.id.tvBillError);
        Button btnCalculateSplit = findViewById(R.id.btnCalculateSplit);

        updateTipLabel(seekBarTip.getProgress());

        seekBarTip.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateTipLabel(progress);
                recalculateIfValid(false);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        rgPeople.setOnCheckedChangeListener((group, checkedId) -> recalculateIfValid(false));

        btnCalculateSplit.setOnClickListener(v -> recalculateIfValid(true));
    }

    private void updateTipLabel(int tipPercent) {
        tvTipPercent.setText(String.format(Locale.US, "Tip: %d%%", tipPercent));
    }

    private void recalculateIfValid(boolean showValidationErrors) {
        String rawBill = etBillAmount.getText().toString().trim();
        if (rawBill.isEmpty()) {
            if (showValidationErrors) {
                showError("Please enter a base bill amount in ETB.");
                etBillAmount.setError("Bill amount is required");
            } else {
                clearResults();
            }
            return;
        }

        double baseBill;
        try {
            baseBill = Double.parseDouble(rawBill);
        } catch (NumberFormatException e) {
            if (showValidationErrors) {
                showError("Please enter a valid numeric bill amount.");
                etBillAmount.setError("Invalid number");
            } else {
                clearResults();
            }
            return;
        }

        if (Double.isNaN(baseBill) || Double.isInfinite(baseBill) || baseBill < 0.0) {
            if (showValidationErrors) {
                showError("Bill amount cannot be negative.");
                etBillAmount.setError("Must be 0 or greater");
            } else {
                clearResults();
            }
            return;
        }

        int peopleCount = getSelectedPeopleCount();
        if (peopleCount <= 0) {
            if (showValidationErrors) {
                showError("Please select the number of people (1 to 4).");
            } else {
                clearResults();
            }
            return;
        }

        etBillAmount.setError(null);
        tvBillError.setVisibility(View.GONE);

        int tipPercent = seekBarTip.getProgress();
        double tipAmount = baseBill * tipPercent / 100.0;
        double totalBill = baseBill + tipAmount;
        double perPerson = totalBill / peopleCount;

        tvTipAmount.setText(String.format(Locale.US, "Tip Amount: %.2f ETB", tipAmount));
        tvTotalBill.setText(String.format(Locale.US, "Total Bill: %.2f ETB", totalBill));
        tvPerPerson.setText(String.format(Locale.US, "Each Person Pays: %.2f ETB", perPerson));
    }

    private int getSelectedPeopleCount() {
        int checkedId = rgPeople.getCheckedRadioButtonId();
        if (checkedId == R.id.rbPeople1) {
            return 1;
        } else if (checkedId == R.id.rbPeople2) {
            return 2;
        } else if (checkedId == R.id.rbPeople3) {
            return 3;
        } else if (checkedId == R.id.rbPeople4) {
            return 4;
        }
        return -1;
    }

    private void showError(String message) {
        tvBillError.setText(message);
        tvBillError.setVisibility(View.VISIBLE);
        clearResults();
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void clearResults() {
        tvTipAmount.setText("Tip Amount: 0.00 ETB");
        tvTotalBill.setText("Total Bill: 0.00 ETB");
        tvPerPerson.setText("Each Person Pays: 0.00 ETB");
    }
}
