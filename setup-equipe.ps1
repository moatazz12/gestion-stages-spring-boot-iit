# Script d'installation automatique pour chaque membre du Groupe 1 (Windows PowerShell)
# Usage : powershell -ExecutionPolicy Bypass -File .\setup-equipe.ps1

Write-Host "=== Configuration Equipe — Mini-Projet Spring Boot (IIT — Groupe 1) ===" -ForegroundColor Cyan
Write-Host "Qui etes-vous ?"
Write-Host "  [1] Moataz Triki  (Etudiant 3 - Metier, Persistance, Securite, Docker)"
Write-Host "  [2] Melek Rekik   (Etudiant 1 - SSR Thymeleaf & Interface Web)"
Write-Host "  [3] Yassin Abida  (Etudiant 2 - API REST, DTO & Interface CSR)"
$choice = Read-Host "Entrez 1, 2 ou 3"

switch ($choice) {
    "1" {
        git config user.name "Moataz Triki"
        git config user.email "trikimoataz2@gmail.com"
        $nextBranch = "feat/moataz-model-jpa"
    }
    "2" {
        git config user.name "Melek Rekik"
        git config user.email "melekrekik90@gmail.com"
        $nextBranch = "feat/melek-layout-i18n"
    }
    "3" {
        git config user.name "Yassin Abida"
        git config user.email "yassin.abida00@gmail.com"
        $nextBranch = "feat/yassin-dto-exceptions"
    }
    default {
        Write-Host "Choix invalide. Relancez le script." -ForegroundColor Red
        exit 1
    }
}

# Activation automatique des garde-fous Git (.githooks)
git config core.hooksPath .githooks

Write-Host ""
Write-Host "[OK] Identite Git configuree : $(git config user.name) <$(git config user.email)>" -ForegroundColor Green
Write-Host "[OK] Garde-fous Git actives  : core.hooksPath = $(git config core.hooksPath)" -ForegroundColor Green
Write-Host "     -> Interdit commit/push sur main, mauvais email, fichiers hors perimetre, violations d'architecture." -ForegroundColor Green
Write-Host ""
Write-Host "Verification rapide Maven (mvn test)..." -ForegroundColor Cyan
mvn test
if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "=== TOUT EST PRET ! Creez votre premiere branche : ===" -ForegroundColor Green
    Write-Host "  git checkout -b $nextBranch" -ForegroundColor Yellow
}
