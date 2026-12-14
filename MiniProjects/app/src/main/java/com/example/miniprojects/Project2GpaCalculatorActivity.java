package com.example.miniprojects;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class Project2GpaCalculatorActivity extends AppCompatActivity {

    private static final int MAX_COURSES = 5;
    private static final String[] CREDIT_OPTIONS = {"2", "3", "4", "5"};

    private final LinearLayout[] courseRows = new LinearLayout[MAX_COURSES];
    private final EditText[] markInputs = new EditText[MAX_COURSES];
    private final Spinner[] creditSpinners = new Spinner[MAX_COURSES];
    private final TextView[] gradeOutputs = new TextView[MAX_COURSES];
    private final int[] selectedCredits = new int[MAX_COURSES];

    private TextView tvSemesterGpa;
    private TextView tvTotalCredits;
    private TextView tvGpaError;
    private int activeCourseCount = MAX_COURSES;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_project2_gpa_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        courseRows[0] = findViewById(R.id.rowCourse1);
        courseRows[1] = findViewById(R.id.rowCourse2);
        courseRows[2] = findViewById(R.id.rowCourse3);
        courseRows[3] = findViewById(R.id.rowCourse4);
        courseRows[4] = findViewById(R.id.rowCourse5);

        markInputs[0] = findViewById(R.id.etMark1);
        markInputs[1] = findViewById(R.id.etMark2);
        markInputs[2] = findViewById(R.id.etMark3);
        markInputs[3] = findViewById(R.id.etMark4);
        markInputs[4] = findViewById(R.id.etMark5);

        creditSpinners[0] = findViewById(R.id.spCredits1);
        creditSpinners[1] = findViewById(R.id.spCredits2);
        creditSpinners[2] = findViewById(R.id.spCredits3);
        creditSpinners[3] = findViewById(R.id.spCredits4);
        creditSpinners[4] = findViewById(R.id.spCredits5);

        gradeOutputs[0] = findViewById(R.id.tvGrade1);
        gradeOutputs[1] = findViewById(R.id.tvGrade2);
        gradeOutputs[2] = findViewById(R.id.tvGrade3);
        gradeOutputs[3] = findViewById(R.id.tvGrade4);
        gradeOutputs[4] = findViewById(R.id.tvGrade5);

        tvSemesterGpa = findViewById(R.id.tvSemesterGpa);
        tvTotalCredits = findViewById(R.id.tvTotalCredits);
        tvGpaError = findViewById(R.id.tvGpaError);

        RadioGroup rgCourseCount = findViewById(R.id.rgCourseCount);
        Button btnCalculateGpa = findViewById(R.id.btnCalculateGpa);
        Button btnClearGpa = findViewById(R.id.btnClearGpa);

        setupSpinners();

        rgCourseCount.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbCourses3) {
                activeCourseCount = 3;
            } else if (checkedId == R.id.rbCourses4) {
                activeCourseCount = 4;
            } else {
                activeCourseCount = 5;
            }
            updateVisibleCourseRows();
            resetResultsOnly();
        });

        btnCalculateGpa.setOnClickListener(v -> calculateSemesterGpa());

        btnClearGpa.setOnClickListener(v ->
                Toast.makeText(this, "Long press Clear to reset all courses.", Toast.LENGTH_SHORT).show()
        );

        btnClearGpa.setOnLongClickListener(v -> {
            resetForm();
            Toast.makeText(this, "Form cleared.", Toast.LENGTH_SHORT).show();
            return true;
        });

        updateVisibleCourseRows();
    }

    private void setupSpinners() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                CREDIT_OPTIONS
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        for (int i = 0; i < MAX_COURSES; i++) {
            final int courseIndex = i;
            selectedCredits[i] = 3;
            creditSpinners[i].setAdapter(adapter);
            creditSpinners[i].setSelection(1); // Default to 3 credit hours
            creditSpinners[i].setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    String value = CREDIT_OPTIONS[position];
                    selectedCredits[courseIndex] = Integer.parseInt(value);
                    tvSemesterGpa.setText("Semester GPA: --");
                    tvTotalCredits.setText("Total Credit Hours: --");
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    selectedCredits[courseIndex] = -1;
                }
            });
        }
    }

    private void updateVisibleCourseRows() {
        for (int i = 0; i < MAX_COURSES; i++) {
            courseRows[i].setVisibility(i < activeCourseCount ? View.VISIBLE : View.GONE);
            if (i >= activeCourseCount) {
                markInputs[i].setError(null);
            }
        }
    }

    private void calculateSemesterGpa() {
        tvGpaError.setVisibility(View.GONE);

        double totalWeightedPoints = 0.0;
        int totalCredits = 0;

        for (int i = 0; i < activeCourseCount; i++) {
            EditText etMark = markInputs[i];
            etMark.setError(null);

            String rawMark = etMark.getText().toString().trim();
            if (rawMark.isEmpty()) {
                showValidationError(etMark, "Course " + (i + 1) + " mark is required.");
                return;
            }

            double mark;
            try {
                mark = Double.parseDouble(rawMark);
            } catch (NumberFormatException e) {
                showValidationError(etMark, "Course " + (i + 1) + " mark must be numeric.");
                return;
            }

            if (Double.isNaN(mark) || Double.isInfinite(mark) || mark < 0.0 || mark > 100.0) {
                showValidationError(etMark, "Course " + (i + 1) + " mark must be between 0 and 100.");
                return;
            }

            int credits = selectedCredits[i];
            if (credits < 2 || credits > 5) {
                showGeneralError("Select valid credit hours (2–5) for Course " + (i + 1) + ".");
                return;
            }

            String letterGrade = getLetterGrade(mark);
            double gradePoint = getGradePoint(mark);
            gradeOutputs[i].setText(letterGrade);

            totalWeightedPoints += gradePoint * credits;
            totalCredits += credits;
        }

        if (totalCredits <= 0) {
            showGeneralError("Total credit hours must be greater than zero.");
            return;
        }

        double gpa = totalWeightedPoints / totalCredits;
        tvSemesterGpa.setText(String.format(Locale.US, "Semester GPA: %.2f", gpa));
        tvTotalCredits.setText(String.format(Locale.US, "Total Credit Hours: %d", totalCredits));
    }

    private String getLetterGrade(double mark) {
        if (mark >= 85.0) return "A";
        if (mark >= 80.0) return "A-";
        if (mark >= 75.0) return "B+";
        if (mark >= 70.0) return "B";
        if (mark >= 65.0) return "B-";
        if (mark >= 60.0) return "C+";
        if (mark >= 50.0) return "C";
        if (mark >= 45.0) return "C-";
        if (mark >= 40.0) return "D";
        return "F";
    }

    private double getGradePoint(double mark) {
        if (mark >= 85.0) return 4.0;
        if (mark >= 80.0) return 3.75;
        if (mark >= 75.0) return 3.5;
        if (mark >= 70.0) return 3.0;
        if (mark >= 65.0) return 2.75;
        if (mark >= 60.0) return 2.5;
        if (mark >= 50.0) return 2.0;
        if (mark >= 45.0) return 1.75;
        if (mark >= 40.0) return 1.0;
        return 0.0;
    }

    private void showValidationError(EditText targetInput, String message) {
        targetInput.setError(message);
        targetInput.requestFocus();
        showGeneralError(message);
    }

    private void showGeneralError(String message) {
        tvGpaError.setText(message);
        tvGpaError.setVisibility(View.VISIBLE);
        resetResultsOnly();
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void resetResultsOnly() {
        for (int i = 0; i < MAX_COURSES; i++) {
            gradeOutputs[i].setText("-");
        }
        tvSemesterGpa.setText("Semester GPA: --");
        tvTotalCredits.setText("Total Credit Hours: --");
    }

    private void resetForm() {
        for (int i = 0; i < MAX_COURSES; i++) {
            markInputs[i].setText("");
            markInputs[i].setError(null);
            creditSpinners[i].setSelection(1);
            selectedCredits[i] = 3;
            gradeOutputs[i].setText("-");
        }
        tvGpaError.setVisibility(View.GONE);
        tvSemesterGpa.setText("Semester GPA: --");
        tvTotalCredits.setText("Total Credit Hours: --");
    }
}
