// Utility & Helper Functions

function showToast(message, type = 'success') {
    const container = document.getElementById('toastContainer');
    if (!container) return;
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    const icon = type === 'success' ? 'check_circle' : (type === 'error' ? 'error' : 'info');
    toast.innerHTML = `<span class="material-icons" style="font-size:18px;">${icon}</span><span>${escapeHtml(message)}</span>`;
    container.appendChild(toast);
    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(10px)';
        toast.style.transition = 'all 0.25s ease';
        setTimeout(() => toast.remove(), 250);
    }, 2500);
}

function sortPatrolsByNumber(patrolList) {
    if (!patrolList || !Array.isArray(patrolList)) return [];
    return [...patrolList].sort((a, b) => {
        const numA = (a.number || "").replace(/\D/g, "");
        const numB = (b.number || "").replace(/\D/g, "");
        const valA = numA !== "" ? parseInt(numA, 10) : Infinity;
        const valB = numB !== "" ? parseInt(numB, 10) : Infinity;
        if (valA !== valB) return valA - valB;
        return (a.name || "").trim().toLowerCase().localeCompare((b.name || "").trim().toLowerCase());
    });
}

function getActivePatrols() {
    const raw = (patrols && patrols.length > 0) ? patrols : DEFAULT_SAMPLE_PATROLS;
    return sortPatrolsByNumber(raw);
}

function getActivePrograms() {
    return (programs && programs.length > 0) ? programs : DEFAULT_SAMPLE_PROGRAMS;
}

function getActiveAspects() {
    return (aspects && aspects.length > 0) ? aspects : DEFAULT_SAMPLE_ASPECTS;
}

