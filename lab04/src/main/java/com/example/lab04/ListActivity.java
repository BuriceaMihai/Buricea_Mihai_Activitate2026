package com.example.lab04;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ListActivity extends AppCompatActivity {

    private ArrayList<MotorBike> bikeList;
    private MotorBikeAdapter adapter;
    private int editedPosition = -1;

    private ActivityResultLauncher<Intent> editLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        ListView lvBikes = findViewById(R.id.lvBikes);

        bikeList = MainActivity.bikeList;

        adapter = new MotorBikeAdapter(bikeList, getApplicationContext(), R.layout.item_motorbike);
        lvBikes.setAdapter(adapter);

        editLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null && editedPosition != -1) {
                        Bundle bundle = result.getData().getExtras();
                        if (bundle != null) {
                            MotorBike updatedBike;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                updatedBike = bundle.getParcelable("new_bike", MotorBike.class);
                            } else {
                                updatedBike = bundle.getParcelable("new_bike");
                            }

                            if (updatedBike != null) {
                                bikeList.set(editedPosition, updatedBike);
                                adapter.notifyDataSetChanged();
                                Toast.makeText(this, "MotorBike updated!", Toast.LENGTH_SHORT).show();
                            }
                        }
                        editedPosition = -1;
                    }
                }
        );
        lvBikes.setOnItemClickListener((parent, view, position, id) -> {
            editedPosition = position;
            MotorBike selectedBike = bikeList.get(position);

            Intent intent = new Intent(ListActivity.this, AddAiActivity.class);
            Bundle bundle = new Bundle();
            bundle.putParcelable("edit_bike", selectedBike);
            intent.putExtras(bundle);

            editLauncher.launch(intent);
        });

        lvBikes.setOnItemLongClickListener((parent, view, position, id) -> {
            bikeList.remove(position);
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "MotorBike deleted!", Toast.LENGTH_SHORT).show();
            return true;
        });
    }
}