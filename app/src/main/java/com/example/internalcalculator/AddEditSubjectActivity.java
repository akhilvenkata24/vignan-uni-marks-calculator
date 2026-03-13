package com.example.internalcalculator;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

import com.example.internalcalculator.db.AppDatabase;
import com.example.internalcalculator.model.Subject;
import com.google.android.material.tabs.TabLayout;

public class AddEditSubjectActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "com.example.internalcalculator.EXTRA_ID";

    private EditText editTextName;
    private EditText mid1PreT1, mid1T1, mid1T2, mid1T3, mid1T4, mid1T5A1, mid1T5A2, mid1T5A3, mid1T5A4;
    private EditText mid2PreT1, mid2T1, mid2T2, mid2T3, mid2T4, mid2T5A1, mid2T5A2, mid2T5A3, mid2T5A4;
    private LinearLayout mid1Container, mid2Container, mainContainer;
    private NestedScrollView nestedScrollView;
    private int subjectId = -1;
    private Subject currentSubject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_subject);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        nestedScrollView = findViewById(R.id.nestedScrollView);
        mainContainer = (LinearLayout) nestedScrollView.getChildAt(0);
        
        initViews();
        setupDynamicKeyboardBehavior();

        subjectId = getIntent().getIntExtra(EXTRA_ID, -1);
        if (subjectId != -1) {
            getSupportActionBar().setTitle("Edit Subject");
            new Thread(() -> {
                currentSubject = AppDatabase.getInstance(this).subjectDao().getSubjectById(subjectId);
                runOnUiThread(this::fillFields);
            }).start();
        } else {
            getSupportActionBar().setTitle("Add Subject");
        }

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    mid1Container.setVisibility(View.VISIBLE);
                    mid2Container.setVisibility(View.GONE);
                } else {
                    mid1Container.setVisibility(View.GONE);
                    mid2Container.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        findViewById(R.id.buttonSave).setOnClickListener(v -> saveSubject());
    }

    private void initViews() {
        editTextName = findViewById(R.id.editTextSubjectName);
        mid1PreT1 = findViewById(R.id.mid1PreT1);
        mid1T1 = findViewById(R.id.mid1T1);
        mid1T2 = findViewById(R.id.mid1T2);
        mid1T3 = findViewById(R.id.mid1T3);
        mid1T4 = findViewById(R.id.mid1T4);
        mid1T5A1 = findViewById(R.id.mid1T5A1);
        mid1T5A2 = findViewById(R.id.mid1T5A2);
        mid1T5A3 = findViewById(R.id.mid1T5A3);
        mid1T5A4 = findViewById(R.id.mid1T5A4);

        mid2PreT1 = findViewById(R.id.mid2PreT1);
        mid2T1 = findViewById(R.id.mid2T1);
        mid2T2 = findViewById(R.id.mid2T2);
        mid2T3 = findViewById(R.id.mid2T3);
        mid2T4 = findViewById(R.id.mid2T4);
        mid2T5A1 = findViewById(R.id.mid2T5A1);
        mid2T5A2 = findViewById(R.id.mid2T5A2);
        mid2T5A3 = findViewById(R.id.mid2T5A3);
        mid2T5A4 = findViewById(R.id.mid2T5A4);

        mid1Container = findViewById(R.id.mid1Container);
        mid2Container = findViewById(R.id.mid2Container);
    }

    private void setupDynamicKeyboardBehavior() {
        // Track keyboard visibility and height using WindowInsets
        ViewCompat.setOnApplyWindowInsetsListener(mainContainer, (v, insets) -> {
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            Insets systemInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            
            // Exact height of the keyboard
            int keyboardHeight = imeInsets.bottom - systemInsets.bottom;
            
            // Only apply padding if the keyboard is visible
            if (insets.isVisible(WindowInsetsCompat.Type.ime())) {
                mainContainer.setPadding(
                    mainContainer.getPaddingLeft(),
                    mainContainer.getPaddingTop(),
                    mainContainer.getPaddingRight(),
                    Math.max(0, keyboardHeight + 100) // Add padding equal to keyboard + comfort margin
                );

                // Auto-scroll to current focused field
                View focusedView = getCurrentFocus();
                if (focusedView instanceof EditText) {
                    v.postDelayed(() -> {
                        Rect rect = new Rect();
                        focusedView.getDrawingRect(rect);
                        nestedScrollView.offsetDescendantRectToMyCoords(focusedView, rect);
                        // Position the field in the upper third of the visible area
                        nestedScrollView.smoothScrollTo(0, rect.top - 150);
                    }, 100);
                }
            } else {
                // Keyboard closed, reset padding to default 20dp
                int p = (int) (20 * getResources().getDisplayMetrics().density);
                mainContainer.setPadding(p, p, p, p);
            }
            return insets;
        });
    }

    private void fillFields() {
        if (currentSubject == null) return;
        editTextName.setText(currentSubject.getName());
        mid1PreT1.setText(String.valueOf(currentSubject.getMid1PreT1()));
        mid1T1.setText(String.valueOf(currentSubject.getMid1T1()));
        mid1T2.setText(String.valueOf(currentSubject.getMid1T2()));
        mid1T3.setText(String.valueOf(currentSubject.getMid1T3()));
        mid1T4.setText(String.valueOf(currentSubject.getMid1T4()));
        mid1T5A1.setText(String.valueOf(currentSubject.getMid1T5A1()));
        mid1T5A2.setText(String.valueOf(currentSubject.getMid1T5A2()));
        mid1T5A3.setText(String.valueOf(currentSubject.getMid1T5A3()));
        mid1T5A4.setText(String.valueOf(currentSubject.getMid1T5A4()));

        mid2PreT1.setText(String.valueOf(currentSubject.getMid2PreT1()));
        mid2T1.setText(String.valueOf(currentSubject.getMid2T1()));
        mid2T2.setText(String.valueOf(currentSubject.getMid2T2()));
        mid2T3.setText(String.valueOf(currentSubject.getMid2T3()));
        mid2T4.setText(String.valueOf(currentSubject.getMid2T4()));
        mid2T5A1.setText(String.valueOf(currentSubject.getMid2T5A1()));
        mid2T5A2.setText(String.valueOf(currentSubject.getMid2T5A2()));
        mid2T5A3.setText(String.valueOf(currentSubject.getMid2T5A3()));
        mid2T5A4.setText(String.valueOf(currentSubject.getMid2T5A4()));
    }

    private void saveSubject() {
        String name = editTextName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter subject name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentSubject == null) {
            currentSubject = new Subject(name);
        } else {
            currentSubject.setName(name);
        }

        currentSubject.setMid1PreT1(getDouble(mid1PreT1));
        currentSubject.setMid1T1(getDouble(mid1T1));
        currentSubject.setMid1T2(getDouble(mid1T2));
        currentSubject.setMid1T3(getDouble(mid1T3));
        currentSubject.setMid1T4(getDouble(mid1T4));
        currentSubject.setMid1T5A1(getDouble(mid1T5A1));
        currentSubject.setMid1T5A2(getDouble(mid1T5A2));
        currentSubject.setMid1T5A3(getDouble(mid1T5A3));
        currentSubject.setMid1T5A4(getDouble(mid1T5A4));

        currentSubject.setMid2PreT1(getDouble(mid2PreT1));
        currentSubject.setMid2T1(getDouble(mid2T1));
        currentSubject.setMid2T2(getDouble(mid2T2));
        currentSubject.setMid2T3(getDouble(mid2T3));
        currentSubject.setMid2T4(getDouble(mid2T4));
        currentSubject.setMid2T5A1(getDouble(mid2T5A1));
        currentSubject.setMid2T5A2(getDouble(mid2T5A2));
        currentSubject.setMid2T5A3(getDouble(mid2T5A3));
        currentSubject.setMid2T5A4(getDouble(mid2T5A4));

        new Thread(() -> {
            if (subjectId == -1) {
                AppDatabase.getInstance(AddEditSubjectActivity.this).subjectDao().insert(currentSubject);
            } else {
                AppDatabase.getInstance(AddEditSubjectActivity.this).subjectDao().update(currentSubject);
            }
            runOnUiThread(() -> {
                Toast.makeText(AddEditSubjectActivity.this, "Subject Saved", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    private double getDouble(EditText editText) {
        String val = editText.getText().toString();
        if (val.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }
}
