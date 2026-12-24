package com.example.bodycomposition;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.bodycomposition.database.MeasurementRepository;
import com.example.bodycomposition.models.BodyComposition;
import com.example.bodycomposition.models.CalculationResult;
import com.example.bodycomposition.utils.Calculations;

public final class ResultsViewModel extends AndroidViewModel {
    enum SaveState { READY, SAVING, SAVED, ERROR }

    private final MeasurementRepository repository;
    private final MutableLiveData<SaveState> saveState = new MutableLiveData<>(SaveState.READY);
    private CalculationResult result;

    public ResultsViewModel(@NonNull Application application) {
        super(application);
        repository = new MeasurementRepository(application);
    }

    CalculationResult calculate(BodyComposition input) {
        if (result == null) {
            result = Calculations.calculateAllComponents(input);
        }
        return result;
    }

    LiveData<SaveState> saveState() {
        return saveState;
    }

    void restoreSaved(boolean saved) {
        if (saved && saveState.getValue() == SaveState.READY) {
            saveState.setValue(SaveState.SAVED);
        }
    }

    void save(String attemptId, BodyComposition input) {
        SaveState current = saveState.getValue();
        if (current == SaveState.SAVING || current == SaveState.SAVED) {
            return;
        }
        CalculationResult snapshot = calculate(input);
        saveState.setValue(SaveState.SAVING);
        repository.runOnIo(() -> {
            try {
                repository.save(attemptId, input, snapshot);
                saveState.postValue(SaveState.SAVED);
            } catch (RuntimeException error) {
                saveState.postValue(SaveState.ERROR);
            }
        });
    }
}
