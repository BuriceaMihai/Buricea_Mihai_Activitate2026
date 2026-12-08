package com.example.lab04;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {MotorBike.class}, version = 1, exportSchema = false)
public abstract class MotorBikeDatabase extends RoomDatabase {

    private static volatile MotorBikeDatabase instance;
    public static final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();

    public abstract MotorBikeDao motorBikeDao();

    public static MotorBikeDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (MotorBikeDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            MotorBikeDatabase.class,
                            "motorbikes_db"
                    ).fallbackToDestructiveMigration(true).build();
                }
            }
        }
        return instance;
    }
}
