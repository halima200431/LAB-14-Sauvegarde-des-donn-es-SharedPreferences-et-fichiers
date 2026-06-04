package com.example.lab14;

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
 * [LAB 14] - GESTIONNAIRE DE PERSISTANCE MULTI-SOURCE
 *
 * Cette classe pilote l'interface utilisateur en utilisant le View Binding.
 * Elle centralise les interactions avec SharedPreferences, Fichiers, Cache et Stockage Externe.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "LAB14_CONSOLE";

    // Constantes pour les noms de fichiers
    private static final String NOM_FICHIER_INTERNE = "ma_note_privee.txt";
    private static final String NOM_FICHIER_CACHE = "session_temporaire.cache";
    private static final String NOM_FICHIER_EXPORT = "export_donnees.bak";

    // Configuration des langues (libellés et codes)
    private final List<String> libellesLangues = Arrays.asList("Français", "English", "Arabic");
    private final List<String> codesIso = Arrays.asList("fr", "en", "ar");

    // Liaison d'interface (Générée automatiquement par Android Studio)
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialisation du View Binding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Configuration de la Toolbar (identifiant XML : top_app_bar)
        setSupportActionBar(binding.topAppBar);

        // Initialisation des composants graphiques
        preparerSélecteurLangue();

        // Branchement des événements
        configurerActionsListeners();

        // Restauration de l'état précédent au démarrage
        restaurerConfiguration();
    }

    private void preparerSélecteurLangue() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                libellesLangues
        );
        binding.selecteurLangue.setAdapter(adapter);
    }

    private void configurerActionsListeners() {
        // Enregistrement profil (identifiants XML : btn_valider_prefs)
        binding.btnValiderPrefs.setOnClickListener(v -> actionSauvegarder());

        // Chargement manuel (identifiant XML : btn_charger_prefs)
        binding.btnChargerPrefs.setOnClickListener(v -> restaurerConfiguration());

        // Gestion Fichiers JSON
        binding.btnEcrireJson.setOnClickListener(v -> actionEcritureInterne());
        binding.btnLireJson.setOnClickListener(v -> actionLectureInterne());

        // Cache
        binding.btnVoirCache.setOnClickListener(v -> actionLireCache());
        binding.btnViderCache.setOnClickListener(v -> actionViderCache());

        // Stockage Externe
        binding.btnExportExt.setOnClickListener(v -> actionExportExterne());
        binding.btnLireExt.setOnClickListener(v -> actionImportExterne());

        // Reset Global
        binding.btnResetGlobal.setOnClickListener(v -> actionReinitialisation());
    }

    private void actionSauvegarder() {
        String nom = binding.champNom.getText().toString().trim();
        String code = codesIso.get(binding.selecteurLangue.getSelectedItemPosition());
        String theme = binding.basculeTheme.isChecked() ? "dark" : "light";

        // Persistance standard
        AppPrefs.save(this, nom, code, theme, false);

        // Persistance sécurisée (identifiant XML : champ_token)
        String jeton = binding.champToken.getText().toString();
        if (!jeton.isEmpty()) {
            try {
                SecurePrefs.saveToken(this, jeton);
            } catch (Exception e) {
                ecrireEnConsole("ERREUR : Impossible de sécuriser le jeton.");
            }
        }

        // Trace en cache
        try {
            CacheStore.write(this, NOM_FICHIER_CACHE, "Dernier accès : " + nom);
        } catch (Exception ignored) {}

        ecrireEnConsole("SYSTÈME : Profil de " + nom + " sauvegardé.");
        Toast.makeText(this, "Modifications enregistrées", Toast.LENGTH_SHORT).show();
    }

    private void restaurerConfiguration() {
        AppPrefs.Triple data = AppPrefs.load(this);

        binding.champNom.setText(data.name);
        int pos = codesIso.indexOf(data.lang);
        binding.selecteurLangue.setSelection(pos >= 0 ? pos : 0);
        binding.basculeTheme.setChecked("dark".equals(data.theme));

        int taille = 0;
        try {
            taille = SecurePrefs.tokenLength(this);
        } catch (Exception ignored) {}

        ecrireEnConsole("LOG : État restauré.\nUtilisateur : " + data.name + "\nToken : " + taille + " octets.");
    }

    private void actionEcritureInterne() {
        List<Student> list = Arrays.asList(new Student(1, "Halim", 20), new Student(2, "Ikram", 22));
        try {
            StudentsJsonStore.save(this, list);
            InternalTextStore.writeUtf8(this, NOM_FICHIER_INTERNE, "Log LAB14.");
            ecrireEnConsole("E/S : Fichiers JSON et texte générés.");
        } catch (Exception e) {
            ecrireEnConsole("ERREUR : Échec d'écriture.");
        }
    }

    private void actionLectureInterne() {
        List<Student> students = StudentsJsonStore.load(this);
        StringBuilder sb = new StringBuilder("RÉSULTAT JSON :\n");
        for (Student s : students) {
            sb.append("• ").append(s.name).append(" (ID:").append(s.id).append(")\n");
        }
        ecrireEnConsole(sb.toString());
    }

    private void actionLireCache() {
        try {
            String c = CacheStore.read(this, NOM_FICHIER_CACHE);
            ecrireEnConsole(c != null ? "CACHE : " + c : "Note : Cache vide.");
        } catch (Exception e) {
            ecrireEnConsole("Erreur : Lecture cache impossible.");
        }
    }

    private void actionViderCache() {
        int nb = CacheStore.purge(this);
        ecrireEnConsole("NETTOYAGE : " + nb + " fichiers supprimés.");
    }

    private void actionExportExterne() {
        try {
            String p = ExternalAppFilesStore.write(this, NOM_FICHIER_EXPORT, "DATA_EXPORT_LAB14");
            ecrireEnConsole("EXPORT : Réussi.\nChemin : " + p);
        } catch (Exception e) {
            ecrireEnConsole("Erreur : Espace externe indisponible.");
        }
    }

    private void actionImportExterne() {
        try {
            String val = ExternalAppFilesStore.read(this, NOM_FICHIER_EXPORT);
            ecrireEnConsole(val != null ? "IMPORT : " + val : "Info : Aucun backup.");
        } catch (Exception e) {
            ecrireEnConsole("Erreur : Lecture externe échouée.");
        }
    }

    private void actionReinitialisation() {
        AppPrefs.clear(this);
        try { SecurePrefs.clear(this); } catch (Exception ignored) {}
        StudentsJsonStore.delete(this);
        InternalTextStore.delete(this, NOM_FICHIER_INTERNE);
        CacheStore.purge(this);
        ExternalAppFilesStore.delete(this, NOM_FICHIER_EXPORT);

        binding.champNom.setText("");
        binding.champToken.setText("");
        binding.selecteurLangue.setSelection(0);
        binding.basculeTheme.setChecked(false);

        ecrireEnConsole("AVERTISSEMENT : Toutes les données ont été effacées.");
        Toast.makeText(this, "Reset global effectué", Toast.LENGTH_SHORT).show();
    }

    private void ecrireEnConsole(String msg) {
        binding.zoneLogs.setText(msg); // identifiant XML : zone_logs
        Log.d(TAG, msg);
    }
}