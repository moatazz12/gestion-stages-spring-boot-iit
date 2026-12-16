#!/bin/sh
# Script de verification qualite avant commit / Pull Request (macOS / Linux / Git Bash — Groupe 1)
# Usage : sh ./.agents/skills/workflow-git-equipe/scripts/verifier-projet.sh

echo "=== Verification Qualite Mini-Projet Spring Boot (Groupe 1) ==="

BRANCH=$(git branch --show-current 2>/dev/null)
if [ "$BRANCH" = "main" ] || [ "$BRANCH" = "master" ]; then
    echo "[ATTENTION] Vous etes sur la branche '$BRANCH'. Creez une branche feat/<prenom>-<tache> avant de developper !"
else
    echo "[OK] Branche active : $BRANCH"
fi

if git status --porcelain | grep -qE '(^.. Docs/|target/|\.env$)'; then
    echo "[ERREUR] Des fichiers interdits (Docs/, target/, .env) apparaissent dans git status."
    exit 1
else
    echo "[OK] Aucun fichier interdit detecte dans git status."
fi

if [ -d "src/main/java/com/iit/stages/controller" ]; then
    if grep -rn "com\.iit\.stages\.repository" src/main/java/com/iit/stages/controller/ 2>/dev/null; then
        echo "[ERREUR ARCHITECTURE] Un controleur importe directement un Repository (passez par I...Service) !"
        exit 1
    fi
    echo "[OK] Separation des couches respectee (aucun Repository dans controller/)."
fi

echo "Execution de 'mvn test'..."
mvn test
EXIT_CODE=$?
if [ $EXIT_CODE -ne 0 ]; then
    echo "[ECHEC] mvn test a echoue. Corrigez les erreurs avant de commiter/pousser."
    exit $EXIT_CODE
fi

echo "=== TOUTES LES VERIFICATIONS SONT AU VERT ! Pret pour commit / PR ==="
