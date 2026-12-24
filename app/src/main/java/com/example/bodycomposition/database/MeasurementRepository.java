package com.example.bodycomposition.database;

import android.content.Context;

import com.example.bodycomposition.models.BodyComposition;
import com.example.bodycomposition.models.CalculationResult;
import com.google.gson.Gson;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public final class MeasurementRepository {
    private static final Executor IO = Executors.newSingleThreadExecutor();
    private final AppDatabase database;
    private final MeasurementDao dao;

    public MeasurementRepository(Context context) {
        database = AppDatabase.getInstance(context);
        dao = database.measurementDao();
    }

    public void runOnIo(Runnable operation) {
        IO.execute(operation);
    }

    public long save(String attemptId, BodyComposition input, CalculationResult result) {
        String saveKey = new Gson().toJson(Collections.singletonMap("saveAttemptId", attemptId));
        return database.runInTransaction(() -> {
            Long savedId = dao.findSavedAttempt(saveKey);
            return savedId != null ? savedId : dao.insert(toEntity(input, result, saveKey));
        });
    }

    private static MeasurementEntity toEntity(BodyComposition input, CalculationResult result,
                                              String saveKey) {
        MeasurementEntity entity = new MeasurementEntity();
        entity.setName(input.getName());
        entity.setGender(input.getGender());
        entity.setAge(input.getAge());
        entity.setHeight(input.getHeight());
        entity.setWeight(input.getWeight());
        entity.setFatAbsolute(result.getFat().getMassKg());
        entity.setFatPercentage(result.getFat().getPercentage());
        entity.setMuscleAbsolute(result.getMuscle().getMassKg());
        entity.setMusclePercentage(result.getMuscle().getPercentage());
        entity.setBoneAbsolute(result.getBone().getMassKg());
        entity.setBonePercentage(result.getBone().getPercentage());
        entity.setRemainingAbsolute(result.getRemaining().getMassKg());
        entity.setRemainingPercentage(result.getRemaining().getPercentage());
        entity.setSpecificGravity(result.getSpecificGravity());
        entity.setWaterPercent(result.getWaterPercentage());
        entity.setBmi(result.getBmi());
        // Keep the existing column compatible with legacy rows while avoiding new raw-data copies.
        entity.setJsonData(saveKey);
        return entity;
    }

    public List<MeasurementEntity> list() {
        return dao.getAllMeasurements();
    }

    public MeasurementEntity find(long id) {
        return dao.getMeasurementById(id);
    }

    public void clear() {
        dao.deleteAll();
    }
}
