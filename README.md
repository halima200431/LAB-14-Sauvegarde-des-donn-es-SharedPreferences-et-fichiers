# LAB 14 - Gestionnaire de Stockage Sécurisé (Android)

Ce projet est un laboratoire pratique (LAB 14) illustrant les différents mécanismes de persistance de données sur Android, allant des préférences simples au stockage chiffré et aux fichiers externes.

## 🚀 Fonctionnalités

L'application propose une interface "Dashboard" permettant de tester :

- **SharedPreferences** : Sauvegarde de données simples (Nom, Langue, Thème).
- **EncryptedSharedPreferences** : Stockage sécurisé et chiffré de jetons (Token API) via la bibliothèque `androidx.security:security-crypto`.
- **Stockage Interne** :
    - Écriture et lecture de fichiers **JSON** (objets complexes).
    - Gestion de fichiers texte simples en UTF-8.
- **Gestion du Cache** : Utilisation du répertoire de cache temporaire de l'application avec option de purge.
- **Stockage Externe (App-Specific)** : Exportation et importation de données dans le dossier externe réservé à l'application.
- **Réinitialisation Globale** : Suppression de toutes les données persistantes en un clic.

## 🛠 Détails Techniques

- **Langage** : Java
- **Architecture** : View Binding pour une manipulation sécurisée des composants UI.
- **UI/UX** : Composants Material Design (CardView, TextInputLayout, MaterialToolbar).
- **Sécurité** : Utilisation de `MasterKey` et `AES256_GCM` pour le chiffrement des données sensibles.

## 📂 Structure du Projet

- `prefs/` : Gestion des préférences (normales et sécurisées).
- `files/` : Manipulation des fichiers internes (JSON/Texte).
- `cache/` : Gestionnaire de cache système.
- `external/` : Gestion du stockage externe spécifique à l'app.
- `model/` : Modèles de données (ex: Student).
- `ui/` : Activité principale et logique d'interface.

## 📝 Installation

1. Cloner le projet dans Android Studio.
2. Synchroniser Gradle (nécessite le SDK 36 pour la compilation).
3. Lancer sur un émulateur ou un appareil physique (Min SDK 24).
   
## DEMO


https://github.com/user-attachments/assets/565bc498-7857-4ca5-bf9c-4b9fd2dcf167


---
*Projet réalisé dans le cadre du LAB 14 sur la sécurité et le stockage des données.*
