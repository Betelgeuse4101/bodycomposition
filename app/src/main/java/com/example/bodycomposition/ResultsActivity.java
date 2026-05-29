package com.example.bodycomposition;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bodycomposition.database.AppDatabase;
import com.example.bodycomposition.database.MeasurementEntity;
import com.example.bodycomposition.models.BodyComposition;
import com.example.bodycomposition.utils.Calculations;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;

import java.util.Map;

public class ResultsActivity extends AppCompatActivity {

    private TextView tvUserName, tvBMI, tvHeight, tvWeight, tvBMIStatus;
    private TextView tvFatValue, tvMuscleValue, tvBoneValue, tvRemainingValue;
    private TextView tvFatInterpretation, tvMuscleInterpretation, tvBoneInterpretation, tvRecommendations;
    private TextView tvSpecificGravity, tvWaterPercent;
    private ProgressBar progressFat, progressMuscle, progressBone;
    private MaterialButton btnNewCalculation, btnSaveMeasurement, btnHistory;

    private BodyComposition data;
    private Map<String, Object> results;
    private double bmi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        initViews();
        getDataFromIntent();
        calculateResults();
        displayResults();
        setupButtons();
        setupBackPressedCallback();

        saveMeasurementToDatabase();
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tvUserName);
        tvBMI = findViewById(R.id.tvBMI);
        tvHeight = findViewById(R.id.tvHeight);
        tvWeight = findViewById(R.id.tvWeight);
        tvBMIStatus = findViewById(R.id.tvBMIStatus);

        tvFatValue = findViewById(R.id.tvFatValue);
        tvMuscleValue = findViewById(R.id.tvMuscleValue);
        tvBoneValue = findViewById(R.id.tvBoneValue);
        tvRemainingValue = findViewById(R.id.tvRemainingValue);

        tvFatInterpretation = findViewById(R.id.tvFatInterpretation);
        tvMuscleInterpretation = findViewById(R.id.tvMuscleInterpretation);
        tvBoneInterpretation = findViewById(R.id.tvBoneInterpretation);
        tvRecommendations = findViewById(R.id.tvRecommendations);

        tvSpecificGravity = findViewById(R.id.tvSpecificGravity);
        tvWaterPercent = findViewById(R.id.tvWaterPercent);

        progressFat = findViewById(R.id.progressFat);
        progressMuscle = findViewById(R.id.progressMuscle);
        progressBone = findViewById(R.id.progressBone);

        btnNewCalculation = findViewById(R.id.btnNewCalculation);
        btnSaveMeasurement = findViewById(R.id.btnSaveMeasurement);
        btnHistory = findViewById(R.id.btnHistory);
    }

    private void getDataFromIntent() {
        data = (BodyComposition) getIntent().getSerializableExtra("body_composition");
    }

    private void calculateResults() {
        results = Calculations.calculateAllComponents(data);
        bmi = Calculations.calculateBMI(data.getHeight(), data.getWeight());
    }

    @SuppressWarnings("unchecked")
    private void displayResults() {
        Map<String, Double> fat = (Map<String, Double>) results.get("fat");
        Map<String, Double> muscle = (Map<String, Double>) results.get("muscle");
        Map<String, Double> bone = (Map<String, Double>) results.get("bone");
        Map<String, Double> remaining = (Map<String, Double>) results.get("remaining");
        double specificGravity = (double) results.get("specificGravity");
        double waterPercent = (double) results.get("waterPercent");

        tvUserName.setText(data.getName() + ", " + data.getAge() + " лет");
        tvBMI.setText(String.valueOf(bmi));
        tvHeight.setText(data.getHeight() + " см");
        tvWeight.setText(data.getWeight() + " кг");

        String bmiStatus = Calculations.getBMIInterpretation(bmi);
        tvBMIStatus.setText(bmiStatus);
        tvBMIStatus.setBackgroundColor(Calculations.getBMIColor(bmi));

        double fatPercent = fat.get("percentage");
        double musclePercent = muscle.get("percentage");
        double bonePercent = bone.get("percentage");

        tvFatValue.setText(String.format("%.1f кг (%.1f%%)", fat.get("absolute"), fatPercent));
        tvMuscleValue.setText(String.format("%.1f кг (%.1f%%)", muscle.get("absolute"), musclePercent));
        tvBoneValue.setText(String.format("%.1f кг (%.1f%%)", bone.get("absolute"), bonePercent));
        tvRemainingValue.setText(String.format("%.1f кг (%.1f%%)",
                remaining.get("absolute"), remaining.get("percentage")));

        tvSpecificGravity.setText(String.format("%.3f г/см³", specificGravity));
        tvWaterPercent.setText(String.format("%.1f%%", waterPercent));

        progressFat.setProgress(Math.min(50, (int) Math.round(fatPercent)));
        progressMuscle.setProgress(Math.min(60, (int) Math.round(musclePercent)));
        progressBone.setProgress(Math.min(20, (int) Math.round(bonePercent)));

        setFatInterpretation(fatPercent);
        setMuscleInterpretation(musclePercent);
        setBoneInterpretation(bonePercent);
        setRecommendations(fatPercent, musclePercent, bonePercent, waterPercent);
    }

    private void setFatInterpretation(double fatPercent) {
        String interpretation;
        String normText;

        if (data.getGender().equals("M")) {
            normText = " (норма 12-15%)";
            if (fatPercent < 8) interpretation = "Сухая форма";
            else if (fatPercent < 12) interpretation = "Низкий уровень (спортивная форма)";
            else if (fatPercent <= 18) interpretation = "Нормальный уровень (здоровый диапазон)";
            else if (fatPercent <= 25) interpretation = "Повышенный уровень";
            else interpretation = "Высокий уровень (ожирение)";
        } else {
            normText = " (норма 18-24%)";
            if (fatPercent < 12) interpretation = "Крайне низкий уровень - следует обратиться к врачу";
            else if (fatPercent < 18) interpretation = "Низкий уровень (спортивная форма)";
            else if (fatPercent <= 28) interpretation = "Нормальный уровень (здоровый диапазон)";
            else if (fatPercent <= 35) interpretation = "Повышенный уровень";
            else interpretation = "Высокий уровень (ожирение)";
        }
        tvFatInterpretation.setText(interpretation + normText);
    }

    private void setMuscleInterpretation(double musclePercent) {
        String interpretation;
        String normText = " (норма 32-54%)";

        if (musclePercent < 30) interpretation = "Ниже нормы - требуется развитие мышечной массы";
        else if (musclePercent < 38) interpretation = "Удовлетворительный уровень";
        else if (musclePercent <= 45) interpretation = "Хороший уровень";
        else if (musclePercent <= 54) interpretation = "Отличный уровень (спортивная норма)";
        else interpretation = "Элитный уровень (превышает норму)";

        tvMuscleInterpretation.setText(interpretation + normText);
    }

    private void setBoneInterpretation(double bonePercent) {
        String interpretation;
        String normText;

        if (data.getGender().equals("M")) {
            normText = " (норма 6-12%)";
            if (bonePercent < 6) interpretation = "Ниже нормы - риск остеопороза";
            else if (bonePercent <= 12) interpretation = "Нормальный уровень";
            else interpretation = "Крепкий костяк (выше нормы)";
        } else {
            normText = " (норма 4.5-10%)";
            if (bonePercent < 4.5) interpretation = "Ниже нормы - риск остеопороза";
            else if (bonePercent <= 10) interpretation = "Нормальный уровень";
            else interpretation = "Крепкий костяк (выше нормы)";
        }

        tvBoneInterpretation.setText(interpretation + normText);
    }

    private void setRecommendations(double fatPercent, double musclePercent, double bonePercent, double waterPercent) {
        StringBuilder recommendations = new StringBuilder();

        if (data.getGender().equals("M")) {
            if (fatPercent > 22) {
                recommendations.append("• Рекомендация по жиру: снижение калорийности питания, увеличение аэробных нагрузок (бег, плавание, велоспорт) 3-4 раза в неделю.\n");
            }
        } else {
            if (fatPercent > 30) {
                recommendations.append("• Рекомендация по жиру: снижение калорийности питания, увеличение аэробных нагрузок 3-4 раза в неделю.\n");
            } else if (fatPercent < 10) {
                recommendations.append("• Рекомендация по жиру: обратите внимание на достаточное питание. Слишком низкий процент жира может привести к проблемам со здоровьем.\n");
            }
        }

        if (musclePercent < 38) {
            recommendations.append("• Рекомендация по мышцам: добавьте силовые тренировки 2-3 раза в неделю. Рекомендуемые упражнения: приседания, отжимания, подтягивания, жимы. 3-4 подхода по 8-12 повторений.\n");
        } else if (musclePercent > 52) {
            recommendations.append("• Отличная мышечная масса! Поддерживайте силовые тренировки 2 раза в неделю.\n");
        }

        if (bonePercent < 9) {
            recommendations.append("• Рекомендация для укрепления костной ткани: увеличьте потребление кальция (молочные продукты, кунжут, зелень), добавьте витамин D, выполняйте упражнения с весом (ходьба, бег, прыжки).\n");
        }

        if (waterPercent < 55) {
            recommendations.append("• Рекомендация по водному балансу: пейте больше воды (не менее 30 мл на 1 кг веса тела). Ограничьте кофеин и сладкие напитки.\n");
        } else if (waterPercent > 70) {
            recommendations.append("• Хороший водный баланс! Продолжайте поддерживать нормальный питьевой режим.\n");
        }

        if (bmi > 27) {
            recommendations.append("• Рекомендация по снижению веса: консультация диетолога, дефицит калорий 300-500 ккал/день, увеличение физической активности.\n");
        } else if (bmi < 18.5) {
            recommendations.append("• Рекомендация по набору веса: увеличьте калорийность рациона за счет белковой пищи и сложных углеводов.\n");
        }

        if (recommendations.length() == 0) {
            recommendations.append("Отличные показатели! Все компоненты тела в норме. Продолжайте поддерживать здоровый образ жизни: сбалансированное питание, регулярные тренировки, достаточный сон.");
        }

        tvRecommendations.setText(recommendations.toString());
    }

    private void saveMeasurementToDatabase() {
        new Thread(() -> {
            try {
                Map<String, Double> fat = (Map<String, Double>) results.get("fat");
                Map<String, Double> muscle = (Map<String, Double>) results.get("muscle");
                Map<String, Double> bone = (Map<String, Double>) results.get("bone");
                Map<String, Double> remaining = (Map<String, Double>) results.get("remaining");
                double specificGravity = (double) results.get("specificGravity");
                double waterPercent = (double) results.get("waterPercent");

                MeasurementEntity entity = new MeasurementEntity();
                entity.setName(data.getName());
                entity.setGender(data.getGender());
                entity.setAge(data.getAge());
                entity.setHeight(data.getHeight());
                entity.setWeight(data.getWeight());
                entity.setFatAbsolute(fat.get("absolute"));
                entity.setFatPercentage(fat.get("percentage"));
                entity.setMuscleAbsolute(muscle.get("absolute"));
                entity.setMusclePercentage(muscle.get("percentage"));
                entity.setBoneAbsolute(bone.get("absolute"));
                entity.setBonePercentage(bone.get("percentage"));
                entity.setRemainingAbsolute(remaining.get("absolute"));
                entity.setRemainingPercentage(remaining.get("percentage"));
                entity.setSpecificGravity(specificGravity);
                entity.setWaterPercent(waterPercent);
                entity.setBmi(bmi);
                entity.setJsonData(new Gson().toJson(data));

                AppDatabase.getInstance(this).measurementDao().insert(entity);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Результат сохранен в историю", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void setupButtons() {
        btnNewCalculation.setOnClickListener(v -> {
            Intent intent = new Intent(ResultsActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(ResultsActivity.this, HistoryActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(ResultsActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }
}