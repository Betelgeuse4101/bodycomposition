package com.example.bodycomposition.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MeasurementDao {
    @Insert
    long insert(MeasurementEntity measurement);

    @Query("SELECT id FROM measurements WHERE jsonData = :saveKey LIMIT 1")
    Long findSavedAttempt(String saveKey);

    @Query("SELECT * FROM measurements ORDER BY timestamp DESC, id DESC")
    List<MeasurementEntity> getAllMeasurements();

    @Query("SELECT * FROM measurements WHERE id = :id")
    MeasurementEntity getMeasurementById(long id);

    @Delete
    void delete(MeasurementEntity measurement);

    @Query("DELETE FROM measurements")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM measurements")
    int getCount();
}
