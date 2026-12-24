package com.example.bodycomposition;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.bodycomposition.database.MeasurementEntity;
import com.example.bodycomposition.database.MeasurementRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HistoryViewModel extends AndroidViewModel {
    private final MeasurementRepository repository;
    private final MutableLiveData<List<MeasurementEntity>> measurements = new MutableLiveData<>();
    private final MutableLiveData<MeasurementEntity> measurement = new MutableLiveData<>();
    private final MutableLiveData<Integer> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> clearing = new MutableLiveData<>(false);

    public HistoryViewModel(@NonNull Application application) {
        super(application);
        repository = new MeasurementRepository(application);
    }

    LiveData<List<MeasurementEntity>> measurements() {
        return measurements;
    }

    LiveData<MeasurementEntity> measurement() {
        return measurement;
    }

    LiveData<Integer> error() {
        return error;
    }

    LiveData<Boolean> clearing() {
        return clearing;
    }

    void load() {
        error.setValue(null);
        repository.runOnIo(this::readHistory);
    }

    private void readHistory() {
        try {
            measurements.postValue(Collections.unmodifiableList(new ArrayList<>(repository.list())));
        } catch (RuntimeException failure) {
            error.postValue(R.string.history_load_failed);
        }
    }

    void loadDetail(long id) {
        error.setValue(null);
        repository.runOnIo(() -> {
            try {
                MeasurementEntity entry = repository.find(id);
                if (entry == null) {
                    error.postValue(R.string.history_missing);
                } else {
                    measurement.postValue(entry);
                }
            } catch (RuntimeException failure) {
                error.postValue(R.string.history_load_failed);
            }
        });
    }

    void clear() {
        if (Boolean.TRUE.equals(clearing.getValue())) {
            return;
        }
        clearing.setValue(true);
        error.setValue(null);
        repository.runOnIo(() -> {
            try {
                repository.clear();
                readHistory();
            } catch (RuntimeException failure) {
                error.postValue(R.string.history_clear_failed);
            } finally {
                clearing.postValue(false);
            }
        });
    }
}
