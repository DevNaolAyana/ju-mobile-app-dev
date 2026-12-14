package com.example.miniprojects;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

public class Project3WordCounterActivity extends AppCompatActivity {

    private static final int TARGET_CHAR_LIMIT = 150;
    private static final int WARNING_THRESHOLD = 130;

    private View rootView;
    private EditText etTextInput;
    private ProgressBar progressChars;
    private TextView tvCharCount;
    private TextView tvWordCount;
    private TextView tvLimitWarning;
    private Button btnUndoClear;

    private int defaultCharTextColor;
    private ColorStateList defaultProgressTint;
    private String lastClearedText = null;
    private boolean isRestoringText = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_project3_word_counter);
        rootView = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etTextInput = findViewById(R.id.etTextInput);
        progressChars = findViewById(R.id.progressChars);
        tvCharCount = findViewById(R.id.tvCharCount);
        tvWordCount = findViewById(R.id.tvWordCount);
        tvLimitWarning = findViewById(R.id.tvLimitWarning);
        Button btnClearText = findViewById(R.id.btnClearText);
        btnUndoClear = findViewById(R.id.btnUndoClear);

        defaultCharTextColor = tvCharCount.getCurrentTextColor();
        defaultProgressTint = progressChars.getProgressTintList();

        etTextInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!isRestoringText && s.length() > 0 && lastClearedText != null) {
                    lastClearedText = null;
                    btnUndoClear.setEnabled(false);
                }
                updateCounts(s.toString());
            }
        });

        btnClearText.setOnClickListener(v -> clearTextWithUndo());
        btnUndoClear.setOnClickListener(v -> restoreClearedText());

        updateCounts("");
    }

    private void updateCounts(String text) {
        int charCount = text.length();
        String trimmed = text.trim();
        int wordCount = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;

        tvCharCount.setText(String.format(Locale.US, "Characters: %d / %d", charCount, TARGET_CHAR_LIMIT));
        tvWordCount.setText(String.format(Locale.US, "Words: %d", wordCount));
        progressChars.setProgress(Math.min(charCount, TARGET_CHAR_LIMIT));

        int warningRed = ContextCompat.getColor(this, R.color.warning_red);
        if (charCount > TARGET_CHAR_LIMIT) {
            int overBy = charCount - TARGET_CHAR_LIMIT;
            tvCharCount.setTextColor(warningRed);
            progressChars.setProgressTintList(ColorStateList.valueOf(warningRed));
            tvLimitWarning.setText(String.format(
                    Locale.US,
                    "Limit exceeded by %d character%s!",
                    overBy,
                    overBy == 1 ? "" : "s"
            ));
            tvLimitWarning.setVisibility(View.VISIBLE);
        } else if (charCount > WARNING_THRESHOLD) {
            int remaining = TARGET_CHAR_LIMIT - charCount;
            tvCharCount.setTextColor(warningRed);
            progressChars.setProgressTintList(ColorStateList.valueOf(warningRed));
            tvLimitWarning.setText(String.format(
                    Locale.US,
                    "Approaching limit! (%d remaining)",
                    remaining
            ));
            tvLimitWarning.setVisibility(View.VISIBLE);
        } else {
            tvCharCount.setTextColor(defaultCharTextColor);
            progressChars.setProgressTintList(defaultProgressTint);
            tvLimitWarning.setVisibility(View.GONE);
        }
    }

    private void clearTextWithUndo() {
        String currentText = etTextInput.getText().toString();
        if (currentText.isEmpty()) {
            Toast.makeText(this, "Text field is already empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        lastClearedText = currentText;
        btnUndoClear.setEnabled(true);
        etTextInput.setText("");

        Snackbar.make(rootView, "Text cleared", Snackbar.LENGTH_LONG)
                .setAction("Undo", v -> restoreClearedText())
                .show();
    }

    private void restoreClearedText() {
        if (lastClearedText == null) {
            return;
        }
        String textToRestore = lastClearedText;
        lastClearedText = null;
        btnUndoClear.setEnabled(false);

        isRestoringText = true;
        etTextInput.setText(textToRestore);
        etTextInput.setSelection(textToRestore.length());
        isRestoringText = false;
    }
}
