package com.example.projet_2;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.materialswitch.MaterialSwitch;

public class LecteurActivity extends AppCompatActivity {
    private static final String FICHIER_DONNEES_LECTEUR = "donnees_lecteur";
    private SharedPreferences preferences;
    private ExoPlayer lecteur;
    private PlayerView playerView;
    private LinearLayout panneauCommandes;
    private MaterialToolbar toolbarLecteur;
    private Button btnPleinEcran;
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
        btnPleinEcran = findViewById(R.id.boutonPleinEcran);

        preferences = getSharedPreferences(FICHIER_DONNEES_LECTEUR, MODE_PRIVATE);
        repetition = preferences.getBoolean("repetition", false);
        btnRejouer.setAlpha(repetition ? 1.0f : 0.50f);
        String nom;
        if (getIntent().getData() != null) {
            uriMedia = getIntent().getData();
            nom = uriMedia.getLastPathSegment();
        } else {
            String texteUri = getIntent().getStringExtra("uri");
            if (texteUri != null) {
                uriMedia = Uri.parse(texteUri);
            }
            nom = getIntent().getStringExtra("nom");
        }

        toolbarLecteur.setTitle(nom);
        switchVeille.setOnCheckedChangeListener((switchbouton, estCoche) -> gererEtatVeille());


        btnPlay.setOnClickListener(v -> changerModeLecture());
        btnArret.setOnClickListener(v -> arreter());
        btnAvancer.setOnClickListener(v -> avancer());
        btnReculer.setOnClickListener(v -> reculer());
        btnRejouer.setOnClickListener(v -> activerRepetition());
        btnPleinEcran.setOnClickListener(v -> changerPleinEcran());
        configurerBoutonRetour();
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
        lecteur.setRepeatMode(repetition ? Player.REPEAT_MODE_ONE : Player.REPEAT_MODE_OFF);


        MediaItem mediaItem = MediaItem.fromUri(uriMedia);
        lecteur.setMediaItem(mediaItem, positionLecture);
        lecteur.addListener(new Player.Listener() {
            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                if (isPlaying) {
                    btnPlay.setImageResource(R.drawable.pause_24px);
                } else {
                    btnPlay.setImageResource(R.drawable.baseline_play_arrow_24);
                }
                gererEtatVeille();
            }
        });

        lecteur.prepare();
        lecteur.play();


    }

    private void changerModeLecture() {
        if (lecteur == null) {
            return;
        }
        if (lecteur.isPlaying()) {
            lecteur.pause();
        } else {
            if (lecteur.getPlaybackState() == Player.STATE_ENDED) {
                lecteur.seekTo(0);
            }
            lecteur.play();
        }

    }

    private void arreter() {
        if (lecteur == null) {
            return;
        }
        lecteur.pause();
        lecteur.seekTo(0);
    }

    private void avancer() {
        if (lecteur == null) {
            return;
        }
        positionLecture = lecteur.getCurrentPosition() + 10000L;
        long dureeMedia = lecteur.getDuration();

        if (positionLecture >= dureeMedia) {
            positionLecture = Math.min(positionLecture, dureeMedia);
        }
        lecteur.seekTo(positionLecture);

    }

    private void reculer() {
        if (lecteur == null) {
            return;
        }
        positionLecture = lecteur.getCurrentPosition() - 10000L;
        positionLecture = Math.max(0, positionLecture);
        lecteur.seekTo(positionLecture);

    }

    private void activerRepetition() {
        repetition = !repetition;
        preferences.edit().putBoolean("repetition", repetition).apply();

        if (lecteur != null) {
            if (repetition) {
                lecteur.setRepeatMode(Player.REPEAT_MODE_ONE);
                btnRejouer.setAlpha(1.0f);
            } else {
                lecteur.setRepeatMode(Player.REPEAT_MODE_OFF);
                btnRejouer.setAlpha(0.50f);
            }

        }

    }

    private void gererEtatVeille() {
        if (lecteur == null) {
            return;

        }
        playerView.setKeepScreenOn(switchVeille.isChecked() && lecteur.isPlaying());
    }

    private void changerPleinEcran() {
        pleinEcran = !pleinEcran;

        if (pleinEcran) {
            toolbarLecteur.setVisibility(View.GONE);

            panneauCommandes.setVisibility(View.GONE);
            getWindow().getDecorView().setSystemUiVisibility(

                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            );
            if (getSupportActionBar() != null) {
                getSupportActionBar().hide();
            }
            btnPleinEcran.setText("Quitter");
        } else {
            afficherInterfaceNormale();
        }
    }

    private void afficherInterfaceNormale() {

        pleinEcran = false;

        toolbarLecteur.setVisibility(View.VISIBLE);

        panneauCommandes.setVisibility(View.VISIBLE);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_VISIBLE
        );

        if (getSupportActionBar() != null) {
            getSupportActionBar().show();
        }

        btnPleinEcran.setText("Plein écran");
    }

    private void configurerBoutonRetour() {

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {

                        if (pleinEcran) {

                            afficherInterfaceNormale();

                        } else {

                            setEnabled(false);

                            getOnBackPressedDispatcher()
                                    .onBackPressed();
                        }
                    }
                }
        );
    }

}
