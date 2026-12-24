package com.example.bodycomposition;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.method.TextKeyListener;
import android.view.View;
import android.view.ViewParent;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.bodycomposition.models.BodyComposition;
import com.example.bodycomposition.utils.Calculations;
import com.example.bodycomposition.utils.MeasurementInput;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.function.Function;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etName, etAge, etHeight, etWeight;
    private TextInputEditText etSkinfoldChest, etSkinfoldAbdominal, etSkinfoldThigh, etSkinfoldTriceps;
    private TextInputEditText etSkinfoldSubscapular, etSkinfoldSuprailiac, etSkinfoldMidaxillary, etSkinfoldCalf;
    private TextInputEditText etCircumferenceArm, etCircumferenceForearm, etCircumferenceThigh, etCircumferenceCalf;
    private TextInputEditText etDiameterArm, etDiameterForearm, etDiameterThigh, etDiameterCalf;
    private RadioGroup rgGender;
    private TextView tvError;
    private TextView tvGenderError;
    private TextInputLayout layoutSkinfoldCalf;
    private TextInputLayout fieldWithError;
    private TextInputEditText[] measurementFields;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        applyWindowInsets();
        initViews();
        setupInputFields();
        setupGenderListener();
        setupButtons();
        setupBackPressedCallback();
    }

    private void applyWindowInsets() {
        View scrollView = findViewById(R.id.measurementScroll);
        ViewCompat.setOnApplyWindowInsetsListener(scrollView, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        });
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
        tvError = findViewById(R.id.tvError);
        tvGenderError = findViewById(R.id.tvGenderError);
        layoutSkinfoldCalf = findViewById(R.id.layoutSkinfoldCalf);
        measurementFields = new TextInputEditText[]{
                etHeight, etWeight,
                etSkinfoldChest, etSkinfoldAbdominal, etSkinfoldThigh, etSkinfoldTriceps,
                etSkinfoldSubscapular, etSkinfoldSuprailiac, etSkinfoldMidaxillary, etSkinfoldCalf,
                etCircumferenceArm, etCircumferenceForearm, etCircumferenceThigh, etCircumferenceCalf,
                etDiameterArm, etDiameterForearm, etDiameterThigh, etDiameterCalf
        };
    }

    private void setupInputFields() {
        TextWatcher clearInputErrors = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                clearFieldAndCalculationErrors();
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        };
        etName.addTextChangedListener(clearInputErrors);
        setNumericKeyboard(etAge, InputType.TYPE_CLASS_NUMBER);
        etAge.addTextChangedListener(clearInputErrors);
        for (TextInputEditText field : measurementFields) {
            setNumericKeyboard(field, InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            field.addTextChangedListener(clearInputErrors);
        }
    }

    private void setNumericKeyboard(TextInputEditText field, int inputType) {
        // Keep pasted text intact so validation can report errors instead of dropping characters.
        field.setKeyListener(TextKeyListener.getInstance());
        field.setRawInputType(inputType);
    }

    private void setupGenderListener() {
        rgGender.setOnCheckedChangeListener((group, checkedId) -> {
            tvGenderError.setVisibility(View.GONE);
            clearFieldAndCalculationErrors();
            if (checkedId == R.id.rbFemale) {
                layoutSkinfoldCalf.setVisibility(View.GONE);
                etSkinfoldCalf.setText("");
            } else {
                layoutSkinfoldCalf.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupButtons() {
        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        findViewById(R.id.btnInstructions).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, InstructionsActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        findViewById(R.id.btnClear).setOnClickListener(v -> clearAllFields());

        findViewById(R.id.btnHistory).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void calculate() {
        clearFieldAndCalculationErrors();
        BodyComposition data;
        try {
            String name = readField(etName, MeasurementInput::name, R.string.measurement_error_name);
            int genderSelection = rgGender.getCheckedRadioButtonId();
            if (genderSelection != R.id.rbMale && genderSelection != R.id.rbFemale) {
                tvGenderError.setVisibility(View.VISIBLE);
                findViewById(R.id.rbMale).requestFocus();
                scrollIntoView(tvGenderError);
                return;
            }
            data = createBodyCompositionFromInputs(name, genderSelection == R.id.rbMale);
        } catch (InvalidFieldException error) {
            showFieldError(error.field, error.messageId);
            return;
        }

        try {
            Calculations.calculateAllComponents(data);
        } catch (IllegalArgumentException invalidMeasurements) {
            tvError.setText(R.string.measurement_error_inconsistent);
            tvError.setVisibility(View.VISIBLE);
            scrollIntoView(tvError);
            return;
        }

        Intent intent = new Intent(this, ResultsActivity.class);
        intent.putExtra("body_composition", data);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void clearAllFields() {
        etName.setText("");
        etAge.setText("");
        for (TextInputEditText field : measurementFields) {
            field.setText("");
        }

        rgGender.clearCheck();
        tvGenderError.setVisibility(View.GONE);
        clearFieldAndCalculationErrors();
        layoutSkinfoldCalf.setVisibility(View.VISIBLE);
    }

    private BodyComposition createBodyCompositionFromInputs(String name, boolean male) {
        int age = readField(etAge, MeasurementInput::age, R.string.measurement_error_age);
        double height = readMeasurement(etHeight);
        double weight = readMeasurement(etWeight);

        double skinfoldChest = readMeasurement(etSkinfoldChest);
        double skinfoldAbdominal = readMeasurement(etSkinfoldAbdominal);
        double skinfoldThigh = readMeasurement(etSkinfoldThigh);
        double skinfoldTriceps = readMeasurement(etSkinfoldTriceps);
        double skinfoldSubscapular = readMeasurement(etSkinfoldSubscapular);
        double skinfoldSuprailiac = readMeasurement(etSkinfoldSuprailiac);
        double skinfoldMidaxillary = readMeasurement(etSkinfoldMidaxillary);
        double skinfoldCalf = male ? readMeasurement(etSkinfoldCalf) : 0;

        double circumferenceArm = readMeasurement(etCircumferenceArm);
        double circumferenceForearm = readMeasurement(etCircumferenceForearm);
        double circumferenceThigh = readMeasurement(etCircumferenceThigh);
        double circumferenceCalf = readMeasurement(etCircumferenceCalf);

        double diameterArm = readMeasurement(etDiameterArm);
        double diameterForearm = readMeasurement(etDiameterForearm);
        double diameterThigh = readMeasurement(etDiameterThigh);
        double diameterCalf = readMeasurement(etDiameterCalf);

        return new BodyComposition(name, male ? "M" : "F", age, height, weight,
                skinfoldChest, skinfoldAbdominal, skinfoldThigh, skinfoldTriceps,
                skinfoldSubscapular, skinfoldSuprailiac, skinfoldMidaxillary, skinfoldCalf,
                circumferenceArm, circumferenceForearm, circumferenceThigh, circumferenceCalf,
                diameterArm, diameterForearm, diameterThigh, diameterCalf);
    }

    private double readMeasurement(TextInputEditText field) {
        return readField(field, MeasurementInput::measurement, R.string.measurement_error_number);
    }

    private <T> T readField(TextInputEditText field, Function<CharSequence, T> parser,
                            @StringRes int messageId) {
        try {
            return parser.apply(field.getText());
        } catch (IllegalArgumentException invalidValue) {
            throw new InvalidFieldException(field, messageId, invalidValue);
        }
    }

    private void showFieldError(TextInputEditText field, @StringRes int messageId) {
        ViewParent parent = field.getParent();
        while (parent != null && !(parent instanceof TextInputLayout)) {
            parent = parent.getParent();
        }
        if (parent instanceof TextInputLayout) {
            fieldWithError = (TextInputLayout) parent;
            fieldWithError.setError(getText(messageId));
        } else {
            field.setError(getText(messageId));
        }
        field.requestFocus();
        scrollIntoView(fieldWithError != null ? fieldWithError : field);
    }

    private void scrollIntoView(View view) {
        view.post(() -> view.requestRectangleOnScreen(new Rect(0, 0, view.getWidth(), view.getHeight())));
    }

    private void clearFieldAndCalculationErrors() {
        if (fieldWithError != null) {
            fieldWithError.setError(null);
            fieldWithError = null;
        }
        tvError.setVisibility(View.GONE);
    }

    private static final class InvalidFieldException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private final TextInputEditText field;
        private final int messageId;

        private InvalidFieldException(TextInputEditText field, @StringRes int messageId, Throwable cause) {
            super(cause);
            this.field = field;
            this.messageId = messageId;
        }
    }
}
