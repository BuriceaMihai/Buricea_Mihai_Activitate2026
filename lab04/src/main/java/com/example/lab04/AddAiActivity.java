package com.example.lab04;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddAiActivity extends AppCompatActivity {

    private MotorBike bikeToEdit = null;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_ai);

        EditText etBrand = findViewById(R.id.etBrandAi);
        EditText etWeightKg = findViewById(R.id.etWeightKg);
        Spinner spCategory = findViewById(R.id.spCategoryAi);
        TextView tvCapacityLabel = findViewById(R.id.tvCapacityLabel);
        SeekBar sbCapacityCc = findViewById(R.id.sbCapacityCc);
        RadioGroup rgEngineType = findViewById(R.id.rgEngineTypeAi);
        RadioButton rb2Stroke = findViewById(R.id.rb2StrokeAi);
        RadioButton rb4Stroke = findViewById(R.id.rb4StrokeAi);
        Switch swElectric = findViewById(R.id.swElectricAi);
        CheckBox cbABS = findViewById(R.id.cbABSAi);
        RatingBar rbRating = findViewById(R.id.rbRatingAi);

        Button btnReset = findViewById(R.id.btnResetAi);
        Button btnCancel = findViewById(R.id.btnCancelAi);
        Button btnSave = findViewById(R.id.btnSaveAi);

        String[] categories = {"Supersport", "Adventure Touring", "Naked", "Cruiser", "Enduro", "Sport", "Off-Road", "Scooter"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        sbCapacityCc.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int cc = Math.max(progress, 50);
                tvCapacityLabel.setText("Engine Displacement: " + cc + " cm³");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        swElectric.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sbCapacityCc.setEnabled(!isChecked);
            if (isChecked) {
                tvCapacityLabel.setText("Engine Displacement: 0 cm³ (Electric)");
            } else {
                tvCapacityLabel.setText("Engine Displacement: " + sbCapacityCc.getProgress() + " cm³");
            }
        });

        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("edit_bike")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                bikeToEdit = extras.getParcelable("edit_bike", MotorBike.class);
            } else {
                //noinspection deprecation
                bikeToEdit = extras.getParcelable("edit_bike");
            }

            if (bikeToEdit != null) {
                btnSave.setText("UPDATE CONFIGURATION");
                etBrand.setText(bikeToEdit.getBrand());
                etWeightKg.setText(String.valueOf(bikeToEdit.getWeightKg()));
                for (int i = 0; i < categories.length; i++) {
                    if (categories[i].equals(bikeToEdit.getCategory())) {
                        spCategory.setSelection(i);
                        break;
                    }
                }

                sbCapacityCc.setProgress(bikeToEdit.getEngineCapacityCc());
                swElectric.setChecked(bikeToEdit.isElectric());
                sbCapacityCc.setEnabled(!bikeToEdit.isElectric());
                if (bikeToEdit.isElectric()) {
                    tvCapacityLabel.setText("Engine Displacement: 0 cm³ (Electric)");
                } else {
                    int cc = Math.max(bikeToEdit.getEngineCapacityCc(), 50);
                    tvCapacityLabel.setText("Engine Displacement: " + cc + " cm³");
                }
                cbABS.setChecked(bikeToEdit.hasABS());
                rbRating.setRating(bikeToEdit.getRating());

                if ("2-Stroke".equals(bikeToEdit.getEngineType())) {
                    rb2Stroke.setChecked(true);
                } else {
                    rb4Stroke.setChecked(true);
                }
            }
        }

        btnReset.setOnClickListener(v -> {
            etBrand.setText("");
            etWeightKg.setText("");
            spCategory.setSelection(0);
            sbCapacityCc.setProgress(600);
            swElectric.setChecked(false);
            cbABS.setChecked(true);
            rbRating.setRating(4.5f);
            Toast.makeText(this, "Form reset", Toast.LENGTH_SHORT).show();
        });

        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String brand = etBrand.getText().toString().trim();
            String weightStr = etWeightKg.getText().toString().trim();

            if (brand.isEmpty()) {
                etBrand.setError("Brand is required!");
                return;
            }
            if (weightStr.isEmpty()) {
                etWeightKg.setError("Weight in kg is required!");
                return;
            }

            double weightKg;
            try {
                weightKg = Double.parseDouble(weightStr);
            } catch (NumberFormatException e) {
                etWeightKg.setError("Enter a valid weight!");
                return;
            }
            String category = spCategory.getSelectedItem().toString();
            boolean isElectric = swElectric.isChecked();
            boolean hasABS = cbABS.isChecked();
            int capacityCc = isElectric ? 0 : Math.max(sbCapacityCc.getProgress(), 50);

            int selectedId = rgEngineType.getCheckedRadioButtonId();
            RadioButton selectedRb = selectedId != -1 ? findViewById(selectedId) : null;
            String strokeType = selectedRb != null ? selectedRb.getText().toString() : "4-Stroke";
            String engineType = isElectric ? "Electric Motor" : strokeType;
            float rating = rbRating.getRating();

            MotorBike resultBike = new MotorBike(brand, category, isElectric, hasABS, engineType, rating, capacityCc, weightKg);

            btnSave.setEnabled(false);
            MotorBikeDatabase.databaseExecutor.execute(() -> {
                MotorBikeDao dao = MotorBikeDatabase.getInstance(getApplicationContext()).motorBikeDao();
                if (bikeToEdit != null && bikeToEdit.getId() > 0) {
                    resultBike.setId(bikeToEdit.getId());
                    dao.update(resultBike);
                } else {
                    long id = dao.insert(resultBike);
                    resultBike.setId((int) id);
                }

                runOnUiThread(() -> {
                    Intent resultIntent = new Intent();
                    Bundle bundle = new Bundle();
                    bundle.putParcelable("new_bike", resultBike);
                    resultIntent.putExtras(bundle);

                    setResult(RESULT_OK, resultIntent);
                    finish();
                });
            });
        });
    }
}
