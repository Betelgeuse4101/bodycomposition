package com.example.bodycomposition;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bodycomposition.models.BodyComposition;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etName, etAge, etHeight, etWeight;
    private TextInputEditText etSkinfoldChest, etSkinfoldAbdominal, etSkinfoldThigh, etSkinfoldTriceps;
    private TextInputEditText etSkinfoldSubscapular, etSkinfoldSuprailiac, etSkinfoldMidaxillary, etSkinfoldCalf;
    private TextInputEditText etCircumferenceArm, etCircumferenceForearm, etCircumferenceThigh, etCircumferenceCalf;
    private TextInputEditText etDiameterArm, etDiameterForearm, etDiameterThigh, etDiameterCalf;
    private RadioGroup rgGender;
    private MaterialButton btnCalculate, btnInstructions, btnClear, btnHistory;
    private TextView tvError;
    private TextInputLayout layoutSkinfoldCalf;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupGenderListener();
        setupButtons();
        setupBackPressedCallback();
    }

    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);

        etSkinfoldChest = findViewById(R.id.etSkinfoldChest);
        etSkinfoldAbdominal = findViewById(R.id.etSkinfoldAbdominal);
        etSkinfoldThigh = findViewById(R.id.etSkinfoldThigh);
        etSkinfoldTriceps = findViewById(R.id.etSkinfoldTriceps);
        etSkinfoldSubscapular = findViewById(R.id.etSkinfoldSubscapular);
        etSkinfoldSuprailiac = findViewById(R.id.etSkinfoldSuprailiac);
        etSkinfoldMidaxillary = findViewById(R.id.etSkinfoldMidaxillary);
        etSkinfoldCalf = findViewById(R.id.etSkinfoldCalf);

        etCircumferenceArm = findViewById(R.id.etCircumferenceArm);
        etCircumferenceForearm = findViewById(R.id.etCircumferenceForearm);
        etCircumferenceThigh = findViewById(R.id.etCircumferenceThigh);
        etCircumferenceCalf = findViewById(R.id.etCircumferenceCalf);

        etDiameterArm = findViewById(R.id.etDiameterArm);
        etDiameterForearm = findViewById(R.id.etDiameterForearm);
        etDiameterThigh = findViewById(R.id.etDiameterThigh);
        etDiameterCalf = findViewById(R.id.etDiameterCalf);

        rgGender = findViewById(R.id.rgGender);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnInstructions = findViewById(R.id.btnInstructions);
        btnClear = findViewById(R.id.btnClear);
        btnHistory = findViewById(R.id.btnHistory);
        tvError = findViewById(R.id.tvError);
        layoutSkinfoldCalf = findViewById(R.id.layoutSkinfoldCalf);
    }

    private void setupGenderListener() {
        rgGender.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbFemale) {
                layoutSkinfoldCalf.setVisibility(View.GONE);
                etSkinfoldCalf.setText("");
            } else {
                layoutSkinfoldCalf.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupButtons() {
        btnCalculate.setOnClickListener(v -> {
            if (validateInputs()) {
                try {
                    BodyComposition data = createBodyCompositionFromInputs();
                    Intent intent = new Intent(MainActivity.this, ResultsActivity.class);
                    intent.putExtra("body_composition", data);
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                } catch (NumberFormatException e) {
                    showError("Пожалуйста, введите корректные числовые значения");
                }
            }
        });

        btnInstructions.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, InstructionsActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnClear.setOnClickListener(v -> clearAllFields());

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void clearAllFields() {
        etName.setText("");
        etAge.setText("");
        etHeight.setText("");
        etWeight.setText("");

        etSkinfoldChest.setText("");
        etSkinfoldAbdominal.setText("");
        etSkinfoldThigh.setText("");
        etSkinfoldTriceps.setText("");
        etSkinfoldSubscapular.setText("");
        etSkinfoldSuprailiac.setText("");
        etSkinfoldMidaxillary.setText("");
        etSkinfoldCalf.setText("");

        etCircumferenceArm.setText("");
        etCircumferenceForearm.setText("");
        etCircumferenceThigh.setText("");
        etCircumferenceCalf.setText("");

        etDiameterArm.setText("");
        etDiameterForearm.setText("");
        etDiameterThigh.setText("");
        etDiameterCalf.setText("");

        rgGender.clearCheck();
        tvError.setVisibility(View.GONE);

        // Показываем поле для складки голени по умолчанию (для мужчин)
        layoutSkinfoldCalf.setVisibility(View.VISIBLE);
    }

    private boolean validateInputs() {
        String error = null;

        if (TextUtils.isEmpty(etName.getText())) {
            error = "Пожалуйста, введите имя";
        } else if (rgGender.getCheckedRadioButtonId() == -1) {
            error = "Пожалуйста, выберите пол";
        } else if (TextUtils.isEmpty(etAge.getText())) {
            error = "Пожалуйста, введите возраст";
        } else if (TextUtils.isEmpty(etHeight.getText())) {
            error = "Пожалуйста, введите рост";
        } else if (TextUtils.isEmpty(etWeight.getText())) {
            error = "Пожалуйста, введите вес";
        } else if (TextUtils.isEmpty(etSkinfoldChest.getText())) {
            error = "Пожалуйста, введите складку на груди";
        } else if (TextUtils.isEmpty(etSkinfoldAbdominal.getText())) {
            error = "Пожалуйста, введите складку на животе";
        } else if (TextUtils.isEmpty(etSkinfoldThigh.getText())) {
            error = "Пожалуйста, введите складку на бедре";
        } else if (TextUtils.isEmpty(etSkinfoldTriceps.getText())) {
            error = "Пожалуйста, введите складку на трицепсе";
        } else if (TextUtils.isEmpty(etSkinfoldSubscapular.getText())) {
            error = "Пожалуйста, введите подлопаточную складку";
        } else if (TextUtils.isEmpty(etSkinfoldSuprailiac.getText())) {
            error = "Пожалуйста, введите надподвздошную складку";
        } else if (TextUtils.isEmpty(etSkinfoldMidaxillary.getText())) {
            error = "Пожалуйста, введите подмышечную складку";
        } else if (rgGender.getCheckedRadioButtonId() == R.id.rbMale &&
                TextUtils.isEmpty(etSkinfoldCalf.getText())) {
            error = "Пожалуйста, введите складку на голени";
        } else if (TextUtils.isEmpty(etCircumferenceArm.getText())) {
            error = "Пожалуйста, введите окружность плеча";
        } else if (TextUtils.isEmpty(etCircumferenceForearm.getText())) {
            error = "Пожалуйста, введите окружность предплечья";
        } else if (TextUtils.isEmpty(etCircumferenceThigh.getText())) {
            error = "Пожалуйста, введите окружность бедра";
        } else if (TextUtils.isEmpty(etCircumferenceCalf.getText())) {
            error = "Пожалуйста, введите окружность голени";
        } else if (TextUtils.isEmpty(etDiameterArm.getText())) {
            error = "Пожалуйста, введите диаметр плеча";
        } else if (TextUtils.isEmpty(etDiameterForearm.getText())) {
            error = "Пожалуйста, введите диаметр предплечья";
        } else if (TextUtils.isEmpty(etDiameterThigh.getText())) {
            error = "Пожалуйста, введите диаметр бедра";
        } else if (TextUtils.isEmpty(etDiameterCalf.getText())) {
            error = "Пожалуйста, введите диаметр голени";
        }

        if (error != null) {
            showError(error);
            return false;
        }

        tvError.setVisibility(View.GONE);
        return true;
    }

    private BodyComposition createBodyCompositionFromInputs() {
        String name = etName.getText().toString();
        String gender = rgGender.getCheckedRadioButtonId() == R.id.rbMale ? "M" : "F";
        int age = Integer.parseInt(etAge.getText().toString());
        double height = Double.parseDouble(etHeight.getText().toString());
        double weight = Double.parseDouble(etWeight.getText().toString());

        double skinfoldChest = Double.parseDouble(etSkinfoldChest.getText().toString());
        double skinfoldAbdominal = Double.parseDouble(etSkinfoldAbdominal.getText().toString());
        double skinfoldThigh = Double.parseDouble(etSkinfoldThigh.getText().toString());
        double skinfoldTriceps = Double.parseDouble(etSkinfoldTriceps.getText().toString());
        double skinfoldSubscapular = Double.parseDouble(etSkinfoldSubscapular.getText().toString());
        double skinfoldSuprailiac = Double.parseDouble(etSkinfoldSuprailiac.getText().toString());
        double skinfoldMidaxillary = Double.parseDouble(etSkinfoldMidaxillary.getText().toString());

        double skinfoldCalf = 0;
        if (gender.equals("M") && !TextUtils.isEmpty(etSkinfoldCalf.getText())) {
            skinfoldCalf = Double.parseDouble(etSkinfoldCalf.getText().toString());
        }

        double circumferenceArm = Double.parseDouble(etCircumferenceArm.getText().toString());
        double circumferenceForearm = Double.parseDouble(etCircumferenceForearm.getText().toString());
        double circumferenceThigh = Double.parseDouble(etCircumferenceThigh.getText().toString());
        double circumferenceCalf = Double.parseDouble(etCircumferenceCalf.getText().toString());

        double diameterArm = Double.parseDouble(etDiameterArm.getText().toString());
        double diameterForearm = Double.parseDouble(etDiameterForearm.getText().toString());
        double diameterThigh = Double.parseDouble(etDiameterThigh.getText().toString());
        double diameterCalf = Double.parseDouble(etDiameterCalf.getText().toString());

        return new BodyComposition(name, gender, age, height, weight,
                skinfoldChest, skinfoldAbdominal, skinfoldThigh, skinfoldTriceps,
                skinfoldSubscapular, skinfoldSuprailiac, skinfoldMidaxillary, skinfoldCalf,
                circumferenceArm, circumferenceForearm, circumferenceThigh, circumferenceCalf,
                diameterArm, diameterForearm, diameterThigh, diameterCalf);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }
}