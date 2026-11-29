# GERTIE-PT — Gebruikers- & Beheerdershandleiding
**Scout Camp Administration, Scoring, Diet & Schedule System (RSW / LSW)**

---

## 📖 Inhoudsopgave
1. [Inleiding & Inloggen](#1-inleiding--inloggen)
2. [Navigatie & Vormgeving (Material You)](#2-navigatie--vormgeving-material-you)
3. [Jurysysteem & Scoren](#3-jurysysteem--scoren)
4. [Klassement & Sleutel/Weging](#4-klassement--sleutelweging)
5. [Draaiboek & 15-Minuten Herinneringen](#5-draaiboek--15-minuten-herinneringen)
6. [PaRoBa's & LSW Deelname-Eisen](#6-parobas--lsw-deelname-eisen)
7. [Kookstaf Overzicht & Maaltijdboxen](#7-kookstaf-overzicht--maaltijdboxen)
8. [Beheerderspaneel (OT Admin) & Firebase Teller](#8-beheerderspaneel-ot-admin--firebase-teller)
9. [Web-App (PWA & iPhone Toegang)](#9-web-app-pwa--iphone-toegang)
10. [CSV Bestandsstructuren & Import Formaten](#10-csv-bestandsstructuren--import-formaten)
11. [Performance, Netwerk & Offline Synchronisatie](#11-performance-netwerk--offline-synchronisatie)

---

## 1. Inleiding & Inloggen

**GERTIE-PT** is de overkoepelende Android- en Web-toepassing voor de administratie, jurering, maaltijdbesturing en draaiboekbewaking van Scouting Kampen (zoals de Regionale Scouting Wedstrijden - RSW en Landelijke Scouting Wedstrijden - LSW).

### 🔑 Inloggen
1. Open de app **GERTIE-PT** (op Android of via de webbrowser).
2. Selecteer je **naam** uit de lijst van geregistreerde medewerkers.
3. Vul je **pincode** in.
4. Tik op **Inloggen**.

> **Eerste keer inloggen:** Nieuwe accounts worden door de Beheerder aangemaakt. Bij de eerste keer inloggen vraagt de app direct om een persoonlijke nieuwe pincode in te stellen.

---

## 2. Navigatie & Vormgeving (Material You)

### 🎨 Material You & Donker Thema
GERTIE-PT ondersteunt de nieuwste **Material You (Dynamic Color)** designtaal van Android:
* Knoppen, achtergronden en kaarten passen hun kleuren automatisch aan op de achtergrondfoto en systeemkleuren van het Android-toestel.
* De app schakelt automatisch mee tussen **Lichte Modus (Light Mode)** en **Donkere Modus (Dark Mode)**.

### ≡ Navigatiemenu
Het hoofdmenu open je via de menuknop (≡) of het ondernavigatiemenu op de web-app. Het menu toont uitsluitend de tabbladen waar jouw specifieke rol bevoegdheid voor heeft:
* **Bovenaan:** GERTIE-PT Logo & actieve kamp-editie (bijv. *RSW 2027*).
* **Jury-onderdelen (Jury / Admin):**
  * 🗳️ **Scoren:** Punten en opmerkingen invoeren.
  * 🏆 **Klassement:** Totaalstand van de PaRoBa's met top-3 podium.
  * 🔑 **Sleutel:** Wegingspercentages en herberekenen.
* **Algemeen:**
  * 📅 **Programma:** Draaiboek met tijden, locaties, dag-badges en teamtaken.
  * 👥 **PaRoBa's:** Patrouilles/Rondes/Baks, contactpersonen, LSW-checks en leden.
  * 🍳 **Kookstaf:** Maaltijdboxen overzicht, aantallen, allergieën en dieetwensen.
* **Beheer (alleen voor Beheerders / OT):**
  * 🛡️ **Beheer:** Gebruikers, kampen, CSV-imports, rechten, audit-logs en de **Firebase Teller**.
* **Onderaan:** Versienummer, build-datum en de rode **Uitloggen**-knop.

---

## 3. Jurysysteem & Scoren

Het scorescherm werkt met een snelle en lichte **2-stappen flow** om vertraging tijdens het jureren te voorkomen.

1. **Kies Jurymoment** (bijv. *01 Vrijdagavond*)
2. **Kies PaRoBa** uit de geordende keuzelijst
3. Vul punten & opmerkingen in per onderdeel
4. Klik onderaan op **"✅ Alles Opslaan"**

### 🌈 Regenboog Jurymomenten
* Kaarten per jurymoment hebben een unieke **regenboog-kleurcode** (rood voor de eerste dag/momenten, verlopend naar paars voor de laatste momenten).
* Elke kaart toont live hoeveel onderdelen nog openstaan. Zodra alle PaRoBa's beoordeeld zijn, wordt de kaart groen (`🟢 COMPLEET`).

### 👥 PaRoBa Keuzelijst met Voortgang
* De keuzelijst sorteert PaRoBa's altijd **numeriek op nummer** (#01, #02, #10).
* De lijst is opgedeeld in twee duidelijke groepen:
  * `⏳ Openstaand (aantal open)`
  * `✓ Compleet (✓)`

### ⚡ 80% Minder Netwerkverzoeken
Bij het klikken op **"Alles Opslaan"** bundelt de app alle cijfers van dat jurymoment in **1 enkel netwerk-document** (`momentScores`). Dit maakt het opslaan 5x sneller en bespaart 80% aan database-verzoeken.

---

## 4. Klassement & Sleutel/Weging

### 🏆 Klassement
* Berekent de totaalstand op schaal van **1337 punten** (volgens de ubernerd van de RSW).
* Inclusief top-3 **Kamppodium** (Goud, Zilver, Brons).
* **Live Fallback:** Mocht de centrale samenvatting nog niet berekend zijn, dan rekent het klassement automatisch de actuele live-scores door.

### 🔑 Sleutel & Weging
* Per categorie (bijv. *Op/Afbouw*, *Keuken*, *Hike*, *Thema*) stel je het gewenste gewichtspercentage van de 1337 punten in.
* **🔒/🔓 Slotje:** Sliders in het sleutelscherm zijn standaard vergrendeld tegen per ongeluk verschuiven tijdens het scrollen.
* **🔄 Totaalscores Herberekenen:** Herrekent de gewogen eindstand voor alle PaRoBa's tegelijk door en synchroniseert deze wereldwijd naar alle telefoons en de web-app.

---

## 5. Draaiboek & 15-Minuten Herinneringen

### 📅 Programmascherm
* **Groepeert & Sorteert op Datum + Tijd:** Programma-items worden strikt chronologisch op datum en tijd weergegeven.
* **Dag-Badges:** Elke kaart toont een opvallende dag-badge (bijv. `📅 Vrijdag 10 april • 10:00 - 16:00`).
* **Regenboog-Dag-Accenten:** Elke kampdag heeft een eigen regenboog-accentkleur.
* **Automatische Dag-Filter:** Het scherm opent automatisch op **Vandaag** als het een kampdag is, of op de **Eerste Kampdag**.

### ⏰ Realtime 15-Minuten Herinneringen
De app controleert op de achtergrond welke taken bestemd zijn voor jouw rol (bijv. *Kookstaf*, *Spelteam*, *OT*, *Subkampleiding*):
1. **In-App Banner:** Bovenin het scherm verschijnt een blauwe herinneringskaart.
2. **Android Statusbalk Push-Notificatie:** Je telefoon trilt en geeft een melding (*"⏰ Draaiboek Herinnering: Koken begint om 17:00 bij Keuken 1"*).
* *Let op:* De meldingen controleren strikt de **datum én de tijd**, zodat je nooit valse meldingen op de verkeerde dag krijgt.

---

## 6. PaRoBa's & LSW Deelname-Eisen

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

## 7. Kookstaf Overzicht & Maaltijdboxen

Het scherm **Kookstaf** is speciaal ingericht voor de maaltijdvoorziening en foeragering:

* **📊 Totaaloverzicht Dieetwensen:** Telt automatisch alle dieetwensen van het hele kamp bij elkaar op:
  * Totaal aantal Scouts / Eters
  * Vegetarisch totaal
  * Glutenvrij totaal
  * Lactosevrij totaal
  * Halal / Geen varkensvlees totaal
  * Ernstige allergieën & medische opmerkingen
* **📦 Maaltijdboxen Lijst met Aantallen:** Overzicht per maaltijdbox (bijv. `Box 01`) met:
  * Het aantal gekoppelde PaRoBa's (`🚩 2 PaRoBa's`).
  * Het totaal aantal eters/scouts uit die box (`👥 12 Scouts`).
  * Gekleurde badges met de exacte aantallen van dieetmaaltijden per box.

---

## 8. Beheerderspaneel (OT Admin) & Firebase Teller

Beheerders (Admin / OrganisatieTeam) hebben toegang tot het tabblad **Beheer**.

Tabs: **Kampen** | **Gebruikers** | **Subkampen** | **Programma CSV** | **Rollen & Rechten** | **Score Logboek** | **🔥 Firebase Teller**

### 🎪 Kampen / Edities
* **Meerdere edities beheren:** Maak een nieuwe editie aan (bijv. *RSW 2028*) of schakel over naar een ander kamp.
* **Wereldwijd Schakelen:** Als een beheerder van actief kamp wisselt, schakelen **alle telefoons en webgebruikers wereldwijd instant mee**.

### 🛡️ Rollen, Rechten & Privacy
Stel per rol (bijv. *Theaterteam*, *Kookstaf*, *Subkampleiding*) in welke schermen toegankelijk zijn. De app laadt uitsluitend de database-gegevens in waar de rol recht op heeft.

### 📜 Score Logboek (Audit & Fraudepreventie)
* Registreert automatisch alle score-wijzigingen die meer dan 15 minuten na de eerste opslag plaatsvonden.

### 🔥 Firebase Request Teller (Gefilterd op Echte Server-Reads)
Toont in een eigen tabblad het live netwerk- en quota-verbruik:
* **📖 Reads Meter:** Telt uitsluitend **echte downloads van de Firebase-server** vergeleken met de gratis daglimiet van **50.000**. *(Gegevens die gratis uit het lokale telefoongeheugen worden gelezen kosten 0 server-reads).*
* **✏️ Writes Meter:** Telt alle bewaarde wijzigingen vergeleken met de gratis daglimiet van **20.000**.
* **Project Totaal (Alle Toestellen Samen):** Berekent de opgetelde som van alle actieve telefoons, tablets en webgebruikers op het kampterrein.
* **`🔄 Verversen` Knop:** Herlaadt de meest actuele stand van alle actieve toestellen.

---

## 9. Web-App (PWA & iPhone Toegang)

Voor medewerkers en juryleden met een **iPhone of iPad** (of voor gebruik op laptops en PC's) is er een volledige Web-App beschikbaar op:
👉 **`https://gertie-rswnvf.web.app`**

* **PWA Ondersteuning:** iPhone-gebruikers tikken in Safari op *"Deel-knop"* ➔ *"Zet op beeldscherm"* om de app op hun startscherm te installeren.
* **Responsive Desktop Layout:** Op laptops en tablets schaalt de web-app automatisch naar een overzichtelijke **2- of 3-koloms grid-indeling**.
* **Rol-Gefilterd:** Toont op basis van de ingelogde rol alleen de toegestane tabbladen.

---

## 10. CSV Bestandsstructuren & Import Formaten

Beheerders kunnen GERTIE-PT snel vullen via CSV-bestanden (geëxporteerd uit Excel of het landelijke inschrijfsysteem). 

> **Excel BOM-beveiliging:** GERTIE-PT filtert automatisch verborgen Excel-BOM karakters (`\uFEFF`) weg, waardoor geüploade CSV-bestanden altijd 100% foutloos worden ingelezen.

---

### A. Programma / Draaiboek CSV Structuur (`Programma CSV`)

Gebruik dit formaat om het volledige kampprogramma in te laden via **Menu ➔ Beheer ➔ Programma CSV**.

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

#### Voorbeeld CSV Inhoud (Programma):
```csv
Datum;Starttijd;Eindtijd;Notificatie;Titel;Omschrijving;Locatie;PaRoBa's;OrganisatieTeam;Spelteam;Theaterteam;Hiketeam;JuryTeam;Subkampleiding;Kookstaf;Handjes
2026-04-10;10:00;16:00;;Opbouw terrein;Opbouwen gezamenlijk en keuken opbouwen;Subkampen;;X;X;X;X;X;X;X;X
2026-04-10;19:00;19:15;;Opening RSW;Officiële opening, vlag en wet;Hoofdterrein;X;X;X;X;X;X;X;X;X
2026-04-11;10:00;17:00;;Hike & Posten;Start hike en posten jureren;Hikeroute;X;X;;;;X;X;;
2026-04-11;18:00;19:00;;Avondmaaltijd Koken;Start bereiden maaltijd op houtvuur;Subkampen;X;X;X;;X;;X;X;
```

---

### B. RSW Inschrijfformulier CSV Structuur (`PaRoBa's & Deelnemers CSV`)

Gebruik dit formaat om alle patrouilles, contactpersonen, maaltijdboxen en individuele scouts tegelijk te uploaden via **Menu ➔ Beheer ➔ PaRoBa's CSV** (of via het scherm PaRoBa's).

#### Header-regel (verplicht, puntkomma-gescheiden `;`):
```csv
Subkamp;Ploegnr;Ploegnaam;Groepsnaam;Plaats;Maaltijdbox;ContactNaam;ContactTel;ContactEmail;Voornaam;Achternaam;Rol;Geboortedatum;Dieetwensen;Medisch
```

#### Kolomtoelichting:
| Kolomkop | Verplicht | Voorbeeld | Toelichting |
| :--- | :---: | :--- | :--- |
| **Subkamp** | Ja | `Subkamp Oranje` | Naam van het subkamp *(Als het subkamp nog niet in de app bestaat, wordt deze **automatisch aangemaakt** met een bijpassende kleur!)*. |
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
| **Dieetwensen** | Nee | `Vegetarisch, geen pinda` | Dieetwensen (wordt automatisch geanalyseerd voor de Kookstaf). |
| **Medisch** | Nee | `ADHD, medicatie 12:00` | Medische opmerkingen/allergieën. |

#### 📅 Ondersteunde Datumnotaties voor Geboortedatum:
De CSV-parser converteert vrijwel alle denkbare datumnotaties automatisch naar een geldige datum:
* **ISO-indeling:** `2012-05-23`
* **Nederlandse indeling:** `23-05-2012` of `23/05/2012`
* **Korte indeling:** `23-05-12`
* **Cijferreeksen zonder scheidingsteken:** `20120523` (YYYYMMDD), `23052012` (DDMMYYYY), `120523` (YYMMDD), `230512` (DDMMYY).
* **Excel Serienummer Datum:** **`40709`** *(Excel date-value voor 15-06-2011; wordt door GERTIE-PT automatisch herleid)*.

#### Voorbeeld CSV Inhoud (PaRoBa's & Deelnemers):
```csv
Subkamp;Ploegnr;Ploegnaam;Groepsnaam;Plaats;Maaltijdbox;ContactNaam;ContactTel;ContactEmail;Voornaam;Achternaam;Rol;Geboortedatum;Dieetwensen;Medisch
Subkamp Oranje;01;De Bosuilen;St. Joris;Zeewolde;Box 01;Jan Janssen;0612345678;jan@stjoris.nl;Piet;Bakker;PL;2011-06-15;;
Subkamp Oranje;01;De Bosuilen;St. Joris;Zeewolde;Box 01;Jan Janssen;0612345678;jan@stjoris.nl;Sanne;De Vries;APL;23-05-2012;Vegetarisch;
Subkamp Oranje;01;De Bosuilen;St. Joris;Zeewolde;Box 01;Jan Janssen;0612345678;jan@stjoris.nl;Tim;Koster;Lid;40709;Glutenvrij;ADHD medicatie
Subkamp Groen;02;De Beren;Polaris;Harderwijk;Box 02;Kees De Jong;0687654321;kees@polaris.nl;Lisa;Smit;PL;20120310;Geen varkensvlees;
```

---

### C. Jurymomenten & Beoordelingsonderdelen CSV Structuur (`Onderdelen CSV`)

Gebruik dit formaat om beoordelingsonderdelen en jurymomenten in te laden.

#### Header-regel (verplicht, puntkomma-gescheiden `;`):
```csv
Jurymoment;Categorie;Onderdeel;MaxPunten;Toelichting
```

#### Kolomtoelichting:
| Kolomkop | Verplicht | Voorbeeld | Toelichting |
| :--- | :---: | :--- | :--- |
| **Jurymoment** | Ja | `01 Vrijdagavond` | Naam van het beoordelingsmoment (krijgt automatisch een regenboog-kleurcode). |
| **Categorie** | Ja | `Kampement` of `Hike` | Categorie voor de sleutelweging over 1337 punten. |
| **Onderdeel** | Ja | `Tenten opzetten` | Naam van het specifieke beoordelingsaspect. |
| **MaxPunten** | Ja | `10` of `25` | Maximaal te behalen punten voor dit onderdeel. |
| **Toelichting** | Nee | `Let op strakke scheerlijnen` | Instructie/beoordelingscriteria voor de jury. |

#### Voorbeeld CSV Inhoud (Onderdelen):
```csv
Jurymoment;Categorie;Onderdeel;MaxPunten;Toelichting
01 Vrijdagavond;Kampement;Tenten opzetten;10;Strakke scheerlijnen en juiste haringen
01 Vrijdagavond;Kampement;Hygiëne & Keuken;15;Schone kookkist en afgedekte etenswaren
02 Zaterdagochtend;Hike;Uitrustingcheck;20;Controle op regenkleding, EHBO en reflectievesten
02 Zaterdagochtend;Hike;Routetechnieken;50;Beoordeling van kompas- en stripkaarttechniek op post 1
03 Zaterdagavond;Maaltijd;Kookkunst & Houtvuur;30;Smaak, garing en veilig gebruik van het houtvuur
```

---

## 11. Performance, Netwerk & Offline Synchronisatie

GERTIE-PT is gebouwd voor maximale betrouwbaarheid onder zware omstandigheden op een kampterrein:

* **⚡ Offline-First Architecture:** Alles wordt eerst lokaal op de telefoon opgeslagen in een SQLite-database. Geen bereik in het bos? Je kunt gewoon doorgaan met scoren.
* **📦 Document Aggregatie:** Vaste gegevens (zoals het draaiboek of onderdelen) worden gebundeld in 1 document verstuurd. Dit vermindert het netwerkverkeer en de laadtijd met meer dan **90%**.
* **🎯 Rol-Gefilterde Luisteraars:** Gebruikers laden alleen de gegevens in waar hun specifieke rol om vraagt (bijv. Kookstaf laadt 0 juryscores in).
* **🔄 Automatische Sync:** Zodra een telefoon weer bereik heeft via Wi-Fi of 4G/5G, worden alle bewaarde gegevens op de achtergrond automatisch gesynchroniseerd met de centrale cloud.
