package com.example.lab09;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WeatherActivity extends AppCompatActivity {

    private static final String TAG = "WeatherLab9";
    private static final String API_KEY = "";

    private EditText etCity;
    private Spinner spDays;
    private Button btnGetWeather;
    private TextView tvWeatherResult;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        etCity = findViewById(R.id.etCity);
        spDays = findViewById(R.id.spDays);
        btnGetWeather = findViewById(R.id.btnGetWeather);
        tvWeatherResult = findViewById(R.id.tvWeatherResult);


        String[] options = {"1 zi", "5 zile"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDays.setAdapter(adapter);

        btnGetWeather.setOnClickListener(v -> {
            String city = etCity.getText().toString().trim();
            if (city.isEmpty()) {
                etCity.setError("Enter a city name");
                return;
            }

            boolean isFiveDays = spDays.getSelectedItemPosition() == 1;
            fetchCityAndForecast(city, isFiveDays);
        });
    }

    private void fetchCityAndForecast(String city, boolean isFiveDays) {
        tvWeatherResult.setText("Loading...");

        executor.execute(() -> {
            try {
                String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8.toString());
                String cityUrl = "https://dataservice.accuweather.com/locations/v1/cities/search?q=" + encodedCity;

                String cityJsonResponse = sendGetRequest(cityUrl);
                JSONArray citiesArray = new JSONArray(cityJsonResponse);

                if (citiesArray.length() == 0) {
                    handler.post(() -> tvWeatherResult.setText("City not found."));
                    return;
                }

                JSONObject firstCity = citiesArray.getJSONObject(0);
                String cityKey = firstCity.getString("Key");
                String cityName = firstCity.getString("LocalizedName");

                Log.d(TAG, "City Key: " + cityKey);

                String periodPath = isFiveDays ? "5days" : "1day";
                String forecastUrl = "https://dataservice.accuweather.com/forecasts/v1/daily/"
                        + periodPath + "/" + cityKey + "?language=en-us&metric=true";

                String forecastJsonResponse = sendGetRequest(forecastUrl);
                JSONObject forecastRoot = new JSONObject(forecastJsonResponse);
                JSONArray dailyForecasts = forecastRoot.getJSONArray("DailyForecasts");

                StringBuilder output = new StringBuilder();
                output.append("City: ").append(cityName).append(" (Key: ").append(cityKey).append(")\n\n");

                for (int i = 0; i < dailyForecasts.length(); i++) {
                    JSONObject dayObj = dailyForecasts.getJSONObject(i);
                    String date = dayObj.getString("Date").substring(0, 10);

                    JSONObject tempObj = dayObj.getJSONObject("Temperature");
                    double minTemp = tempObj.getJSONObject("Minimum").getDouble("Value");
                    double maxTemp = tempObj.getJSONObject("Maximum").getDouble("Value");

                    output.append("Date: ").append(date)
                            .append("\nMin: ").append(minTemp).append(" °C")
                            .append(" | Max: ").append(maxTemp).append(" °C\n\n");
                }

                String finalText = output.toString();

                handler.post(() -> {
                    Toast.makeText(WeatherActivity.this, "Key: " + cityKey, Toast.LENGTH_SHORT).show();
                    tvWeatherResult.setText(finalText);
                });

            } catch (Exception e) {
                Log.e(TAG, "Error fetching weather", e);
                handler.post(() -> tvWeatherResult.setText("Error: " + e.getMessage()));
            }
        });
    }

    private String sendGetRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        int responseCode = conn.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            String errorMsg = "";
            if (conn.getErrorStream() != null) {
                BufferedReader errReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder errBuilder = new StringBuilder();
                String line;
                while ((line = errReader.readLine()) != null) {
                    errBuilder.append(line);
                }
                errReader.close();
                errorMsg = errBuilder.toString();
            }
            conn.disconnect();
            throw new Exception("HTTP " + responseCode + ": " + errorMsg);
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder builder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            builder.append(line);
        }
        reader.close();
        conn.disconnect();
        return builder.toString();
    }
}