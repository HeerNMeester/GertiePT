# GERTIE-PT — Gebruikers- & Beheerdershandleiding
**#RSW_NVF - Puntentelling Tool - Draaiboek - Subkamp en Kookstaf info - #RSW_NVF**

---

## 📖 Inhoudsopgave
1. [Inleiding & Inloggen / Registreren](#1-inleiding--inloggen--registreren)
2. [Omgeving Koppelen (Bring Your Own Firebase)](#2-omgeving-koppelen-bring-your-own-firebase)
3. [Navigatie & Vormgeving](#3-navigatie--vormgeving)
4. [Jurysysteem & Scoren](#4-jurysysteem--scoren)
5. [Klassement & Sleutel/Weging](#5-klassement--sleutelweging)
6. [Draaiboek & 15-Minuten Herinneringen](#6-draaiboek--15-minuten-herinneringen)
7. [PaRoBa's & LSW Deelname-Eisen](#7-parobas--lsw-deelname-eisen)
8. [Kookstaf Overzicht & Maaltijdboxen](#8-kookstaf-overzicht--maaltijdboxen)
9. [Beheerderspaneel (OT Admin), Hoofd-Admin & Firebase Teller](#9-beheerderspaneel-ot-admin-hoofd-admin--firebase-teller)
10. [Web-App (PWA & iPhone Toegang)](#10-web-app-pwa--iphone-toegang)
11. [CSV Bestandsstructuren & Import Formaten](#11-csv-bestandsstructuren--import-formaten)
12. [Performance, Beveiliging & Offline Synchronisatie](#12-performance-beveiliging--offline-synchronisatie)

---

## 1. Inleiding & Inloggen / Registreren

**GERTIE-PT** is de overkoepelende Android- en Web-toepassing voor de administratie, jurering, maaltijdbesturing en draaiboekbewaking van Scouting Kampen (zoals de Regionale Scouting Wedstrijden - RSW).

### 🔑 Inloggen
1. Open de app **GERTIE-PT** (op Android of via de webbrowser).
2. Vul je **e-mailadres** en **wachtwoord** in.
3. Tik op **Inloggen**.

### 📝 Account Aanvragen (Nieuwe Vrijwilligers)
1. Schakel op het inlogscherm over naar het tabblad **Registreren** (of *Account aanvragen*).
2. Vul je **voor- en achternaam**, **e-mailadres**, gewenste **rol** (bijv. *JuryTeam*, *Kookstaf*, *Spelteam*) en een wachtwoord in.
3. Tik op **Account aanvragen**.
4. Je ontvangt automatisch een **verificatiemail**. Klik op de link in de mail om je e-mailadres te verifiëren.
5. Na verificatie staat je account in de stand **Wachten op goedkeuring**. Een Beheerder (OrganisatieTeam) keurt je account goed in het Beheerderspaneel voordat je toegang krijgt tot de kampgegevens.

---

## 2. Omgeving Koppelen (Bring Your Own Firebase)

GERTIE-PT ondersteunt het werken met verschillende kamp-omgevingen. Elke scoutingregio kan de app gebruiken met een eigen afgeschermde Firebase-database.

* **Schakelen op het inlogscherm:** Tik onderaan het inlogscherm op **"Ander Firebase koppelen"** om een ontvangen Koppel-link of JSON-configuratie in te voeren, of gebruik de knop **"Scan QR-code"** om een koppel-link direct via de camera te scannen.
* **Koppelen via link:** Als een beheerder je een koppel-link heeft gestuurd (`https://.../?connect=...`), schakelt de app bij het openen van de link automatisch over naar die kamp-omgeving.

> 📘 **Installatie- & Setup handleiding:** Raadpleeg het document [FIREBASE_INSTALLATIE.md](FIREBASE_INSTALLATIE.md) voor de volledige stapsgewijze instructies voor het aanmaken, inrichten, beveiligen en claimen van een nieuw Firebase-project.

---

## 3. Navigatie & Vormgeving

### 🌙 Donker Thema (Dark Mode)
GERTIE-PT ondersteunt automatische weergave in Lichte Modus (Light Mode) en Donkere Modus (Dark Mode):
* Schakelt mee met de systeeminstelling van het toestel.
* Zowel op Android als in de Web-app (inclusief geopende kaarten en tabellen).

### 🛡️ Kamp-Embleem & Badge
Elk kamp/jaartal (bijv. *RSW 2027*) kan worden voorzien van een eigen **Kamp-Embleem / Badge Afbeelding URL**. Het kamplogo wordt getoond in de header van het navigatiemenu en bij het kampenbeheer.

### 📱 Bottom Navigation Bar & TopAppBar
* **Bottom Navigation Bar:** Biedt snelle eenhandige bediening met rol-gebaseerde startbestemming (`Scoren` voor jury, `Programma` voor niet-jury).
* **TopAppBar & Profielkaart:** Rustige TopAppBar met het actieve schermlabel, editie-subtitel en een live **Online/Offline netwerkindicator** (oranje Offline badge bij wegvallen van verbinding). De profielkaart met gebruikersnaam, rol en kleur-avatar is geplaatst in de header van het navigatiemenu.

### ≡ Navigatiemenu
Het hoofdmenu open je via de menuknop (≡) of het ondernavigatiemenu op de web-app. Het menu toont uitsluitend de tabbladen waar jouw specifieke rol bevoegdheid voor heeft:
* **Bovenaan:** Kamp-Embleem badge, GERTIE-PT Logo, gebruikersprofiel & actieve kamp-editie.
* **Jury-onderdelen (Jury / Admin):**
  * 🗳️ **Scoren:** Punten en opmerkingen invoeren per jurymoment.
  * 🏆 **Klassement:** Totaalstand van de PaRoBa's met top-3 podium en uitvouwbare samenvatting per hoofdonderdeel.
  * 🔑 **Sleutel:** Wegingspercentages over 1337 punten herberekenen.
  * 📋 **Onderdelen:** Jurymomenten meewegen en beoordelingsonderdelen inzien/beheren.
* **Algemeen:**
  * 📅 **Programma:** Draaiboek met tijden, locaties, dag-badges en teamtaken.
  * 👥 **PaRoBa's:** Patrouilles/Rondes/Baks, contactpersonen, LSW-checks en leden.
  * 🍳 **Kookstaf:** Maaltijdboxen overzicht, aantallen, allergieën en dieetwensen.
* **Beheer (alleen voor Beheerders / OT):**
  * 🛡️ **Beheer:** Gebruikers, kampen, CSV-imports, rechten, score-logboek en de **🔥 Firebase** tab (omgeving delen + request teller).
* **Onderaan:** Versienummer, build-datum en de rode **Uitloggen**-knop.

---

## 4. Jurysysteem & Scoren

Het scorescherm werkt met een 2-stappen flow voor snelle invoer:

1. **Kies Jurymoment** (bijv. *01 Vrijdagavond*)
2. **Kies PaRoBa** uit de keuzelijst of gebruik de **vorige/volgende sneltab-knoppen** (`◀` / `▶`)
3. Vul punten in via sliders of de 5 snelkeuze-chips (**`0 pt`**, **`25%`**, **`50%`**, **`75%`**, **`Max`**) & voeg optioneel opmerkingen toe
4. Klik onderaan op **"✅ Alles Opslaan"**
5. Tik in de verschijnende Snackbar op **"Volgende open →"** om direct naar de volgende onvoltooide PaRoBa te springen

### 📊 Jurymomenten Voortgang
* Elke kaart toont een visuele voortgangsbalk (`LinearProgressIndicator`) en een live indicator van het aantal beoordeelde onderdelen (`X/Y beoordeeld`). Zodra alle PaRoBa's beoordeeld zijn, krijgt de kaart de status `🟢 COMPLEET`.

### 👥 PaRoBa Keuzelijst met Voortgang
* De keuzelijst sorteert PaRoBa's altijd **numeriek op nummer** (#01, #02, #10).
* De lijst is opgedeeld in twee duidelijke groepen:
  * `⏳ Openstaand (aantal open)`
  * `✓ Compleet (✓)`

### ⚡ MomentScores Bundeling
Bij het klikken op **"Alles Opslaan"** bundelt de app alle cijfers en notities van dat jurymoment in **1 netwerk-document** (`momentScores`). Dit maakt het opslaan sneller en bespaart netwerkverzoeken.

---

## 5. Klassement & Sleutel/Weging

### 🏆 Klassement
* Berekent de totaalstand op schaal van **[1337](https://en.wikipedia.org/wiki/Leet) punten** (volgens de formule van de RSW).
* Inclusief top-3 **Kamppodium** (Goud, Zilver, Brons).
* **Uitvouwbare Puntenlijst per Hoofdonderdeel:** Tik op een patrouille-kaart in het klassement (zowel in de Android-app als de Web-app) om de relatief behaalde punten en percentages per categorie (*Kampement*, *Hike*, *Maaltijd*, etc.) in te zien.
* **Live Fallback:** Mocht de centrale samenvatting nog niet berekend zijn, dan rekent het klassement automatisch de actuele live-scores door.

### 🔑 Sleutel & Weging
* Per categorie (bijv. *Op/Afbouw*, *Keuken*, *Hike*, *Thema*) stel je het gewenste gewichtspercentage van de 1337 punten in.
* **📥 CSV Import:** Beheerders kunnen categorieën en hun wegingspercentages direct importeren via de knoppen **"Bestand CSV"** of **"Plak CSV"**.
* **⚠️ Ongebruikte Categorieën:** Als een categorie wel in de sleutel staat maar er geen jury-onderdelen aan gekoppeld zijn, toont het Sleutel-scherm de melding `⚠️ Geen onderdelen gekoppeld` en wordt deze categorie automatisch verborgen in de gedetailleerde uitslag op het klassement.
* **🔒/🔓 Slotje:** Sliders in het sleutelscherm zijn standaard vergrendeld tegen per ongeluk verschuiven tijdens het scrollen.
* **🔄 Totaalscores Herberekenen:** Herrekent de gewogen eindstand voor alle PaRoBa's tegelijk door en synchroniseert deze wereldwijd naar alle telefoons en de web-app.

---

## 6. Draaiboek & 15-Minuten Herinneringen

### 📅 Programmascherm
* **Groepeert & Sorteert op Datum + Tijd:** Programma-items worden chronologisch op datum en tijd weergegeven.
* **Dag-Badges:** Elke kaart toont een dag-badge (bijv. `📅 Vrijdag 10 april • 10:00 - 16:00`).
* **Automatische Dag-Filter:** Het scherm opent automatisch op **Vandaag** als het een kampdag is, of op de **Eerste Kampdag**.

### ⏰ Realtime 15-Minuten Herinneringen
De app controleert op de achtergrond welke taken bestemd zijn voor jouw rol (bijv. *Kookstaf*, *Spelteam*, *OT*, *Subkampleiding*):
1. **In-App Banner:** Bovenin het scherm verschijnt een herinneringskaart.
2. **Android Push-Notificatie:** Je telefoon geeft een melding (*"⏰ Draaiboek Herinnering: Koken begint om 17:00 bij Keuken 1"*).
* *Let op:* De meldingen controleren de **datum én de tijd**, om valse meldingen te voorkomen.

---

## 7. PaRoBa's & LSW Deelname-Eisen

### 👥 PaRoBa Overzicht
* **Zoeken & Filteren:** Filter op subkamp (bijv. *Subkamp Oranje*) of zoek op nummer of groepsnaam.
* **Detailvenster:** Toont contactpersoon, maaltijdbox en de complete ledenlijst van scouts met geboortedatum, rol, allergieën en medische opmerkingen.

### ⚠️ Automatische LSW Deelname-Eisen Controle
De app toont automatisch een waarschuwing (`⚠️ LSW`) op de kaart en in het detailvenster als een PaRoBa niet voldoet aan de landelijke LSW-regels:
1. **Ploeggrootte:** Minimaal 5, maximaal 7 deelnemers.
2. **Leeftijd op 1e dag van LSW (Pinksterzaterdag):** Minimaal 11 jaar, maximaal 15 jaar op Pinksterzaterdag van het RSW-jaartal.
3. **Maximum aantal 15-jarigen:**
   * Bij een ploeg van 5 personen: maximaal **2** leden van 15 jaar.
   * Bij een ploeg van 6 of 7 personen: maximaal **3** leden van 15 jaar.

---

## 8. Kookstaf Overzicht & Maaltijdboxen

Het scherm **Kookstaf** is ingericht voor de maaltijdvoorziening en foeragering:

* **📊 Totaaloverzicht Dieetwensen:** Telt alle dieetwensen van het hele kamp bij elkaar op:
  * Totaal aantal Scouts / Eters
  * Vegetarisch totaal
  * Glutenvrij totaal
  * Lactosevrij totaal
  * Halal / Geen varkensvlees totaal
  * Ernstige allergieën & medische opmerkingen
* **📦 Maaltijdboxen Lijst met Aantallen:** Overzicht per maaltijdbox (bijv. `Box 01`) met:
  * Het aantal gekoppelde PaRoBa's (`🚩 2 PaRoBa's`).
  * Het totaal aantal eters/scouts uit die box (`👥 12 Scouts`).
  * Badges met de exacte aantallen van dieetmaaltijden per box.
* **📋 Kopiëren Knop:** Kopieert de kookstaf-samenvatting met 1 tik naar het klembord voor delen via berichtenapps of e-mail.

---

## 9. Beheerderspaneel (OT Admin), Hoofd-Admin & Firebase Tab

Beheerders (Admin / OrganisatieTeam) hebben toegang tot het tabblad **Beheer**. Het beheerderspaneel is modulair georganiseerd in de package `ui/screens/admin/`:

Tabs: **Kampen** | **Gebruikers** | **Subkampen** | **Programma CSV** | **Rollen & Rechten** | **Score Logboek** | **🔥 Firebase**

### 👑 Hoofd-Admin (Master-Admin)
* **Bescherming:** Een Hoofd-admin (opgeslagen in `/systemConfig/owner` in Firestore) kan door een gewone admin niet worden verwijderd of gedegradeerd. Dit is zowel in de interface als server-side in `firestore.rules` afgedwongen.
* **Beheer:** Een Hoofd-admin kan in Firestore eventueel extra Hoofd-admins toevoegen aan de lijst `masterAdminUids`.

### 🔥 Firebase Tab (Omgeving Delen & Request Teller)
In **Beheer ➔ 🔥 Firebase** staan de omgevingsinstellingen en de netwerkteller bij elkaar:
* **🔗 Omgeving Delen & QR-Code:**
  * **Link kopiëren:** Klik op het **Kopieer-icoon** om de unieke koppel-link (`https://gertie-rswnvf.web.app/?connect=...`) naar je klembord te kopiëren.
  * **QR-code tonen & kopiëren:** Klik op het **QR-code knopje** om de QR-code te genereren en op het scherm te tonen. Tik op **📋 Kopieer QR** om de QR-afbeelding rechtstreeks naar je klembord te kopiëren (om te plakken in WhatsApp, Word of e-mail) of gebruik **📤 Deel QR** om de afbeelding direct via het Android-deelscherm te versturen.
* **🔥 Firebase Request Teller:** Live netwerk- en quota-tracking (Reads/Writes) over alle actieve toestellen samen:
  * **📖 Reads Meter:** Telt downloads van de Firebase-server vergeleken met de gratis daglimiet (50.000 reads).
  * **✏️ Writes Meter:** Telt bewaarde wijzigingen vergeleken met de gratis daglimiet (20.000 writes).
  * **Project Totaal:** Berekent de som van alle actieve toestellen.
  * **`🔄 Verversen` Knop:** Herlaadt de meest actuele stand van alle actieve toestellen.
  * **🕛 Dagelijkse Reset:** De teller reset elke nacht om middernacht (00:00 uur) automatisch naar 0.

### 🎪 Kampen / Edities
* **Meerdere edities beheren:** Maak een nieuwe editie aan (bijv. *RSW 2028*), voeg optioneel een **Kamp-Embleem URL** toe, of schakel over naar een ander kamp.
* **Centraal Schakelen:** Als een beheerder van actief kamp wisselt, schakelen alle aangemelde telefoons en webgebruikers mee.

### 🛡️ Rollen, Rechten & Privacy
Stel per rol (bijv. *Theaterteam*, *Kookstaf*, *Subkampleiding*) in welke schermen toegankelijk zijn. De app laadt uitsluitend de database-gegevens in waar de rol recht op heeft.

### 📜 Score Logboek (Audit)
* Registreert alle score-herzieningen en wijzigingen voor het OrganisatieTeam.

---

## 10. Web-App (PWA & iPhone Toegang)

Voor medewerkers en juryleden met een **iPhone of iPad** (of op laptops en PC's) is er een Web-App beschikbaar op:
👉 **`https://gertie-rswnvf.web.app`**

* **PWA Ondersteuning:** iPhone-gebruikers tikken in Safari op *"Deel-knop"* ➔ *"Zet op beeldscherm"* om de app op hun startscherm te installeren.
* **Responsive Layout:** Op laptops en tablets schaalt de web-app naar een **2- of 3-koloms indeling**.
* **Rol-Gefilterd:** Toont op basis van de ingelogde rol alleen de toegestane tabbladen.
* **Omgeving Koppelen via Link:** Webgebruikers koppelen een omgeving via een ge-gedeelde `?connect=` link.

---

## 11. CSV Bestandsstructuren & Import Formaten

Beheerders kunnen GERTIE-PT vullen via CSV-bestanden (geëxporteerd uit Excel of inschrijfsystemen). 

> **Excel BOM-beveiliging:** GERTIE-PT filtert automatisch verborgen Excel-BOM karakters (`\uFEFF`) weg.

---

### A. Programma / Draaiboek CSV Structuur (`Programma CSV`)

Gebruik dit formaat om het kampprogramma in te laden via **Menu ➔ Beheer ➔ Programma CSV**.

#### Header-regel (verplicht, puntkomma-gescheiden `;`):
```csv
Datum;Starttijd;Eindtijd;Notificatie;Titel;Omschrijving;Locatie;PaRoBa's;OrganisatieTeam;Spelteam;Theaterteam;Hiketeam;JuryTeam;Subkampleiding;Kookstaf;Handjes
```

#### Kolomtoelichting:
| Kolomkop | Verplicht | Voorbeeld | Toelichting |
| :--- | :---: | :--- | :--- |
| **Datum** | Ja | `2026-04-10` of `10-04-2026` | Datum van het onderdeel (`YYYY-MM-DD` of `DD-MM-YYYY`). |
| **Starttijd** | Ja | `10:00` | Aanvangstijdstip in `HH:mm` indeling. |
| **Eindtijd** | Nee | `16:00` | Eindtijdstip in `HH:mm` indeling. |
| **Notificatie** | Nee | `Let op materiaal` | Extra toelichting bij herinneringen. |
| **Titel** | Ja | `Opbouw terrein` | Naam van het programma-onderdeel. |
| **Omschrijving** | Nee | `Keuken en staftenten opbouwen` | Gedetailleerde instructies voor medewerkers. |
| **Locatie** | Nee | `Subkampen` of `Theater` | Locatie op het terrein. |
| **Team-kolommen**<br>*(OrganisatieTeam / OT, Spelteam, Theaterteam, Hiketeam, JuryTeam, Subkampleiding, Kookstaf, Handjes)* | Nee | `X` | Vul een **`X`** in bij de teams die bij dit onderdeel worden verwacht. Medewerkers van deze teams ontvangen automatisch de **15-minuten herinnering**! |

---

### B. RSW Inschrijfformulier CSV Structuur (`PaRoBa's & Deelnemers CSV`)

Gebruik dit formaat om alle patrouilles, contactpersonen, maaltijdboxen en individuele scouts tegelijk te uploaden via **Menu ➔ Beheer ➔ PaRoBa's CSV** (of via het scherm PaRoBa's).

#### Header-regel (verplicht, puntkomma-gescheiden `;`):
```csv
Subkamp;Ploegnr;Ploegnaam;Groepsnaam;Plaats;Maaltijdbox;ContactNaam;ContactTel;ContactEmail;Voornaam;Achternaam;Rol;Geboortedatum;ScoutTel;Dieetwensen;Medisch
```

#### Kolomtoelichting:
| Kolomkop | Verplicht | Voorbeeld | Toelichting |
| :--- | :---: | :--- | :--- |
| **Subkamp** | Ja | `Subkamp Oranje` | Naam van het subkamp *(Als het subkamp nog niet in de app bestaat, wordt deze **automatisch aangemaakt**)*. |
| **Ploegnr** | Ja | `01` of `1` | Nummer van de PaRoBa (wordt automatisch numeriek gesorteerd). |
| **Ploegnaam** | Ja | `De Bosuilen` | Naam van de patrouille/ronde/bak. |
| **Groepsnaam** | Ja | `Scouting St. Joris` | Naam van de scoutinggroep. |
| **Plaats** | Nee | `Zeewolde` | Woonplaats van de scoutinggroep. |
| **Maaltijdbox** | Ja | `Box 01` | Nummer/id van de toegewezen maaltijdbox. |
| **ContactNaam** | Nee | `Jan Janssen` | Naam van de begeleidend leiding/contactpersoon. |
| **ContactTel** | Nee | `0612345678` | Telefoonnummer voor noodgevallen. |
| **ContactEmail** | Nee | `info@stjoris.nl` | E-mailadres van de begeleiding. |
| **Voornaam** | Ja | `Piet` | Voornaam van de scout. |
| **Achternaam** | Ja | `Bakker` | Achternaam van de scout. |
| **Rol** | Ja | `PL`, `APL` of `Lid` | Rol in de ploeg (`Ploegleider`, `Assistent Ploegleider` of `Lid`). |
| **Geboortedatum** | Ja | `2012-05-23` of `40709` | Geboortedatum van de scout (zie ondersteunde indelingen hieronder). |
| **ScoutTel** | Nee | `0698765432` | Mobiel telefoonnummer van de scout zelf (optioneel). |
| **Dieetwensen** | Nee | `Vegetarisch, geen pinda` | Dieetwensen (wordt automatisch geanalyseerd voor de Kookstaf). |
| **Medisch** | Nee | `ADHD, medicatie 12:00` | Medische opmerkingen/allergieën. |

#### 📅 Ondersteunde Datumnotaties voor Geboortedatum:
De CSV-parser converteert vrijwel alle datumnotaties automatisch naar een geldige datum:
* **ISO-indeling:** `2012-05-23`
* **Nederlandse indeling:** `23-05-2012` of `23/05/2012`
* **Korte indeling:** `23-05-12`
* **Cijferreeksen zonder scheidingsteken:** `20120523` (YYYYMMDD), `23052012` (DDMMYYYY), `120523` (YYMMDD), `230512` (DDMMYY).
* **Excel Serienummer Datum:** **`40709`** *(Excel date-value voor 15-06-2011)*.

---

### C. Jurymomenten & Beoordelingsonderdelen CSV Structuur (`Onderdelen CSV`)

Gebruik dit formaat om beoordelingsonderdelen en jurymomenten in te laden via **Menu ➔ Beheer ➔ Onderdelen CSV** (of via het scherm Onderdelen).

#### Header-regel (verplicht, puntkomma-gescheiden `;`):
```csv
Jurymoment;Categorie;Onderdeel;MaxPunten;Toelichting
```

#### Kolomtoelichting:
| Kolomkop | Verplicht | Voorbeeld | Toelichting |
| :--- | :---: | :--- | :--- |
| **Jurymoment** | Ja | `01 Vrijdagavond` | Naam of nummering van het jurymoment. Bepaalt de groepering en volgorde in de jury-app. |
| **Categorie** | Ja | `Op/Afbouw` | Categorie waartoe het onderdeel behoort (bijv. `Op/Afbouw`, `Kampement`, `Hike`, `Maaltijd`, `Thema`, `Logboek`, `Spellen`, `Uniform`, `Tijd`, `Rust`). |
| **Onderdeel** | Ja | `Materiaalzorg & Tentopbouw` | Naam of korte omschrijving van het beoordelingspunt. |
| **MaxPunten** | Ja | `8` of `16` | Het maximaal te behalen aantal punten voor dit onderdeel. |
| **Toelichting** | Nee | `Wordt er zorgvuldig omgegaan met tenten en pionierhout?` | Extra toelichting of instructie voor de jury. |

---

### D. Categorieën & Sleutel-percentages CSV Structuur (`Sleutel CSV`)

Gebruik dit formaat om categorieën en gewichtspercentages in te laden via **Menu ➔ Sleutel ➔ Bestand CSV** of **Plak CSV**.

#### Header-regel (optioneel, puntkomma- `;` of komma-gescheiden `,`):
```csv
Naam Categorie;Standaard Sleutel Percentage
```

#### Voorbeeld:
```csv
Kampement;16.5
Hike;16.0
Maaltijd;16.0
Op/Afbouw;10.0
Thema;10.0
Spellen;17.0
Logboek;8.0
Uniform;2.0
Tijd;2.5
Rust;2.0
```

---

## 12. Performance, Beveiliging & Offline Synchronisatie

GERTIE-PT is gebouwd voor betrouwbaarheid onder zware omstandigheden op een kampterrein:

* **⚡ Offline-First Architecture:** Alles wordt lokaal op de telefoon opgeslagen in een SQLite-database (op Android) of IndexedDB (op Web). Geen bereik in het bos? Je kunt gewoon doorgaan met scoren.
* **🔐 Geauthenticeerde Beveiliging:** Inloggen verloopt via Firebase Authentication (E-mail & Wachtwoord). Zelf-geregistreerde accounts krijgen standaard 0 rechten totdat ze door een beheerder worden goedgekeurd.
* **🛡️ Eigenaarsbescherming:** `systemConfig/owner` beschermt Hoofd-admins tegen onbedoeld wissen of degraderen.
* **📦 Document Aggregatie:** Vaste gegevens (zoals het draaiboek of onderdelen) worden gebundeld verstuurd om netwerkverkeer te minimaliseren.
* **🎯 Rol-Gefilterde Luisteraars:** Gebruikers laden alleen gegevens in waar hun rol om vraagt (bijv. Kookstaf laadt 0 juryscores in).
* **🔄 Automatische Sync:** Zodra een telefoon weer bereik heeft via Wi-Fi of mobiel netwerk, worden bewaarde gegevens automatisch gesynchroniseerd met de centrale cloud.

## 14. To-Do lijstje
* [x] **Jury categorie & sleutel variabel** en via CSV te importeren
* [x] **Jurysleutel** variabel en aanpasbaar via Sleutel-scherm
* [ ] **Medewerkersrollen** nog variabel maken
* [ ] Testen.... :(
