#!/bin/sh
# Script d'installation automatique pour chaque membre du Groupe 1 (macOS / Linux / Git Bash)
# Usage : sh ./setup-equipe.sh

echo "=== Configuration Equipe — Mini-Projet Spring Boot (IIT — Groupe 1) ==="
echo "Qui etes-vous ?"
echo "  [1] Moataz Triki  (Etudiant 3 - Metier, Persistance, Securite, Docker)"
echo "  [2] Melek Rekik   (Etudiant 1 - SSR Thymeleaf & Interface Web)"
echo "  [3] Yassin Abida  (Etudiant 2 - API REST, DTO & Interface CSR)"
printf "Entrez 1, 2 ou 3 : "
read choice

case "$choice" in
    1)
        git config user.name "Moataz Triki"
        git config user.email "trikimoataz2@gmail.com"
        NEXT_BRANCH="feat/moataz-model-jpa"
        ;;
    2)
        git config user.name "Melek Rekik"
        git config user.email "melekrekik90@gmail.com"
        NEXT_BRANCH="feat/melek-layout-i18n"
        ;;
    3)
        git config user.name "Yassin Abida"
        git config user.email "yassin.abida00@gmail.com"
        NEXT_BRANCH="feat/yassin-dto-exceptions"
        ;;
    *)
        echo "Choix invalide."
        exit 1
        ;;
esac

chmod +x .githooks/pre-commit .githooks/commit-msg .githooks/pre-push
git config core.hooksPath .githooks

echo "[OK] Identite Git configuree : $(git config user.name) <$(git config user.email)>"
echo "[OK] Garde-fous Git actives  : core.hooksPath = $(git config core.hooksPath)"
echo "Verification rapide Maven (mvn test)..."
mvn test && echo "=== TOUT EST PRET ! Creez votre premiere branche : git checkout -b $NEXT_BRANCH ==="
