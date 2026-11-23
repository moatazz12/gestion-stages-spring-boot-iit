---
name: bonus-i18n-trilingue
description: >-
  Procédure pour implémenter et maintenir le support trilingue Français (fr), Anglais (en)
  et Arabe (ar avec support RTL automatique dir="rtl") à la fois côté SSR Thymeleaf
  et côté CSR (frontend-csr). À utiliser lors de la création de toute interface utilisateur,
  message de validation, libellé ou notification.
---

# Skill : Bonus Trilingue i18n — Français / English / العربية (RTL)

Consulter le glossaire standard et les conventions de clés dans [cles-i18n-standard.md](./references/cles-i18n-standard.md).

## 1. Côté SSR (Spring Boot + Thymeleaf — Melek Rekik)

1. Créer `com.iit.stages.config.LocaleConfig implements WebMvcConfigurer` :
   - `@Bean LocaleResolver localeResolver()` : `CookieLocaleResolver("STAGE_LANG")` avec langue par défaut `Locale.FRENCH`.
   - `@Bean LocaleChangeInterceptor localeChangeInterceptor()` : `setParamName("lang")`.
   - `@Bean MessageSource messageSource()` : `ReloadableResourceBundleMessageSource` avec `basename = "classpath:messages"` et `defaultEncoding = "UTF-8"`.
   - Enregistrer l'intercepteur dans `addInterceptors(InterceptorRegistry)`.
2. Créer 4 fichiers UTF-8 sous `src/main/resources/` :
   - `messages.properties` (fallback français)
   - `messages_fr.properties`
   - `messages_en.properties`
   - `messages_ar.properties`
3. Dans `templates/layout.html` :
   - `<html xmlns:th="http://www.thymeleaf.org" th:lang="${#locale.language}" th:dir="${#locale.language == 'ar' ? 'rtl' : 'ltr'}">`
   - Charger Bootstrap RTL (`bootstrap.rtl.min.css`) si `#locale.language == 'ar'`, sinon `bootstrap.min.css`.
   - Ajouter un sélecteur de langue dans la barre de navigation :
     - `?lang=fr` (FR), `?lang=en` (EN), `?lang=ar` (العربية).
4. Dans tous les templates : remplacer les textes statiques par `th:text="#{cle}"`, `th:placeholder="#{cle}"`, `th:title="#{cle}"`.
5. Pour les messages de validation (`@NotBlank(message = "{validation.titre.obligatoire}")`), placer les clés correspondantes dans les 3 fichiers `.properties`.

## 2. Côté CSR (`frontend-csr/` — Yassin Abida)

1. Créer 3 dictionnaires JSON synchronisés : `locales/fr.json`, `locales/en.json`, `locales/ar.json` reprenant exactement les mêmes clés hiérarchiques que le SSR.
2. Stocker la langue active dans `localStorage.getItem('lang') || 'fr'`.
3. Lors d'un changement de langue :
   - Mettre à jour `document.documentElement.lang = lang`.
   - Mettre à jour `document.documentElement.dir = (lang === 'ar' ? 'rtl' : 'ltr')`.
   - Envoyer l'en-tête HTTP `Accept-Language: <lang>` sur tous les appels REST vers Spring Boot pour recevoir aussi les messages d'erreur traduits !

## 3. Vérification obligatoire
- Vérifier que les 3 fichiers (`fr`, `en`, `ar`) possèdent **strictement le même jeu de clés** (aucune clé manquante `??cle??`).
- Tester un parcours complet en Arabe (`?lang=ar`) : alignement RTL, tableaux, formulaires, barres de progression et menus corrects.
