package com.example.lab14.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab14.cache.CacheStore;
import com.example.lab14.databinding.ActivityMainBinding;
import com.example.lab14.external.ExternalAppFilesStore;
import com.example.lab14.files.InternalTextStore;
import com.example.lab14.files.StudentsJsonStore;
import com.example.lab14.model.Student;
import com.example.lab14.prefs.AppPrefs;
import com.example.lab14.prefs.SecurePrefs;

import java.util.Arrays;
import java.util.List;

/**
 * [LAB 14] - GESTIONNAIRE DE PERSISTANCE (VERSION CORRIGÉE)
 * 
 * Cette classe pilote l'interface utilisateur et coordonne les différents
 * types de stockage. Elle utilise le View Binding pour une manipulation sécurisée des composants.
 */
public class MainActivity extends AppCompatActivity {

    // Identifiants pour le suivi et les noms de fichiers
    private static final String APP_TAG = "LAB14_APP";
    private static final String FICHIER_INTERNE_TXT = "note_lab14.txt";
    private static final String FICHIER_CACHE_TEMP = "derniere_action.tmp";
    private static final String FICHIER_EXT_BACKUP = "backup_externe.dat";

    // Gestion des localisations
    private final List<String> libellesLangues = Arrays.asList("Français", "English", "Arabic");
    private final List<String> codesLangues = Arrays.asList("fr", "en", "ar");

    // Objet de liaison généré automatiquement par le View Binding
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialisation du View Binding (remplace setContentView(R.layout.activity_main))
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Configuration de la barre d'outils (Toolbar)
        setSupportActionBar(binding.topAppBar);

        // Mise en place du sélecteur de langue
        configurerSpinner();

        // Liaison des clics sur les boutons
        initEcouteurs();

