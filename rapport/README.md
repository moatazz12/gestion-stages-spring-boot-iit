# Rapport de Mini-Projet (LaTeX) & Diagrammes UML (Style Lucidchart)

**3ème année GLID — Groupe 3 (Option IA Générative) — IIT Sfax (2026–2027)**
Encadrant : **M. Mohamed Zayeni** — Équipe : **Moataz Triki, Melek Rekik, Yassin Abida**

Ce dossier est **100 % autonome** (aucun chemin `../`, aucun fichier intermédiaire inutile) et validé **0 erreur / 0 avertissement** sur **Overleaf (`pdfLaTeX`)** : **25 pages PDF** au total (`1` page de garde avec QR code GitHub + `4` pages liminaires `Page i–iv` + **`20` pages de corps `Page 1–20`**).

## Arborescence finale propre

```text
rapport/
├── rapport-architecture-iit.tex     # Rapport LaTeX IIT Sfax 12pt (0 erreur, 0 warning, pdfLaTeX)
├── rapport-architecture-iit.pdf     # PDF final compilé depuis Overleaf (25 pages : garde + i–iv + 1–20)
├── recette-e2e.md                   # Preuve complète de recette E2E (49/49 PASS) & conflit Git réel (bf34b8c)
├── script-video-presentation.md     # Conducteur minuté vidéo (6m00, 3 membres) & Top 8 questions jury
├── demo-realisation-gestion-stages-iit.mp4 # Vidéo démo live HD 1080p (5m55, 0%->20% SSR, Swagger, 20%->40% CSR)
├── README.md                        # Ce guide
├── uml/                             # 8 diagrammes UML style Lucidchart (PNG HD 2×, N&B strict)
│   ├── 01-diagramme-cas-utilisation.png
│   ├── 02-diagramme-paquetages.png
│   ├── 03-diagramme-classes-model.png
│   ├── 04-diagramme-classes-service-repo.png
│   ├── 05-diagramme-classes-web-rest-dto.png
│   ├── 06-diagramme-deploiement.png
│   ├── 07-sequence-ssr.png
│   └── 08-sequence-csr.png
└── captures/                        # Logo IIT officiel + 15 captures HD 1440×900 (SSR, CSR, Swagger, GitHub)
    ├── iit-logo-officiel.png
    ├── 01-ssr-login.png
    ├── 02-ssr-admin-dashboard.png
    ├── 03-ssr-admin-stages.png
    ├── 04-ssr-admin-ar-rtl.png
    ├── 05-ssr-enseignant-stage.png
    ├── 06-ssr-etudiant-dashboard.png
    ├── 07-csr-admin-dashboard.png
    ├── 08-csr-etudiant-ar-rtl.png
    ├── 09-swagger-openapi.png
    ├── 10-csr-login.png
    ├── 11-csr-admin-stages.png
    ├── 12-csr-enseignant-stage.png
    ├── 13-csr-etudiant-dashboard.png
    ├── 14-github-actions.png
    └── 15-github-prs.png
```

## Contenu & structure du PDF compilé (25 pages)

- **Page de garde (`PDF p. 1`)** : en-tête officiel IIT Sfax (3 lignes symétriques + logo), titre centré dans un double cadre, auteurs et encadrant en casse naturelle, **QR code vectoriel GitHub** scannable.
- **Pages liminaires (`Page i–iv`)** : *Liste des figures* (`i`), *Liste des tableaux* (`ii`, 7 tableaux), *Liste des abréviations et acronymes* (`iii`, 31 entrées sans tableau), *Table des matières* (`iv`).
- **Corps (`Page 1–20`, 100 % équilibré)** : *Introduction générale* (`1`), 6 chapitres dotés chacun d'une `\section{Conclusion}` (`2–19`), *Conclusion Générale* avec principes SOLID et perspectives (`20`).

## Compiler le rapport en PDF sur Overleaf (1 clic)

1. Compresser le dossier `rapport/` en un fichier `rapport.zip` (PowerShell : `Compress-Archive -Path rapport\* -DestinationPath rapport.zip -Force`).
2. Ouvrir [Overleaf](https://www.overleaf.com/) → **New Project** → **Upload Project** → sélectionner `rapport.zip`.
3. Vérifier dans **Menu** :
   - **Compiler** = `pdfLaTeX`
   - **Main document** = `rapport-architecture-iit.tex`
4. Cliquer sur **Recompile** pour générer le PDF final complet (0 erreur, 0 avertissement).
5. Penser à supprimer `rapport.zip` après l'upload pour garder le dépôt Git propre.

## Recompiler localement (optionnel, si MiKTeX / TeX Live installé)

```powershell
cd rapport
pdflatex rapport-architecture-iit.tex
pdflatex rapport-architecture-iit.tex
```

> Les deux passes mettent automatiquement à jour la table des matières, la liste des figures, la liste des tableaux et les références croisées (`\ref{...}`).
