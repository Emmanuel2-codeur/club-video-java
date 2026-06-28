#!/bin/bash
# ============================================================
#  run.sh — Compiler et lancer Club Vidéo (Linux / macOS)
# ============================================================

echo ""
echo " ==================================="
echo "  CLUB VIDEO — Compilation + Lancement"
echo " ==================================="
echo ""

# Créer le dossier de sortie
mkdir -p out

# Compilation
echo " [1/2] Compilation en cours..."
javac -encoding UTF-8 \
      -cp "lib/mysql-connector-j-9.6.0.jar" \
      -d out \
      -sourcepath src \
      src/clubvideo/Main.java

if [ $? -ne 0 ]; then
    echo ""
    echo " [ERREUR] La compilation a échoué."
    echo " Vérifiez que Java JDK 17+ est installé : java -version"
    exit 1
fi

# Lancement
echo " [2/2] Lancement de l'application..."
echo ""
java -cp "out:lib/mysql-connector-j-9.6.0.jar" clubvideo.Main