        // Chargement automatique des données au lancement
        chargerDernierEtat();
    }

    /**
     * Remplit le menu déroulant avec les langues disponibles.
     */
    private void configurerSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, 
                android.R.layout.simple_spinner_dropdown_item, 
                libellesLangues
        );
        binding.selecteurLangue.setAdapter(adapter);
    }

    /**
     * Définit le comportement de chaque bouton de l'interface.
     */
    private void initEcouteurs() {
        // Enregistrement des préférences et du token chiffré
        binding.btnValiderPrefs.setOnClickListener(v -> sauvegarderTout());
        
        // Chargement manuel des préférences
        binding.btnChargerPrefs.setOnClickListener(v -> chargerDernierEtat());

        // Stockage interne (JSON & Texte)
        binding.btnEcrireJson.setOnClickListener(v -> actionStockageInterne());
        binding.btnLireJson.setOnClickListener(v -> actionLectureInterne());

        // Cache
        binding.btnVoirCache.setOnClickListener(v -> lireCacheUI());
        binding.btnViderCache.setOnClickListener(v -> viderCacheUI());

        // Stockage Externe (App-Specific)
        binding.btnExportExt.setOnClickListener(v -> exporterDonnees());
        binding.btnLireExt.setOnClickListener(v -> importerDonnees());

        // Bouton de réinitialisation complète
        binding.btnResetGlobal.setOnClickListener(v -> purgeComplete());
    }

    /**
     * Récupère les entrées utilisateur et les persiste dans les sources correspondantes.
     */
    private void sauvegarderTout() {
        String nom = binding.champNom.getText().toString().trim();
        String codeLangue = codesLangues.get(binding.selecteurLangue.getSelectedItemPosition());
        String theme = binding.basculeTheme.isChecked() ? "dark" : "light";

        // Sauvegarde SharedPreferences standard
        AppPrefs.save(this, nom, codeLangue, theme, false);

        // Sauvegarde sécurisée du token (chiffrement AES)
        String token = binding.champToken.getText().toString();
        if (!token.isEmpty()) {
            try {
                SecurePrefs.saveToken(this, token);
            } catch (Exception e) {
                afficherMessageConsole("ERREUR : Échec de la sécurisation du jeton.");
            }
        }

        // Enregistrement d'une trace en cache
        try {
            CacheStore.write(this, FICHIER_CACHE_TEMP, "Dernier accès par : " + nom);
        } catch (Exception ignored) {}

        afficherMessageConsole("SUCCESS : Configuration '" + nom + "' sauvegardée.");
        Toast.makeText(this, "Profil enregistré", Toast.LENGTH_SHORT).show();
    }

    /**
     * Remplit les champs de l'interface avec les données chargées du stockage.
     */
    private void chargerDernierEtat() {
        AppPrefs.Triple data = AppPrefs.load(this);
        
        binding.champNom.setText(data.name);
        int langIdx = codesLangues.indexOf(data.lang);
        binding.selecteurLangue.setSelection(langIdx >= 0 ? langIdx : 0);
        binding.basculeTheme.setChecked("dark".equals(data.theme));

        // On vérifie la taille du token sans l'afficher
        int tSize = 0;
        try {
            tSize = SecurePrefs.tokenLength(this);
        } catch (Exception ignored) {}

        afficherMessageConsole("SYSTÈME : État chargé.\nUtilisateur : " + data.name + "\nToken crypté : " + tSize + " octets.");
    }

    private void actionStockageInterne() {
        List<Student> students = Arrays.asList(new Student(1, "Halim", 20), new Student(2, "Ikram", 22));
        try {
            StudentsJsonStore.save(this, students);
            InternalTextStore.writeUtf8(this, FICHIER_INTERNE_TXT, "Contenu texte privé.");
            afficherMessageConsole("I/O : Fichiers JSON et texte générés.");
        } catch (Exception e) {
            afficherMessageConsole("ERREUR : Échec de l'écriture en mémoire interne.");
        }
    }

    private void actionLectureInterne() {
        List<Student> list = StudentsJsonStore.load(this);
        StringBuilder sb = new StringBuilder("DONNÉES JSON LUES :\n");
        for (Student s : list) {
            sb.append("- ").append(s.name).append(" (ID:").append(s.id).append(")\n");
        }
        afficherMessageConsole(sb.toString());
    }

    private void lireCacheUI() {
        try {
            String content = CacheStore.read(this, FICHIER_CACHE_TEMP);
            afficherMessageConsole(content != null ? "CACHE : " + content : "Info : Cache vide.");
        } catch (Exception e) {
            afficherMessageConsole("Erreur : Lecture cache impossible.");
        }
    }

    private void viderCacheUI() {
        int count = CacheStore.purge(this);
        afficherMessageConsole("CACHE : " + count + " fichiers supprimés.");
    }

    private void exporterDonnees() {
        try {
            String path = ExternalAppFilesStore.write(this, FICHIER_EXT_BACKUP, "BACKUP_DATA_LAB14");
            afficherMessageConsole("EXPORT : Succès.\nChemin : " + path);
        } catch (Exception e) {
            afficherMessageConsole("Erreur : Stockage externe indisponible.");
        }
    }

    private void importerDonnees() {
        try {
            String val = ExternalAppFilesStore.read(this, FICHIER_EXT_BACKUP);
            afficherMessageConsole(val != null ? "IMPORT : " + val : "Info : Aucun backup trouvé.");
        } catch (Exception e) {
            afficherMessageConsole("Erreur : Lecture externe impossible.");
        }
    }

    private void purgeComplete() {
        // SharedPreferences
        AppPrefs.clear(this);
        try { SecurePrefs.clear(this); } catch (Exception ignored) {}
        
        // Fichiers
        StudentsJsonStore.delete(this);
        InternalTextStore.delete(this, FICHIER_INTERNE_TXT);
        
        // Cache et Externe
        CacheStore.purge(this);
        ExternalAppFilesStore.delete(this, FICHIER_EXT_BACKUP);

        // Interface
        binding.champNom.setText("");
        binding.champToken.setText("");
        binding.selecteurLangue.setSelection(0);
        binding.basculeTheme.setChecked(false);
        
        afficherMessageConsole("!!! ALERTE !!! : Remise à zéro totale effectuée.");
    }

    /**
     * Affiche un message dans la zone de logs verte en bas de l'écran.
     */
    private void afficherMessageConsole(String msg) {
        binding.zoneLogs.setText(msg);
        Log.d(APP_TAG, msg);
    }
}