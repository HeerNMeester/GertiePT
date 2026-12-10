// Main Application Logic & Event Handlers

function initTheme() {
    try {
        const saved = localStorage.getItem('gertie_theme');
        const theme = saved || (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
        document.documentElement.setAttribute('data-theme', theme);
    } catch(e){}
}

function toggleTheme() {
    try {
        const current = document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
        const next = current === 'dark' ? 'light' : 'dark';
        document.documentElement.setAttribute('data-theme', next);
        localStorage.setItem('gertie_theme', next);
        render();
    } catch(e){}
}

initTheme();

function selectMoment(mom) {
    selectedMoment = mom;
    render();
}

function selectPatrol(patrolId, mom) {
    selectedPatrolIdWeb = patrolId;
    renderScoringDetail(mom);
}

function updateAspectValue(aspectId, val) {
    const el = document.getElementById('val_' + aspectId);
    if (el) el.innerText = val;
}

function adjustAspectValue(aspectId, delta, max) {
    const slider = document.getElementById('pts_' + aspectId);
    if (!slider) return;
    let val = (parseInt(slider.value) || 0) + delta;
    if (val < 0) val = 0;
    if (val > max) val = max;
    slider.value = val;
    updateAspectValue(aspectId, val);
}

function setAspectPreset(aspectId, pct, max) {
    const slider = document.getElementById('pts_' + aspectId);
    if (!slider) return;
    const val = Math.round((pct / 100) * max);
    slider.value = val;
    updateAspectValue(aspectId, val);
}

function filterProgramDay(day) {
    programDayFilter = day;
    render();
}

function filterProgramTeam(team) {
    programTeamFilter = team;
    render();
}

function filterPatrolSubcamp(sc) {
    patrolSubcampFilter = sc;
    render();
}

function filterKitchenSubcamp(sc) {
    kitchenSubcampFilter = sc;
    render();
}

function saveAllScoresInMoment() {
    if (!currentUser || !selectedMoment) return;
    const currentAspects = getActiveAspects();
    const currentPatrols = getActivePatrols();
    const patrolId = selectedPatrolIdWeb || document.getElementById('patrolSelect')?.value || (currentPatrols[0] && currentPatrols[0].id);
    if (!patrolId) return;

    const momAspects = currentAspects.filter(a => (a.juryMoment || "Algemeen").trim() === selectedMoment);
    const judgeName = currentUser.name || "Anoniem";
    const cleanMoment = selectedMoment.trim().replace(/[^a-zA-Z0-9_]/g, "_");
    const docId = `${patrolId}_${cleanMoment}_${judgeName.replace(/ /g, '_')}`;
    const now = Date.now();

    const pointsMap = {};
    const notesMap = {};

    momAspects.forEach(aspect => {
        const ptsInput = document.getElementById('pts_' + aspect.id);
        const notesInput = document.getElementById('notes_' + aspect.id);
        if (ptsInput) {
            pointsMap[aspect.id] = parseInt(ptsInput.value);
            notesMap[aspect.id] = notesInput ? notesInput.value : "";
        }
    });

    const momentEntry = {
        id: docId, patrolId: patrolId, juryMoment: selectedMoment, judgeName: judgeName,
        pointsMap: pointsMap, notesMap: notesMap, timestamp: now, firstSavedTimestamp: now
    };

    if (activeEditionId) {
        db.collection("editions").doc(activeEditionId)
          .collection("momentScores").doc(docId).set(momentEntry)
          .then(() => {
              trackWebWrite(1);
              showToast("Alle scores opgeslagen voor deze PaRoBa!", "success");
              recalculateTotalScores(true);
          })
          .catch(err => alert("Fout bij opslaan: " + err.message));
    } else {
        showToast("Alle scores opgeslagen!", "success");
        recalculateTotalScores(true);
    }
}

function getScoreForWeb(patrolId, aspectId) {
    if (!patrolId || !aspectId) return null;
    const judge = currentUser ? currentUser.name : null;

    const matching = scores.filter(s => s && s.patrolId === patrolId && s.aspectId === aspectId);
    if (matching.length === 0) return null;

    if (judge) {
        const myScore = matching.find(s => (s.judgeName || "").toLowerCase() === judge.toLowerCase());
        if (myScore) return myScore;
    }

    matching.sort((a,b) => (b.timestamp || 0) - (a.timestamp || 0));
    return matching[0];
}

function getPatrolWeightedScoreTotal(patrol) {
    if (!patrol) return 0;
    const currentAspects = getActiveAspects();
    const weights = getCompleteCategoryWeights();
    const weightsMap = {};
    weights.forEach(w => {
        weightsMap[w.categoryName.trim().toLowerCase()] = w.percentage;
    });

    const categories = [...new Set(currentAspects.map(a => a.category).filter(Boolean))];
    let totalWeighted = 0.0;

    categories.forEach(category => {
        const catAspects = currentAspects.filter(a => (a.category || '').trim().toLowerCase() === category.trim().toLowerCase());
        const catMaxRaw = catAspects.reduce((sum, a) => sum + (a.maxPoints || 0), 0);

        if (catMaxRaw > 0) {
            let catEarnedRaw = 0;
            catAspects.forEach(aspect => {
                const s = getScoreForWeb(patrol.id, aspect.id);
                if (s && s.points !== undefined) {
                    catEarnedRaw += (s.points || 0);
                }
            });

            const normCat = category.trim().toLowerCase();
            const percentage = weightsMap[normCat] !== undefined ? weightsMap[normCat] : 10;
            const catMaxWeighted = (percentage / 100.0) * 1337.0;
            const catEarnedWeighted = (catEarnedRaw / catMaxRaw) * catMaxWeighted;

            totalWeighted += catEarnedWeighted;
        }
    });

    return Math.round(totalWeighted);
}

function getPatrolScoreTotal(patrol) {
    if (!patrol) return 0;
    if (calculatedSummary && calculatedSummary.scoresMap) {
        if (calculatedSummary.scoresMap[patrol.id] !== undefined) {
            return calculatedSummary.scoresMap[patrol.id];
        }
    }
    return getPatrolWeightedScoreTotal(patrol);
}

function getCompleteCategoryWeights() {
    const existingMap = {};
    categoryWeights.forEach(w => {
        if (w && w.categoryName) {
            existingMap[w.categoryName.trim().toLowerCase()] = w.percentage;
        }
    });

    const aspectCategories = [...new Set(aspects.map(a => a.category).filter(Boolean))];
    const allCatNames = [...new Set([...Object.keys(DEFAULT_RAW_MAX_MAP), ...aspectCategories])];

    const result = [];
    allCatNames.forEach(cat => {
        const norm = cat.trim();
        const perc = existingMap[norm.toLowerCase()] !== undefined ? existingMap[norm.toLowerCase()] : (DEFAULT_RAW_MAX_MAP[norm] !== undefined ? (norm === "Hike" ? 20 : 10) : 10);
        result.push({ categoryName: norm, percentage: perc });
    });

    return result;
}

function toggleKeyEditing() {
    if (!currentUser || !currentUser.isAdmin) return alert("Alleen beheerders kunnen de sleutel aanpassen.");
    isKeyEditing = !isKeyEditing;
    if(isKeyEditing) {
        const weights = getCompleteCategoryWeights();
        draftWeights = {};
        weights.forEach(w => draftWeights[w.categoryName] = w.percentage);
    }
    render();
}

function resetKeyWeightsToDefault() {
    if (!currentUser || !currentUser.isAdmin) return alert("Alleen beheerders kunnen de sleutel herstellen.");
    if (!confirm("Weet je zeker dat je de sleutel-weging wilt herstellen naar de standaardwaarden?")) return;

    const defaults = [
        { categoryName: "Kampement", percentage: 16.5 },
        { categoryName: "Hike", percentage: 16.0 },
        { categoryName: "Maaltijd", percentage: 16.0 },
        { categoryName: "Op/Afbouw", percentage: 10.0 },
        { categoryName: "Thema", percentage: 10.0 },
        { categoryName: "Spellen", percentage: 17.0 },
        { categoryName: "Logboek", percentage: 8.0 },
        { categoryName: "Uniform", percentage: 2.0 },
        { categoryName: "Tijd", percentage: 2.5 },
        { categoryName: "Rust", percentage: 2.0 }
    ];

    draftWeights = {};
    defaults.forEach(w => draftWeights[w.categoryName] = w.percentage);
    saveKeyWeights();
}

function saveKeyWeights() {
    if (!currentUser || !currentUser.isAdmin) return alert("Alleen beheerders kunnen de sleutel opslaan.");
    const weights = getCompleteCategoryWeights();
    const updatedList = weights.map(w => {
        const newPerc = draftWeights[w.categoryName] !== undefined ? parseFloat(draftWeights[w.categoryName]) : w.percentage;
        return { categoryName: w.categoryName, percentage: newPerc };
    });

    const edRef = db.collection("editions").doc(activeEditionId);
    edRef.collection("data").doc("weights").set({ list: updatedList }).then(() => trackWebWrite(1)).catch(() => {});

    const cwRef = edRef.collection("categoryWeights");
    updatedList.forEach(w => {
        cwRef.doc(w.categoryName).set(w).then(() => trackWebWrite(1)).catch(() => {});
    });

    categoryWeights = updatedList;
    isKeyEditing = false;
    alert("Sleutel opgeslagen!");
    recalculateTotalScores();
}

function recalculateTotalScores(silent = false) {
    if (!activeEditionId) return;
    const scoresMap = {};
    const currentPatrols = getActivePatrols();
    currentPatrols.forEach(p => {
        scoresMap[p.id] = getPatrolWeightedScoreTotal(p);
    });

    const summaryObj = {
        scoresMap: scoresMap,
        timestamp: Date.now()
    };

    db.collection("editions").doc(activeEditionId).collection("calculatedState").doc("summary").set(summaryObj)
        .then(() => {
            trackWebWrite(1);
            calculatedSummary = summaryObj;
            if (!silent) alert("Totaalscores herberekend voor alle PaRoBa's!");
            render();
        })
        .catch(err => { if (!silent) alert("Fout bij herberekenen: " + err.message); });
}

function copyKitchenSummary() {
    const activePatrolsList = getActivePatrols();
    let summary = `🍳 KOOKSTAF OVERZICHT RSWNVF\n`;
    summary += `Totaal Scouts: ${activePatrolsList.reduce((sum, p) => sum + ((p.members&&p.members.length)||p.membersCount||6), 0)}\n\n`;

    activePatrolsList.forEach(p => {
        const membersWithDiet = (p.members || []).filter(m => m.dietNotes && m.dietNotes.trim().length > 0);
        if (membersWithDiet.length > 0) {
            summary += `📦 Box ${p.mealBox || 'N.v.t.'} - #${p.number||''} ${p.name} (${p.subcamp||''}):\n`;
            membersWithDiet.forEach(m => {
                summary += `  • ${m.firstName} ${m.lastName}: ${m.dietNotes}\n`;
            });
            summary += `\n`;
        }
    });

    navigator.clipboard.writeText(summary).then(() => showToast("Kookstaf samenvatting gekopieerd naar klembord!", "success")).catch(e => showToast("Kopiëren mislukt.", "error"));
}

function formatProgramDate(rawDate) {
    if (!rawDate || !rawDate.trim()) return "";
    const clean = rawDate.trim();
    if (clean === "2026-04-10" || clean === "10-04-2026") return "Vrijdag 10 april";
    if (clean === "2026-04-11" || clean === "11-04-2026") return "Zaterdag 11 april";
    if (clean === "2026-04-12" || clean === "12-04-2026") return "Zondag 12 april";
    if (clean === "2027-04-09" || clean === "09-04-2027") return "Vrijdag 9 april";

    try {
        const parts = clean.split(/[-/.]/);
        if (parts.length === 3) {
            let y, m, d;
            if (parts[0].length === 4) { y = parseInt(parts[0]); m = parseInt(parts[1]) - 1; d = parseInt(parts[2]); }
            else { d = parseInt(parts[0]); m = parseInt(parts[1]) - 1; y = parseInt(parts[2]); }
            const dateObj = new Date(y, m, d);
            const dayName = dateObj.toLocaleDateString('nl-NL', { weekday: 'long' });
            const monthName = dateObj.toLocaleDateString('nl-NL', { month: 'long' });
            return dayName.charAt(0).toUpperCase() + dayName.slice(1) + ' ' + d + ' ' + monthName;
        }
    } catch(e){}
    return clean;
}

// Authentication Functions
function loginWithEmailWeb() {
    const email = (document.getElementById('emailInput')?.value || '').trim();
    const pass = document.getElementById('passwordInput')?.value || '';
    if (!email || !pass) { authError = 'Vul een e-mailadres en wachtwoord in.'; render(); return; }

    authBusy = true; authError = ''; authInfo = ''; render();
    auth.signInWithEmailAndPassword(email, pass)
        .then(() => { authBusy = false; })
        .catch(err => { authBusy = false; authError = mapAuthErrorWeb(err); render(); });
}

function registerWithEmailWeb() {
    const name = (document.getElementById('regNameInput')?.value || '').trim();
    const email = (document.getElementById('regEmailInput')?.value || '').trim();
    const role = (document.getElementById('regRoleSelect')?.value || 'JuryTeam').trim();
    const pass = document.getElementById('regPasswordInput')?.value || '';
    const passConfirm = document.getElementById('regConfirmPasswordInput')?.value || '';

    if (!name || !email || !pass) { authError = 'Vul alle verplichte velden in.'; render(); return; }
    if (pass.length < 6) { authError = 'Wachtwoord moet minimaal 6 tekens lang zijn.'; render(); return; }
    if (pass !== passConfirm) { authError = 'Wachtwoorden komen niet overeen.'; render(); return; }

    authBusy = true; authError = ''; authInfo = ''; render();

    auth.createUserWithEmailAndPassword(email, pass)
        .then(res => {
            const uid = res.user.uid;

            // Volgens firestore.rules mag een gebruiker zichzelf alleen registreren met deze vlaggen op false.
            // Dit komt overeen met de Android-app logica in CampViewModel.kt.
            const profile = {
                id: uid,
                name: name,
                email: email,
                role: role,
                isAdmin: false,
                isJury: false,
                approved: false,
                avatarColorHex: getTeamColorHexNumber(role)
            };

            return db.collection("users").doc(uid).set(profile)
                .then(() => {
                    trackWebWrite(1);
                    return res.user.sendEmailVerification().catch(e => console.warn("Email verification error:", e));
                })
                .then(() => {
                    authBusy = false;
                    authInfo = 'Account aangemaakt! Er is een verificatiemail gestuurd naar ' + email + '.';
                    authState = 'needsVerification';
                    render();
                });
        })
        .catch(err => { authBusy = false; authError = mapAuthErrorWeb(err); render(); });
}

function sendPasswordResetWeb() {
    const email = (document.getElementById('emailInput')?.value || '').trim();
    if (!email) { authError = 'Vul je e-mailadres in om het wachtwoord te herstellen.'; render(); return; }

    authBusy = true; authError = ''; authInfo = ''; render();
    auth.sendPasswordResetEmail(email)
        .then(() => {
            authBusy = false;
            authInfo = 'Herstelmail verstuurd naar ' + email + '. Controleer je spambox als je deze niet ziet.';
            render();
        })
        .catch(err => { authBusy = false; authError = mapAuthErrorWeb(err); render(); });
}

function resendVerificationWeb() {
    if (!firebaseUser) return;
    authBusy = true; authError = ''; authInfo = ''; render();
    firebaseUser.sendEmailVerification()
        .then(() => { authBusy = false; authInfo = 'Verificatiemail opnieuw verstuurd!'; render(); })
        .catch(err => { authBusy = false; authError = mapAuthErrorWeb(err); render(); });
}

function refreshAuthStatusWeb() {
    if (!auth.currentUser) { render(); return; }
    authBusy = true; render();
    auth.currentUser.reload()
        .then(() => {
            authBusy = false;
            handleFirebaseAuthChange(auth.currentUser);
        })
        .catch(err => { authBusy = false; authError = mapAuthErrorWeb(err); render(); });
}

function logout() {
    auth.signOut().then(() => {
        clearAllDataAndListeners();
        authState = 'signedOut';
        authMode = 'login';
        authError = '';
        authInfo = '';
        render();
    });
}

function switchTab(tab) {
    currentTab = tab;
    render();
}

// Admin Bundle Sync Functions
function syncSubcampsBundle() {
    if (!activeEditionId) return;
    db.collection("editions").doc(activeEditionId).collection("data").doc("subcamps").set({ list: subcamps })
        .then(() => trackWebWrite(1))
        .catch(()=>{});
}

function syncPatrolsBundle() {
    if (!activeEditionId) return;
    db.collection("editions").doc(activeEditionId).collection("data").doc("patrols").set({ list: patrols })
        .then(() => trackWebWrite(1))
        .catch(()=>{});
}

function syncProgramsBundle() {
    if (!activeEditionId) return;
    db.collection("editions").doc(activeEditionId).collection("data").doc("schedule").set({ list: programs })
        .then(() => trackWebWrite(1))
        .catch(()=>{});
}

function syncAspectsBundle() {
    if (!activeEditionId) return;
    db.collection("editions").doc(activeEditionId).collection("data").doc("aspects").set({ list: aspects })
        .then(() => trackWebWrite(1))
        .catch(()=>{});
}

function syncWeightsBundle() {
    if (!activeEditionId) return;
    db.collection("editions").doc(activeEditionId).collection("data").doc("weights").set({ list: categoryWeights })
        .then(() => trackWebWrite(1))
        .catch(()=>{});
}

function adminSaveBadgeUrl(url) {
    if (!activeEditionId) return;
    const cleanUrl = (url || '').trim();
    db.collection("editions").doc(activeEditionId).update({ badgeImageUrl: cleanUrl })
        .then(() => {
            trackWebWrite(1);
            alert("Kampbadge afbeeldings-URL opgeslagen!");
            render();
        })
        .catch(e => alert("Fout bij opslaan: " + e.message));
}

function adminAddProgramItem() {
    if (!activeEditionId) return;
    const title = (document.getElementById('progTitle')?.value || '').trim();
    const date = document.getElementById('progDate')?.value || '';
    const startTime = document.getElementById('progStartTime')?.value || '';
    const endTime = document.getElementById('progEndTime')?.value || '';
    const location = document.getElementById('progLocation')?.value || '';
    const description = document.getElementById('progDesc')?.value || '';

    if (!title) return alert("Vul een titel in voor het programma-onderdeel.");

    const newItem = {
        id: "prog_" + Date.now(),
        title: title,
        date: date,
        startTime: startTime,
        endTime: endTime,
        location: location,
        description: description,
        requiredTeams: []
    };

    programs.push(newItem);
    db.collection("editions").doc(activeEditionId).collection("programs").doc(newItem.id).set(newItem)
        .then(() => {
            trackWebWrite(1);
            syncProgramsBundle();
            alert("Programma item toegevoegd!");
            render();
        })
        .catch(e => alert("Fout bij toevoegen: " + e.message));
}

function adminDeleteProgramItem(itemId) {
    if (!activeEditionId || !confirm("Programma-item verwijderen?")) return;
    programs = programs.filter(p => p.id !== itemId);
    db.collection("editions").doc(activeEditionId).collection("programs").doc(itemId).delete()
        .then(() => {
            trackWebWrite(1);
            syncProgramsBundle();
            render();
        })
        .catch(e => alert(e.message));
}

function adminClearAllPrograms() {
    if (!activeEditionId || !confirm("Weet je zeker dat je alle programma-items wilt verwijderen?")) return;
    const count = programs.length;
    programs.forEach(p => db.collection("editions").doc(activeEditionId).collection("programs").doc(p.id).delete());
    trackWebWrite(count);
    programs = [];
    syncProgramsBundle();
    alert("Alle programma-items gewist!");
    render();
}

function adminResetProgramToDefault() {
    if (!activeEditionId || !confirm("Programma herstellen naar de standaard RSW planning?")) return;
    programs = [...DEFAULT_SAMPLE_PROGRAMS];
    const progRef = db.collection("editions").doc(activeEditionId).collection("programs");
    programs.forEach(p => progRef.doc(p.id).set(p));
    trackWebWrite(DEFAULT_SAMPLE_PROGRAMS.length);
    syncProgramsBundle();
    alert("Draaiboek hersteld naar standaard!");
    render();
}

function adminImportProgramCsv(csvContent) {
    if (!activeEditionId || !csvContent || !csvContent.trim()) return alert("Plak eerst CSV-data.");
    const lines = csvContent.split('\n').filter(l => l.trim().length > 0);
    let importedCount = 0;

    lines.forEach((line, idx) => {
        const tokens = line.split(';').map(t => t.trim().replace(/^"|"$/g, ''));
        if (tokens.length >= 4 && !tokens[0].toLowerCase().includes("datum")) {
            const prog = {
                id: "prog_csv_" + Date.now() + "_" + idx,
                date: tokens[0] || "",
                startTime: tokens[1] || "",
                endTime: tokens[2] || "",
                title: tokens[3] || "Programma Item",
                description: tokens[4] || "",
                location: tokens[5] || "",
                requiredTeams: tokens.slice(6).filter(Boolean)
            };
            programs.push(prog);
            db.collection("editions").doc(activeEditionId).collection("programs").doc(prog.id).set(prog);
            importedCount++;
        }
    });

    if (importedCount > 0) trackWebWrite(importedCount);
    syncProgramsBundle();
    alert(`${importedCount} programma-items succesvol geïmporteerd!`);
    render();
}

function adminAddAspectItem() {
    if (!activeEditionId) return;
    const name = (document.getElementById('aspName')?.value || '').trim();
    const category = (document.getElementById('aspCat')?.value || 'Algemeen').trim();
    const juryMoment = (document.getElementById('aspMoment')?.value || 'Algemeen').trim();
    const maxPoints = parseInt(document.getElementById('aspMaxPts')?.value || '10');
    const description = (document.getElementById('aspDesc')?.value || '').trim();

    if (!name) return alert("Vul een naam in voor het onderdeel.");

    const newAspect = {
        id: "asp_" + Date.now(),
        name: name,
        category: category || "Algemeen",
        juryMoment: juryMoment || "Algemeen",
        maxPoints: maxPoints > 0 ? maxPoints : 10,
        description: description
    };

    aspects.push(newAspect);
    db.collection("editions").doc(activeEditionId).collection("aspects").doc(newAspect.id).set(newAspect)
        .then(() => {
            trackWebWrite(1);
            syncAspectsBundle();
            alert("Onderdeel " + name + " toegevoegd!");
            render();
        })
        .catch(e => alert(e.message));
}

function adminDeleteAspectItem(aspectId) {
    if (!activeEditionId || !confirm("Onderdeel (aspect) verwijderen?")) return;
    aspects = aspects.filter(a => a.id !== aspectId);
    db.collection("editions").doc(activeEditionId).collection("aspects").doc(aspectId).delete()
        .then(() => {
            trackWebWrite(1);
            syncAspectsBundle();
            render();
        })
        .catch(e => alert(e.message));
}

function adminResetAspectsToDefault() {
    if (!activeEditionId || !confirm("Weet je zeker dat je alle onderdelen wilt herstellen naar de standaard RSW aspecten?")) return;
    aspects = [...DEFAULT_SAMPLE_ASPECTS];
    const aspRef = db.collection("editions").doc(activeEditionId).collection("aspects");
    aspects.forEach(a => aspRef.doc(a.id).set(a));
    trackWebWrite(DEFAULT_SAMPLE_ASPECTS.length);
    syncAspectsBundle();
    alert("Aspecten hersteld naar standaard!");
    render();
}

function adminImportAspectsCsv(csvContent) {
    if (!activeEditionId || !csvContent || !csvContent.trim()) return alert("Plak eerst CSV-data.");
    const lines = csvContent.split('\n').filter(l => l.trim().length > 0);
    let importedCount = 0;

    lines.forEach((line, idx) => {
        const tokens = line.split(';').map(t => t.trim().replace(/^"|"$/g, ''));
        if (tokens.length >= 3 && !tokens[0].toLowerCase().includes("categorie")) {
            const asp = {
                id: "asp_csv_" + Date.now() + "_" + idx,
                category: tokens[0] || "Algemeen",
                juryMoment: tokens[1] || "Algemeen",
                name: tokens[2] || "Onderdeel",
                maxPoints: parseInt(tokens[3]) || 10,
                description: tokens[4] || ""
            };
            aspects.push(asp);
            db.collection("editions").doc(activeEditionId).collection("aspects").doc(asp.id).set(asp);
            importedCount++;
        }
    });

    if (importedCount > 0) trackWebWrite(importedCount);
    syncAspectsBundle();
    alert(`${importedCount} aspecten succesvol geïmporteerd!`);
    render();
}

function adminImportCategoryWeightsCsv(csvContent) {
    if (!activeEditionId || !csvContent || !csvContent.trim()) return alert("Plak eerst CSV-data.");
    const lines = csvContent.split('\n').filter(l => l.trim().length > 0);
    let importedCount = 0;
    const newWeights = [...categoryWeights];

    lines.forEach((line) => {
        const delimiter = line.includes(';') ? ';' : ',';
        const tokens = line.split(delimiter).map(t => t.trim().replace(/^"|"$/g, ''));
        if (tokens.length >= 2) {
            const catName = tokens[0];
            const rawPct = tokens[1].replace('%', '').replace(',', '.').trim();
            const pct = parseFloat(rawPct);
            if (catName && !catName.toLowerCase().includes("categorie") && !isNaN(pct)) {
                const existingIdx = newWeights.findIndex(w => w.categoryName.toLowerCase() === catName.toLowerCase());
                if (existingIdx >= 0) {
                    newWeights[existingIdx] = { categoryName: catName, percentage: pct };
                } else {
                    newWeights.push({ categoryName: catName, percentage: pct });
                }
                importedCount++;
            }
        }
    });

    if (importedCount > 0) {
        categoryWeights = newWeights;
        const edRef = db.collection("editions").doc(activeEditionId);
        const cwRef = edRef.collection("categoryWeights");
        categoryWeights.forEach(cw => cwRef.doc(cw.categoryName.replace(/\//g, '_')).set(cw));
        edRef.collection("data").doc("weights").set({ list: categoryWeights });

        trackWebWrite(importedCount);
        recalculateTotalScores(true);
        showToast(`Succesvol ${importedCount} categorieën & sleutel-percentages geïmporteerd!`, "success");
        render();
    } else {
        showToast("Geen geldige categorieën gevonden in de CSV data.", "error");
    }
}

function adminAddPatrolItem() {
    if (!activeEditionId) return;
    const number = (document.getElementById('patNumber')?.value || '').trim();
    const name = (document.getElementById('patName')?.value || '').trim();
    const subcamp = (document.getElementById('patSubcamp')?.value || '').trim();
    const scoutingGroup = (document.getElementById('patGroup')?.value || '').trim();
    const city = (document.getElementById('patCity')?.value || '').trim();
    const mealBox = (document.getElementById('patBox')?.value || '').trim();

    if (!name) return alert("Vul een ploegnaam in.");

    const newPatrol = {
        id: "patrol_" + Date.now(),
        number: number || "01",
        name: name,
        subcamp: subcamp || "Subkamp Algemeen",
        scoutingGroup: scoutingGroup,
        city: city,
        mealBox: mealBox || "Box 1",
        membersCount: 0,
        members: []
    };

    patrols.push(newPatrol);
    db.collection("editions").doc(activeEditionId).collection("patrols").doc(newPatrol.id).set(newPatrol)
        .then(() => {
            trackWebWrite(1);
            syncPatrolsBundle();
            alert("PaRoBa " + name + " toegevoegd!");
            render();
        })
        .catch(e => alert(e.message));
}

function adminDeletePatrolItem(patrolId) {
    if (!activeEditionId || !confirm("PaRoBa en bijbehorende gegevens verwijderen?")) return;
    patrols = patrols.filter(p => p.id !== patrolId);
    db.collection("editions").doc(activeEditionId).collection("patrols").doc(patrolId).delete()
        .then(() => {
            trackWebWrite(1);
            syncPatrolsBundle();
            render();
        })
        .catch(e => alert(e.message));
}

function adminResetPatrolsToDefault() {
    if (!activeEditionId || !confirm("Weet je zeker dat je alle PaRoBa's wilt herstellen naar de standaard RSW ploegen?")) return;
    patrols = [...DEFAULT_SAMPLE_PATROLS];
    const patRef = db.collection("editions").doc(activeEditionId).collection("patrols");
    patrols.forEach(p => patRef.doc(p.id).set(p).then(() => trackWebWrite(1)).catch(() => {}));
    syncPatrolsBundle();
    alert("PaRoBa's hersteld naar standaard!");
    render();
}

function adminImportPatrolsCsv(csvContent) {
    if (!activeEditionId || !csvContent || !csvContent.trim()) return alert("Plak eerst CSV-data.");
    const parsedPatrols = parsePatrolsFromCsvJs(csvContent);

    if (parsedPatrols.length > 0) {
        patrols = parsedPatrols;
        const patRef = db.collection("editions").doc(activeEditionId).collection("patrols");
        parsedPatrols.forEach(p => patRef.doc(p.id).set(p));
        trackWebWrite(parsedPatrols.length);
        syncPatrolsBundle();
        alert(`${parsedPatrols.length} PaRoBa's succesvol geïmporteerd!`);
        render();
    } else {
        alert("Geen geldige PaRoBa's gevonden in het CSV-bestand.");
    }
}

function adminAddSubcamp(name) {
    if(!name || !name.trim()) return alert("Vul een naam in");
    const cleanName = name.trim().toLowerCase().startsWith("subkamp") ? name.trim() : "Subkamp " + name.trim();
    const newSub = { id: "sub_" + Date.now(), name: cleanName, colorHex: 0xFF1976D2 };
    subcamps.push(newSub);
    db.collection("editions").doc(activeEditionId).collection("subcamps").doc(newSub.id).set(newSub)
      .then(() => {
          trackWebWrite(1);
          syncSubcampsBundle();
          alert("Subkamp " + cleanName + " toegevoegd!");
          render();
      })
      .catch(e => alert(e.message));
}

function adminDeleteSubcamp(subId) {
    if (!activeEditionId || !confirm("Subkamp verwijderen?")) return;
    subcamps = subcamps.filter(s => s.id !== subId);
    db.collection("editions").doc(activeEditionId).collection("subcamps").doc(subId).delete()
        .then(() => {
            trackWebWrite(1);
            syncSubcampsBundle();
            render();
        })
        .catch(e => alert(e.message));
}

function adminResetSubcampsToDefault() {
    if (!activeEditionId || !confirm("Subkampen herstellen naar de standaard RSW subkampen?")) return;
    subcamps = [
        { id: "sub_1", name: "Subkamp Oranje", colorHex: 0xFFE65100 },
        { id: "sub_2", name: "Subkamp Rood", colorHex: 0xFFD32F2F },
        { id: "sub_3", name: "Subkamp Blauw", colorHex: 0xFF1976D2 },
        { id: "sub_4", name: "Subkamp Groen", colorHex: 0xFF388E3C }
    ];
    const subRef = db.collection("editions").doc(activeEditionId).collection("subcamps");
    subcamps.forEach(s => subRef.doc(s.id).set(s));
    trackWebWrite(4);
    syncSubcampsBundle();
    alert("Subkampen hersteld naar standaard!");
    render();
}

function adminResetRolePermissionsToDefault() {
    if (!confirm("Rollen & Rechten herstellen naar de standaard fabrieksinstellingen?")) return;
    const defaults = [
        { roleName: "OrganisatieTeam", canViewProgram: true, canViewPatrols: true, canViewScoutDetailsAndAllergies: true, canViewMedicalNotes: true, canViewJury: true, canViewAdmin: true, description: "Admin & OT mogen alles zien en beheren." },
        { roleName: "JuryTeam", canViewProgram: true, canViewPatrols: true, canViewScoutDetailsAndAllergies: false, canViewMedicalNotes: false, canViewJury: true, canViewAdmin: false, description: "Mag PaRoBa's en Jury-onderdelen zien, maar GEEN allergieën, scout-details en medicatie." },
        { roleName: "Subkampleiding", canViewProgram: true, canViewPatrols: true, canViewScoutDetailsAndAllergies: true, canViewMedicalNotes: true, canViewJury: false, canViewAdmin: false, description: "Mag alles van de PaRoBa op het subkamp zien inclusief medische bijzonderheden." },
        { roleName: "Kookstaf", canViewProgram: true, canViewPatrols: true, canViewScoutDetailsAndAllergies: true, canViewMedicalNotes: false, canViewJury: false, canViewAdmin: false, description: "Mag de aantallen scouts, maaltijdboxen en allergieën/dieetwensen zien (GEEN medicatie)." },
        { roleName: "Spelteam", canViewProgram: true, canViewPatrols: false, canViewScoutDetailsAndAllergies: false, canViewMedicalNotes: false, canViewJury: false, canViewAdmin: false, description: "Mag alleen het programma zien." },
        { roleName: "Theaterteam", canViewProgram: true, canViewPatrols: false, canViewScoutDetailsAndAllergies: false, canViewMedicalNotes: false, canViewJury: false, canViewAdmin: false, description: "Mag alleen het programma zien." },
        { roleName: "Hiketeam", canViewProgram: true, canViewPatrols: false, canViewScoutDetailsAndAllergies: false, canViewMedicalNotes: false, canViewJury: false, canViewAdmin: false, description: "Mag alleen het programma zien." },
        { roleName: "Handjes", canViewProgram: true, canViewPatrols: false, canViewScoutDetailsAndAllergies: false, canViewMedicalNotes: false, canViewJury: false, canViewAdmin: false, description: "Mag alleen het programma zien." }
    ];
    defaults.forEach(p => db.collection("rolePermissions").doc(p.roleName).set(p));
    trackWebWrite(defaults.length);
    rolePermissions = defaults;
    alert("Rollen & Rechten hersteld naar standaard!");
    render();
}

function adminResetCategoryWeightsToDefault() {
    if (!activeEditionId || !confirm("Categorie-wegingen herstellen naar de standaard percentages?")) return;
    categoryWeights = [
        { categoryName: "Kampement", percentage: 16.5 },
        { categoryName: "Hike", percentage: 16.0 },
        { categoryName: "Maaltijd", percentage: 16.0 },
        { categoryName: "Op/Afbouw", percentage: 10.0 },
        { categoryName: "Thema", percentage: 10.0 },
        { categoryName: "Spellen", percentage: 17.0 },
        { categoryName: "Logboek", percentage: 8.0 },
        { categoryName: "Uniform", percentage: 2.0 },
        { categoryName: "Tijd", percentage: 2.5 },
        { categoryName: "Rust", percentage: 2.0 }
    ];
    const cwRef = db.collection("editions").doc(activeEditionId).collection("categoryWeights");
    categoryWeights.forEach(cw => cwRef.doc(cw.categoryName.replace(/\//g, '_')).set(cw));
    trackWebWrite(categoryWeights.length);
    syncWeightsBundle();
    recalculateTotalScores(true);
    showToast("Wegingen hersteld naar standaard!", "success");
    render();
}

function adminSaveRolePermission(role) {
    const p = {
        roleName: role,
        canViewProgram: !!document.getElementById('perm_prog_' + role)?.checked,
        canViewPatrols: !!document.getElementById('perm_pat_' + role)?.checked,
        canViewScoutDetailsAndAllergies: !!document.getElementById('perm_scout_' + role)?.checked,
        canViewMedicalNotes: !!document.getElementById('perm_med_' + role)?.checked,
        canViewJury: !!document.getElementById('perm_jury_' + role)?.checked,
        canViewAdmin: !!document.getElementById('perm_adm_' + role)?.checked
    };

    db.collection("rolePermissions").doc(role).set(p)
        .then(() => {
            trackWebWrite(1);
            alert(`Rechten voor ${role} opgeslagen!`);
            render();
        })
        .catch(e => alert(e.message));
}

function adminAddUser(name, email, role) {
    if(!name || !name.trim()) return alert("Vul een naam in");
    if(!email || !email.trim()) return alert("Vul een geldig e-mailadres in");
    const cleanName = name.trim();
    const cleanEmail = email.trim();
    const cleanRole = (role || "JuryTeam").trim();
    const isAdminRole = cleanRole.toLowerCase().includes("organisatie");
    const isJuryRole = cleanRole.toLowerCase().includes("jury") || isAdminRole;

    const appName = "UserCreator_" + Date.now();
    const secondaryApp = firebase.initializeApp(firebaseConfig, appName);
    const secondaryAuth = secondaryApp.auth();
    const tempPass = (crypto.randomUUID ? crypto.randomUUID() : String(Date.now())) + "Aa1!";

    secondaryAuth.createUserWithEmailAndPassword(cleanEmail, tempPass)
        .then(res => {
            const uid = res.user.uid;
            return secondaryAuth.signOut()
                .then(() => secondaryApp.delete())
                .then(() => db.collection("users").doc(uid).set({
                    id: uid,
                    name: cleanName,
                    email: cleanEmail,
                    role: cleanRole,
                    isAdmin: false,
                    isJury: isJuryRole,
                    approved: true,
                    avatarColorHex: getTeamColorHexNumber(cleanRole)
                }));
        })
        .then(() => {
            trackWebWrite(1);
            return auth.sendPasswordResetEmail(cleanEmail);
        })
        .then(() => {
            alert("Gebruiker " + cleanName + " aangemaakt! Wachtwoord-instelmail is verstuurd naar " + cleanEmail);
            render();
        })
        .catch(e => {
            try { secondaryApp.delete(); } catch(_){}
            alert(mapAuthErrorWeb(e));
        });
}

function adminApproveUser(userId, approved) {
    db.collection("users").doc(userId).update({ approved: !!approved })
        .then(() => {
            trackWebWrite(1);
            render();
        })
        .catch(e => alert(e.message));
}

function adminDeleteUser(userId) {
    const target = users.find(u => u.id === userId);
    if (!target) return;
    if (masterAdminUids.includes(target.id)) {
        return alert("Hoofd-admin kan niet worden verwijderd.");
    }
    if (!confirm(`Account van ${target.name} verwijderen uit de gebruikerslijst?`)) return;
    db.collection("users").doc(userId).delete()
        .then(() => {
            trackWebWrite(1);
            render();
        })
        .catch(e => alert(e.message));
}

function adminSendPasswordReset(email) {
    if(!email) return alert("Geen e-mailadres bekend.");
    if(!confirm(`Wachtwoord-resetmail sturen naar ${email}?`)) return;
    auth.sendPasswordResetEmail(email)
      .then(() => alert(`Resetmail verstuurd naar ${email}!`))
      .catch(e => alert(mapAuthErrorWeb(e)));
}

function switchGlobalEdition(newId) {
    db.collection("systemConfig").doc("activeEdition").set({ activeEditionId: newId })
        .then(() => {
            trackWebWrite(1);
            alert("Kamp succesvol geschakeld voor alle gebruikers!");
        })
        .catch(err => alert("Fout bij schakelen: " + err.message));
}

function switchAdminSubTab(tab) {
    adminSubTab = tab;
    if (tab === 'audit') {
        loadAuditLogsWeb();
    } else if (tab === 'firebase') {
        refreshFirebaseStatsWeb();
    } else {
        render();
    }
}

function loadAuditLogsWeb() {
    const perms = getUserPermission();
    const edId = activeEditionId || (allEditions[0] && allEditions[0].id);
    if (!edId || !perms || !perms.canViewAdmin) {
        render();
        return;
    }
    db.collection("editions").doc(edId).collection("auditLogs").get()
        .then(snap => {
            processWebQueryGetReads(snap);
            auditLogs = [];
            snap.forEach(doc => auditLogs.push(doc.data()));
            auditLogs.sort((a, b) => (b.newSavedTimestamp || 0) - (a.newSavedTimestamp || 0));
            render();
        })
        .catch(() => {
            render();
        });
}

function refreshFirebaseStatsWeb() {
    const perms = getUserPermission();
    syncWebDeviceStats(true);
    const edId = activeEditionId || (allEditions[0] && allEditions[0].id);
    if (!edId || !perms || !perms.canViewAdmin) {
        render();
        return;
    }
    db.collection("editions").doc(edId).collection("deviceStats").get()
        .then(snap => {
            processWebQueryGetReads(snap);
            allDeviceStats = [];
            snap.forEach(doc => allDeviceStats.push(doc.data()));
            render();
        })
        .catch(e => {
            render();
        });
}

function adminResetFirebaseCounters() {
    const edId = activeEditionId || (allEditions[0] && allEditions[0].id);
    if (!edId || !currentUser || !currentUser.isAdmin) return alert("Alleen beheerders kunnen de tellers resetten.");
    if (!confirm("Weet je zeker dat je de Firebase verzoeken-tellers wilt resetten naar 0 voor alle toestellen?")) return;

    db.collection("editions").doc(edId).collection("deviceStats").get()
        .then(snap => {
            processWebQueryGetReads(snap);
            const batch = db.batch();
            snap.forEach(doc => {
                batch.update(doc.ref, { readsCount: 0, writesCount: 0, lastUpdatedTimestamp: Date.now() });
            });
            return batch.commit();
        })
        .then(() => {
            webReadsCount = 0;
            webWritesCount = 0;
            lastSyncedWebReads = 0;
            lastSyncedWebWrites = 0;
            saveWebCountersToStorage();
            alert("Firebase tellers gereset naar 0!");
            refreshFirebaseStatsWeb();
        })
        .catch(err => alert("Fout bij resetten: " + err.message));
}

function toggleLeaderboardWeb(visible) {
    db.collection("editions").doc(activeEditionId).update({ isLeaderboardVisible: visible })
        .then(() => {
            trackWebWrite(1);
            alert(visible ? "Klassement openbaar gemaakt voor alle juryleden!" : "Klassement verborgen voor juryleden!");
        })
        .catch(err => alert("Fout bij wijzigen: " + err.message));
}

// Listener & Lifecycle Logic
function clearEditionListeners() {
    editionUnsubs.forEach(u => { try { u(); } catch(e){} });
    editionUnsubs = [];
    lastEditionListeningId = null;
    lastEditionListeningUid = null;
    lastEditionPermsKey = null;
    patrols = [];
    aspects = [];
    legacyScoresList = [];
    momentScoresList = [];
    scores = [];
    programs = [];
    subcamps = [];
    categoryWeights = [];
    auditLogs = [];
    allDeviceStats = [];
    calculatedSummary = { scoresMap: {}, timestamp: 0 };
}

function clearGlobalAndEditionListeners() {
    globalUnsubs.forEach(u => { try { u(); } catch(e){} });
    globalUnsubs = [];
    lastGlobalIsAdmin = null;
    clearEditionListeners();
}

function clearAllDataAndListeners() {
    if (userDocUnsub) { try { userDocUnsub(); } catch(e){} userDocUnsub = null; }
    clearGlobalAndEditionListeners();
    currentUser = null;
    hasSetInitialTab = false;
    users = [];
    allEditions = [];
    patrols = [];
    aspects = [];
    scores = [];
    programs = [];
    subcamps = [];
    categoryWeights = [];
    auditLogs = [];
    allDeviceStats = [];
    calculatedSummary = { scoresMap: {}, timestamp: 0 };
}

function rebuildScores() {
    const combinedMap = {};
    momentScoresList.forEach(s => {
        const key = `${s.patrolId}_${s.aspectId}_${s.judgeName || ''}`.toLowerCase();
        if (!combinedMap[key]) {
            combinedMap[key] = s;
        }
    });
    scores = Object.values(combinedMap);
}

function render() {
    try {
        const container = document.getElementById('mainContent');
        if (!container) return;
        const logoutBtn = document.getElementById('logoutBtn');
        const userNameSpan = document.getElementById('userNameSpan');

        const themeIcon = document.getElementById('themeIcon');
        if (themeIcon) {
            const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
            themeIcon.innerText = isDark ? 'light_mode' : 'dark_mode';
        }

        if (authState === 'loading') {
            if (logoutBtn) logoutBtn.style.display = 'none';
            renderTopNav();
            container.innerHTML = `
                <div id="loader">
                    <div class="spinner"></div>
                    <b>Sessie controleren...</b>
                </div>
            `;
            return;
        }

        if (authState === 'needsVerification') {
            logoutBtn.style.display = 'none';
            renderTopNav();
            const emailText = escapeHtml(firebaseUser && firebaseUser.email ? firebaseUser.email : '');
            container.innerHTML = `
                <div class="login-box card">
                    <span class="material-icons" style="font-size:48px; color:var(--gp-brand);">mark_email_read</span>
                    <h2 style="margin:8px 0;">E-mailadres bevestigen</h2>
                    <p style="color:var(--gp-muted); font-size:14px; margin-bottom:16px;">
                        We hebben een verificatielink gestuurd naar <b>${emailText}</b>. Klik op de link in je mailbox en klik daarna op Status vernieuwen.
                    </p>
                    ${authError ? `<div style="color:var(--gp-red-text); font-weight:bold; font-size:13px; margin-bottom:12px;">${escapeHtml(authError)}</div>` : ''}
                    ${authInfo ? `<div style="color:var(--gp-brand-text); font-weight:bold; font-size:13px; margin-bottom:12px;">${escapeHtml(authInfo)}</div>` : ''}
                    <button class="btn-primary" ${authBusy ? 'disabled' : ''} onclick="refreshAuthStatusWeb()">
                        <span class="material-icons">refresh</span> Status vernieuwen
                    </button>
                    <button class="btn-outlined" style="width:100%; justify-content:center; margin-top:10px;" ${authBusy ? 'disabled' : ''} onclick="resendVerificationWeb()">
                        Verificatiemail opnieuw sturen
                    </button>
                    <button class="btn-outlined" style="width:100%; justify-content:center; margin-top:10px; border-color:#C62828; color:#C62828;" onclick="logout()">
                        Uitloggen
                    </button>
                </div>
            `;
            return;
        }

        if (authState === 'pendingApproval') {
            logoutBtn.style.display = 'none';
            renderTopNav();
            const uName = escapeHtml(currentUser ? currentUser.name : '');
            const uEmail = escapeHtml(currentUser ? currentUser.email : (firebaseUser ? firebaseUser.email : ''));

            const claimHtml = (!projectHasOwner && firebaseUser && firebaseUser.emailVerified) ? `
                <div style="margin-top: 16px; padding: 12px; border-radius: 12px; background: var(--gp-brand-soft); border: 1px solid var(--gp-brand);">
                    <b style="color:var(--gp-brand-text); font-size: 14px;">Dit is een nieuwe, lege omgeving.</b>
                    <p style="color:var(--gp-brand-text); font-size: 12px; margin: 6px 0 10px 0;">Omdat jij de eerste bent die zich registreert met een geverifieerd e-mailadres, kun je jezelf activeren als Hoofd-admin.</p>
                    <button class="btn-primary" style="width:100%;" ${authBusy ? 'disabled' : ''} onclick="claimProjectAsOwnerWeb()">
                        <span class="material-icons">admin_panel_settings</span> Activeer mij als Hoofd-admin
                    </button>
                </div>
            ` : '';

            container.innerHTML = `
                <div class="login-box card">
                    <span class="material-icons" style="font-size:48px; color:var(--gp-amber-text);">hourglass_top</span>
                    <h2 style="margin:8px 0;">Wachten op goedkeuring</h2>
                    <p style="color:var(--gp-muted); font-size:14px; margin-bottom:16px;">
                        Je account <b>${uName}</b> (${uEmail}) wacht nog op goedkeuring door het OrganisatieTeam.
                    </p>
                    ${authError ? `<div style="color:var(--gp-red-text); font-weight:bold; font-size:13px; margin-bottom:12px;">${escapeHtml(authError)}</div>` : ''}
                    <button class="btn-primary" ${authBusy ? 'disabled' : ''} onclick="refreshAuthStatusWeb()">
                        <span class="material-icons">refresh</span> Status vernieuwen
                    </button>
                    ${claimHtml}
                    <button class="btn-outlined" style="width:100%; justify-content:center; margin-top:10px; border-color:#C62828; color:#C62828;" onclick="logout()">
                        Uitloggen
                    </button>
                </div>
            `;
            return;
        }

        if (authState !== 'authenticated' || !currentUser) {
            logoutBtn.style.display = 'none';
            renderTopNav();
            container.innerHTML = `
                <div class="login-box card">
                    <div style="display:flex; justify-content:center; margin-bottom:12px;">
                        <div style="width:64px; height:64px; border-radius:50%; background:var(--gp-brand-soft); display:flex; align-items:center; justify-content:center; color:var(--gp-brand);">
                            <span class="material-icons" style="font-size:36px;">scouting</span>
                        </div>
                    </div>
                    <h2 style="margin:4px 0 2px 0;">GERTIE-PT</h2>
                    <p style="color:var(--gp-muted); font-size:13px; margin-bottom:16px;">Scouting Kamp Administratie & Jurering</p>

                    <div style="display:flex; background:var(--gp-surface-2); padding:4px; border-radius:var(--gp-radius-pill); margin-bottom:16px;">
                        <button class="chip ${authMode==='login'?'active':''}" style="flex:1; padding:8px; border:none; margin:0;" onclick="authMode='login'; authError=''; authInfo=''; render();">Inloggen</button>
                        <button class="chip ${authMode==='register'?'active':''}" style="flex:1; padding:8px; border:none; margin:0;" onclick="authMode='register'; authError=''; authInfo=''; render();">Registreren</button>
                    </div>

                    ${authMode === 'login' ? `
                        <input id="emailInput" type="email" placeholder="E-mailadres" class="text-input">
                        <input id="passwordInput" type="password" placeholder="Wachtwoord" class="text-input">
                        ${authError ? `<div style="color:var(--gp-red-text); font-weight:bold; font-size:13px; margin-bottom:12px;">${escapeHtml(authError)}</div>` : ''}
                        ${authInfo ? `<div style="color:var(--gp-brand-text); font-weight:bold; font-size:13px; margin-bottom:12px;">${escapeHtml(authInfo)}</div>` : ''}
                        <button class="btn-primary" ${authBusy ? 'disabled' : ''} onclick="loginWithEmailWeb()">
                            <span class="material-icons">login</span> ${authBusy ? 'Bezig...' : 'Inloggen'}
                        </button>
                        <button class="btn-outlined" style="width:100%; justify-content:center; margin-top:10px; border:none;" ${authBusy ? 'disabled' : ''} onclick="sendPasswordResetWeb()">
                            Wachtwoord vergeten?
                        </button>
                    ` : `
                        <input id="regNameInput" type="text" placeholder="Voor- en achternaam" class="text-input">
                        <input id="regEmailInput" type="email" placeholder="E-mailadres" class="text-input">
                        <select id="regRoleSelect" class="select-input">
                            ${TEAM_ROLES.map(r => `<option value="${escapeHtml(r)}" ${r==='JuryTeam'?'selected':''}>Gewenste rol: ${escapeHtml(r)}</option>`).join('')}
                        </select>
                        <input id="regPasswordInput" type="password" placeholder="Wachtwoord (min. 6 tekens)" class="text-input">
                        <input id="regConfirmPasswordInput" type="password" placeholder="Bevestig wachtwoord" class="text-input">
                        ${authError ? `<div style="color:var(--gp-red-text); font-weight:bold; font-size:13px; margin-bottom:12px;">${escapeHtml(authError)}</div>` : ''}
                        ${authInfo ? `<div style="color:var(--gp-brand-text); font-weight:bold; font-size:13px; margin-bottom:12px;">${escapeHtml(authInfo)}</div>` : ''}
                        <button class="btn-primary" ${authBusy ? 'disabled' : ''} onclick="registerWithEmailWeb()">
                            <span class="material-icons">person_add</span> ${authBusy ? 'Bezig...' : 'Account aanvragen'}
                        </button>
                    `}

                    <div style="margin-top: 20px; padding-top: 14px; border-top: 1px solid var(--gp-border);">
                        <div style="font-size: 11px; color: var(--gp-muted); margin-bottom: 6px;">Huidige Omgeving:</div>
                        <div style="font-weight: bold; font-size: 13px; color: var(--gp-brand-text); margin-bottom: 10px;">● ${escapeHtml(activeTenantConfig.name || activeTenantConfig.projectId)}</div>
                        <button class="btn-outlined" style="width:100%; justify-content:center; font-size: 12px; padding: 6px;" onclick="openSwitchEnvironmentModal()">
                            <span class="material-icons" style="font-size:16px;">swap_horiz</span> Ander Firebase koppelen
                        </button>
                    </div>
                </div>
            `;
            return;
        }

        logoutBtn.style.display = 'flex';
        userNameSpan.innerText = currentUser.name;
        renderTopNav();

        const activeEd = allEditions.find(e => e.id === activeEditionId);
        const titleDiv = document.getElementById('topTitle');
        if (titleDiv) {
            const safeBadgeUrl = activeEd ? sanitizeHttpUrl(activeEd.badgeImageUrl) : '';
            if (safeBadgeUrl) {
                titleDiv.innerHTML = `<img src="${escapeHtml(safeBadgeUrl)}" style="width:28px; height:28px; border-radius:6px; object-fit:cover;"><span>GERTIE-PT</span> <span style="font-size:11px; opacity:0.85; font-weight:normal; background:rgba(255,255,255,0.2); padding:2px 6px; border-radius:4px;">${escapeHtml(activeEd.name || '')}</span>`;
            } else {
                titleDiv.innerHTML = `<span class="material-icons" style="font-size:26px;">scouting</span><span>GERTIE-PT</span> ${activeEd ? `<span style="font-size:11px; opacity:0.85; font-weight:normal; background:rgba(255,255,255,0.2); padding:2px 6px; border-radius:4px;">${escapeHtml(activeEd.name || '')}</span>` : ''}`;
            }
        }

        let bannerHtml = '';
        if (latestReminder) {
            bannerHtml = `
                <div class="banner">
                    <div style="display:flex; align-items:center; gap:8px;">
                        <span class="material-icons">schedule</span>
                        <span><b>DRAAIBOEK HERINNERING (over ${escapeHtml(latestReminder.min)} min)</b><br>
                        ${escapeHtml(latestReminder.title)} (Start: ${escapeHtml(latestReminder.start)}${latestReminder.loc ? ' @ ' + escapeHtml(latestReminder.loc) : ''})</span>
                    </div>
                    <button class="btn-icon" style="color:#1B5E20;" onclick="latestReminder=null; render();"><span class="material-icons">close</span></button>
                </div>
            `;
        }

        const wrapper = document.createElement('div');
        wrapper.innerHTML = bannerHtml;

        if (currentTab === 'scoring') { renderScoring(wrapper); }
        else if (currentTab === 'leaderboard') { renderLeaderboard(wrapper); }
        else if (currentTab === 'key') { renderKey(wrapper); }
        else if (currentTab === 'kitchen') { renderKitchen(wrapper); }
        else if (currentTab === 'program') { renderProgram(wrapper); }
        else if (currentTab === 'patrols') { renderPatrols(wrapper); }
        else if (currentTab === 'admin') { renderAdmin(wrapper); }

        container.innerHTML = '';
        container.appendChild(wrapper);
    } catch (err) {
        console.error("Render error:", err);
    }
}

function handleFirebaseAuthChange(fbUser) {
    firebaseUser = fbUser;
    if (!fbUser) {
        clearAllDataAndListeners();
        if (notifInterval) { clearInterval(notifInterval); notifInterval = null; }
        authState = 'signedOut';
        projectHasOwner = true;
        masterAdminUids = [];
        render();
        return;
    }

    const email = (fbUser.email || '').trim();

    if (!fbUser.emailVerified) {
        clearGlobalAndEditionListeners();
        currentUser = null;
        authState = 'needsVerification';
        render();
        return;
    }

    // Controleer owner document
    db.collection("systemConfig").doc("owner").get().then(ownerDoc => {
        trackWebRead(1);
        if (!ownerDoc.exists) {
            projectHasOwner = false;
            masterAdminUids = [];
        } else {
            projectHasOwner = true;
            masterAdminUids = ownerDoc.data().masterAdminUids || [];
        }

        if (userDocUnsub) { try { userDocUnsub(); } catch(e){} }
        userDocUnsub = db.collection("users").doc(fbUser.uid).onSnapshot(doc => {
            processWebDocRead(doc);
            let profile = null;
            const isMasterAdmin = masterAdminUids.includes(fbUser.uid);

            if (!doc.exists) {
                if (isMasterAdmin) {
                    // FIX BUG 6: als isMasterAdmin && !doc.exists(), maak direct zijn goedgekeurde OrganisatieTeam profiel aan!
                    const savedName = currentUser?.name || fbUser.displayName || (email ? email.split('@')[0] : 'OrganisatieTeam');
                    profile = {
                        id: fbUser.uid,
                        name: savedName,
                        email: email,
                        role: 'OrganisatieTeam',
                        isAdmin: true,
                        isJury: true,
                        approved: true,
                        avatarColorHex: getTeamColorHexNumber('OrganisatieTeam')
                    };
                    db.collection("users").doc(fbUser.uid).set(profile).catch(e => console.error(e));
                    currentUser = profile;
                    authState = 'authenticated';
                    startFirebaseListeners(true);
                    render();
                    return;
                } else {
                    // Nieuw account, maak profiel aan (altijd unapproved)
                    profile = {
                        id: fbUser.uid,
                        name: fbUser.displayName || email.split('@')[0],
                        email: email,
                        role: 'Handjes',
                        isAdmin: false,
                        isJury: false,
                        approved: false,
                        avatarColorHex: getTeamColorHexNumber('Handjes')
                    };
                    db.collection("users").doc(fbUser.uid).set(profile).catch(e => console.error(e));
                    currentUser = profile;
                    authState = 'pendingApproval';
                    render();
                    return;
                }
            } else {
                profile = Object.assign({ id: fbUser.uid }, doc.data());
            }

            // Upgrade profiel als we master-admin zijn maar profiel nog niet is goedgekeurd of admin is
            if (isMasterAdmin && (!profile.isAdmin || !profile.approved)) {
                profile.isAdmin = true;
                profile.isJury = true;
                profile.approved = true;
                profile.role = 'OrganisatieTeam';
                db.collection("users").doc(fbUser.uid).set(profile, { merge: true }).catch(e => console.error(e));
            }

            if (!profile.approved && !isMasterAdmin) {
                clearGlobalAndEditionListeners();
                currentUser = profile;
                authState = 'pendingApproval';
                render();
                return;
            }

            currentUser = profile;
            authState = 'authenticated';
            authError = '';
            authInfo = '';

            startFirebaseListeners(!!profile.isAdmin);
            if (!hasSetInitialTab) {
                const perms = getUserPermission();
                currentTab = (perms && perms.canViewJury) ? 'scoring' : 'program';
                hasSetInitialTab = true;
            }
            startNotificationChecker();
            render();
        }, err => {
            console.error("User doc snapshot error:", err);
            authError = 'Kan profiel niet laden: ' + err.message;
            authState = 'signedOut';
            render();
        });

    }).catch(err => {
        console.error("Fout bij laden systemConfig/owner:", err);
        authError = "Kan systeemconfiguratie niet laden: " + err.message;
        authState = 'signedOut';
        render();
    });
}

function claimProjectAsOwnerWeb() {
    if (!firebaseUser || !firebaseUser.emailVerified) return;
    authBusy = true;
    render();

    const ownerData = {
        masterAdminUids: [firebaseUser.uid],
        claimedAt: Date.now(),
        organizationName: activeTenantConfig.name || firebaseConfig.projectId
    };

    db.collection("systemConfig").doc("owner").set(ownerData)
        .then(() => {
            trackWebWrite(1);
            projectHasOwner = true;
            masterAdminUids = [firebaseUser.uid];

            const savedName = currentUser?.name || firebaseUser.displayName || (firebaseUser.email ? firebaseUser.email.split('@')[0] : 'OrganisatieTeam');
            const profile = {
                id: firebaseUser.uid,
                name: savedName,
                email: firebaseUser.email || '',
                role: 'OrganisatieTeam',
                isAdmin: true,
                isJury: true,
                approved: true,
                avatarColorHex: getTeamColorHexNumber('OrganisatieTeam')
            };
            return db.collection("users").doc(firebaseUser.uid).set(profile);
        })
        .then(() => {
            trackWebWrite(1);
            authBusy = false;
            render();
        })
        .catch(err => {
            console.error("Fout bij claimen project:", err);
            authBusy = false;
            alert("Claimen mislukt: " + err.message);
            render();
        });
}

function startFirebaseListeners(isAdmin) {
    if (lastGlobalIsAdmin === isAdmin && globalUnsubs.length > 0) return;
    clearGlobalAndEditionListeners();
    lastGlobalIsAdmin = isAdmin;

    if (isAdmin) {
        globalUnsubs.push(
            db.collection("users").onSnapshot(snap => {
                processWebSnapshotReads(snap);
                users = [];
                snap.forEach(doc => users.push(doc.data()));
                render();
            })
        );
    } else {
        users = currentUser ? [currentUser] : [];
    }

    globalUnsubs.push(
        db.collection("rolePermissions").onSnapshot(snap => {
            processWebSnapshotReads(snap);
            rolePermissions = [];
            snap.forEach(doc => rolePermissions.push(doc.data()));
            if (authState === 'authenticated' && !hasSetInitialTab) {
                const perms = getUserPermission();
                currentTab = (perms && perms.canViewJury) ? 'scoring' : 'program';
                hasSetInitialTab = true;
            }
            if (activeEditionId) {
                listenActiveEdition(activeEditionId);
            }
            render();
        })
    );

    let hasReceivedSystemConfig = false;

    globalUnsubs.push(
        db.collection("systemConfig").doc("activeEdition").onSnapshot(doc => {
            processWebDocRead(doc);
            hasReceivedSystemConfig = true;
            if (doc.exists && doc.data().activeEditionId) {
                activeEditionId = doc.data().activeEditionId;
                listenActiveEdition(activeEditionId);
            } else if (allEditions.length > 0 && !activeEditionId) {
                activeEditionId = allEditions[0].id;
                listenActiveEdition(activeEditionId);
            }
        })
    );

    globalUnsubs.push(
        db.collection("editions").onSnapshot(snap => {
            processWebSnapshotReads(snap);
            allEditions = [];
            snap.forEach(doc => allEditions.push(doc.data()));
            if (hasReceivedSystemConfig && !activeEditionId && allEditions.length > 0) {
                activeEditionId = allEditions[0].id;
                listenActiveEdition(activeEditionId);
            }
            render();
        })
    );
}

function listenActiveEdition(edId) {
    if (!edId) return;
    const perms = getUserPermission();
    if (!perms) {
        clearEditionListeners();
        return;
    }
    const uid = currentUser ? currentUser.id : "guest";
    const permsKey = JSON.stringify(perms);
    if (lastEditionListeningId === edId && lastEditionListeningUid === uid && lastEditionPermsKey === permsKey && editionUnsubs.length > 0) return;
    clearEditionListeners();
    lastEditionListeningId = edId;
    lastEditionListeningUid = uid;
    lastEditionPermsKey = permsKey;

    const edRef = db.collection("editions").doc(edId);
    const roleLower = (currentUser && currentUser.role ? currentUser.role : '').toLowerCase();

    // 1. Subkampen
    let subcampsFallbackDone = false;
    editionUnsubs.push(
        edRef.collection("data").doc("subcamps").onSnapshot(doc => {
            processWebDocRead(doc);
            const data = doc.exists ? doc.data() : null;
            if (doc.exists && data && Array.isArray(data.list)) {
                subcamps = data.list;
                render();
            } else if (!subcampsFallbackDone && subcamps.length === 0) {
                subcampsFallbackDone = true;
                edRef.collection("subcamps").get().then(snap => {
                    processWebQueryGetReads(snap);
                    const list = [];
                    snap.forEach(d => list.push(d.data()));
                    if (list.length > 0) {
                        subcamps = list;
                        if (currentUser && currentUser.isAdmin) syncSubcampsBundle();
                        render();
                    }
                }).catch(() => {});
            }
        })
    );

    // 2. PaRoBa's
    if (perms.canViewPatrols || perms.canViewScoutDetailsAndAllergies || perms.canViewJury || roleLower.includes('kook')) {
        let patrolsFallbackDone = false;
        editionUnsubs.push(
            edRef.collection("data").doc("patrols").onSnapshot(doc => {
                processWebDocRead(doc);
                const data = doc.exists ? doc.data() : null;
                if (doc.exists && data && Array.isArray(data.list)) {
                    patrols = data.list;
                    render();
                } else if (!patrolsFallbackDone && patrols.length === 0) {
                    patrolsFallbackDone = true;
                    edRef.collection("patrols").get().then(snap => {
                        processWebQueryGetReads(snap);
                        const list = [];
                        snap.forEach(d => list.push(d.data()));
                        if (list.length > 0) {
                            patrols = list;
                            if (currentUser && currentUser.isAdmin) syncPatrolsBundle();
                            render();
                        }
                    }).catch(() => {});
                }
            })
        );
    } else {
        patrols = [];
    }

    // 3. Programma / Draaiboek
    if (perms.canViewProgram) {
        let programsFallbackDone = false;
        editionUnsubs.push(
            edRef.collection("data").doc("schedule").onSnapshot(doc => {
                processWebDocRead(doc);
                const data = doc.exists ? doc.data() : null;
                if (doc.exists && data && Array.isArray(data.list)) {
                    programs = data.list;
                    render();
                } else if (!programsFallbackDone && programs.length === 0) {
                    programsFallbackDone = true;
                    edRef.collection("programs").get().then(snap => {
                        processWebQueryGetReads(snap);
                        const list = [];
                        snap.forEach(d => list.push(d.data()));
                        if (list.length > 0) {
                            programs = list;
                            if (currentUser && currentUser.isAdmin) syncProgramsBundle();
                            render();
                        }
                    }).catch(() => {});
                }
            })
        );
    } else {
        programs = [];
    }

    // 4. Jury data
    if (perms.canViewJury) {
        let aspectsFallbackDone = false;
        editionUnsubs.push(
            edRef.collection("data").doc("aspects").onSnapshot(doc => {
                processWebDocRead(doc);
                const data = doc.exists ? doc.data() : null;
                if (doc.exists && data && Array.isArray(data.list)) {
                    aspects = data.list;
                    render();
                } else if (!aspectsFallbackDone && aspects.length === 0) {
                    aspectsFallbackDone = true;
                    edRef.collection("aspects").get().then(snap => {
                        processWebQueryGetReads(snap);
                        const list = [];
                        snap.forEach(d => list.push(d.data()));
                        if (list.length > 0) {
                            aspects = list;
                            if (currentUser && currentUser.isAdmin) syncAspectsBundle();
                            render();
                        }
                    }).catch(() => {});
                }
            })
        );

        let weightsFallbackDone = false;
        editionUnsubs.push(
            edRef.collection("data").doc("weights").onSnapshot(doc => {
                processWebDocRead(doc);
                const data = doc.exists ? doc.data() : null;
                if (doc.exists && data && Array.isArray(data.list)) {
                    categoryWeights = data.list;
                    render();
                } else if (!weightsFallbackDone && categoryWeights.length === 0) {
                    weightsFallbackDone = true;
                    edRef.collection("categoryWeights").get().then(snap => {
                        processWebQueryGetReads(snap);
                        const list = [];
                        snap.forEach(d => list.push(d.data()));
                        if (list.length > 0) {
                            categoryWeights = list;
                            if (currentUser && currentUser.isAdmin) syncWeightsBundle();
                            render();
                        }
                    }).catch(() => {});
                }
            })
        );

        editionUnsubs.push(
            edRef.collection("momentScores").onSnapshot(snap => {
                processWebSnapshotReads(snap);
                momentScoresList = [];
                snap.forEach(doc => {
                    const ms = doc.data();
                    if (ms && ms.pointsMap) {
                        Object.keys(ms.pointsMap).forEach(aspectId => {
                            const scoreId = `${ms.id}_${aspectId}`;
                            momentScoresList.push({
                                id: scoreId,
                                patrolId: ms.patrolId,
                                aspectId: aspectId,
                                judgeName: ms.judgeName || "",
                                points: ms.pointsMap[aspectId],
                                notes: (ms.notesMap && ms.notesMap[aspectId]) || "",
                                timestamp: ms.timestamp || Date.now(),
                                firstSavedTimestamp: ms.firstSavedTimestamp || Date.now()
                            });
                        });
                    }
                });
                rebuildScores();
                render();
            })
        );

        editionUnsubs.push(
            edRef.collection("calculatedState").doc("summary").onSnapshot(doc => {
                processWebDocRead(doc);
                if (doc.exists) calculatedSummary = doc.data();
                render();
            })
        );
    } else {
        aspects = [];
        legacyScoresList = [];
        momentScoresList = [];
        scores = [];
        categoryWeights = [];
        calculatedSummary = { scoresMap: {}, timestamp: 0 };
    }
}

function initApp() {
    try { localStorage.removeItem('gertie_user'); } catch(e){}

    render();

    let authSafetyTimer = setTimeout(() => {
        if (authState === 'loading') {
            authState = 'signedOut';
            render();
        }
    }, 2000);

    auth.onAuthStateChanged(fbUser => {
        if (authSafetyTimer) { clearTimeout(authSafetyTimer); authSafetyTimer = null; }
        handleFirebaseAuthChange(fbUser);
    });

    if ("Notification" in window && Notification.permission !== "granted" && Notification.permission !== "denied") {
        try { Notification.requestPermission(); } catch(e){}
    }
}

function openSwitchEnvironmentModal() {
    const container = document.getElementById('modalContainer');
    if (!container) return;

    container.style.display = 'flex';
    container.className = 'modal-overlay';

    const currName = escapeHtml(activeTenantConfig.name || activeTenantConfig.projectId || 'Standaard NVF');
    const currProj = escapeHtml(activeTenantConfig.projectId || '');

    container.innerHTML = `
        <div class="modal-body">
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
                <h3 style="margin:0; font-size:18px;">🔥 Firebase Omgeving Koppelen</h3>
                <button class="btn-icon" onclick="closeModal()"><span class="material-icons">close</span></button>
            </div>
            <p style="font-size:13px; color:var(--gp-muted); margin-bottom:12px;">
                Plak hieronder een koppel-link (bijv. <code>?connect=...</code>) of een Firebase configuratie (JSON / JS object) om naar een ander kamp of regio te schakelen.
            </p>

            <div class="card card-blue" style="margin-bottom:12px; padding:10px;">
                <div style="font-size:11px; color:var(--gp-blue-text);">Actieve omgeving:</div>
                <div style="font-weight:bold; font-size:13px; color:var(--gp-blue-text);">● ${currName} (${currProj})</div>
            </div>

            <textarea id="envConnectInput" class="textarea-input" rows="4" placeholder="Plak hier je koppel-link of firebaseConfig..."></textarea>
            <div id="envModalError" style="color:var(--gp-red-text); font-weight:bold; font-size:12px; margin-bottom:12px; display:none;"></div>

            <div style="display:flex; gap:8px; flex-wrap:wrap; margin-top:12px;">
                <button class="btn-primary" style="flex:1;" onclick="submitSwitchEnvironmentModal()">Koppelen & Herladen</button>
                <button class="btn-outlined" onclick="resetToDefaultTenantWeb()">Terug naar NVF</button>
                <button class="btn-outlined" onclick="closeModal()">Annuleren</button>
            </div>
        </div>
    `;
}

function promptSwitchEnvironment() {
    openSwitchEnvironmentModal();
}

function parseConfigFromInputString(input) {
    if (!input || !input.trim()) return null;
    let jsonStr = input.trim();
    if (jsonStr.includes('?connect=')) {
        const rawConnect = jsonStr.substring(jsonStr.indexOf('?connect=') + 9).split('&')[0].split('#')[0];
        const decodedUrl = decodeURIComponent(rawConnect);
        const decodedJson = safeBase64Decode(decodedUrl) || safeBase64Decode(rawConnect);
        if (decodedJson) jsonStr = decodedJson;
    }

    try {
        return JSON.parse(jsonStr);
    } catch (_) {
        let cleaned = jsonStr
            .replace(/(^|\s)\/\/.*/gm, "$1")
            .replace(/\/\*[\s\S]*?\*\//g, "")
            .replace(/([{,\n]\s*)([a-zA-Z0-9_]+)\s*:/g, '$1"$2":')
            .replace(/'([^'\\]*(\\.[^'\\]*)*)'/g, '"$1"')
            .replace(/,\s*([}\]])/g, "$1");

        const match = cleaned.match(/\{[^}]+\}/);
        if (match) cleaned = match[0];
        try {
            return JSON.parse(cleaned);
        } catch(e) {
            return null;
        }
    }
}

function submitSwitchEnvironmentModal() {
    const input = (document.getElementById('envConnectInput')?.value || '').trim();
    const errDiv = document.getElementById('envModalError');
    if (!input) {
        if (errDiv) { errDiv.innerText = "Voer eerst een koppel-link of Firebase configuratie in."; errDiv.style.display = 'block'; }
        return;
    }

    const parsed = parseConfigFromInputString(input);
    if (parsed && parsed.projectId && parsed.apiKey) {
        if (!parsed.name) parsed.name = parsed.projectId;
        localStorage.setItem('gertie_firebase_config', JSON.stringify(parsed));
        showToast("Omgeving gekoppeld! Pagina herladen...", "success");
        setTimeout(() => {
            auth.signOut().then(() => location.reload()).catch(() => location.reload());
        }, 600);
    } else {
        if (errDiv) { errDiv.innerText = "Ongeldige configuratie. Zorg dat apiKey en projectId aanwezig zijn."; errDiv.style.display = 'block'; }
    }
}

function resetToDefaultTenantWeb() {
    localStorage.removeItem('gertie_firebase_config');
    showToast("Standaard NVF omgeving hersteld...", "info");
    setTimeout(() => {
        auth.signOut().then(() => location.reload()).catch(() => location.reload());
    }, 600);
}

function closeModal() {
    const container = document.getElementById('modalContainer');
    if (container) {
        container.style.display = 'none';
        container.innerHTML = '';
        container.className = '';
    }
}

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initApp);
} else {
    initApp();
}
