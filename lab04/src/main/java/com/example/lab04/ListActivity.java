package com.example.lab04;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ListActivity extends AppCompatActivity {

    private final ArrayList<MotorBike> bikeList = new ArrayList<>();
    private MotorBikeAdapter adapter;
    private TextView tvDbStatus;
    private Spinner spFilterCategory;
    private boolean isSpinnerInitialized = false;
    private boolean suppressNextSpinnerEvent = false;

    private ActivityResultLauncher<Intent> editLauncher;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        tvDbStatus = findViewById(R.id.tvDbStatus);
        EditText etSearchBrand = findViewById(R.id.etSearchBrand);
        Button btnSearchBrand = findViewById(R.id.btnSearchBrand);
        spFilterCategory = findViewById(R.id.spFilterCategory);
        Button btnSortRating = findViewById(R.id.btnSortRating);
        Button btnClearAll = findViewById(R.id.btnClearAll);
        ListView lvBikes = findViewById(R.id.lvBikes);

        adapter = new MotorBikeAdapter(bikeList, ListActivity.this, R.layout.item_motorbike);
        lvBikes.setAdapter(adapter);

        String[] filterCategories = {
                "All", "Sport", "Supersport", "Adventure Touring",
                "Naked", "Cruiser", "Enduro", "Off-Road", "Scooter"
        };
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filterCategories
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterCategory.setAdapter(categoryAdapter);

        editLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bundle bundle = result.getData().getExtras();
                        if (bundle != null) {
                            MotorBike updatedBike;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                updatedBike = bundle.getParcelable("new_bike", MotorBike.class);
                            } else {
                                //noinspection deprecation
                                updatedBike = bundle.getParcelable("new_bike");
                            }

                            if (updatedBike != null && updatedBike.getId() > 0) {
                                for (int i = 0; i < MainActivity.bikeList.size(); i++) {
                                    if (MainActivity.bikeList.get(i).getId() == updatedBike.getId()) {
                                        MainActivity.bikeList.set(i, updatedBike);
                                        break;
                                    }
                                }
                            }
                            Toast.makeText(this, "MotorBike updated in DB!", Toast.LENGTH_SHORT).show();
                        }
                        resetCategoryFilterToAll();
                        loadBikes();
                    }
                }
        );

        btnSearchBrand.setOnClickListener(v -> {
            String query = etSearchBrand.getText().toString().trim();
            if (query.isEmpty()) {
                resetCategoryFilterToAll();
                loadBikes();
                return;
            }
            MotorBikeDatabase.databaseExecutor.execute(() -> {
                MotorBikeDao dao = MotorBikeDatabase.getInstance(getApplicationContext()).motorBikeDao();
                MotorBike found = dao.getByBrand(query);
                int totalCount = dao.getCount();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (found != null) {
                        bikeList.clear();
                        bikeList.add(found);
                        adapter.notifyDataSetChanged();
                        tvDbStatus.setText("Saved in DB: " + totalCount + " | Displayed: " + bikeList.size());
                        Toast.makeText(
                                this,
                                "Found: " + found.getBrand() + " (" + found.getCategory() + ")",
                                Toast.LENGTH_SHORT
                        ).show();
                    } else {
                        tvDbStatus.setText("Saved in DB: " + totalCount + " | Displayed: " + bikeList.size());
                        Toast.makeText(this, "No motorbike found for: " + query, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        spFilterCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!isSpinnerInitialized) {
                    isSpinnerInitialized = true;
                    return;
                }
                if (suppressNextSpinnerEvent) {
                    suppressNextSpinnerEvent = false;
                    return;
                }
                String selectedCategory = filterCategories[position];
                if ("All".equals(selectedCategory)) {
                    loadBikes();
                } else {
                    loadBikesByCategory(selectedCategory);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnSortRating.setOnClickListener(v ->
                MotorBikeDatabase.databaseExecutor.execute(() -> {
                    MotorBikeDao dao = MotorBikeDatabase.getInstance(getApplicationContext()).motorBikeDao();
                    List<MotorBike> sortedBikes = dao.getAllOrderedByRatingDesc();
                    int totalCount = dao.getCount();

                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        bikeList.clear();
                        bikeList.addAll(sortedBikes);
                        adapter.notifyDataSetChanged();
                        tvDbStatus.setText("Saved in DB: " + totalCount + " | Displayed: " + bikeList.size());
                        Toast.makeText(this, "Sorted by rating (descending)", Toast.LENGTH_SHORT).show();
                    });
                })
        );

        btnClearAll.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete All")
                .setMessage("Are you sure you want to delete all motorbikes from the database?")
                .setPositiveButton("Delete", (dialog, which) ->
                        MotorBikeDatabase.databaseExecutor.execute(() -> {
                            MotorBikeDatabase.getInstance(getApplicationContext())
                                    .motorBikeDao()
                                    .deleteAll();
                            MainActivity.bikeList.clear();

                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                bikeList.clear();
                                adapter.notifyDataSetChanged();
                                tvDbStatus.setText("Saved in DB: 0 | Displayed: 0");
                                Toast.makeText(this, "All motorbikes deleted!", Toast.LENGTH_SHORT).show();
                            });
                        })
                )
                .setNegativeButton("Cancel", null)
                .show()
        );

        lvBikes.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= bikeList.size()) return;
            MotorBike selectedBike = bikeList.get(position);
            if (selectedBike.getId() > 0) {
                MotorBikeDatabase.databaseExecutor.execute(() -> {
                    MotorBike freshBike = MotorBikeDatabase.getInstance(getApplicationContext())
                            .motorBikeDao()
                            .getById(selectedBike.getId());
                    MotorBike bikeForEdit = freshBike != null ? freshBike : selectedBike;

                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        launchEditActivity(bikeForEdit);
                    });
                });
            } else {
                launchEditActivity(selectedBike);
            }
        });

        lvBikes.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= bikeList.size()) return true;
            MotorBike bikeToDelete = bikeList.remove(position);
            adapter.notifyDataSetChanged();

            if (bikeToDelete.getId() > 0) {
                for (int i = MainActivity.bikeList.size() - 1; i >= 0; i--) {
                    if (MainActivity.bikeList.get(i).getId() == bikeToDelete.getId()) {
                        MainActivity.bikeList.remove(i);
                    }
                }
                MotorBikeDatabase.databaseExecutor.execute(() -> {
                    MotorBikeDao dao = MotorBikeDatabase.getInstance(getApplicationContext()).motorBikeDao();
                    dao.delete(bikeToDelete);
                    int totalCount = dao.getCount();
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        tvDbStatus.setText("Saved in DB: " + totalCount + " | Displayed: " + bikeList.size());
                    });
                });
            } else {
                MainActivity.bikeList.remove(bikeToDelete);
                MotorBikeDatabase.databaseExecutor.execute(() -> {
                    int totalCount = MotorBikeDatabase.getInstance(getApplicationContext())
                            .motorBikeDao()
                            .getCount();
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        tvDbStatus.setText("Saved in DB: " + totalCount + " | Displayed: " + bikeList.size());
                    });
                });
            }

            Toast.makeText(this, "MotorBike deleted!", Toast.LENGTH_SHORT).show();
            return true;
        });

        loadBikes();
    }

    private void resetCategoryFilterToAll() {
        if (spFilterCategory.getSelectedItemPosition() != 0) {
            suppressNextSpinnerEvent = true;
            spFilterCategory.setSelection(0);
        }
    }

    private void launchEditActivity(MotorBike bikeForEdit) {
        Intent intent = new Intent(ListActivity.this, AddAiActivity.class);
        Bundle bundle = new Bundle();
        bundle.putParcelable("edit_bike", bikeForEdit);
        intent.putExtras(bundle);
        editLauncher.launch(intent);
    }

    @SuppressLint("SetTextI18n")
    private void loadBikesByCategory(String category) {
        MotorBikeDatabase.databaseExecutor.execute(() -> {
            MotorBikeDao dao = MotorBikeDatabase.getInstance(getApplicationContext()).motorBikeDao();
            List<MotorBike> filteredBikes = dao.getByCategory(category);
            int totalCount = dao.getCount();

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                bikeList.clear();
                bikeList.addAll(filteredBikes);
                adapter.notifyDataSetChanged();
                tvDbStatus.setText("Saved in DB: " + totalCount + " | Displayed: " + bikeList.size());
            });
        });
    }

    @SuppressLint("SetTextI18n")
    private void loadBikes() {
        MotorBikeDatabase.databaseExecutor.execute(() -> {
            MotorBikeDao dao = MotorBikeDatabase.getInstance(getApplicationContext()).motorBikeDao();
            List<MotorBike> dbBikes = dao.getAll();
            int totalCount = dao.getCount();

            ArrayList<MotorBike> combinedList = new ArrayList<>();
            Set<Integer> dbIds = new HashSet<>();
            for (MotorBike dbBike : dbBikes) {
                combinedList.add(dbBike);
                if (dbBike.getId() > 0) {
                    dbIds.add(dbBike.getId());
                }
            }

            for (MotorBike memBike : MainActivity.bikeList) {
                if (memBike.getId() <= 0 || !dbIds.contains(memBike.getId())) {
                    combinedList.add(memBike);
                }
            }

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                bikeList.clear();
                bikeList.addAll(combinedList);
                adapter.notifyDataSetChanged();
                tvDbStatus.setText("Saved in DB: " + totalCount + " | Displayed: " + bikeList.size());
            });
        });
    }
}
