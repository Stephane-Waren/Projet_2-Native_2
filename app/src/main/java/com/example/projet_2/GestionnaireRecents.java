package com.example.projet_2;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


public class GestionnaireRecents {


    private static final String FICHIER_PREFERENCES = "recents";


    private static final String CLE_LISTE = "liste_recents";

    private static final int MAXIMUM = 10;

    private static final String TYPE_VIDEO = "video";
    private static final String TYPE_AUDIO = "audio";

    private final SharedPreferences preferences;


    public GestionnaireRecents(Context contexte) {
        preferences = contexte.getSharedPreferences(FICHIER_PREFERENCES, Context.MODE_PRIVATE);
    }


    public ArrayList<Media> charger() {
        ArrayList<Media> liste = new ArrayList<>();
        String texte = preferences.getString(CLE_LISTE, "[]");

        try {
            JSONArray tableau = new JSONArray(texte);
            for (int i = 0; i < tableau.length(); i++) {
                JSONObject objet = tableau.getJSONObject(i);
                String nom = objet.optString("nom", "");
                long duree = objet.optLong("duree", 0);
                Uri uri = Uri.parse(objet.getString("uri"));

                if (TYPE_AUDIO.equals(objet.optString("type"))) {
                    String artiste = objet.optString("artiste", null);
                    String titre = objet.optString("titre", null);
                    liste.add(new Audio(nom, duree, uri, artiste, titre));
                } else {
                    liste.add(new Video(nom, duree, uri));
                }
            }
        } catch (JSONException e) {
        }
        return liste;
    }

    public void ajouter(Media media) {
        ArrayList<Media> liste = charger();

        for (int i = liste.size() - 1; i >= 0; i--) {
            if (liste.get(i).getUri().equals(media.getUri())) {
                liste.remove(i);
            }
        }

        liste.add(0, media);

        while (liste.size() > MAXIMUM) {
            liste.remove(liste.size() - 1);
        }

        enregistrer(liste);
    }


    private void enregistrer(List<Media> liste) {
        JSONArray tableau = new JSONArray();
        try {
            for (Media media : liste) {
                JSONObject objet = new JSONObject();
                objet.put("nom", media.getNom());
                objet.put("duree", media.getDuree());
                objet.put("uri", media.getUri().toString());

                if (media instanceof Audio) {
                    Audio audio = (Audio) media;
                    objet.put("type", TYPE_AUDIO);
                    objet.put("titre", audio.getTitre());
                    objet.put("artiste", audio.getNomArtiste());
                } else {
                    objet.put("type", TYPE_VIDEO);
                }
                tableau.put(objet);
            }
        } catch (JSONException e) {
            return;
        }
        preferences.edit().putString(CLE_LISTE, tableau.toString()).apply();
    }
}