# GERTIE-PT 🏕️
**Scouting Kamp Administratie, Jurering, Kookstaf & Draaiboek Systeem**

**GERTIE-PT** is de overkoepelende, moderne Android- en Web-toepassing voor het beheren van Scoutingkampen (ontwikkeld voor en door vrijwilligers van de Regionale Scouting Wedstrijden - RSW van Scouting Regio Noord-Veluwe & Flevoland). 

Het systeem combineert realtime jurering op het terrein, gewogen klassementen, draaiboekbewaking met automatische herinneringen, maaltijdbesturing voor de kookstaf en meervoudig kamp-beheer.

---

## ✨ Belangrijkste Functionaliteiten

* 🗳️ **Sneller Scoren in het Veld (2-Stappen Flow):**
  * **Stap 1:** Jurymomenten-overzicht met visuele voortgangsbalk (`LinearProgressIndicator`) en geopende/voltooide status per jurymoment.
  * **Stap 2:** Snel switchen tussen PaRoBa's via **vorige/volgende sneltab-knoppen**, 5 snelkeuze chips (**`0 pt`**, **`25%`**, **`50%`**, **`75%`**, **`Max`**) bij sliders en **"✅ Alles Opslaan"** knop.
  * **Volgende Open Snelkoppeling:** Na opslaan verschijnt via de Snackbar direct de actieknop **"Volgende open →"** om meteen door te gaan.
  * Scores worden per jurymoment gebundeld opgeslagen (`momentScores`).

* 📱 **Moderne Navigatie & Status:**
  * **Bottom Navigation Bar:** Snelle eenhandige bediening met rol-afhankelijke startbestemming (`Scoren` voor jury, `Programma` voor niet-jury).
  * **TopAppBar & Profiel:** Schone titel- en editieweergave, profielkaart in het navigatiemenu en live **Online/Offline netwerkindicator** met `SnackbarHost`.

* 🏆 **Gewogen Klassement & Sleutel/Weging:**
  * Officiële RSW-berekening geschaald naar **1337 max punten** over aanpasbare categorie-percentages.
  * **Afschermschakelaar:** Beheerders kunnen het klassement via een schakelaar verbergen voor juryleden tot de officiële prijsuitreiking.
  * **Top-3 Kamppodium & Transparante Tijdstempel:** Direct zichtbaar wanneer de stand voor het laatst is doorberekened.

* 📅 **Draaiboek & 15-Minuten Herinneringen:**
  * Chronologisch programma gesorteerd op datum en tijd met opvallende **dag-badges** en team-filtering (*Spelteam*, *Kookstaf*, *OT*, *Subkampleiding*).
  * **Dubbele Herinneringen:** In-app blauwe herinneringsbanners én Android Push-Notificaties in de statusbalk (inclusief datum- en tijd-check).

* 👥 **PaRoBa's & LSW Deelname-Eisen:**
  * Geordend PaRoBa-overzicht met snelle zoekbalk en subkamp-filters.
  * **⚠️ Automatische LSW-Controle:** Controleert landelijke LSW-regels op ploeggrootte (5-7 scouts), leeftijden op Pinksterzaterdag (11-15 jaar) en het maximum aantal 15-jarigen.

* 🍳 **Kookstaf & Maaltijdboxen Dashboard:**
  * Totaaloverzicht van alle scouts, vegetariërs, glutenvrij, lactosevrij, halal en medische allergieën per maaltijdbox.
  * **📋 Kopiëren Knop:** Kopieert de kookstaf-samenvatting met 1 tik naar het klembord om te delen via WhatsApp of e-mail.

* 🛡️ **Beheerderspaneel (Admin Dashboard):**
  * **Modulaire Structuur:** Opgesplitst in een schone `ui/screens/admin/` architectuur met 7 overzichtelijke onderdelen.
  * **Kamp-Schakelen:** Wissel van actief kamp (bijv. *RSW 2027* / *RSW 2028*), waarna alle telefoons op het kampterrein instant meeschakelen.
  * **Rollen & Rechten:** Fijnmazige bevoegdheidsinstellingen per teamrol.
  * **🔥 Firebase Tab:** Combineert **Omgeving Delen** (klembord & QR-code) met de live **Firebase Request Teller** (Reads/Writes) over alle actieve toestellen samen.
  * **📷 1-Klik QR Scanner & Delen:** Ingebouwde Google Code Scanner op het inlogscherm, plus opties om de gegenereerde QR-afbeelding direct te kopiëren (copy-paste) of te delen via WhatsApp/mail.

* 🌐 **Cross-Platform Web-App (PWA):**
  * Werkt live in de browser op iPhone, iPad, Android of PC via 👉 **`https://gertie-rswnvf.web.app`**.

---

## 🛠️ Architectuur & Tech Stack

* **Taal:** 100% Kotlin
* **UI Framework:** Jetpack Compose met Material 3 & Material You (Dynamic Color)
* **Architectuur:** MVVM (Model-View-ViewModel) + StateFlow & Coroutines
* **Database & Sync:** Firebase Firestore met lokaal persistent SQLite-geheugen (*Offline-First*)
* **Afbeeldingen:** Coil Image Loader (`coil-compose`)
* **Build Systeem:** Gradle met Version Catalogs (`libs.versions.toml`) & AGP 9.5.1
* **Compatibiliteit:** Android 8.0 (API level 26) en hoger

---

## 🚀 Aan de Slag

### Vereisten
* Android Studio (Ladybug 2024.2.1 of nieuwer aanbevolen)
* JDK 17 of hoger
* Android SDK 35+

### Installatie & Bouwen
1. Kloon de repository:
   ```bash
   git clone https://github.com/HeerNMeester/GertiePT.git
   ```
2. Plaats het `google-services.json` configuratiebestand in de `app/` map.
3. Open het project in Android Studio.
4. Voer de Gradle taak uit of start de app rechtstreeks op een emulator/telefoon:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 📖 Documentatie

Raadpleeg de complete **[HANDLEIDING.md](HANDLEIDING.md)** voor uitgebreide instructies over het gebruik van de app, de beheerdersmodules en de **exacte CSV-bestandsstructuren** voor het importeren van het draaiboek, PaRoBa's en juryonderdelen.

---

## 📄 Licentie & Rechten

Ontwikkeld voor en door Scoutingregio Noord-Veluwe Flevoland (#RSW_NVF). Alle rechten voorbehouden.
