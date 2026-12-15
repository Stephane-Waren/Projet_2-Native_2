package com.example.projet_2;

import android.media.browse.MediaBrowser;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.materialswitch.MaterialSwitch;

public class LecteurActivity extends AppCompatActivity {

    private ExoPlayer lecteur;
    private PlayerView playerView;
    private LinearLayout panneauCommandes;
    private MaterialToolbar toolbarLecteur;
    private ImageButton btnReculer;
    private ImageButton btnAvancer;
    private ImageButton btnArret;
    private ImageButton btnPlay;
    private ImageButton btnRejouer;
    private MaterialSwitch switchVeille;
    private boolean pleinEcran = false;
    private long positionLecture = 0;
    private boolean repetition = false;

    private Uri uriMedia;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lecteur);

        playerView = findViewById(R.id.playerView);
        panneauCommandes = findViewById(R.id.panneauCommandes);
        btnArret = findViewById(R.id.boutonArretez);
        btnReculer = findViewById(R.id.boutonReculer);
        btnAvancer = findViewById(R.id.boutonAvancer);
        btnPlay = findViewById(R.id.boutonPlay);
        btnRejouer = findViewById(R.id.boutonRejouer);
        switchVeille = findViewById(R.id.boutonVeille);
        toolbarLecteur = findViewById(R.id.toolbarLecteur);

        String texteUri = getIntent().getStringExtra("uri");
        if (texteUri != null) {
            uriMedia = Uri.parse(texteUri);
        }

        String nom = getIntent().getStringExtra("nom");
        toolbarLecteur.setTitle(nom);
        toolbarLecteur.setNavigationOnClickListener(v -> finish());

    }


    @Override
    protected void onStop() {

        super.onStop();
        if (lecteur != null) {
            positionLecture = lecteur.getCurrentPosition();
            playerView.setPlayer(null);
            lecteur.release();
            lecteur = null;

        }
    }

    @Override
    protected void onStart() {

        super.onStart();
        creerLecteur();

    }

    private void creerLecteur() {

        if (uriMedia == null) {
            return;
        }

        lecteur = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(lecteur);
        MediaItem mediaItem = MediaItem.fromUri(uriMedia);
        lecteur.setMediaItem(mediaItem, positionLecture);
        lecteur.prepare();
        lecteur.play();


    }
}
