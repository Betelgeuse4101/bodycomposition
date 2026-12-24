package com.example.bodycomposition;

import android.app.Activity;
import android.widget.TextView;

import com.example.bodycomposition.database.MeasurementEntity;
import com.example.bodycomposition.models.BodyComposition;
import com.example.bodycomposition.models.CalculationResult;
import com.example.bodycomposition.models.CalculationResult.Component;

final class MeasurementSummary {
    private final Activity screen;

    MeasurementSummary(Activity screen) {
        this.screen = screen;
    }

    void show(BodyComposition input, CalculationResult result) {
        showHeader(input.getName(), input.getAge(), input.getHeight(), input.getWeight(), result.getBmi());
        showComponent(R.id.tvFatValue, result.getFat());
        showComponent(R.id.tvMuscleValue, result.getMuscle());
        showComponent(R.id.tvBoneValue, result.getBone());
        showComponent(R.id.tvRemainingValue, result.getRemaining());
        showDerived(result.getSpecificGravity(), result.getWaterPercentage());
    }

    void show(MeasurementEntity entry) {
        showHeader(entry.getName(), entry.getAge(), entry.getHeight(), entry.getWeight(), entry.getBmi());
        showComponent(R.id.tvFatValue, entry.getFatAbsolute(), entry.getFatPercentage());
        showComponent(R.id.tvMuscleValue, entry.getMuscleAbsolute(), entry.getMusclePercentage());
        showComponent(R.id.tvBoneValue, entry.getBoneAbsolute(), entry.getBonePercentage());
        showComponent(R.id.tvRemainingValue, entry.getRemainingAbsolute(), entry.getRemainingPercentage());
        showDerived(entry.getSpecificGravity(), entry.getWaterPercent());
    }

    private void showHeader(String name, int age, double height, double weight, double bmi) {
        text(R.id.tvUserName, R.string.result_name_age, name, age);
        text(R.id.result_measurements, R.string.result_measurements, height, weight);
        text(R.id.tvBMI, R.string.result_bmi_value, bmi);
    }

    private void showComponent(int id, Component component) {
        showComponent(id, component.getMassKg(), component.getPercentage());
    }

    private void showComponent(int id, double massKg, double percent) {
        text(id, R.string.result_mass_and_share, massKg, percent);
    }

    private void showDerived(double gravity, double water) {
        text(R.id.tvSpecificGravity, R.string.result_density, gravity);
        text(R.id.tvWaterPercent, R.string.result_percent, water);
    }

    private void text(int id, int format, Object... args) {
        TextView view = screen.findViewById(id);
        view.setText(screen.getString(format, args));
    }
}
