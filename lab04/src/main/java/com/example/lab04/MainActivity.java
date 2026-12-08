package com.example.lab04;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult;
    public static ArrayList<MotorBike> bikeList = new ArrayList<>();
    private ActivityResultLauncher<Intent> launcher;
    private MotorBike lastAddedBike;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvResult = findViewById(R.id.tvResult);
        Button btnAddStandard = findViewById(R.id.btnAddStandard);
        Button btnAddAi = findViewById(R.id.btnAddAi);
        Button btnViewList = findViewById(R.id.btnViewList);

        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bundle bundle = result.getData().getExtras();
                        if (bundle != null) {
                            MotorBike bike;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                bike = bundle.getParcelable("new_bike", MotorBike.class);
                            } else {
                                //noinspection deprecation
                                bike = bundle.getParcelable("new_bike");
                            }

                            if (bike != null) {
                                lastAddedBike = bike;
                                bikeList.add(bike);
                                Toast.makeText(this, "MotorBike added!", Toast.LENGTH_SHORT).show();
                                refreshDbCount();
                            }
                        }
                    }
                }
        );

        btnAddStandard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddActivity.class);
            launcher.launch(intent);
        });

        btnAddAi.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddAiActivity.class);
            launcher.launch(intent);
        });

        btnViewList.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListActivity.class);
            intent.putParcelableArrayListExtra("bike_list", bikeList);
            startActivity(intent);
        });

        Button btnViewGallery = findViewById(R.id.btnViewGallery);
        btnViewGallery.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GalleryActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDbCount();
    }

    @SuppressLint("SetTextI18n")
    private void refreshDbCount() {
        MotorBikeDatabase.databaseExecutor.execute(() -> {
            int dbCount = MotorBikeDatabase.getInstance(getApplicationContext())
                    .motorBikeDao()
                    .getCount();

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (lastAddedBike != null) {
                    tvResult.setText("Last Added:\n" + lastAddedBike.toString() + "\n\nTotal in DB: " + dbCount);
                } else {
                    tvResult.setText("Total MotorBikes in DB: " + dbCount);
                }
            });
        });
    }
}
