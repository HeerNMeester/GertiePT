# GERTIE-PT — Gebruikers- & Beheerdershandleiding
**Scout Camp Administration & Scoring System (RSW / LSW)**

---

## 📖 Inhoudsopgave
1. [Inleiding & Inloggen](#1-inleiding--inloggen)
2. [Navigatie & Algemene Opbouw](#2-navigatie--algemene-opbouw)
3. [Jurysysteem & Scoren](#3-jurysysteem--scoren)
4. [Klassement & Sleutel/Weging](#4-klassement--sleutelweging)
5. [Draaiboek & 15-Minuten Herinneringen](#5-draaiboek--15-minuten-herinneringen)
6. [PaRoBa's & Deelnemersbeheer](#6-parobas--deelnemersbeheer)
7. [Kookstaf Overzicht (Dieet & Allergieën)](#7-kookstaf-overzicht-dieet--allergieën)
8. [Beheerderspaneel (OT Admin)](#8-beheerderspaneel-ot-admin)
9. [Offline Werken & Synchronisatie](#9-offline-werken--synchronisatie)

---

## 1. Inleiding & Inloggen

**GERTIE-PT** is de overkoepelende Android-toepassing voor de administratie, jurering, maaltijdbesturing en draaiboekbewaking van Scouting Kampen (zoals de Regionale Scouting Wedstrijden - RSW).

### 🔑 Inloggen
1. Open de app **GERTIE-PT**.
2. Selecteer je **naam** uit de lijst van geregistreerde medewerkers.
3. Vul je **pincode** in.
4. Tik op **Inloggen**.

> **Eerste keer inloggen:** Nieuwe accounts worden door de Beheerder aangemaakt met de standaard pincode `0000`. Bij de eerste keer inloggen vraagt de app direct om een persoonlijke nieuwe pincode in te stellen.

---

## 2. Navigatie & Algemene Opbouw

Het hoofdmenu bereik je door linksboven op de **menuknop (≡)** te tikken. 

### Menu-opbouw:
* **Bovenaan:** GERTIE-PT Logo & actieve kamp-editie (bijv. *RSW 2027*).
* **Jury Onderdelen (uitklapbaar):**
  * 🗳️ **Scoren:** Punten en opmerkingen invoeren.
  * 🏆 **Klassement:** Totaalstand van de PaRoBa's.
  * 🔑 **Sleutel:** Wegingspercentages en herberekenen.
  * 📋 **Onderdelen:** Overzicht van alle beoordelingsonderdelen.
* **Algemeen:**
  * 📅 **Programma:** Draaiboek met tijden, locaties en teamtaken.
  * 👥 **PaRoBa's:** Patrouilles/Rondes/Baks, contactpersonen en leden.
  * 🍳 **Kookstaf:** Maaltijdboxen, allergieën en dieetwensen.
* **Beheer (alleen voor Beheerders / OT):**
  * 🛡️ **Beheer:** Gebruikers, kampen, CSV-imports, rechten en audit-logs.
* **Onderaan:**
  * 🚪 **Uitloggen ([Naam]):** Rood gemarkeerde knop om veilig uit te loggen.

---

## 3. Jurysysteem & Scoren

Het scorescherm werkt met een snelle en lichte **2-stappen flow** om vertraging te voorkomen.

1. **Kies Jurymoment** (bijv. *01 Vrijdagavond*)
2. **Kies PaRoBa** (bijv. *#01 De Bosuilen*)
3. Vul punten & opmerkingen in
4. Klik op **"Score Opslaan"**

### Stap 1: Jurymoment Kiezen
* Na het openen van **Scoren** zie je overzichtelijke kaarten per **Jurymoment** (bijv. `01 Vrijdagavond`, `02 Zaterdagochtend`).
* De kaarten hebben een **regenboog-kleurverloop** (bovenste moment rood, onderste violet) voor snelle herkenning.
* Elke kaart toont direct het aantal openstaande scores. Zodra alle PaRoBa's beoordeeld zijn, wordt de kaart groen (`🟢 COMPLEET`).

### Stap 2: Punten Invoeren & Opslaan
* Tik op een Jurymoment om alleen de onderdelen van dát moment te openen.
* Kies de PaRoBa uit de keuzelijst.
* Stel het aantal punten in via de **min/plus knoppen** of de **schuifbalk**.
* Voeg optioneel een opmerking toe via het **notitie-icoon (📝)**.
* Tik op **"Opslaan"** bij de PaRoBa, of onderaan op **"Alles Opslaan"**.

> **Score Wijziging Audit (15+ Minuten Regel):**
> Indien een score langer dan 15 minuten na de allereerste invoer wordt gewijzigd, maakt de app automatisch een **ScoreAuditLog** aan. Het OrganisatieTeam (OT) ontvangt hiervan direct een melding ter controle van de eerlijkheid.

---

## 4. Klassement & Sleutel/Weging

### 🏆 Klassement (`LeaderboardScreen`)
* Toont de huidige totaalstand op schaal van **1337 punten** (volgens de landelijke RSW-sleutel).
* Inclusief top-3 **Kamppodium** (Goud, Zilver, Brons).
* **Transparante tijdstempel:** Bovenin het klassement staat altijd aangegeven wanneer de ranglijst voor het laatst is herberekend (*"Laatste berekening: Zaterdag 11 april om 14:35 uur"*).

### 🔑 Sleutel & Weging (`SleutelScreen`)
* Per categorie (bijv. *Op/Afbouw*, *Keuken*, *Hike*, *Thema*) kan het gewenste percentage van de 1337 punten worden ingesteld.
* **🔄 Totaalscores Herberekenen:** Tik op deze knop om de gewogen eindstand voor alle PaRoBa's tegelijk door te rekenen. Tijdens het berekenen draait er een wacht-indicator.
* **🔒/🔓 Bewerken vrijgeven:** Sliders in het sleutelscherm zijn standaard vergrendeld om per ongeluk verschuiven tijdens het scrollen te voorkomen.

---

## 5. Draaiboek & 15-Minuten Herinneringen

Het scherm **Programma** geeft het chronologische overzicht van het kamp.

### ⏰ Realtime 15-Minuten Herinneringen
De app controleert op de achtergrond welke taken bestemd zijn voor jouw rol (bijv. *Kookstaf*, *Spelteam*, *Subkampleiding*):
1. **In-App Banner:** Overal in de app verschijnt bovenin een blauwe kaart als een programma-item over 15 minuten (of minder) begint.
2. **Android Push-Notificatie:** Je telefoon trilt/geeft geluid met een melding in de statusbalk (*"⏰ Draaiboek Herinnering: Koken begint om 17:00 bij Keuken 1"*).

---

## 6. PaRoBa's & Deelnemersbeheer

In het scherm **PaRoBa's** vind je alle patrouilles, rondes en bakken.

* **Zoeken & Filteren:** Filter op subkamp (bijv. *Subkamp Oranje*) of zoek op nummer/groepsnaam.
* **Details bekijken:** Tik op een PaRoBa voor:
  * Contactpersoon gegevens (Naam, telefoon, e-mail).
  * Maaltijdbox nummer.
  * Lijst van alle deelnemende scouts met leeftijd, rol, allergieën en eventuele medische opmerkingen.

---

## 7. Kookstaf Overzicht (Dieet & Allergieën)

Het scherm **Kookstaf** is speciaal ingericht voor de maaltijdvoorziening.

| Onderdeel | Omschrijving |
| :--- | :--- |
| 📦 **Maaltijdboxen** | Koppelingslijst van PaRoBa's aan hun specifieke maaltijdbox. |
| 🥗 **Dieetwensen** | Direct overzicht van vegetariërs, gluten-, lactose- en halaldieet per subkamp. |
| 💊 **Medisch & Allergieën** | (Alleen zichtbaar voor geautoriseerde rollen) Overzicht van ernstige allergieën (zoals koemelk of noten). |

---

## 8. Beheerderspaneel (OT Admin)

Leden van het OrganisatieTeam met beheerdersrechten hebben toegang tot het scherm **Beheer**.

Tabs: **Kampen** | **Gebruikers** | **Subkampen** | **Programma CSV** | **Rollen & Rechten** | **Score Logboek**

### 🎪 Kampen / Edities
* **Meerdere edities beheren:** Maak een nieuwe editie aan (bijv. *RSW 2028*) of schakel over naar een ander kamp.
* **Diepe opschoning:** Het verwijderen van een kamp gebeurt via een beveiligde Pincode-check en een atomaire database-batch.

### 👥 Gebruikers
* Gebruikers toevoegen, bewerken of pincodes resetten.
* Gebruikers worden overzichtelijk gesorteerd op functie/bevoegdheid en alfabet.

### 📥 CSV-Imports
* **RSW Inschrijfformulieren (PaRoBa's):** Importeer één of meerdere `.csv` inschrijfformulieren tegelijk. De app parst automatisch de contactpersonen, maaltijdboxen en alle individuele scouts.
* **Programma CSV:** Importeer het complete draaiboek uit Excel/CSV.

### 🛡️ Rollen, Rechten & Privacy
Stel per rol (bijv. *Theaterteam*, *Kookstaf*, *Subkampleiding*) in welke schermen toegankelijk zijn:
* Programma inzien
* PaRoBa's inzien
* Scout-details & allergieën inzien
* Medische opmerkingen inzien
* Jury-toegang (Scoren & Klassement)
* Beheerdersrechten

### 📜 Score Logboek (Audit)
* Overzicht van alle scorewijzigingen die meer dan 15 minuten na invoer zijn aangepast, inclusief oude score, nieuwe score, jurylid en tijdstempels.

---

## 9. Offline Werken & Synchronisatie

GERTIE-PT maakt gebruik van **Firebase Firestore Realtime Offline Caching**:

* **Geen internet op het terrein?** Je kunt gewoon stappen invullen en scoren. Alle data wordt veilig lokaal op de telefoon opgeslagen.
* **Automatische synchronisatie:** Zodra de telefoon weer verbinding maakt met Wi-Fi of 4G/5G, worden alle wijzigingen op de achtergrond automatisch gesynchroniseerd met de centrale database.
* **Minimaal datagebruik:** Firestore verstuurt alleen de gewijzigde verschillen (*delta's*), waardoor het dataverbruik op het kampterrein uiterst laag is.
