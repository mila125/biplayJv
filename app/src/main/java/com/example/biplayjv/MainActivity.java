package com.example.biplayjv;

import android.Manifest;
import android.app.DownloadManager;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ExoPlayer player;

    private ArrayList<Song> songs;
    private ArrayList<OnlineSong> onlineSongs;

    private Song selectedSong;
    private OnlineSong selectedOnlineSong;

    private TextView currentSong;
    private ListView songList;
    private Button playButton;
    private Button downloadButton;
    private Button localButton;
    private Button onlineButton;
    private Button searchButton;
    private EditText searchInput;
    private LinearLayout searchLayout;

    private boolean onlineMode = false;

    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        currentSong = findViewById(R.id.currentSong);
        songList = findViewById(R.id.songList);
        playButton = findViewById(R.id.playButton);
        downloadButton = findViewById(R.id.downloadButton);

        localButton = findViewById(R.id.localButton);
        onlineButton = findViewById(R.id.onlineButton);
        searchButton = findViewById(R.id.searchButton);
        searchInput = findViewById(R.id.searchInput);
        searchLayout = findViewById(R.id.searchLayout);

        player = new ExoPlayer.Builder(this).build();

        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        loadSongs();
                    } else {
                        currentSong.setText(
                                "Necesitamos permiso para leer tu música."
                        );
                    }
                }
        );

        checkPermission();

        localButton.setOnClickListener(v -> showLocalMusic());

        onlineButton.setOnClickListener(v -> showOnlineMusic());

        searchButton.setOnClickListener(v -> searchOnlineMusic());

        songList.setOnItemClickListener((parent, view, position, id) -> {

            if (onlineMode) {
                selectedOnlineSong = onlineSongs.get(position);
                selectedSong = null;

                playOnlineSong(selectedOnlineSong);

            } else {
                selectedSong = songs.get(position);
                selectedOnlineSong = null;

                playSong(selectedSong);
            }
        });

        playButton.setOnClickListener(v -> {

            if (player.isPlaying()) {
                player.pause();
                playButton.setText("Play");
            } else {
                if (selectedSong == null && selectedOnlineSong == null) {
                    currentSong.setText(
                            "Selecciona una canción primero."
                    );
                    return;
                }

                player.play();
                playButton.setText("Pause");
            }
        });

        downloadButton.setOnClickListener(v -> downloadOnlineSong());
    }

    private void checkPermission() {

        String permission;

        if (Build.VERSION.SDK_INT >= 33) {
            permission = Manifest.permission.READ_MEDIA_AUDIO;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(
                this, permission) == PackageManager.PERMISSION_GRANTED) {

            loadSongs();

        } else {
            permissionLauncher.launch(permission);
        }
    }

    private void loadSongs() {

        songs = MusicRepository.getSongs(this);

        if (!onlineMode) {
            showLocalMusic();
        }
    }

    private void showLocalMusic() {

        onlineMode = false;

        searchLayout.setVisibility(View.GONE);
        downloadButton.setVisibility(View.GONE);

        if (songs == null) {
            songs = new ArrayList<>();
        }

        ArrayAdapter<Song> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                songs
        );

        songList.setAdapter(adapter);

        if (songs.isEmpty()) {
            currentSong.setText("No se encontraron canciones.");
        } else {
            currentSong.setText(
                    "Canciones locales: " + songs.size()
            );
        }
    }

    private void showOnlineMusic() {

        onlineMode = true;

        searchLayout.setVisibility(View.VISIBLE);
        downloadButton.setVisibility(View.GONE);

        onlineSongs = new ArrayList<>();

        songList.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                onlineSongs
        ));

        currentSong.setText("Busca canciones en Jamendo.");

    }

    private void searchOnlineMusic() {

        String query = searchInput.getText().toString().trim();

        currentSong.setText("Buscando canciones...");

        searchButton.setEnabled(false);

        new Thread(() -> {

            try {

                ArrayList<OnlineSong> results =
                        JamendoRepository.searchTracks(query);

                runOnUiThread(() -> {

                    onlineSongs = results;

                    ArrayAdapter<OnlineSong> adapter =
                            new ArrayAdapter<>(
                                    this,
                                    android.R.layout.simple_list_item_1,
                                    onlineSongs
                            );

                    songList.setAdapter(adapter);

                    currentSong.setText(
                            "Canciones encontradas: " + results.size()
                    );

                    searchButton.setEnabled(true);
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    currentSong.setText(
                            "Error al consultar Jamendo: " + e.getMessage()
                    );

                    searchButton.setEnabled(true);
                });
            }

        }).start();
    }

    private void playSong(Song song) {

        Uri uri = Uri.parse(song.getPath());

        MediaItem mediaItem = MediaItem.fromUri(uri);

        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();

        currentSong.setText(
                song.getTitle() + "\n" + song.getArtist()
        );

        playButton.setText("Pause");
    }

    private void playOnlineSong(OnlineSong song) {

        Uri uri = Uri.parse(song.getAudioUrl());

        MediaItem mediaItem = MediaItem.fromUri(uri);

        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();

        currentSong.setText(
                song.getTitle() + "\n" +
                        song.getArtist() + "\nJamendo"
        );

        playButton.setText("Pause");

        if (song.isDownloadAllowed()
                && !song.getDownloadUrl().isEmpty()) {

            downloadButton.setVisibility(View.VISIBLE);

        } else {
            downloadButton.setVisibility(View.GONE);
        }
    }

    private void downloadOnlineSong() {

        if (selectedOnlineSong == null) {
            return;
        }

        if (!selectedOnlineSong.isDownloadAllowed()
                || selectedOnlineSong.getDownloadUrl().isEmpty()) {

            Toast.makeText(
                    this,
                    "La descarga no está permitida para esta canción.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String fileName = selectedOnlineSong.getTitle()
                .replaceAll("[^a-zA-Z0-9._-]", "_") + ".mp3";

        DownloadManager.Request request =
                new DownloadManager.Request(
                        Uri.parse(selectedOnlineSong.getDownloadUrl())
                );

        request.setTitle(selectedOnlineSong.getTitle());
        request.setDescription(
                "Descargando desde Jamendo"
        );

        request.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
        );

        request.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_MUSIC,
                fileName
        );

        DownloadManager manager =
                (DownloadManager) getSystemService(DOWNLOAD_SERVICE);

        if (manager != null) {

            manager.enqueue(request);

            Toast.makeText(
                    this,
                    "Descarga iniciada.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (player != null) {
            player.release();
            player = null;
        }
    }
}