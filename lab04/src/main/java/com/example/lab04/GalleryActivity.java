package com.example.lab04;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GalleryActivity extends AppCompatActivity {

    private List<BikeGalleryItem> itemList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        ListView lvImages = findViewById(R.id.lvGallery);

        List<String> linkuriImagini = new ArrayList<>();
        linkuriImagini.add("https://upload.wikimedia.org/wikipedia/commons/thumb/c/c3/Yamaha_YZF-R1_2015.jpg/640px-Yamaha_YZF-R1_2015.jpg");
        linkuriImagini.add("https://upload.wikimedia.org/wikipedia/commons/thumb/3/36/Ducati_Panigale_V4_S.jpg/640px-Ducati_Panigale_V4_S.jpg");
        linkuriImagini.add("https://upload.wikimedia.org/wikipedia/commons/thumb/0/07/Kawasaki_Ninja_H2_2015.jpg/640px-Kawasaki_Ninja_H2_2015.jpg");
        linkuriImagini.add("https://upload.wikimedia.org/wikipedia/commons/thumb/5/5e/BMW_S1000RR_Studio.JPG/640px-BMW_S1000RR_Studio.JPG");
        linkuriImagini.add("https://upload.wikimedia.org/wikipedia/commons/thumb/8/87/Honda_CBR1000RR_2008.jpg/640px-Honda_CBR1000RR_2008.jpg");

        List<String> texteDescriptive = new ArrayList<>();
        texteDescriptive.add("Yamaha YZF-R1 (998 cm³, 200 kg)");
        texteDescriptive.add("Ducati Panigale V4 (1103 cm³, 195 kg)");
        texteDescriptive.add("Kawasaki Ninja H2 (998 cm³ supercharged)");
        texteDescriptive.add("BMW S1000RR (999 cm³, 197 kg)");
        texteDescriptive.add("Honda CBR1000RR Fireblade (999 cm³, 196 kg)");

        List<String> linkuriWeb = new ArrayList<>();
        linkuriWeb.add("https://en.wikipedia.org/wiki/Yamaha_YZF-R1");
        linkuriWeb.add("https://en.wikipedia.org/wiki/Ducati_Panigale_V4");
        linkuriWeb.add("https://en.wikipedia.org/wiki/Kawasaki_Ninja_H2");
        linkuriWeb.add("https://en.wikipedia.org/wiki/BMW_S1000RR");
        linkuriWeb.add("https://en.wikipedia.org/wiki/Honda_CBR1000RR");

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            List<Bitmap> downloadedImages = new ArrayList<>();

            for (String urlString : linkuriImagini) {
                Bitmap bmp = null;
                try {
                    URL url = new URL(urlString);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0");
                    connection.connect();
                    InputStream inputStream = connection.getInputStream();
                    bmp = BitmapFactory.decodeStream(inputStream);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                downloadedImages.add(bmp);
            }

            handler.post(() -> {
                for (int i = 0; i < linkuriImagini.size(); i++) {
                    itemList.add(new BikeGalleryItem(
                            texteDescriptive.get(i),
                            downloadedImages.get(i),
                            linkuriWeb.get(i)
                    ));
                }

                GalleryAdapter adapter = new GalleryAdapter(itemList, getApplicationContext(), R.layout.item_gallery);
                lvImages.setAdapter(adapter);
            });
        });

        lvImages.setOnItemClickListener((parent, view, position, id) -> {
            String linkToOpen = itemList.get(position).getLink();
            Intent intent = new Intent(GalleryActivity.this, WebActivity.class);
            intent.putExtra("web_url", linkToOpen);
            startActivity(intent);
        });
    }
}