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

    private final List<BikeGalleryItem> itemList = new ArrayList<>();
    private ExecutorService executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        ListView lvImages = findViewById(R.id.lvGallery);

        List<String> linkuriImagini = new ArrayList<>();
        linkuriImagini.add("https://images.pexels.com/photos/2626665/pexels-photo-2626665.jpeg?auto=compress&cs=tinysrgb&w=600");
        linkuriImagini.add("https://images.pexels.com/photos/2116475/pexels-photo-2116475.jpeg?auto=compress&cs=tinysrgb&w=600");
        linkuriImagini.add("https://images.pexels.com/photos/12970257/pexels-photo-12970257.jpeg?auto=compress&cs=tinysrgb&w=600");
        linkuriImagini.add("https://images.pexels.com/photos/1715184/pexels-photo-1715184.jpeg?auto=compress&cs=tinysrgb&w=600");
        linkuriImagini.add("https://images.pexels.com/photos/2611691/pexels-photo-2611691.jpeg?auto=compress&cs=tinysrgb&w=600");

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

        executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            List<Bitmap> downloadedImages = new ArrayList<>();

            for (String urlString : linkuriImagini) {
                Bitmap bmp = null;
                HttpURLConnection connection = null;
                InputStream inputStream = null;
                try {
                    URL url = new URL(urlString);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setConnectTimeout(8000);
                    connection.setReadTimeout(8000);
                    connection.setInstanceFollowRedirects(true);
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
                    connection.connect();

                    int status = connection.getResponseCode();
                    if (status == HttpURLConnection.HTTP_MOVED_TEMP || status == HttpURLConnection.HTTP_MOVED_PERM || status == 307) {
                        String redirectUrl = connection.getHeaderField("Location");
                        if (redirectUrl != null && !redirectUrl.isEmpty()) {
                            connection.disconnect();
                            connection = (HttpURLConnection) new URL(redirectUrl).openConnection();
                            connection.setConnectTimeout(8000);
                            connection.setReadTimeout(8000);
                            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
                            connection.connect();
                        }
                    }

                    inputStream = connection.getInputStream();
                    bmp = BitmapFactory.decodeStream(inputStream);
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Exception ignored) {
                        }
                    }
                    if (connection != null) {
                        connection.disconnect();
                    }
                }
                downloadedImages.add(bmp);
            }

            handler.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                itemList.clear();
                for (int i = 0; i < linkuriImagini.size(); i++) {
                    itemList.add(new BikeGalleryItem(
                            texteDescriptive.get(i),
                            downloadedImages.get(i),
                            linkuriWeb.get(i)
                    ));
                }

                GalleryAdapter adapter = new GalleryAdapter(itemList, GalleryActivity.this, R.layout.item_gallery);
                lvImages.setAdapter(adapter);
            });
        });

        lvImages.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= itemList.size()) return;
            String linkToOpen = itemList.get(position).getLink();
            Intent intent = new Intent(GalleryActivity.this, WebActivity.class);
            intent.putExtra("web_url", linkToOpen);
            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdownNow();
        }
    }
}
