package com.example.internalcalculator;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.transition.Slide;
import android.transition.TransitionManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.internalcalculator.adapter.SubjectAdapter;
import com.example.internalcalculator.db.AppDatabase;
import com.example.internalcalculator.model.Subject;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private SubjectAdapter adapter;
    private AppDatabase database;
    private Toolbar toolbar;
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private TextView textOverallAverage;
    private View cardOverallAverage;
    private View homeLayout;
    private View internalMarksLayout;
    private View sgpaLayout;
    private ViewGroup contentContainer;
    
    private boolean isInternalMode = false;
    private boolean isSgpaMode = false;
    private long backPressedTime;
    private Toast backToast;

    // SGPA UI Components
    private TextInputLayout layoutNumSubjects;
    private TextInputEditText editNumSubjects;
    private LinearLayout sgpaSubjectsContainer;
    private MaterialCardView sgpaResultCard;
    private TextView textSgpaResult;
    private List<SubjectInput> sgpaSubjectInputs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        contentContainer = findViewById(R.id.contentContainer);
        homeLayout = findViewById(R.id.homeLayout);
        internalMarksLayout = findViewById(R.id.internalMarksLayout);
        sgpaLayout = findViewById(R.id.sgpaLayout);
        textOverallAverage = findViewById(R.id.textOverallAverage);
        cardOverallAverage = findViewById(R.id.cardOverallAverage);

        // Modern Back Press Handling
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (isInternalMode || isSgpaMode) {
                    showHome();
                } else {
                    // We are on Home page
                    if (backPressedTime + 2000 > System.currentTimeMillis()) {
                        if (backToast != null) backToast.cancel();
                        finish();
                    } else {
                        backToast = Toast.makeText(MainActivity.this, "Press back again to exit", Toast.LENGTH_SHORT);
                        backToast.show();
                    }
                    backPressedTime = System.currentTimeMillis();
                }
            }
        });

        // Sidebar Setup
        toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Important: Use the dispatcher for toolbar navigation clicks
        toggle.setToolbarNavigationClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_sgpa) {
                showSgpa();
            } else if (id == R.id.nav_internal) {
                showInternalMarks();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Dashboard/Welcome Screen Buttons
        findViewById(R.id.btnInternalMarksDashboard).setOnClickListener(v -> showInternalMarks());
        findViewById(R.id.btnSgpaDashboard).setOnClickListener(v -> showSgpa());

        // Internal Marks Setup
        database = AppDatabase.getInstance(this);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewSubjects);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectAdapter();
        recyclerView.setAdapter(adapter);

        ExtendedFloatingActionButton fab = findViewById(R.id.fabAddSubject);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditSubjectActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0) fab.shrink();
                else if (dy < 0) fab.extend();
            }
        });

        adapter.setOnSubjectClickListener(new SubjectAdapter.OnSubjectClickListener() {
            @Override
            public void onEditClick(Subject subject) {
                Intent intent = new Intent(MainActivity.this, AddEditSubjectActivity.class);
                intent.putExtra(AddEditSubjectActivity.EXTRA_ID, subject.getId());
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }

            @Override
            public void onDeleteClick(Subject subject) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Subject")
                        .setMessage("Are you sure you want to delete '" + subject.getName() + "'?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            new Thread(() -> {
                                database.subjectDao().delete(subject);
                                runOnUiThread(MainActivity.this::loadSubjects);
                            }).start();
                            Toast.makeText(MainActivity.this, "Subject deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        // SGPA Setup
        layoutNumSubjects = findViewById(R.id.layoutNumSubjects);
        editNumSubjects = findViewById(R.id.editNumSubjects);
        sgpaSubjectsContainer = findViewById(R.id.sgpaSubjectsContainer);
        sgpaResultCard = findViewById(R.id.sgpaResultCard);
        textSgpaResult = findViewById(R.id.textSgpaResult);

        findViewById(R.id.btnGenerateFields).setOnClickListener(v -> generateSgpaFields());
        findViewById(R.id.btnCalculateSgpa).setOnClickListener(v -> calculateSgpa());

        // Initial state
        homeLayout.setVisibility(View.VISIBLE);
        internalMarksLayout.setVisibility(View.GONE);
        sgpaLayout.setVisibility(View.GONE);
    }

    private void showHome() {
        if (!isInternalMode && !isSgpaMode) return;

        Slide slide = new Slide(Gravity.START);
        slide.setDuration(300);
        TransitionManager.beginDelayedTransition(contentContainer, slide);

        isInternalMode = false;
        isSgpaMode = false;
        homeLayout.setVisibility(View.VISIBLE);
        internalMarksLayout.setVisibility(View.GONE);
        sgpaLayout.setVisibility(View.GONE);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Score Engine");
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
        
        // Morph back to Hamburger
        animateHamburger(false);
        toggle.setDrawerIndicatorEnabled(true);
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
        
        hideKeyboard();
    }

    private void showInternalMarks() {
        if (isInternalMode) return;

        Slide slide = new Slide(Gravity.END);
        slide.setDuration(300);
        TransitionManager.beginDelayedTransition(contentContainer, slide);

        isInternalMode = true;
        isSgpaMode = false;
        homeLayout.setVisibility(View.GONE);
        internalMarksLayout.setVisibility(View.VISIBLE);
        sgpaLayout.setVisibility(View.GONE);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Internal Marks");
        }
        
        // Morph Hamburger to Arrow and enable back navigation
        animateHamburger(true);
        toggle.setDrawerIndicatorEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        loadSubjects();
    }

    private void showSgpa() {
        if (isSgpaMode) return;

        Slide slide = new Slide(Gravity.END);
        slide.setDuration(300);
        TransitionManager.beginDelayedTransition(contentContainer, slide);

        isInternalMode = false;
        isSgpaMode = true;
        homeLayout.setVisibility(View.GONE);
        internalMarksLayout.setVisibility(View.GONE);
        sgpaLayout.setVisibility(View.VISIBLE);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("SGPA Calculator");
        }

        // Morph Hamburger to Arrow and enable back navigation
        animateHamburger(true);
        toggle.setDrawerIndicatorEnabled(false);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
    }

    private void animateHamburger(boolean toArrow) {
        float start = toArrow ? 0f : 1f;
        float end = toArrow ? 1f : 0f;
        ValueAnimator anim = ValueAnimator.ofFloat(start, end);
        anim.addUpdateListener(valueAnimator -> {
            float slideOffset = (Float) valueAnimator.getAnimatedValue();
            toggle.onDrawerSlide(drawerLayout, slideOffset);
        });
        anim.setDuration(300);
        anim.start();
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

    private void generateSgpaFields() {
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

        sgpaSubjectsContainer.removeAllViews();
        sgpaSubjectInputs.clear();
        sgpaResultCard.setVisibility(View.GONE);

        for (int i = 1; i <= num; i++) {
            addSgpaSubjectField(i);
        }
        findViewById(R.id.btnCalculateSgpa).setVisibility(View.VISIBLE);
    }

    private void addSgpaSubjectField(int index) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, 16);

        TextInputLayout gpLayout = new TextInputLayout(this, null, com.google.android.material.R.style.Widget_Material3_TextInputLayout_OutlinedBox);
        LinearLayout.LayoutParams gpParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        gpParams.setMarginEnd(8);
        gpLayout.setLayoutParams(gpParams);
        gpLayout.setHint("Sub " + index + " GP");
        TextInputEditText gpEdit = new TextInputEditText(gpLayout.getContext());
        gpEdit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        gpLayout.addView(gpEdit);

        TextInputLayout creditLayout = new TextInputLayout(this, null, com.google.android.material.R.style.Widget_Material3_TextInputLayout_OutlinedBox);
        LinearLayout.LayoutParams creditParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        creditLayout.setLayoutParams(creditParams);
        creditLayout.setHint("Credits");
        TextInputEditText creditEdit = new TextInputEditText(creditLayout.getContext());
        creditEdit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        creditLayout.addView(creditEdit);

        row.addView(gpLayout);
        row.addView(creditLayout);
        sgpaSubjectsContainer.addView(row);

        sgpaSubjectInputs.add(new SubjectInput(gpEdit, creditEdit));
    }

    private void calculateSgpa() {
        hideKeyboard();
        double totalWeightedPoints = 0;
        double totalCredits = 0;

        try {
            for (SubjectInput input : sgpaSubjectInputs) {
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
            sgpaResultCard.setVisibility(View.VISIBLE);
            textSgpaResult.setText(String.format(Locale.getDefault(), "%.2f", sgpa));

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isInternalMode) {
            loadSubjects();
        }
    }

    private void loadSubjects() {
        new Thread(() -> {
            List<Subject> subjects = database.subjectDao().getAllSubjects();
            runOnUiThread(() -> {
                adapter.setSubjects(subjects);
                updateOverallAverage(subjects);
                cardOverallAverage.setVisibility(subjects.isEmpty() ? View.GONE : View.VISIBLE);
            });
        }).start();
    }

    private void updateOverallAverage(List<Subject> subjects) {
        if (subjects.isEmpty()) {
            textOverallAverage.setText("0.00");
            return;
        }

        double total = 0;
        for (Subject subject : subjects) {
            total += subject.calculateOverallTotal();
        }
        double overallAverage = total / subjects.size();
        textOverallAverage.setText(String.format(Locale.getDefault(), "%.2f", overallAverage));
    }

    @Override
    public void onBackPressed() {
        getOnBackPressedDispatcher().onBackPressed();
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
