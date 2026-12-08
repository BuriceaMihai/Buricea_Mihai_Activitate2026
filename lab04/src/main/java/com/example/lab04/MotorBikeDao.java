package com.example.lab04;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MotorBikeDao {
    @Insert
    long insert(MotorBike motorBike);

    @Query("SELECT * FROM motorbikes")
    List<MotorBike> getAll();

    @Query("SELECT * FROM motorbikes WHERE id = :id LIMIT 1")
    MotorBike getById(int id);

    @Query("SELECT * FROM motorbikes WHERE LOWER(brand) LIKE '%' || LOWER(:brand) || '%' LIMIT 1")
    MotorBike getByBrand(String brand);

    @Query("SELECT * FROM motorbikes WHERE category = :category")
    List<MotorBike> getByCategory(String category);

    @Query("SELECT * FROM motorbikes ORDER BY rating DESC")
    List<MotorBike> getAllOrderedByRatingDesc();

    @Query("SELECT COUNT(*) FROM motorbikes")
    int getCount();

    @Update
    void update(MotorBike motorBike);

    @Delete
    void delete(MotorBike motorBike);

    @Query("DELETE FROM motorbikes")
    void deleteAll();
}
