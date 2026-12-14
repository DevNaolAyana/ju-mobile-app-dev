package com.example.miniprojects;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class Project4TempConverterActivity extends AppCompatActivity {

    private static final double ABS_ZERO_CELSIUS = -273.15;
    private static final double ABS_ZERO_FAHRENHEIT = -459.67;
    private static final double ABS_ZERO_KELVIN = 0.0;

    private EditText etTempInput;
    private RadioGroup rgSourceUnit;
    private Switch switchLiveConversion;
    private Button btnConvertTemp;
    private TextView tvTempError;
    private TextView tvConvertedFirst;
    private TextView tvConvertedSecond;

    private boolean isLiveConversion = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_project4_temp_converter);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etTempInput = findViewById(R.id.etTempInput);
        rgSourceUnit = findViewById(R.id.rgSourceUnit);
        switchLiveConversion = findViewById(R.id.switchLiveConversion);
        btnConvertTemp = findViewById(R.id.btnConvertTemp);
        tvTempError = findViewById(R.id.tvTempError);
        tvConvertedFirst = findViewById(R.id.tvConvertedFirst);
        tvConvertedSecond = findViewById(R.id.tvConvertedSecond);

        isLiveConversion = switchLiveConversion.isChecked();
        btnConvertTemp.setEnabled(!isLiveConversion);

        etTempInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (isLiveConversion) {
                    convertTemperature(false);
                }
            }
        });

        rgSourceUnit.setOnCheckedChangeListener((group, checkedId) -> {
            if (isLiveConversion) {
                convertTemperature(false);
            }
        });

        switchLiveConversion.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isLiveConversion = isChecked;
            btnConvertTemp.setEnabled(!isChecked);
            if (isChecked) {
                convertTemperature(false);
            }
        });

        btnConvertTemp.setOnClickListener(v -> convertTemperature(true));

        clearResultPlaceholders();
    }

    private void convertTemperature(boolean showEmptyOrIncompleteError) {
        String raw = etTempInput.getText().toString().trim();

        if (raw.isEmpty()) {
            if (showEmptyOrIncompleteError) {
                showError("Please enter a temperature value.", true);
                etTempInput.setError("Temperature is required");
            } else {
                etTempInput.setError(null);
                tvTempError.setVisibility(View.GONE);
                clearResultPlaceholders();
            }
            return;
        }

        if (!showEmptyOrIncompleteError && isIncompleteSignOrDot(raw)) {
            etTempInput.setError(null);
            tvTempError.setVisibility(View.GONE);
            clearResultPlaceholders();
            return;
        }

        double inputValue;
        try {
            inputValue = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            showError("Invalid numeric temperature value.", showEmptyOrIncompleteError);
            etTempInput.setError("Invalid number");
            return;
        }

        if (Double.isNaN(inputValue) || Double.isInfinite(inputValue)) {
            showError("Invalid numeric temperature value.", showEmptyOrIncompleteError);
            etTempInput.setError("Invalid number");
            return;
        }

        int checkedId = rgSourceUnit.getCheckedRadioButtonId();
        if (checkedId == R.id.rbCelsius) {
            if (inputValue < ABS_ZERO_CELSIUS) {
                showError("Celsius temperature cannot be below absolute zero (-273.15 °C).", showEmptyOrIncompleteError);
                etTempInput.setError("Below -273.15 °C");
                return;
            }
            double fahrenheit = (inputValue * 9.0 / 5.0) + 32.0;
            double kelvin = inputValue + 273.15;
            displayConvertedResults(fahrenheit, "°F", kelvin, "K");
        } else if (checkedId == R.id.rbFahrenheit) {
            if (inputValue < ABS_ZERO_FAHRENHEIT) {
                showError("Fahrenheit temperature cannot be below absolute zero (-459.67 °F).", showEmptyOrIncompleteError);
                etTempInput.setError("Below -459.67 °F");
                return;
            }
            double celsius = (inputValue - 32.0) * 5.0 / 9.0;
            double kelvin = celsius + 273.15;
            displayConvertedResults(celsius, "°C", kelvin, "K");
        } else if (checkedId == R.id.rbKelvin) {
            if (inputValue < ABS_ZERO_KELVIN) {
                showError("Kelvin temperature cannot be below absolute zero (0 K).", showEmptyOrIncompleteError);
                etTempInput.setError("Below 0 K");
                return;
            }
            double celsius = inputValue - 273.15;
            double fahrenheit = celsius * 9.0 / 5.0 + 32.0;
            displayConvertedResults(celsius, "°C", fahrenheit, "°F");
        } else {
            showError("Please select a source temperature unit.", showEmptyOrIncompleteError);
        }
    }

    private boolean isIncompleteSignOrDot(String raw) {
        return "-".equals(raw) || "+".equals(raw) || ".".equals(raw)
                || "-.".equals(raw) || "+.".equals(raw);
    }

    private void displayConvertedResults(double firstVal, String firstUnit,
                                         double secondVal, String secondUnit) {
        etTempInput.setError(null);
        tvTempError.setVisibility(View.GONE);
        tvConvertedFirst.setText(String.format(Locale.US, "%.2f %s", normalizeZero(firstVal), firstUnit));
        tvConvertedSecond.setText(String.format(Locale.US, "%.2f %s", normalizeZero(secondVal), secondUnit));
    }

    private double normalizeZero(double value) {
        return Math.abs(value) < 0.005 ? 0.0 : value;
    }

    private void showError(String message, boolean showToast) {
        tvTempError.setText(message);
        tvTempError.setVisibility(View.VISIBLE);
        clearResultPlaceholders();
        if (showToast) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    private void clearResultPlaceholders() {
        int checkedId = rgSourceUnit.getCheckedRadioButtonId();
        if (checkedId == R.id.rbFahrenheit) {
            tvConvertedFirst.setText("-- °C");
            tvConvertedSecond.setText("-- K");
        } else if (checkedId == R.id.rbKelvin) {
            tvConvertedFirst.setText("-- °C");
            tvConvertedSecond.setText("-- °F");
        } else {
            tvConvertedFirst.setText("-- °F");
            tvConvertedSecond.setText("-- K");
        }
    }
}
