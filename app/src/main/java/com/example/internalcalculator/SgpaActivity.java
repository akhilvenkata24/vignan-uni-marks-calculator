package com.example.internalcalculator;

import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SgpaActivity extends AppCompatActivity {

    private TextInputLayout layoutNumSubjects;
    private TextInputEditText editNumSubjects;
    private LinearLayout subjectsContainer;
    private MaterialCardView resultCard;
    private TextView textResult;
    private List<SubjectInput> subjectInputs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sgpa);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        layoutNumSubjects = findViewById(R.id.layoutNumSubjects);
        editNumSubjects = findViewById(R.id.editNumSubjects);
        subjectsContainer = findViewById(R.id.subjectsContainer);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        findViewById(R.id.btnGenerateFields).setOnClickListener(v -> generateFields());
        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculateSgpa());
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    private void generateFields() {
        hideKeyboard();
        String numStr = editNumSubjects.getText().toString();
        if (numStr.isEmpty()) {
            Toast.makeText(this, "Enter number of subjects", Toast.LENGTH_SHORT).show();
            return;
        }

        int num = Integer.parseInt(numStr);
        if (num <= 0 || num > 15) {
            Toast.makeText(this, "Enter a valid number (1-15)", Toast.LENGTH_SHORT).show();
            return;
        }

        subjectsContainer.removeAllViews();
        subjectInputs.clear();
        resultCard.setVisibility(View.GONE);

        for (int i = 1; i <= num; i++) {
            addSubjectField(i);
        }
        findViewById(R.id.btnCalculate).setVisibility(View.VISIBLE);
    }

    private void addSubjectField(int index) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, 16);

        // Grade Point Input
        TextInputLayout gpLayout = new TextInputLayout(this, null, com.google.android.material.R.style.Widget_Material3_TextInputLayout_OutlinedBox);
        LinearLayout.LayoutParams gpParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        gpParams.setMarginEnd(8);
        gpLayout.setLayoutParams(gpParams);
        gpLayout.setHint("Sub " + index + " GP");
        TextInputEditText gpEdit = new TextInputEditText(gpLayout.getContext());
        gpEdit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        gpLayout.addView(gpEdit);

        // Credits Input
        TextInputLayout creditLayout = new TextInputLayout(this, null, com.google.android.material.R.style.Widget_Material3_TextInputLayout_OutlinedBox);
        LinearLayout.LayoutParams creditParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        creditLayout.setLayoutParams(creditParams);
        creditLayout.setHint("Credits");
        TextInputEditText creditEdit = new TextInputEditText(creditLayout.getContext());
        creditEdit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        creditLayout.addView(creditEdit);

        row.addView(gpLayout);
        row.addView(creditLayout);
        subjectsContainer.addView(row);

        subjectInputs.add(new SubjectInput(gpEdit, creditEdit));
    }

    private void calculateSgpa() {
        hideKeyboard();
        double totalWeightedPoints = 0;
        double totalCredits = 0;

        try {
            for (SubjectInput input : subjectInputs) {
                String gpStr = input.gpEdit.getText().toString();
                String creditStr = input.creditEdit.getText().toString();

                if (gpStr.isEmpty() || creditStr.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                double gp = Double.parseDouble(gpStr);
                double credit = Double.parseDouble(creditStr);

                totalWeightedPoints += (gp * credit);
                totalCredits += credit;
            }

            if (totalCredits == 0) {
                Toast.makeText(this, "Total credits cannot be zero", Toast.LENGTH_SHORT).show();
                return;
            }

            double sgpa = totalWeightedPoints / totalCredits;
            resultCard.setVisibility(View.VISIBLE);
            textResult.setText(String.format(Locale.getDefault(), "SGPA: %.2f", sgpa));

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private static class SubjectInput {
        TextInputEditText gpEdit;
        TextInputEditText creditEdit;

        SubjectInput(TextInputEditText gpEdit, TextInputEditText creditEdit) {
            this.gpEdit = gpEdit;
            this.creditEdit = creditEdit;
        }
    }
}
