# GERTIE-PT — Firebase Installatie & Omgeving Configuratie
**"Bring Your Own Firebase" (BYO Firebase) Handleiding**

In dit document staat stap voor stap beschreven hoe een scoutingregio of -groep een **eigen gratis Firebase-omgeving** opzet en koppelt aan **GERTIE-PT**. Zo kun je de gehoste Web-app of de Android-APK gebruiken met een eigen afgeschermde database, zonder de broncode van de app te hoeven aanpassen.

---

## 📖 Inhoudsopgave
1. [Stap 1: Firebase Project Aanmaken](#stap-1-firebase-project-aanmaken)
2. [Stap 2: Authenticatie Inschakelen & Domeinen Toevoegen](#stap-2-authenticatie-inschakelen--domeinen-toevoegen)
3. [Stap 3: Firestore Database Aanmaken & Beveiligingsregels Plakken](#stap-3-firestore-database-aanmaken--beveiligingsregels-plakken)
4. [Stap 4: Web-app Registreren & Configuratie Kopiëren](#stap-4-web-app-registreren--configuratie-kopi%C3%ABren)
5. [Stap 5: Omgeving Koppelen in GERTIE-PT](#stap-5-omgeving-koppelen-in-gertie-pt)
6. [Stap 6: Registreren & Hoofd-Admin (Master-Admin) Claimen](#stap-6-registreren--hoofd-admin-master-admin-claimen)
7. [Stap 7: Koppel-link Delen met Staf & Juryleden](#stap-7-koppel-link-delen-met-staf--juryleden)

---

## Stap 1: Firebase Project Aanmaken

1. Ga naar de [Firebase Console](https://console.firebase.google.com/) en log in met een Google-account.
2. Klik op **Project toevoegen** (*Add project*).
3. Vul een duidelijke naam in voor jouw scoutingregio of kamp (bijv. `RSW-Regio-Voorbeeld`).
4. Google Analytics mag optioneel worden uitgeschakeld.
5. Klik op **Project maken** (*Create project*). Het gratis **Spark (Gratis)** pakket is ruimschoots voldoende voor een RSW-kamp.

---

## Stap 2: Authenticatie Inschakelen & Domeinen Toevoegen

### A. E-mail / Wachtwoord Inloggen Inschakelen
1. Kies in het linkermenu voor **Build ➔ Authentication**.
2. Klik op **Aan de slag** (*Get started*).
3. Kies onder *Sign-in method* voor **E-mailadres/wachtwoord** (*Email/Password*).
4. Schakel de bovenste schakelaar **Inschakelen** (*Enable*) in. *(E-mail link / passwordless mag uit blijven).*
5. Klik op **Opslaan**.

### B. Geautoriseerde Domeinen Toevoegen
1. Ga binnen **Authentication** naar het tabblad **Settings** ➔ **Authorized domains** (*Geautoriseerde domeinen*).
2. Klik op **Domein toevoegen** (*Add domain*).
3. Voeg het domein toe waarop de GERTIE-PT Web-app wordt gebruikt (bijv. `gertie-rswnvf.web.app` of jouw eigen hosting-domein).

---

## Stap 3: Firestore Database Aanmaken & Beveiligingsregels Plakken

### A. Database Aanmaken
1. Kies in het linkermenu voor **Build ➔ Firestore Database**.
2. Klik op **Database maken** (*Create database*).
3. Kies een locatie dicht in de buurt (bijv. `europe-west4` in Eemshaven / `eur3`).
4. Kies bij beveiligingsregels voor **Starten in productiemodus** (*Start in production mode*).
5. Klik op **Maken** (*Create*).

### B. Beveiligingsregels (`firestore.rules`) Plakken
1. Ga binnen Firestore Database naar het tabblad **Regels** (*Rules*).
2. Wis alle bestaande inhoud en plak exact de inhoud van het bestand `firestore.rules` uit de GERTIE-PT broncode:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    function isAuthenticated() {
      return request.auth != null;
    }

    function isOwner() {
      return isAuthenticated()
        && request.auth.token.email_verified == true
        && exists(/databases/$(database)/documents/systemConfig/owner)
        && request.auth.uid in get(/databases/$(database)/documents/systemConfig/owner).data.masterAdminUids;
    }

    function isApprovedUser() {
      return isOwner()
        || (isAuthenticated()
            && exists(/databases/$(database)/documents/users/$(request.auth.uid))
            && get(/databases/$(database)/documents/users/$(request.auth.uid)).data.approved == true);
    }

    function isAdmin() {
      return isOwner()
        || (isAuthenticated()
            && exists(/databases/$(database)/documents/users/$(request.auth.uid))
            && get(/databases/$(database)/documents/users/$(request.auth.uid)).data.approved == true
            && get(/databases/$(database)/documents/users/$(request.auth.uid)).data.isAdmin == true);
    }

    // --- EENMALIGE PROJECT-CLAIM (Hoofd-admin) ---
    match /systemConfig/owner {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated()
        && request.auth.token.email_verified == true
        && !exists(/databases/$(database)/documents/systemConfig/owner)
        && request.resource.data.masterAdminUids is list
        && request.resource.data.masterAdminUids.size() == 1
        && request.resource.data.masterAdminUids[0] == request.auth.uid;
      allow update: if isOwner()
        && request.resource.data.masterAdminUids is list
        && request.resource.data.masterAdminUids.size() >= 1;
      allow delete: if false;
    }

    // --- USERS ---
    match /users/{userId} {
      allow read: if isAuthenticated() && (request.auth.uid == userId || isAdmin());
      allow create: if isAdmin() || (
        isAuthenticated()
        && request.auth.uid == userId
        && request.resource.data.approved == false
        && request.resource.data.isAdmin == false
        && request.resource.data.isJury == false
      );
      allow update: if isAdmin() && (
        !(exists(/databases/$(database)/documents/systemConfig/owner)
          && userId in get(/databases/$(database)/documents/systemConfig/owner).data.masterAdminUids)
        || isOwner()
      );
      allow delete: if isAdmin() && !(
        exists(/databases/$(database)/documents/systemConfig/owner)
        && userId in get(/databases/$(database)/documents/systemConfig/owner).data.masterAdminUids
      );
    }

    // --- SYSTEM CONFIG ---
    match /systemConfig/{docId} {
      allow read: if isApprovedUser() && docId != 'owner';
      allow write: if isAdmin() && docId != 'owner';
    }

    // --- ROLE PERMISSIONS ---
    match /rolePermissions/{roleName} {
      allow read: if isApprovedUser();
      allow write: if isAdmin();
    }

    // --- EDITIONS & SUBCOLLECTIONS ---
    match /editions/{editionId} {
      allow read: if isApprovedUser();
      allow write: if isAdmin();

      match /programs/{progId} {
        allow read: if isApprovedUser();
        allow write: if isAdmin();
      }
      match /patrols/{patrolId} {
        allow read: if isApprovedUser();
        allow write: if isAdmin();
      }
      match /subcamps/{subcampId} {
        allow read: if isApprovedUser();
        allow write: if isAdmin();
      }
      match /aspects/{aspectId} {
        allow read: if isApprovedUser();
        allow write: if isAdmin();
      }
      match /categoryWeights/{catName} {
        allow read: if isApprovedUser();
        allow write: if isAdmin();
      }
      match /data/{docId} {
        allow read: if isApprovedUser();
        allow write: if isAdmin();
      }
      match /calculatedState/{docId} {
        allow read: if isApprovedUser();
        allow write: if isApprovedUser();
      }
      match /momentScores/{scoreId} {
        allow read: if isApprovedUser();
        allow write: if isApprovedUser();
      }
      match /scores/{scoreId} {
        allow read: if isApprovedUser();
        allow write: if isApprovedUser();
      }
      match /auditLogs/{logId} {
        allow read: if isAdmin();
        allow write: if isApprovedUser();
      }
      match /deviceStats/{deviceId} {
        allow read: if isAdmin();
        allow write: if isApprovedUser();
      }
    }
  }
}
```

3. Klik op **Publiceren** (*Publish*).

---

## Stap 4: Web-app Registreren & Configuratie Kopiëren

1. Ga in de Firebase Console naar **Projectinstellingen** (klik op het tandwiel-icoontje `⚙️` linksboven).
2. Scrol onderaan naar het blok *Jouw apps* (*Your apps*) en klik op het **Web-icoontje (`</>`)**.
3. Vul een app-naam in (bijv. `GERTIE-PT Web`) en klik op **App registreren**. *(Firebase Hosting instellen hoeft niet als je de centrale web-app gebruikt).*
4. Je ziet nu een codeblok met `firebaseConfig`. Kopieer het JSON-object:

```json
{
  "name": "RSW Regio Voorbeeld",
  "apiKey": "AIzaSy...",
  "authDomain": "jouw-project.firebaseapp.com",
  "projectId": "jouw-project",
  "storageBucket": "jouw-project.firebasestorage.app",
  "appId": "1:123456789:web:abcdef"
}
```

---

## Stap 5: Omgeving Koppelen in GERTIE-PT

1. Open **GERTIE-PT** (op de Web-app of in de Android-app).
2. Onderaan het inlogscherm staat een kaart met de **actieve omgeving**.
3. Tik op **"Ander Firebase koppelen"**.
4. Plak het gekopieerde JSON-configuratieblok, plak een eerder ontvangen `?connect=` link, of gebruik de knop **"Scan QR-code"** om de koppeling direct te scannen.
5. Klik op **Opslaan & Koppelen**. De app herlaadt en is nu gekoppeld aan jouw Firebase-project.

---

## Stap 6: Registreren & Hoofd-Admin (Master-Admin) Claimen

Zodra je gekoppeld bent aan jouw nieuwe (lege) Firebase-omgeving:

1. Klik op het inlogscherm op **Registreren** (of *Account aanvragen*).
2. Vul je voor- en achternaam, e-mailadres en wachtwoord in en kies de rol **OrganisatieTeam**.
3. Tik op **Account aanvragen**.
4. Open je e-mail en klik op de **verificatielink** die Firebase je heeft gestuurd.
5. Keer terug naar GERTIE-PT en klik op **Status verversen**.
6. Omdat de database nog leeg is en nog geen eigenaar heeft, herkent de app dit automatisch en verschijnt de knop:
   **"👑 Activeer mij als Hoofd-admin"**.
7. Klik op deze knop. Jouw account wordt onmiddellijk geregistreerd in `/systemConfig/owner` en krijgt alle beheerdersrechten.
8. De omgeving is nu **definitief beveiligd**: niemand anders kan de claim-knop meer gebruiken.

---

## Stap 7: Koppel-link & QR-Code Delen met Staf & Juryleden

Als Hoofd-admin kun je jouw omgeving eenvoudig delen met de rest van het team:

1. Log in als Beheerder in GERTIE-PT.
2. Ga in het navigatiemenu naar **Beheer** ➔ **🔥 Firebase**.
3. Bovenaan staat de blauwe kaart **"🔗 Firebase Omgeving Delen & QR-Code"**.
4. Tik op het **Kopieer-icoon** om de unieke link te kopiëren (`https://gertie-rswnvf.web.app/?connect=...`), of tik op het **QR-code knopje** om de QR-code te tonen.
5. Gebruik **"📋 Kopieer QR"** om de QR-afbeelding direct te kopiëren naar je klembord (om te plakken in berichtjes of documenten) of **"📤 Deel QR"** om de QR-afbeelding via WhatsApp/mail te versturen.
6. Wanneer staf/juryleden de link openen of de QR-code scannen op hun telefoon of PC, schakelt hun app **automatisch in 1 klik** over naar jouw kampomgeving!