function escapeJsString(str) {
    if (!str) return '';
    return String(str)
        .replace(/\\/g, '\\\\')
        .replace(/'/g, "\\'")
        .replace(/"/g, '&quot;')
        .replace(/\n/g, '\\n')
        .replace(/\r/g, '\\r');
}

function escapeHtml(value) {
    if (value === null || value === undefined) return '';
    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function sanitizeHttpUrl(url) {
    if (!url || typeof url !== 'string') return '';
    const trimmed = url.trim();
    if (/^data:image\/(png|jpeg|jpg|webp|gif|svg\+xml);base64,/i.test(trimmed)) return trimmed;
    return /^https?:\/\//i.test(trimmed) ? trimmed : '';
}

function getTeamColorHexNumber(role) {
    const r = (role || '').toLowerCase();
    if (r.includes('organisatie')) return 0xFFD32F2F;
    if (r.includes('spel')) return 0xFF1976D2;
    if (r.includes('theater')) return 0xFF7B1FA2;
    if (r.includes('hike')) return 0xFF388E3C;
    if (r.includes('jury')) return 0xFFFBC02D;
    if (r.includes('subkamp')) return 0xFFE65100;
    if (r.includes('kook')) return 0xFF5D4037;
    return 0xFF00796B;
}

function getRainbowColor(index, total) {
    if (total <= 1) return '#E53935';
    const hue = (index / (total - 1)) * 285;
    return `hsl(${hue}, 80%, 45%)`;
}

function getWebCounterPrefix() {
    const projId = (typeof activeTenantConfig !== 'undefined' && activeTenantConfig.projectId) ? activeTenantConfig.projectId : 'default';
    return `gertie_${projId}_web_`;
}

function initDailyWebCounters() {
    try {
        const prefix = getWebCounterPrefix();
        const todayStr = new Date().toLocaleDateString('sv');
        const savedDate = localStorage.getItem(prefix + 'counters_date') || '';
        if (savedDate !== todayStr) {
            webReadsCount = 0;
            webWritesCount = 0;
            localStorage.setItem(prefix + 'counters_date', todayStr);
            localStorage.setItem(prefix + 'reads_count', '0');
            localStorage.setItem(prefix + 'writes_count', '0');
        } else {
            webReadsCount = parseInt(localStorage.getItem(prefix + 'reads_count') || '0', 10) || 0;
            webWritesCount = parseInt(localStorage.getItem(prefix + 'writes_count') || '0', 10) || 0;
        }
    } catch (e) {}
}
initDailyWebCounters();

function saveWebCountersToStorage() {
    try {
        const prefix = getWebCounterPrefix();
        localStorage.setItem(prefix + 'counters_date', new Date().toLocaleDateString('sv'));
        localStorage.setItem(prefix + 'reads_count', String(webReadsCount));
        localStorage.setItem(prefix + 'writes_count', String(webWritesCount));
    } catch (e) {}
}

function trackWebRead(count = 1) {
    if (!count || count <= 0) return;
    initDailyWebCounters();
    webReadsCount += count;
    saveWebCountersToStorage();
    syncWebDeviceStats();
}

function trackWebWrite(count = 1) {
    if (!count || count <= 0) return;
    initDailyWebCounters();
    webWritesCount += count;
    saveWebCountersToStorage();
    syncWebDeviceStats();
}

function processWebSnapshotReads(snap) {
    if (!snap || (snap.metadata && snap.metadata.fromCache)) return;
    const changes = typeof snap.docChanges === 'function' ? snap.docChanges() : [];
    const count = changes.filter(c => c.type !== 'removed').length;
    if (count > 0) trackWebRead(count);
}

function processWebQueryGetReads(snap) {
    if (!snap || (snap.metadata && snap.metadata.fromCache)) return;
    trackWebRead(Math.max(1, snap.size || 0));
}

function processWebDocRead(doc) {
    if (!doc || (doc.metadata && doc.metadata.fromCache)) return;
    trackWebRead(1);
}

function syncWebDeviceStats(force = false) {
    const now = Date.now();
    if (!force && webReadsCount === lastSyncedWebReads && webWritesCount === lastSyncedWebWrites) return;
    if (!force && now - lastWebStatsSync < 180000) return;

    const edId = activeEditionId || (allEditions[0] && allEditions[0].id);
    if (!edId || !currentUser || !currentUser.approved) return;

    lastWebStatsSync = now;
    lastSyncedWebReads = webReadsCount;
    lastSyncedWebWrites = webWritesCount;

    const deviceId = "web_" + (currentUser.id || "guest").slice(0, 12);
    const name = currentUser.name || "Web Browser";
    const role = currentUser.role || "";
    const deviceName = role ? `${name} (${role} - Web)` : `${name} (Web)`;

    db.collection("editions").doc(edId)
      .collection("deviceStats").doc(deviceId).set({
          id: deviceId,
          deviceName: deviceName,
          readsCount: webReadsCount,
          writesCount: webWritesCount,
          lastUpdatedTimestamp: now
      }).catch(() => {});
}

function getLswFirstDayJs(year) {
    const a = year % 19;
    const b = Math.floor(year / 100);
    const c = year % 100;
    const d = Math.floor(b / 4);
    const e = b % 4;
    const f = Math.floor((b + 8) / 25);
    const g = Math.floor((b - f + 1) / 3);
    const h = (19 * a + b - d - g + 15) % 30;
    const i = Math.floor(c / 4);
    const k = c % 4;
    const l = (32 + 2 * e + 2 * i - h - k) % 7;
    const m = Math.floor((a + 11 * h + 22 * l) / 451);
    const month = Math.floor((h + l - 7 * m + 114) / 31);
    const day = ((h + l - 7 * m + 114) % 31) + 1;

    const easter = new Date(year, month - 1, day);
    easter.setDate(easter.getDate() + 48);
    return easter;
}

function parseBirthDateJs(rawStr) {
    if (!rawStr || !rawStr.trim()) return null;
    const clean = rawStr.trim().replace(/['"]/g, '');
    if (!clean) return null;

    // 1. Excel serienummer (30000..60000)
    const asInt = parseInt(clean);
    if (!isNaN(asInt) && asInt >= 30000 && asInt <= 60000) {
        const excelEpoch = new Date(1899, 11, 30);
        excelEpoch.setDate(excelEpoch.getDate() + asInt);
        return {
            day: excelEpoch.getDate(),
            month: excelEpoch.getMonth() + 1,
            year: excelEpoch.getFullYear()
        };
    }

    // 2. YYYY-MM-DD of YYYY/MM/DD
    const yyyyMmDd = clean.match(/^(\d{4})[-/. ](\d{1,2})[-/. ](\d{1,2})$/);
    if (yyyyMmDd) {
        return {
            year: parseInt(yyyyMmDd[1]),
            month: parseInt(yyyyMmDd[2]),
            day: parseInt(yyyyMmDd[3])
        };
    }

    // 3. DD-MM-YYYY of DD/MM/YYYY
    const ddMmYyyy = clean.match(/^(\d{1,2})[-/. ](\d{1,2})[-/. ](\d{4})$/);
    if (ddMmYyyy) {
        return {
            day: parseInt(ddMmYyyy[1]),
            month: parseInt(ddMmYyyy[2]),
            year: parseInt(ddMmYyyy[3])
        };
    }

    // 4. DD-MM-YY of DD/MM/YY
    const ddMmYy = clean.match(/^(\d{1,2})[-/. ](\d{1,2})[-/. ](\d{2})$/);
    if (ddMmYy) {
        const y = parseInt(ddMmYy[3]);
        const fullYear = y <= 30 ? 2000 + y : 1900 + y;
        return {
            day: parseInt(ddMmYy[1]),
            month: parseInt(ddMmYy[2]),
            year: fullYear
        };
    }

    // 5. 8-cijferige datums zonder scheidingsteken (20120523 of 23052012)
    if (clean.length === 8 && /^\d+$/.test(clean)) {
        const first4 = parseInt(clean.substring(0, 4));
        const last4 = parseInt(clean.substring(4, 8));
        if (first4 >= 1990 && first4 <= 2030) {
            return {
                year: parseInt(clean.substring(0, 4)),
                month: parseInt(clean.substring(4, 6)),
                day: parseInt(clean.substring(6, 8))
            };
        } else if (last4 >= 1990 && last4 <= 2030) {
            return {
                day: parseInt(clean.substring(0, 2)),
                month: parseInt(clean.substring(2, 4)),
                year: parseInt(clean.substring(4, 8))
            };
        }
    }

    return null;
}

function getAgeOnDateJs(birthStr, targetDate) {
    const bDate = parseBirthDateJs(birthStr);
    if (!bDate) return null;
    let age = targetDate.getFullYear() - bDate.year;
    const targetMonth = targetDate.getMonth() + 1;
    const targetDay = targetDate.getDate();

    if (targetMonth < bDate.month || (targetMonth === bDate.month && targetDay < bDate.day)) {
        age--;
    }
    return age;
}

function checkLswWarnings(patrol) {
    const warnings = [];
    if (!patrol) return warnings;
    const members = patrol.members || [];
    const count = members.length > 0 ? members.length : (patrol.membersCount || 0);

    if (count < 5) {
        warnings.push(`Ploeg telt te weinig leden (${count} personen, minimaal 5 vereist voor LSW).`);
    } else if (count > 7) {
        warnings.push(`Ploeg telt te veel leden (${count} personen, maximaal 7 toegestaan voor LSW).`);
    }

    if (members.length > 0) {
        const activeEd = (allEditions || []).find(e => e.id === activeEditionId) || (allEditions || [])[0];
        const campYear = activeEd ? (parseInt(activeEd.year) || 2027) : 2027;
        const lswStart = getLswFirstDayJs(campYear);

        const monthNames = ["januari", "februari", "maart", "april", "mei", "juni", "juli", "augustus", "september", "oktober", "november", "december"];
        const lswDateStr = `${lswStart.getDate()} ${monthNames[lswStart.getMonth()]} ${lswStart.getFullYear()}`;

        let fifteenYearOldsCount = 0;

        members.forEach(m => {
            const age = getAgeOnDateJs(m.birthDate, lswStart);
            if (age !== null) {
                const name = m.fullName || `${m.firstName || ''} ${m.lastName || ''}`.trim() || 'Scout';
                if (age < 11) {
                    warnings.push(`${name} is te jong (${age} jaar op LSW ${lswDateStr}, minimaal 11 jaar vereist).`);
                } else if (age > 15) {
                    warnings.push(`${name} is te oud (${age} jaar op LSW ${lswDateStr}, maximaal 15 jaar toegestaan).`);
                } else if (age === 15) {
                    fifteenYearOldsCount++;
                }
            }
        });

        if (count === 5 && fifteenYearOldsCount > 2) {
            warnings.push(`Ploeg van 5 personen heeft ${fifteenYearOldsCount} leden van 15 jaar (maximaal 2 toegestaan voor LSW).`);
        } else if ((count === 6 || count === 7) && fifteenYearOldsCount > 3) {
            warnings.push(`Ploeg van ${count} personen heeft ${fifteenYearOldsCount} leden van 15 jaar (maximaal 3 toegestaan voor LSW).`);
        }
    }
    return warnings;
}

function calculateProgramDiffMinutes(dateStr, timeStr, now) {
    if (!timeStr) return null;
    const timeMatch = timeStr.trim().match(/(\d{1,2}):(\d{2})/);
    if (!timeMatch) return null;
    const hour = parseInt(timeMatch[1]);
    const min = parseInt(timeMatch[2]);

    let targetDate = new Date(now.getFullYear(), now.getMonth(), now.getDate(), hour, min, 0, 0);

    if (dateStr && dateStr.trim() !== "") {
        const cleanDate = dateStr.trim();
        const yyyymmdd = cleanDate.match(/^(\d{4})[-/.](\d{1,2})[-/.](\d{1,2})/);
        if (yyyymmdd) {
            targetDate = new Date(parseInt(yyyymmdd[1]), parseInt(yyyymmdd[2])-1, parseInt(yyyymmdd[3]), hour, min, 0, 0);
        } else {
            const ddmmyyyy = cleanDate.match(/^(\d{1,2})[-/.](\d{1,2})[-/.](\d{4})/);
            if (ddmmyyyy) {
                targetDate = new Date(parseInt(ddmmyyyy[3]), parseInt(ddmmyyyy[2])-1, parseInt(ddmmyyyy[1]), hour, min, 0, 0);
            } else {
                return null;
            }
        }
    }

    const diffMs = targetDate.getTime() - now.getTime();
    return diffMs / (1000 * 60);
}

function isProgramActiveNow(prog) {
    if (!prog || !prog.startTime) return false;
    const now = new Date();
    const diffMin = calculateProgramDiffMinutes(prog.date, prog.startTime, now);
    if (diffMin === null) return false;

    let durationMin = 60;
    if (prog.endTime) {
        const endDiff = calculateProgramDiffMinutes(prog.date, prog.endTime, now);
        if (endDiff !== null && endDiff < diffMin) {
            durationMin = diffMin - endDiff;
        }
    }
    return diffMin <= 0 && diffMin >= -durationMin;
}

function checkNotifications() {
    if (!currentUser || !programs || !programs.length) return;
    const userRole = currentUser.role || "";
    const now = new Date();

    programs.forEach(prog => {
        let isRequired = false;
        if (!prog.requiredTeams || prog.requiredTeams.length === 0) {
            isRequired = true;
        } else {
            isRequired = prog.requiredTeams.some(t => {
                const team = (t || "").toLowerCase();
                const r = userRole.toLowerCase();
                if (r.includes(team) || team.includes(r)) return true;
                if (team === "ot" && r.includes("organisatie")) return true;
                if (team.includes("organisatie") && r.includes("ot")) return true;
                return false;
            });
        }

        if (isRequired && prog.startTime) {
            const diffMin = calculateProgramDiffMinutes(prog.date, prog.startTime, now);
            if (diffMin !== null && diffMin >= 0 && diffMin <= 15 && !notifiedProgramIds.includes(prog.id)) {
                notifiedProgramIds.push(prog.id);
                latestReminder = { title: prog.title, start: prog.startTime, loc: prog.location, min: Math.round(diffMin) };

                if ("Notification" in window && Notification.permission === "granted") {
                    try {
                        new Notification("⏰ Draaiboek Herinnering", {
                            body: `${prog.title} begint om ${prog.startTime}${prog.location ? ' bij ' + prog.location : ''}!`,
                            icon: '/favicon.ico'
                        });
                    } catch(e){}
                }
                render();
            }
        }
    });
}

function startNotificationChecker() {
    if (notifInterval) clearInterval(notifInterval);
    checkNotifications();
    notifInterval = setInterval(checkNotifications, 30000);
}

function getUserPermission() {
    if (!currentUser || !currentUser.approved) return null;
    if (currentUser.isAdmin) return { canViewProgram: true, canViewPatrols: true, canViewScoutDetailsAndAllergies: true, canViewMedicalNotes: true, canViewJury: true, canViewAdmin: true };

    const p = rolePermissions.find(r => (r.roleName || '').trim().toLowerCase() === (currentUser.role || '').trim().toLowerCase());
    if (p) {
        return {
            canViewProgram: !!p.canViewProgram,
            canViewPatrols: !!p.canViewPatrols,
            canViewJury: !!p.canViewJury,
            canViewScoutDetailsAndAllergies: !!p.canViewScoutDetailsAndAllergies,
            canViewMedicalNotes: !!p.canViewMedicalNotes,
            canViewAdmin: !!p.canViewAdmin
        };
    }

    const r = (currentUser.role || '').toLowerCase();
    const isKook = r.includes("kook");
    const isSubkamp = r.includes("subkamp");
    const isOrganisatie = r.includes("organisatie");
    const isJury = r.includes("jury");

    return {
        canViewProgram: true,
        canViewPatrols: isKook || isSubkamp || isOrganisatie || isJury,
        canViewJury: isOrganisatie || isJury,
        canViewScoutDetailsAndAllergies: isKook || isSubkamp || isOrganisatie,
        canViewMedicalNotes: isSubkamp || isOrganisatie,
        canViewAdmin: isOrganisatie
    };
}

function mapAuthErrorWeb(err) {
    const code = err && err.code ? err.code : '';
    if (code === 'auth/invalid-credential' || code === 'auth/wrong-password' || code === 'auth/invalid-login-credentials') {
        return 'E-mailadres of wachtwoord is onjuist.';
    }
    if (code === 'auth/user-not-found') return 'Geen account gevonden voor dit e-mailadres.';
    if (code === 'auth/email-already-in-use') return 'Er bestaat al een account met dit e-mailadres.';
    if (code === 'auth/invalid-email') return 'Ongeldig e-mailadres.';
    if (code === 'auth/weak-password') return 'Wachtwoord moet minimaal 6 tekens bevatten.';
    if (code === 'auth/too-many-requests') return 'Te veel pogingen. Probeer het later opnieuw.';
    return (err && err.message) || 'Authenticatie mislukt.';
}

function classifyScoutNotesJs(rawDiet, rawMedical, rawSpecial) {
    const dietKeywords = ["dieet", "allergie", "allergisch", "lactose", "intolerant", "gluten", "glutenvrij", "pinda", "noten", "varkensvlees", "halal", "vegetarisch", "vega", "vegan", "melk", "vis", "soja", "suiker", "diabeet"];
    const medicalKeywords = ["medicijn", "medicatie", "pil", "pillen", "adhd", "add", "astma", "puffer", "migraine", "epilepsie", "bril", "opgehaald", "bedplassen", "slaapwandelen", "autisme"];

    const combined = [rawDiet, rawMedical, rawSpecial].filter(Boolean).join(" ");
    const parts = combined.split(/[,;\n]+/).map(s => s.trim()).filter(Boolean);

    const diets = [];
    const medicals = [];

    parts.forEach(part => {
        const lower = part.toLowerCase();
        const isDiet = dietKeywords.some(k => lower.includes(k));
        const isMed = medicalKeywords.some(k => lower.includes(k));

        if (isDiet && !isMed) diets.push(part);
        else if (isMed && !isDiet) medicals.push(part);
        else {
            if (rawDiet && rawDiet.includes(part)) diets.push(part);
            else if (rawMedical && rawMedical.includes(part)) medicals.push(part);
            else diets.push(part);
        }
    });

    return {
        dietNotes: [...new Set(diets)].join(", "),
        medicalNotes: [...new Set(medicals)].join(", ")
    };
}
