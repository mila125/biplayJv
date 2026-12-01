package com.example.biplayjv;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class JamendoRepository {

    private static final String CLIENT_ID = "17553baf";

    public static ArrayList<OnlineSong> searchTracks(String search)
            throws Exception {

        Uri.Builder builder = Uri.parse(
                "https://api.jamendo.com/v3.0/tracks/"
        ).buildUpon();

        builder.appendQueryParameter("client_id", CLIENT_ID);
        builder.appendQueryParameter("format", "json");
        builder.appendQueryParameter("limit", "20");
        builder.appendQueryParameter("audioformat", "mp32");
        builder.appendQueryParameter("include", "licenses");

        if (search != null && !search.trim().isEmpty()) {
            builder.appendQueryParameter("search", search.trim());
        }

        URL url = new URL(builder.build().toString());

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(15000);

        ArrayList<OnlineSong> songs = new ArrayList<>();

        try {
            int responseCode = connection.getResponseCode();

            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new Exception("Error HTTP: " + responseCode);
            }

            InputStream input = connection.getInputStream();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8)
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            JSONObject json = new JSONObject(response.toString());

            JSONObject headers = json.getJSONObject("headers");

            if (!"success".equals(headers.optString("status"))) {
                throw new Exception(
                        headers.optString("error_message",
                                "Error consultando Jamendo")
                );
            }

            JSONArray results = json.getJSONArray("results");

            for (int i = 0; i < results.length(); i++) {

                JSONObject track = results.getJSONObject(i);

                String audio = track.optString("audio", "");

                if (audio.isEmpty()) {
                    continue;
                }

                OnlineSong song = new OnlineSong(
                        track.optString("id"),
                        track.optString("name", "Sin título"),
                        track.optString("artist_name", "Artista desconocido"),
                        audio,
                        track.optString("audiodownload", ""),
                        track.optString("image", ""),
                        track.optBoolean("audiodownload_allowed", false),
                        track.optString("license_ccurl", "")
                );

                songs.add(song);
            }

        } finally {
            connection.disconnect();
        }

        return songs;
    }
}
