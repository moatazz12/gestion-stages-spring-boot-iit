# Script de vérification qualité avant commit / Pull Request (Groupe 1 - IIT)
# Usage : powershell -ExecutionPolicy Bypass -File .\.agents\skills\workflow-git-equipe\scripts\verifier-projet.ps1

$ErrorActionPreference = "Continue"
Write-Host "=== Verification Qualite Mini-Projet Spring Boot (Groupe 1) ===" -ForegroundColor Cyan

# 1. Verification de la branche Git (compatible avant et apres le premier commit)
$branch = (git branch --show-current 2>$null | Out-String).Trim()
if ([string]::IsNullOrWhiteSpace($branch)) {
    $branch = "inconnu"
}
if ($branch -eq "main" -or $branch -eq "master") {
    Write-Host "[ATTENTION] Vous etes sur la branche '$branch'. Creez une branche feat/<prenom>-<tache> avant de developper !" -ForegroundColor Yellow
} else {
    Write-Host "[OK] Branche active : $branch" -ForegroundColor Green
}

# 2. Verification absence de fichiers interdits dans Git
$trackedForbidden = git status --porcelain | Where-Object { $_ -match '(^.. Docs/|target/|\.env$)' }
if ($trackedForbidden) {
    Write-Host "[ERREUR] Des fichiers interdits (Docs/, target/, .env) apparaissent dans git status :" -ForegroundColor Red
    $trackedForbidden | ForEach-Object { Write-Host "  $_" -ForegroundColor Red }
    exit 1
} else {
    Write-Host "[OK] Aucun fichier interdit detecte dans git status." -ForegroundColor Green
}

# 3. Verification architecture multi-couches (aucun Repository importe dans controller/)
$controllerPath = "src\main\java\com\iit\stages\controller"
if (Test-Path $controllerPath) {
    $javaFiles = Get-ChildItem -Path $controllerPath -Recurse -Filter "*.java" -ErrorAction SilentlyContinue
    if ($javaFiles) {
        $violations = $javaFiles | Select-String -Pattern "com\.iit\.stages\.repository" -ErrorAction SilentlyContinue
        if ($violations) {
            Write-Host "[ERREUR ARCHITECTURE] Un controleur importe directement un Repository (passez par I...Service) :" -ForegroundColor Red
            $violations | ForEach-Object { Write-Host "  $($_.Path):$($_.LineNumber) -> $($_.Line.Trim())" -ForegroundColor Red }
            exit 1
        }
    }
    Write-Host "[OK] Separation des couches respectee (aucun Repository dans controller/)." -ForegroundColor Green
}

# 4. Verification compilation & tests Maven (profil test H2)
Write-Host "Execution de 'mvn test'..." -ForegroundColor Cyan
mvn test
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ECHEC] mvn test a echoue. Corrigez les erreurs avant de commiter/pousser." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host "=== TOUTES LES VERIFICATIONS SONT AU VERT ! Pret pour commit / PR ===" -ForegroundColor Green
