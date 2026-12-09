// UI Views & Rendering Sub-functions

function renderTopNav() {
    const nav = document.getElementById('topNav');
    const perms = getUserPermission();
    if (!perms || !currentUser) {
        nav.style.display = 'none';
        return;
    }

    nav.style.display = 'flex';
    let html = '';

    if (perms.canViewJury) {
        html += `<div class="nav-item ${currentTab==='scoring'?'active':''}" onclick="switchTab('scoring')"><span class="material-icons">how_to_vote</span><span>Scoren</span></div>`;
        html += `<div class="nav-item ${currentTab==='leaderboard'?'active':''}" onclick="switchTab('leaderboard')"><span class="material-icons">emoji_events</span><span>Klassement</span></div>`;
        html += `<div class="nav-item ${currentTab==='key'?'active':''}" onclick="switchTab('key')"><span class="material-icons">vpn_key</span><span>Sleutel</span></div>`;
    }
    if (perms.canViewProgram) {
        html += `<div class="nav-item ${currentTab==='program'?'active':''}" onclick="switchTab('program')"><span class="material-icons">view_agenda</span><span>Draaiboek</span></div>`;
    }
    if (perms.canViewPatrols) {
        html += `<div class="nav-item ${currentTab==='patrols'?'active':''}" onclick="switchTab('patrols')"><span class="material-icons">groups</span><span>PaRoBa's</span></div>`;
    }
    if (perms.canViewScoutDetailsAndAllergies || (currentUser.role || '').toLowerCase().includes("kook")) {
        html += `<div class="nav-item ${currentTab==='kitchen'?'active':''}" onclick="switchTab('kitchen')"><span class="material-icons">soup_kitchen</span><span>Kookstaf</span></div>`;
    }
    if (perms.canViewAdmin) {
        html += `<div class="nav-item ${currentTab==='admin'?'active':''}" onclick="switchTab('admin')"><span class="material-icons">admin_panel_settings</span><span>Beheer</span></div>`;
    }
    nav.innerHTML = html;
}

function renderScoring(wrapper) {
    const currentAspects = getActiveAspects();
    const currentPatrols = getActivePatrols();
    const moments = [...new Set(currentAspects.map(a => (a.juryMoment || "Algemeen").trim()))].sort();
    const perms = getUserPermission();
    if(!perms || !perms.canViewJury) { wrapper.innerHTML += `<div class="card">Geen toegang tot scoren.</div>`; return; }

    if (selectedMoment) {
        const momentAspects = currentAspects.filter(a => (a.juryMoment || "Algemeen").trim() === selectedMoment);

        const sortedPatrols = [...currentPatrols].sort((a, b) => {
            const numA = (a.number || "").replace(/\D/g, "");
            const numB = (b.number || "").replace(/\D/g, "");
            const valA = numA ? parseInt(numA, 10) : Infinity;
            const valB = numB ? parseInt(numB, 10) : Infinity;
            if (valA !== valB) return valA - valB;
            return (a.name || "").trim().toLowerCase().localeCompare((b.name || "").trim().toLowerCase());
        });

        const uncompleted = [];
        const completed = [];

        sortedPatrols.forEach(p => {
            const openCount = momentAspects.filter(a => !getScoreForWeb(p.id, a.id)).length;
            if (openCount > 0 || momentAspects.length === 0) uncompleted.push({ p, openCount });
            else completed.push({ p, openCount });
        });

        if (!selectedPatrolIdWeb || !currentPatrols.some(p => p.id === selectedPatrolIdWeb)) {
            if (uncompleted.length > 0) selectedPatrolIdWeb = uncompleted[0].p.id;
            else if (completed.length > 0) selectedPatrolIdWeb = completed[0].p.id;
        }

        let patrolChipsHtml = `<div class="chip-group" style="margin-bottom:12px;">`;
        sortedPatrols.forEach(p => {
            const hasOpen = momentAspects.some(a => !getScoreForWeb(p.id, a.id));
            const isSel = p.id === selectedPatrolIdWeb;
            patrolChipsHtml += `<button class="chip ${isSel ? 'active' : ''}" onclick="selectPatrol('${escapeJsString(p.id)}', '${escapeJsString(selectedMoment)}')">#${escapeHtml(p.number || '')} ${escapeHtml(p.name)} ${hasOpen ? '⏳' : '✓'}</button>`;
        });
        patrolChipsHtml += `</div>`;

        let optionsHtml = '';
        if (uncompleted.length > 0) {
            optionsHtml += `<optgroup label="⏳ Openstaand (${uncompleted.length})">`;
            uncompleted.forEach(item => {
                const sel = item.p.id === selectedPatrolIdWeb ? 'selected' : '';
                optionsHtml += `<option value="${escapeHtml(item.p.id)}" ${sel}>#${escapeHtml(item.p.number || '')} ${escapeHtml(item.p.name)} (${item.openCount} open)</option>`;
            });
            optionsHtml += `</optgroup>`;
        }
        if (completed.length > 0) {
            optionsHtml += `<optgroup label="✓ Compleet (${completed.length})">`;
            completed.forEach(item => {
                const sel = item.p.id === selectedPatrolIdWeb ? 'selected' : '';
                optionsHtml += `<option value="${escapeHtml(item.p.id)}" ${sel}>#${escapeHtml(item.p.number || '')} ${escapeHtml(item.p.name)} (✓)</option>`;
            });
            optionsHtml += `</optgroup>`;
        }

        wrapper.innerHTML += `
            <button class="btn-outlined" style="margin-bottom:14px;" onclick="selectedMoment=null; render();">
                <span class="material-icons">arrow_back</span> Kies ander jurymoment
            </button>
            <h3 style="margin: 0 0 12px 0;">Jurymoment: ${escapeHtml(selectedMoment)}</h3>

            ${patrolChipsHtml}

            <select id="patrolSelect" class="select-input" onchange="selectPatrol(this.value, '${escapeJsString(selectedMoment)}')">
                ${optionsHtml}
            </select>

            <div id="scoringAspectsList"></div>

            <div class="sticky-save-bar">
                <button class="btn-primary btn-success" onclick="saveAllScoresInMoment()">
                    <span class="material-icons">check_circle</span> Alles Opslaan
                </button>
            </div>
        `;
        setTimeout(() => renderScoringDetail(selectedMoment), 0);
        return;
    }

    let totalAspectsAllMoments = currentAspects.length * currentPatrols.length;
    let totalCompletedAll = 0;
    currentAspects.forEach(a => {
        currentPatrols.forEach(p => {
            if (scores.some(s => s.patrolId === p.id && s.aspectId === a.id)) {
                totalCompletedAll++;
            }
        });
    });
    const overallPct = totalAspectsAllMoments > 0 ? Math.round((totalCompletedAll / totalAspectsAllMoments) * 100) : 0;

    let html = `
        <div class="hero-card">
            <div style="font-size:12px; opacity:0.85; font-weight:700; text-transform:uppercase; letter-spacing:0.5px;">Scoren & Beoordelen</div>
            <h2 style="margin:4px 0 6px 0; font-size:22px;">Ingelogd als: ${escapeHtml(currentUser.name)} (${escapeHtml(currentUser.role)})</h2>
            <div style="font-size:13px; opacity:0.9; margin-bottom:10px;">Voortgang totaal: ${totalCompletedAll} van ${totalAspectsAllMoments} beoordelingen (${overallPct}%)</div>
            <div style="background:rgba(255,255,255,0.25); height:6px; border-radius:3px; width:100%; overflow:hidden;">
                <div style="background:#FFFFFF; height:100%; width:${overallPct}%;"></div>
            </div>
        </div>

        <h3 style="margin:0 0 12px 0;">Selecteer Jurymoment</h3>
        <div class="card-grid">
    `;

    moments.forEach((mom, idx) => {
        const momAspects = currentAspects.filter(a => (a.juryMoment || "Algemeen").trim() === mom);
        const color = getRainbowColor(idx, moments.length);

        let openCount = 0;
        momAspects.forEach(a => {
            currentPatrols.forEach(p => {
                if (!scores.some(s => s.patrolId === p.id && s.aspectId === a.id)) {
                    openCount++;
                }
            });
        });
        const totalRequired = momAspects.length * currentPatrols.length;
        const scoredCount = totalRequired - openCount;
        const pct = totalRequired > 0 ? Math.round((scoredCount / totalRequired) * 100) : 0;
        const isComplete = openCount === 0 && totalRequired > 0;

        html += `
            <div class="rainbow-card" onclick="selectMoment('${escapeJsString(mom)}')">
                <div class="rainbow-strip" style="background:${color};"></div>
                <div style="flex:1;">
                    <div style="font-weight:bold; font-size:16px;">${escapeHtml(mom)}</div>
                    <div style="font-size:12px; color:var(--gp-muted); margin-top:2px;">${momAspects.length} onderdelen • ${scoredCount}/${totalRequired} (${pct}%)</div>
                    <div style="background:var(--gp-surface-2); height:4px; border-radius:2px; margin-top:6px; width:100%; overflow:hidden;">
                        <div style="background:${color}; height:100%; width:${pct}%;"></div>
                    </div>
                </div>
                <span class="badge ${isComplete ? 'badge-brand' : 'badge-amber'}" style="margin-left:12px;">
                    ${isComplete ? '🟢 Compleet' : openCount + ' open'}
                </span>
            </div>
        `;
    });
    html += `</div>`;
    wrapper.innerHTML += html;
}

function renderScoringDetail(mom) {
    const currentAspects = getActiveAspects();
    const currentPatrols = getActivePatrols();
    const patrolId = selectedPatrolIdWeb || document.getElementById('patrolSelect')?.value || (currentPatrols[0] && currentPatrols[0].id);
    if (!patrolId) return;
    const listDiv = document.getElementById('scoringAspectsList');
    if (!listDiv) return;

    const momAspects = currentAspects.filter(a => (a.juryMoment || "Algemeen").trim() === mom);

    let html = '';
    momAspects.forEach(aspect => {
        const existing = getScoreForWeb(patrolId, aspect.id);
        const pts = existing ? existing.points : 0;
        const notes = existing ? existing.notes : '';

        html += `
            <div class="card" style="margin-bottom:12px;">
                <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:10px;">
                    <div>
                        <span class="badge badge-brand" style="margin-bottom:4px;">${escapeHtml(aspect.category || 'Algemeen')}</span>
                        <div style="font-weight:700; font-size:16px;">${escapeHtml(aspect.name)}</div>
                    </div>
                    <div style="text-align:right;">
                        <span style="font-size:12px; color:var(--gp-muted);">Max ${escapeHtml(aspect.maxPoints)} pt</span>
                    </div>
                </div>

                <div class="preset-group">
                    <button class="btn-preset" onclick="setAspectPreset('${escapeJsString(aspect.id)}', 0, ${aspect.maxPoints})">0</button>
                    <button class="btn-preset" onclick="setAspectPreset('${escapeJsString(aspect.id)}', 25, ${aspect.maxPoints})">25%</button>
                    <button class="btn-preset" onclick="setAspectPreset('${escapeJsString(aspect.id)}', 50, ${aspect.maxPoints})">50%</button>
                    <button class="btn-preset" onclick="setAspectPreset('${escapeJsString(aspect.id)}', 75, ${aspect.maxPoints})">75%</button>
                    <button class="btn-preset" onclick="setAspectPreset('${escapeJsString(aspect.id)}', 100, ${aspect.maxPoints})">Max</button>
                </div>

                <div class="stepper-container">
                    <button class="btn-step" onclick="adjustAspectValue('${escapeJsString(aspect.id)}', -1, ${aspect.maxPoints})">−</button>
                    <input type="range" id="pts_${escapeHtml(aspect.id)}" min="0" max="${escapeHtml(aspect.maxPoints)}" value="${escapeHtml(pts)}" oninput="updateAspectValue('${escapeJsString(aspect.id)}', this.value)">
                    <button class="btn-step" onclick="adjustAspectValue('${escapeJsString(aspect.id)}', 1, ${aspect.maxPoints})">+</button>
                    <div style="min-width:44px; text-align:right;">
                        <b id="val_${escapeHtml(aspect.id)}" class="score-val" style="font-size:22px; color:var(--gp-brand); font-weight:800;">${escapeHtml(pts)}</b>
                        <span style="font-size:11px; color:var(--gp-muted);">/${escapeHtml(aspect.maxPoints)}</span>
                    </div>
                </div>

                <input id="notes_${escapeHtml(aspect.id)}" type="text" placeholder="Opmerking / Feedback..." value="${escapeHtml(notes)}" class="text-input" style="margin:0; font-size:13px;">
            </div>
        `;
    });
    listDiv.innerHTML = html;
}

function renderLeaderboard(wrapper) {
    const perms = getUserPermission();
    if(!perms || !perms.canViewJury) { wrapper.innerHTML += `<div class="card">Geen toegang tot klassement.</div>`; return; }

    const currentPatrols = getActivePatrols();
    const activeEd = allEditions.find(e => e.id === activeEditionId);
    const isVisible = activeEd ? (activeEd.isLeaderboardVisible === true) : false;
    const isAdmin = currentUser && currentUser.isAdmin;

    if (!isAdmin && !isVisible) {
        wrapper.innerHTML += `
            <div class="card" style="text-align:center; padding:40px 20px;">
                <span class="material-icons" style="font-size:64px; color:var(--gp-brand);">emoji_events</span>
                <h2 style="margin:12px 0 8px 0;">🏆 Het Klassement is Tijdelijk Verborgen</h2>
                <p style="color:var(--gp-muted); font-size:14px; max-width:400px; margin:0 auto;">Het OrganisatieTeam maakt de uitslag later bekend tijdens de officiële prijsuitreiking van het kamp!</p>
            </div>
        `;
        return;
    }

    const ranked = currentPatrols.map(p => {
        const total = getPatrolScoreTotal(p);
        return { patrol: p, points: total };
    }).sort((a,b) => b.points - a.points);

    let html = `
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px; margin-bottom:16px;">
            <div>
                <h2 style="margin:0;">🏆 Totaalklassement</h2>
                <div style="font-size:12px; color:var(--gp-muted); margin-top:2px;">
                    Laatste herberekening: ${calculatedSummary.timestamp ? new Date(calculatedSummary.timestamp).toLocaleString('nl-NL') : 'Nog niet berekend'}
                </div>
            </div>
            <div style="display:flex; gap:8px;">
                <button class="btn-outlined btn-brand-outlined" onclick="recalculateTotalScores()">
                    <span class="material-icons" style="font-size:16px;">refresh</span> Herberekenen
                </button>
                ${isAdmin ? `
                    <button class="chip ${isVisible ? 'active' : ''}" onclick="toggleLeaderboardWeb(!${isVisible})">
                        ${isVisible ? '👁 Zichtbaar voor jury' : '🔒 Afgeschermd'}
                    </button>
                ` : ''}
            </div>
        </div>
    `;

    if (ranked.length >= 3) {
        html += `
            <div class="podium">
                <div class="podium-step podium-2">
                    <div style="font-size:18px; font-weight:800;">2e</div>
                    <div style="font-size:13px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">${escapeHtml(ranked[1].patrol.name)}</div>
                    <div style="font-size:15px; font-weight:800; margin-top:4px;">${escapeHtml(ranked[1].points)} pt</div>
                </div>
                <div class="podium-step podium-1">
                    <div style="font-size:22px; font-weight:800;">🥇 1e</div>
                    <div style="font-size:14px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">${escapeHtml(ranked[0].patrol.name)}</div>
                    <div style="font-size:17px; font-weight:800; margin-top:4px;">${escapeHtml(ranked[0].points)} pt</div>
                </div>
                <div class="podium-step podium-3">
                    <div style="font-size:16px; font-weight:800;">3e</div>
                    <div style="font-size:12px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">${escapeHtml(ranked[2].patrol.name)}</div>
                    <div style="font-size:14px; font-weight:800; margin-top:4px;">${escapeHtml(ranked[2].points)} pt</div>
                </div>
            </div>
        `;
    }

    html += `<div class="card-grid">`;
    const categories = [...new Set(aspects.map(a => a.category).filter(Boolean))];
    const weights = getCompleteCategoryWeights();

    ranked.forEach((item, idx) => {
        let categoriesHtml = ``;
        categories.forEach(cat => {
            const catAspects = aspects.filter(a => (a.category || "").toLowerCase() === cat.toLowerCase());
            const catTotalCount = catAspects.length;

            const catScoredCount = catAspects.filter(a => {
                const s = getScoreForWeb(item.patrol.id, a.id);
                return s && s.points !== undefined;
            }).length;

            const catRawEarned = catAspects.reduce((sum, a) => {
                const s = getScoreForWeb(item.patrol.id, a.id);
                return sum + (s ? (s.points || 0) : 0);
            }, 0);
            const catRawMax = catAspects.reduce((sum, a) => sum + (a.maxPoints || 0), 0);

            const wObj = weights.find(w => w.categoryName.toLowerCase() === cat.toLowerCase());
            const catPercentage = wObj ? wObj.percentage : 10;
            const catWeightedMax = (catPercentage / 100.0) * 1337.0;
            const catWeightedEarned = catRawMax > 0 ? (catRawEarned / catRawMax) * catWeightedMax : 0;
            const catFraction = catRawMax > 0 ? Math.min(1, catRawEarned / catRawMax) : 0;

            categoriesHtml += `
                <div class="sub-box" style="padding:8px 12px; border-radius:8px; margin-top:6px; border:none;">
                    <div style="display:flex; justify-content:space-between; align-items:center;">
                        <div>
                            <b style="font-size:13px;">${escapeHtml(cat)}</b>
                            <span style="font-size:11px; color:var(--gp-muted); margin-left:4px;">(${catScoredCount}/${catTotalCount})</span>
                        </div>
                        <b style="font-size:13px; color:var(--gp-brand-text);">${catWeightedEarned.toFixed(1)} / ${catWeightedMax.toFixed(1)} pt (${Math.round(catFraction * 100)}%)</b>
                    </div>
                    <div style="background:var(--gp-border); height:4px; border-radius:2px; margin-top:4px; width:100%; overflow:hidden;">
                        <div style="background:var(--gp-brand); height:100%; width:${catFraction * 100}%;"></div>
                    </div>
                </div>
            `;
        });

        const toggleId = "details_" + item.patrol.id;

        html += `
            <div class="card card-clickable" onclick="document.getElementById('${toggleId}').style.display = document.getElementById('${toggleId}').style.display === 'none' ? 'block' : 'none'">
                <div style="display:flex; justify-content:space-between; align-items:center;">
                    <div>
                        <b style="font-size:16px;">#${idx + 1} ${escapeHtml(item.patrol.name)}</b>
                        <div style="font-size:12px; color:var(--gp-muted); margin-top:2px;">${escapeHtml(item.patrol.scoutingGroup || '')}</div>
                    </div>
                    <div style="text-align:right;">
                        <b style="font-size:20px; color:var(--gp-brand-text); font-weight:800;">${escapeHtml(item.points)} pt</b>
                        <div style="font-size:11px; color:var(--gp-muted); margin-top:2px;">Details ▼</div>
                    </div>
                </div>
                <div id="${toggleId}" style="display:none; margin-top:12px; border-top:1px solid var(--gp-border); padding-top:8px;">
                    <div style="font-size:12px; font-weight:bold; color:var(--gp-brand-text); margin-bottom:6px;">Subscores per Categorie:</div>
                    ${categoriesHtml}
                </div>
            </div>
        `;
    });
    html += `</div>`;
    wrapper.innerHTML += html;
}

function renderKey(wrapper) {
    const perms = getUserPermission();
    if(!perms || !perms.canViewJury) { wrapper.innerHTML += `<div class="card">Geen toegang tot sleutel.</div>`; return; }

    const weights = getCompleteCategoryWeights();
    const isAdmin = !!(currentUser && currentUser.isAdmin);

    let totalRawPoints = 0;
    let totalPct = 0;

    const tableRowsHtml = weights.map(w => {
        const catName = w.categoryName;
        const catPct = isKeyEditing && draftWeights[catName] !== undefined ? parseFloat(draftWeights[catName]) : w.percentage;
        totalPct += catPct;

        const catAspects = aspects.filter(a => (a.category || "").toLowerCase() === catName.toLowerCase());
        const aspectMax = catAspects.reduce((sum, a) => sum + (a.maxPoints || 0), 0);
        const rawMax = aspectMax > 0 ? aspectMax : (DEFAULT_RAW_MAX_MAP[catName] || 100);
        totalRawPoints += rawMax;

        const maxInclSleutel = (catPct / 100.0) * 1337.0;
        const sleutelFactor = rawMax > 0 ? (maxInclSleutel / rawMax) : 0;

        return `
            <tr>
                <td style="text-align:left; font-weight:bold;">${escapeHtml(catName)}</td>
                <td>${rawMax}</td>
                <td style="color:var(--gp-blue-text); font-weight:600;">${sleutelFactor.toFixed(2)}</td>
                <td style="font-weight:bold;">${maxInclSleutel.toFixed(1)}</td>
                <td style="color:var(--gp-brand-text); font-weight:bold;">${catPct.toFixed(1)}%</td>
            </tr>
            ${isAdmin && isKeyEditing ? `
                <tr>
                    <td colspan="5" style="padding:4px 10px 12px 10px; border-bottom:1px solid var(--gp-border);">
                        <input type="range" min="0" max="50" step="0.5" value="${catPct}" style="width:100%;"
                            oninput="draftWeights[${JSON.stringify(catName).replace(/"/g, '&quot;')}] = parseFloat(this.value); render();">
                    </td>
                </tr>
            ` : ''}
        `;
    }).join('');

    const isTotalValid = Math.round(totalPct) === 100;

    let html = `
        <h2>🔑 Sleutel & Weging Template</h2>
        <p style="font-size:13px; margin-bottom:16px; color:var(--gp-muted);">Wegingspercentages per categorie over maximaal 1337 punten${isAdmin ? '' : ' (Alleen-lezen)'}</p>

        <div class="card card-green" style="margin-bottom:16px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px;">
            <div style="font-size:13px;">
                <b>Laatste herberekening:</b><br>${calculatedSummary.timestamp ? new Date(calculatedSummary.timestamp).toLocaleString('nl-NL') : 'Nog niet berekend'}
            </div>
            <div style="display:flex; gap:8px;">
                <button class="btn-primary" style="padding:8px 12px; width:auto;" onclick="recalculateTotalScores()">
                    <span class="material-icons" style="font-size:18px;">refresh</span> Herberekenen
                </button>
                ${isAdmin ? `
                    <button class="btn-outlined" style="padding:8px 12px;" onclick="toggleKeyEditing()">
                        <span class="material-icons" style="font-size:18px;">${isKeyEditing ? 'lock_open' : 'lock'}</span> ${isKeyEditing ? 'Vergrendelen' : 'Bewerken'}
                    </button>
                    <button class="btn-outlined" style="padding:8px 12px;" onclick="resetKeyWeightsToDefault()">
                        <span class="material-icons" style="font-size:18px;">restart_alt</span> Herstellen
                    </button>
                ` : ''}
            </div>
        </div>

        <div class="card" style="overflow-x:auto;">
            <h3 style="margin-top:0;">Sleutel Tabel (${weights.length} Categorieën)</h3>
            <table class="sleutel-table">
                <thead>
                    <tr>
                        <th style="text-align:left;">Onderdeel</th>
                        <th>Max Zonder</th>
                        <th>Sleutel</th>
                        <th>Max Incl</th>
                        <th>%Max</th>
                    </tr>
                </thead>
                <tbody>
                    ${tableRowsHtml}
                    <tr class="sleutel-totaal-row">
                        <td style="text-align:left;">Totaal</td>
                        <td>${totalRawPoints}</td>
                        <td>—</td>
                        <td style="color:var(--gp-brand-text);">1337</td>
                        <td style="color:${isTotalValid ? 'var(--gp-brand-text)' : 'var(--gp-red-text)'};">${totalPct.toFixed(0)}%</td>
                    </tr>
                </tbody>
            </table>
        </div>

        ${isAdmin && isKeyEditing ? `
            <button class="btn-primary btn-success" style="margin-top:16px;" onclick="saveKeyWeights()">
                <span class="material-icons">save</span> Opslaan & Herberekenen
            </button>
        ` : ''}
    `;
    wrapper.innerHTML += html;
}

function renderKitchen(wrapper) {
    const perms = getUserPermission();
    if(!perms.canViewScoutDetailsAndAllergies && !currentUser.role.toLowerCase().includes("kook")) { wrapper.innerHTML += `<div class="card">Geen toegang tot kookstaf overzicht.</div>`; return; }

    const activePatrolsList = getActivePatrols();
    let totalScouts = 0; let totalVegetarian = 0; let totalGluten = 0; let totalLactose = 0; let totalHalal = 0; let totalOtherAllergies = 0;
    const mealBoxMap = {};

    const subcampOptions = ['Alle', ...new Set(activePatrolsList.map(p => p.subcamp).filter(Boolean))];

    const filteredPatrols = sortPatrolsByNumber(activePatrolsList.filter(p => {
        const matchesSub = kitchenSubcampFilter === 'Alle' || p.subcamp === kitchenSubcampFilter;
        const matchesSearch = !kitchenSearchQuery || p.name.toLowerCase().includes(kitchenSearchQuery.toLowerCase()) || (p.number && p.number.includes(kitchenSearchQuery));
        const hasDiets = (p.members || []).some(m => (m.dietNotes && m.dietNotes.trim().length > 0) || (perms.canViewMedicalNotes && m.medicalNotes && m.medicalNotes.trim().length > 0));
        const matchesDiet = !kitchenOnlyDiets || hasDiets;
        return matchesSub && matchesSearch && matchesDiet;
    }));

    filteredPatrols.forEach(p => {
        const members = p.members || [];
        const scoutCount = (members.length || p.membersCount || 6);
        totalScouts += scoutCount;

        const boxName = (p.mealBox && p.mealBox.trim()) ? p.mealBox.trim() : "Onbekende Box";
        if (!mealBoxMap[boxName]) mealBoxMap[boxName] = { boxName: boxName, patrols: [], totalScouts: 0, vegetarian: 0, gluten: 0, lactose: 0, halal: 0, other: 0 };

        mealBoxMap[boxName].patrols.push(p);
        mealBoxMap[boxName].totalScouts += scoutCount;

        members.forEach(m => {
            const notes = ((m.dietNotes || "") + " " + (perms.canViewMedicalNotes ? (m.medicalNotes || "") : "")).toLowerCase();
            if (notes.length > 0) {
                if (notes.includes("vega") || notes.includes("vegetarisch")) { totalVegetarian++; mealBoxMap[boxName].vegetarian++; }
                if (notes.includes("gluten")) { totalGluten++; mealBoxMap[boxName].gluten++; }
                if (notes.includes("lactose") || notes.includes("melk")) { totalLactose++; mealBoxMap[boxName].lactose++; }
                if (notes.includes("halal") || notes.includes("varken")) { totalHalal++; mealBoxMap[boxName].halal++; }
                if (notes.includes("allergie") || notes.includes("noten") || notes.includes("pinda")) { totalOtherAllergies++; mealBoxMap[boxName].other++; }
            }
        });
    });

    const sortedBoxes = Object.values(mealBoxMap).sort((a,b) => a.boxName.localeCompare(b.boxName, undefined, {numeric: true}));

    let html = `
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px; margin-bottom:12px;">
            <h2 style="margin:0;">🍳 Kookstaf & Maaltijdvoorziening</h2>
            <button class="btn-outlined btn-brand-outlined" onclick="copyKitchenSummary()">
                <span class="material-icons" style="font-size:16px;">content_copy</span> Kopieer voor WhatsApp
            </button>
        </div>

        <input type="text" placeholder="🔍 Zoek op PaRoBa of nummer..." value="${escapeHtml(kitchenSearchQuery)}" class="text-input" style="margin-bottom:8px;" oninput="kitchenSearchQuery=this.value; render();">

        <div class="chip-group">
            ${subcampOptions.map(sc => `<button class="chip ${kitchenSubcampFilter===sc?'active':''}" onclick="kitchenSubcampFilter='${sc}'; render();">${escapeHtml(sc)}</button>`).join('')}
        </div>

        <div style="display:flex; align-items:center; gap:8px; margin-bottom:16px;">
            <input type="checkbox" id="dietOnlyCheck" ${kitchenOnlyDiets ? 'checked' : ''} onchange="kitchenOnlyDiets=this.checked; render();">
            <label for="dietOnlyCheck" style="font-size:13px; font-weight:600; cursor:pointer;">Alleen PaRoBa's met dieet/allergie tonen</label>
        </div>

        <!-- 4 KPI Summary Tiles -->
        <div style="display:grid; grid-template-columns: repeat(2, 1fr); gap:10px; margin-bottom:20px;">
            <div class="card stat-box" style="padding:12px; text-align:center;">
                <div style="font-size:24px; font-weight:800; color:var(--gp-blue-text);">${totalScouts}</div>
                <div style="font-size:11px; color:var(--gp-muted); font-weight:600; margin-top:2px;">👥 Totaal Scouts</div>
            </div>
            <div class="card stat-box" style="padding:12px; text-align:center;">
                <div style="font-size:24px; font-weight:800; color:var(--gp-brand-text);">${totalVegetarian}</div>
                <div style="font-size:11px; color:var(--gp-muted); font-weight:600; margin-top:2px;">🥗 Vegetarisch</div>
            </div>
            <div class="card stat-box" style="padding:12px; text-align:center;">
                <div style="font-size:24px; font-weight:800; color:var(--gp-amber-text);">${totalGluten}</div>
                <div style="font-size:11px; color:var(--gp-muted); font-weight:600; margin-top:2px;">🌾 Glutenvrij</div>
            </div>
            <div class="card stat-box" style="padding:12px; text-align:center;">
                <div style="font-size:24px; font-weight:800; color:var(--gp-red-text);">${totalOtherAllergies + totalLactose + totalHalal}</div>
                <div style="font-size:11px; color:var(--gp-muted); font-weight:600; margin-top:2px;">⚠️ Allergie / Overig</div>
            </div>
        </div>

        <h3 style="margin-bottom:12px;">📦 Maaltijdboxen (${sortedBoxes.length})</h3>
        <div class="card-grid" style="margin-bottom:24px;">
            ${sortedBoxes.map(box => `
                <div class="card" style="border-left: 5px solid var(--gp-brand);">
                    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
                        <b style="font-size:16px;">📦 Box ${escapeHtml(box.boxName)}</b>
                        <span class="badge badge-brand">👥 ${box.totalScouts} Scouts</span>
                    </div>
                    <div style="font-size:12px; color:var(--gp-muted); margin-bottom:8px;">
                        <b>PaRoBa('s):</b> ${sortPatrolsByNumber(box.patrols).map(p => `#${escapeHtml(p.number||'')} ${escapeHtml(p.name)}`).join(', ')}
                    </div>
                    ${(box.vegetarian || box.gluten || box.lactose || box.halal || box.other) ? `
                        <div style="display:flex; flex-wrap:wrap; gap:4px; margin-bottom:4px;">
                            ${box.vegetarian ? `<span class="badge badge-brand">🥗 ${box.vegetarian} Vega</span>` : ''}
                            ${box.gluten ? `<span class="badge badge-amber">🌾 ${box.gluten} Glutenvr.</span>` : ''}
                            ${box.lactose ? `<span class="badge badge-blue">🥛 ${box.lactose} Lactosevr.</span>` : ''}
                            ${box.halal ? `<span class="badge badge-red">🥩 ${box.halal} Halal</span>` : ''}
                            ${box.other ? `<span class="badge badge-red">⚠️ ${box.other} Allergie</span>` : ''}
                        </div>
                    ` : `<div style="font-size:12px; color:var(--gp-brand-text);">✓ Geen specifieke dieetwensen.</div>`}
                </div>
            `).join('')}
        </div>

        <h3 style="margin-bottom:12px;">👥 PaRoBa Dieet Details (${filteredPatrols.length})</h3>
        <div class="card-grid" style="margin-bottom:24px;">
            ${filteredPatrols.map(p => {
                const membersWithDiet = (p.members || []).filter(m => (m.dietNotes && m.dietNotes.trim().length > 0) || (perms.canViewMedicalNotes && m.medicalNotes && m.medicalNotes.trim().length > 0));
                return `
                    <div class="card">
                        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:6px;">
                            <b>#${escapeHtml(p.number||'')} ${escapeHtml(p.name)}</b>
                            <span class="badge badge-default">${escapeHtml(p.subcamp || 'Geen subkamp')}</span>
                        </div>
                        <div style="font-size:12px; color:var(--gp-muted); margin-bottom:8px;">📦 ${escapeHtml(p.mealBox || 'N.v.t.')} | ${escapeHtml(p.scoutingGroup || '')}</div>
                        ${membersWithDiet.length > 0 ? `
                            <div style="display:flex; flex-direction:column; gap:6px;">
                                ${membersWithDiet.map(m => `
                                    <div class="sub-box" style="padding:6px 10px; border-radius:8px; font-size:13px;">
                                        <b>${escapeHtml(m.firstName || '')} ${escapeHtml(m.preposition || '')} ${escapeHtml(m.lastName || '')}</b> <span style="font-size:11px; color:var(--gp-muted);">(${escapeHtml(m.role || 'Lid')})</span>
                                        ${m.dietNotes ? `<div style="color:var(--gp-amber-text); font-weight:bold; font-size:12px; margin-top:2px;">🥗 ${escapeHtml(m.dietNotes)}</div>` : ''}
                                        ${perms.canViewMedicalNotes && m.medicalNotes ? `<div style="color:var(--gp-red-text); font-size:12px; margin-top:2px;">💊 ${escapeHtml(m.medicalNotes)}</div>` : ''}
                                    </div>
                                `).join('')}
                            </div>
                        ` : `<div style="font-size:12px; color:var(--gp-brand-text);">✓ Geen specifieke dieetwensen gemeld.</div>`}
                    </div>
                `;
            }).join('')}
        </div>
    `;
    wrapper.innerHTML += html;
}

function renderProgram(wrapper) {
    const currentPrograms = getActivePrograms();
    const availableDates = ['Alle', ...new Set(currentPrograms.map(p => formatProgramDate(p.date)).filter(Boolean))].sort();
    const dateColors = {};
    availableDates.forEach((d, idx) => dateColors[d] = getRainbowColor(idx, availableDates.length));

    const availableTeams = currentUser && currentUser.role ? ['Alle', 'Mijn Rol'] : ['Alle'];

    const filtered = currentPrograms.filter(prog => {
        const formattedD = formatProgramDate(prog.date);
        const matchesDay = programDayFilter === 'Alle' || formattedD === programDayFilter;
        let matchesTeam = true;
        if (programTeamFilter === 'Mijn Rol' && currentUser) {
            const r = currentUser.role.toLowerCase();
            matchesTeam = (prog.requiredTeams || []).some(t => t.toLowerCase().includes(r) || r.includes(t.toLowerCase()));
        }
        return matchesDay && matchesTeam;
    }).sort((a,b) => {
        const cmpDate = (a.date||'').localeCompare(b.date||'');
        if (cmpDate !== 0) return cmpDate;
        return (a.startTime||'').localeCompare(b.startTime||'');
    });

    let html = `
        <h2>📅 Draaiboek Programma</h2>

        <div class="chip-group">
            ${availableDates.map(d => `<button class="chip ${programDayFilter===d?'active':''}" onclick="programDayFilter=${JSON.stringify(d).replace(/"/g, '&quot;')}; render();">${escapeHtml(d)}</button>`).join('')}
        </div>

        ${availableTeams.length > 1 ? `
            <div class="chip-group" style="margin-bottom:16px;">
                <button class="chip ${programTeamFilter==='Alle'?'active':''}" onclick="programTeamFilter='Alle'; render();">Alle Teams</button>
                <button class="chip ${programTeamFilter==='Mijn Rol'?'active':''}" onclick="programTeamFilter='Mijn Rol'; render();">⭐ Mijn Rol (${escapeHtml(currentUser.role)})</button>
            </div>
        ` : ''}

        <div class="card-grid">
    `;

    filtered.forEach(prog => {
        const formattedD = formatProgramDate(prog.date);
        const color = formattedD ? dateColors[formattedD] : 'var(--gp-brand)';
        const active = isProgramActiveNow(prog);

        const isMyTeam = currentUser && (prog.requiredTeams || []).some(t => t.toLowerCase().includes(currentUser.role.toLowerCase()) || currentUser.role.toLowerCase().includes(t.toLowerCase()));

        html += `
            <div class="card ${active ? 'card-active' : ''}">
                <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:6px;">
                    ${formattedD ? `
                        <div style="display:flex; align-items:center;">
                            <div style="width:6px; height:24px; border-radius:3px; background:${color}; margin-right:8px;"></div>
                            <span style="font-size:12px; font-weight:bold; color:${color};">📅 ${escapeHtml(formattedD)}</span>
                        </div>
                    ` : '<span></span>'}
                    <div style="display:flex; align-items:center; gap:6px;">
                        ${active ? `<span class="badge badge-brand">🟢 NU BEZIG</span>` : ''}
                        <span style="color:var(--gp-muted); font-weight:bold; font-size:13px;" class="num-tabular">🕒 ${escapeHtml(prog.startTime || '')} ${prog.endTime ? '- ' + escapeHtml(prog.endTime) : ''}</span>
                    </div>
                </div>
                <h3 style="margin:6px 0;">${escapeHtml(prog.title || 'Onderdeel')}</h3>
                <div style="font-size:13px; color:var(--gp-muted);">${escapeHtml(prog.description || '')}</div>
                ${prog.location ? `<div style="font-size:12px; color:var(--gp-muted); margin-top:6px;">📍 ${escapeHtml(prog.location)}</div>` : ''}
                ${(prog.requiredTeams && prog.requiredTeams.length > 0) ? `
                    <div style="display:flex; flex-wrap:wrap; gap:4px; margin-top:8px;">
                        ${prog.requiredTeams.map(t => `<span class="badge ${isMyTeam ? 'badge-myteam' : 'badge-default'}">${isMyTeam ? '⭐ ' : ''}${escapeHtml(t)}</span>`).join('')}
                    </div>
                ` : ''}
            </div>
        `;
    });
    html += `</div>`;
    wrapper.innerHTML += html;
}

function renderPatrols(wrapper) {
    const perms = getUserPermission();
    if(!perms || !perms.canViewPatrols) { wrapper.innerHTML += `<div class="card">Geen toegang tot PaRoBa's.</div>`; return; }

    const currentPatrols = getActivePatrols();
    const subcampOptions = ['Alle', ...new Set(currentPatrols.map(p => p.subcamp).filter(Boolean))];

    const filtered = currentPatrols.filter(p => {
        const matchesSub = patrolSubcampFilter === 'Alle' || p.subcamp === patrolSubcampFilter;
        const matchesSearch = !patrolSearchQuery || p.name.toLowerCase().includes(patrolSearchQuery.toLowerCase()) || (p.number && p.number.includes(patrolSearchQuery)) || (p.scoutingGroup && p.scoutingGroup.toLowerCase().includes(patrolSearchQuery.toLowerCase()));
        return matchesSub && matchesSearch;
    });

    let html = `
        <h2>👥 PaRoBa Overzicht (${filtered.length})</h2>

        <input type="text" placeholder="🔍 Zoek PaRoBa, nummer of groep..." value="${escapeHtml(patrolSearchQuery)}" class="text-input" style="margin-bottom:8px;" oninput="patrolSearchQuery=this.value; render();">

        <div class="chip-group" style="margin-bottom:16px;">
            ${subcampOptions.map(sc => `<button class="chip ${patrolSubcampFilter===sc?'active':''}" onclick="patrolSubcampFilter=${JSON.stringify(sc).replace(/"/g, '&quot;')}; render();">${escapeHtml(sc)}</button>`).join('')}
        </div>

        <div class="card-grid">
    `;

    filtered.forEach(p => {
        const warnings = checkLswWarnings(p);
        html += `
            <div class="card card-clickable" onclick="openPatrolModal(${JSON.stringify(p.id).replace(/"/g, '&quot;')})">
                <div style="display:flex; justify-content:space-between; align-items:center;">
                    <b style="font-size:16px;">#${escapeHtml(p.number || '')} ${escapeHtml(p.name)}</b>
                    <span class="badge badge-default">${escapeHtml(p.subcamp || 'Geen subkamp')}</span>
                </div>
                <div style="font-size:13px; color:var(--gp-muted); margin-top:4px;">${escapeHtml(p.scoutingGroup || '')} (${escapeHtml(p.city || '')})</div>
                <div style="display:flex; gap:8px; margin-top:8px;">
                    <span class="badge badge-amber">📦 Box: ${escapeHtml(p.mealBox || 'N.v.t.')}</span>
                    ${warnings.length > 0 ? `<span class="badge badge-red">⚠️ LSW (${warnings.length})</span>` : ''}
                </div>
            </div>
        `;
    });
    html += `</div>`;
    wrapper.innerHTML += html;
}

function renderAdmin(wrapper) {
    const perms = getUserPermission();
    if(!perms.canViewAdmin) { wrapper.innerHTML += `<div class="card">Geen beheerdersrechten.</div>`; return; }

    const activeEd = allEditions.find(e => e.id === activeEditionId);
    let statsToDisplay = allDeviceStats;
    if (allDeviceStats.length > 0) {
        const todayStr = new Date().toLocaleDateString('sv');
        const filtered = allDeviceStats.filter(d => {
            if (!d.lastUpdatedTimestamp) return false;
            const dDateStr = new Date(d.lastUpdatedTimestamp).toLocaleDateString('sv');
            return dDateStr === todayStr;
        });
        if (filtered.length > 0) statsToDisplay = filtered;
    }

    let totalWebReads = Math.max(statsToDisplay.reduce((sum, d) => sum + (d.readsCount || 0), 0), webReadsCount);
    let totalWebWrites = Math.max(statsToDisplay.reduce((sum, d) => sum + (d.writesCount || 0), 0), webWritesCount);
    let activeDevices = Math.max(statsToDisplay.length, 1);

    let html = `
        <h2>🛡️ Beheerderspaneel</h2>

        <div class="chip-group" style="margin-bottom:16px;">
            <button class="chip ${adminSubTab==='editions'?'active':''}" onclick="switchAdminSubTab('editions')">Kampen</button>
            <button class="chip ${adminSubTab==='users'?'active':''}" onclick="switchAdminSubTab('users')">Gebruikers</button>
            <button class="chip ${adminSubTab==='subcamps'?'active':''}" onclick="switchAdminSubTab('subcamps')">Subkampen</button>
            <button class="chip ${adminSubTab==='csv_imports'?'active':''}" onclick="switchAdminSubTab('csv_imports')">📥 CSV Importeren</button>
            <button class="chip ${adminSubTab==='aspects'?'active':''}" onclick="switchAdminSubTab('aspects')">Onderdelen</button>
            <button class="chip ${adminSubTab==='patrols_admin'?'active':''}" onclick="switchAdminSubTab('patrols_admin')">PaRoBa Beheer</button>
            <button class="chip ${adminSubTab==='program'?'active':''}" onclick="switchAdminSubTab('program')">Draaiboek Beheer</button>
            <button class="chip ${adminSubTab==='permissions'?'active':''}" onclick="switchAdminSubTab('permissions')">Rollen & Rechten</button>
            <button class="chip ${adminSubTab==='audit'?'active':''}" onclick="switchAdminSubTab('audit')">Score Logboek</button>
            <button class="chip ${adminSubTab==='firebase'?'active':''}" onclick="switchAdminSubTab('firebase')">🔥 Firebase</button>
        </div>
    `;

    if (adminSubTab === 'editions') {
        const isLeaderboardVisible = activeEd ? (activeEd.isLeaderboardVisible === true) : false;
        const safeBadgeUrl = activeEd ? (activeEd.badgeImageUrl || '') : '';

        html += `
            <div class="card" style="margin-bottom:16px;">
                <div style="display:flex; justify-content:space-between; align-items:center;">
                    <div>
                        <b style="font-size:16px;">🏆 Klassement Openbaar Zichtbaar</b>
                        <div style="font-size:12px; color:var(--gp-muted); margin-top:2px;">
                            ${isLeaderboardVisible ? 'Zichtbaar voor alle juryleden in het menu.' : 'Verborgen voor juryleden (alleen beheerders).'}
                        </div>
                    </div>
                    <input type="checkbox" style="width:20px; height:20px; cursor:pointer;" ${isLeaderboardVisible ? 'checked' : ''} onchange="toggleLeaderboardWeb(this.checked)">
                </div>
            </div>

            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">Actieve Kamp Editie</h3>
                <p style="font-size:13px; color:var(--gp-muted); margin-bottom:12px;">Wissel van actief kamp of bewerk de gegevens/kampbadge.</p>

                <div style="display:flex; gap:10px; align-items:center; margin-bottom:12px;">
                    <select id="adminEditionSelect" class="select-input" style="margin:0; flex:1;">
                        ${allEditions.map(e => `<option value="${e.id}" ${e.id === activeEditionId ? 'selected' : ''}>🏆 ${e.name} (${e.year})</option>`).join('')}
                    </select>
                    <button class="btn-primary" style="width:auto;" onclick="switchGlobalEdition(document.getElementById('adminEditionSelect').value)">
                        Schakelen
                    </button>
                </div>

                ${activeEd ? `
                    <hr style="border:none; border-top:1px solid var(--gp-border); margin:12px 0;">
                    <b>🏷️ Kampbadge / Embleem URL voor ${escapeHtml(activeEd.name)}:</b>
                    <div style="display:flex; gap:8px; margin-top:6px; align-items:center;">
                        <input id="badgeUrlInput" type="text" placeholder="Afbeeldings URL of data:image..." value="${escapeHtml(safeBadgeUrl)}" class="text-input" style="margin:0; flex:1;">
                        <button class="btn-primary" style="width:auto;" onclick="adminSaveBadgeUrl(document.getElementById('badgeUrlInput').value)">Opslaan</button>
                    </div>
                ` : ''}
            </div>
        `;
    } else if (adminSubTab === 'users') {
        const pendingUsers = users.filter(u => !u.approved);
        const approvedUsers = users.filter(u => u.approved);

        html += `
            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">Nieuwe Gebruiker Toevoegen</h3>
                <input id="newUserName" type="text" placeholder="Naam medewerker..." class="text-input">
                <input id="newUserEmail" type="email" placeholder="E-mailadres..." class="text-input">
                <select id="newUserRole" class="select-input">
                    ${TEAM_ROLES.map(r => `<option value="${escapeHtml(r)}" ${r==='JuryTeam'?'selected':''}>${escapeHtml(r)}</option>`).join('')}
                </select>
                <button class="btn-primary" onclick="adminAddUser(document.getElementById('newUserName').value, document.getElementById('newUserEmail').value, document.getElementById('newUserRole').value)">+ Account Aanmaken & Uitnodigen</button>
            </div>

            ${pendingUsers.length > 0 ? `
                <h3 style="color:var(--gp-amber-text);">⏳ Wachten op goedkeuring (${pendingUsers.length})</h3>
                <div class="card-grid" style="margin-bottom:16px;">
                    ${pendingUsers.map(u => {
                        const isMaster = masterAdminUids.includes(u.id);
                        return `
                        <div class="card" style="border-left:4px solid var(--gp-amber-text);">
                            <div style="display:flex; justify-content:space-between; align-items:center;">
                                <div>
                                    <b>${escapeHtml(u.name)}</b>
                                    <div style="font-size:12px; color:var(--gp-muted);">${escapeHtml(u.email || '')}</div>
                                </div>
                                <span class="badge badge-amber">${escapeHtml(u.role)}</span>
                            </div>
                            <div style="display:flex; gap:8px; margin-top:12px; flex-wrap:wrap;">
                                <button class="btn-primary" style="width:auto; padding:6px 12px; font-size:12px;" onclick="adminApproveUser('${escapeHtml(u.id)}', true)">✓ Goedkeuren</button>
                                ${!isMaster && u.id !== currentUser.id ? `<button class="btn-outlined" style="padding:6px 12px; font-size:12px; border-color:#C62828; color:#C62828;" onclick="adminDeleteUser('${escapeHtml(u.id)}')">Weigeren</button>` : ''}
                            </div>
                        </div>`;
                    }).join('')}
                </div>
            ` : ''}

            <h3>Goedgekeurde Gebruikers (${approvedUsers.length})</h3>
            <div class="card-grid">
                ${approvedUsers.map(u => {
                    const isMaster = masterAdminUids.includes(u.id);
                    return `
                    <div class="card">
                        <div style="display:flex; justify-content:space-between; align-items:center;">
                            <div>
                                <b>${escapeHtml(u.name)}</b>
                                ${u.email ? `<div style="font-size:12px; color:var(--gp-muted);">${escapeHtml(u.email)}</div>` : ''}
                            </div>
                            <div style="display:flex; gap:4px; align-items:center;">
                                <span class="badge badge-blue">${escapeHtml(u.role)}</span>
                                ${u.isAdmin ? `<span class="badge badge-amber">${isMaster ? 'Hoofd-admin' : 'Admin'}</span>` : ''}
                            </div>
                        </div>
                        <div style="display:flex; gap:8px; margin-top:12px; flex-wrap:wrap;">
                            ${u.email ? `<button class="btn-outlined" style="padding:4px 8px; font-size:11px;" onclick="adminSendPasswordReset(${JSON.stringify(u.email).replace(/"/g, '&quot;')})">Wachtwoord-reset</button>` : ''}
                            ${!isMaster && u.id !== currentUser.id ? `<button class="btn-outlined" style="padding:4px 8px; font-size:11px; border-color:#C62828; color:#C62828;" onclick="adminDeleteUser('${escapeHtml(u.id)}')">Verwijderen</button>` : ''}
                        </div>
                    </div>`;
                }).join('')}
            </div>
        `;
    } else if (adminSubTab === 'subcamps') {
        html += `
            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">Nieuw Subkamp Toevoegen</h3>
                <input id="newSubcampName" type="text" placeholder="Naam subkamp (bijv. Geel)..." class="text-input">
                <button class="btn-primary" onclick="adminAddSubcamp(document.getElementById('newSubcampName').value)">+ Subkamp Toevoegen</button>
            </div>

            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
                <h3 style="margin:0;">Subkampen (${subcamps.length})</h3>
                <button class="btn-outlined" style="padding:4px 10px; font-size:12px;" onclick="adminResetSubcampsToDefault()">Herstel Standaard Subkampen</button>
            </div>
            <div class="card-grid">
                ${subcamps.map(s => `
                    <div class="card" style="display:flex; justify-content:space-between; align-items:center;">
                        <b>${escapeHtml(s.name)}</b>
                        <button class="btn-outlined" style="padding:4px 8px; font-size:11px; border-color:#C62828; color:#C62828;" onclick="adminDeleteSubcamp('${escapeHtml(s.id)}')">Verwijderen</button>
                    </div>
                `).join('')}
            </div>
        `;
    } else if (adminSubTab === 'csv_imports') {
        const currentAspects = getActiveAspects();
        const currentPatrols = getActivePatrols();
        const currentPrograms = getActivePrograms();

        html += `
            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">1. 📅 Programma & Draaiboek CSV</h3>
                <p style="font-size:12px; color:var(--gp-muted); margin-bottom:8px;">${currentPrograms.length} programma-items geladen in het draaiboek.</p>
                <textarea id="progCsvInput" placeholder="Plak hier CSV data (Datum;Starttijd;Eindtijd;Titel;Omschrijving;Locatie;Teams...)" class="textarea-input" rows="3"></textarea>
                <button class="btn-primary" onclick="adminImportProgramCsv(document.getElementById('progCsvInput').value)">CSV Verwerken & Opslaan</button>
            </div>

            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">2. 👥 PaRoBa's & Deelnemers CSV</h3>
                <p style="font-size:12px; color:var(--gp-muted); margin-bottom:8px;">${currentPatrols.length} PaRoBa's en bijbehorende scouts/leiding geladen.</p>
                <textarea id="patCsvInput" placeholder="Plak hier de CSV data uit Excel / SOL..." class="textarea-input" rows="3"></textarea>
                <button class="btn-primary" onclick="adminImportPatrolsCsv(document.getElementById('patCsvInput').value)">CSV Verwerken & Opslaan</button>
            </div>

            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">3. 📝 Jurymomenten & Beoordelingsonderdelen CSV</h3>
                <p style="font-size:12px; color:var(--gp-muted); margin-bottom:8px;">${currentAspects.length} jurymomenten en onderwerpen geladen.</p>
                <textarea id="aspCsvInput" placeholder="Plak CSV (Categorie;Jurymoment;Onderwerp;MaxPunten;Omschrijving)..." class="textarea-input" rows="3"></textarea>
                <button class="btn-primary" onclick="adminImportAspectsCsv(document.getElementById('aspCsvInput').value)">CSV Verwerken & Opslaan</button>
            </div>

            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">4. 🔑 Categorieën & Sleutel-percentages CSV</h3>
                <p style="font-size:12px; color:var(--gp-muted); margin-bottom:8px;">${categoryWeights.length} categorie-wegingen ingesteld.</p>
                <textarea id="catCsvInput" placeholder="Format: Naam Categorie;Standaard Sleutel Percentage&#10;Bijv:&#10;Kampement;16.5&#10;Hike;16.0" class="textarea-input" rows="3"></textarea>
                <button class="btn-primary" onclick="adminImportCategoryWeightsCsv(document.getElementById('catCsvInput').value)">CSV Verwerken & Opslaan</button>
            </div>
        `;
    } else if (adminSubTab === 'aspects') {
        const currentAspects = getActiveAspects();
        html += `
            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">➕ Nieuw Onderdeel (Aspect) Toevoegen</h3>
                <input id="aspName" type="text" placeholder="Naam (bijv. Materiaalzorg & Tentopbouw)..." class="text-input">
                <div style="display:flex; gap:8px;">
                    <input id="aspCat" type="text" placeholder="Categorie (bijv. Op/Afbouw)..." class="text-input" style="flex:1;">
                    <input id="aspMoment" type="text" placeholder="Jurymoment (bijv. Vrijdagavond)..." class="text-input" style="flex:1;">
                    <input id="aspMaxPts" type="number" placeholder="Max" class="text-input" style="width:90px;" value="10">
                </div>
                <textarea id="aspDesc" placeholder="Omschrijving / Criterium..." class="textarea-input" rows="2"></textarea>
                <button class="btn-primary" onclick="adminAddAspectItem()">+ Aspect Toevoegen</button>
            </div>

            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
                <h3 style="margin:0;">Onderdelen (${currentAspects.length})</h3>
                <button class="btn-outlined" style="padding:4px 10px; font-size:12px;" onclick="adminResetAspectsToDefault()">Herstel Standaard Aspecten</button>
            </div>

            <div class="card-grid">
                ${currentAspects.map(a => `
                    <div class="card">
                        <div style="display:flex; justify-content:space-between; align-items:center;">
                            <b>${escapeHtml(a.name)}</b>
                            <span class="badge badge-brand">${escapeHtml(a.category || 'Algemeen')}</span>
                        </div>
                        <div style="font-size:12px; color:var(--gp-muted); margin-top:4px;">🕒 ${escapeHtml(a.juryMoment || 'Algemeen')} | Max ${escapeHtml(a.maxPoints || 10)} pt</div>
                        <div style="font-size:13px; margin-top:6px;">${escapeHtml(a.description || '')}</div>
                        <button class="btn-outlined" style="margin-top:10px; padding:4px 8px; font-size:11px; border-color:#C62828; color:#C62828;" onclick="adminDeleteAspectItem('${escapeHtml(a.id)}')">Verwijderen</button>
                    </div>
                `).join('')}
            </div>
        `;
    } else if (adminSubTab === 'patrols_admin') {
        const currentPatrols = getActivePatrols();
        html += `
            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">➕ Nieuwe PaRoBa Toevoegen</h3>
                <div style="display:flex; gap:8px;">
                    <input id="patNumber" type="text" placeholder="Ploegnr (01)" class="text-input" style="width:100px;">
                    <input id="patName" type="text" placeholder="Ploegnaam (De Bosuilen)" class="text-input" style="flex:1;">
                    <input id="patSubcamp" type="text" placeholder="Subkamp (Oranje)" class="text-input" style="flex:1;">
                </div>
                <div style="display:flex; gap:8px;">
                    <input id="patGroup" type="text" placeholder="Scoutinggroep..." class="text-input" style="flex:1;">
                    <input id="patCity" type="text" placeholder="Plaats..." class="text-input" style="flex:1;">
                    <input id="patBox" type="text" placeholder="Maaltijdbox (Box 1)..." class="text-input" style="flex:1;">
                </div>
                <button class="btn-primary" onclick="adminAddPatrolItem()">+ PaRoBa Toevoegen</button>
            </div>

            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
                <h3 style="margin:0;">Geregistreerde PaRoBa's (${currentPatrols.length})</h3>
                <button class="btn-outlined" style="padding:4px 10px; font-size:12px;" onclick="adminResetPatrolsToDefault()">Herstel Standaard PaRoBa's</button>
            </div>

            <div class="card-grid">
                ${currentPatrols.map(p => `
                    <div class="card">
                        <div style="display:flex; justify-content:space-between; align-items:center;">
                            <b>#${escapeHtml(p.number || '')} ${escapeHtml(p.name)}</b>
                            <span class="badge badge-default">${escapeHtml(p.subcamp || 'Geen subkamp')}</span>
                        </div>
                        <div style="font-size:13px; color:var(--gp-muted); margin-top:4px;">${escapeHtml(p.scoutingGroup || '')} (${escapeHtml(p.city || '')})</div>
                        <div style="font-size:12px; color:var(--gp-muted); margin-top:4px;">📦 ${escapeHtml(p.mealBox || 'N.v.t.')} | 👥 ${p.members ? p.members.length : (p.membersCount || 0)} leden</div>
                        <div style="display:flex; gap:8px; margin-top:10px;">
                            <button class="btn-outlined" style="padding:4px 8px; font-size:11px;" onclick="openPatrolModal('${escapeHtml(p.id)}')">Details / Leden</button>
                            <button class="btn-outlined" style="padding:4px 8px; font-size:11px; border-color:#C62828; color:#C62828;" onclick="adminDeletePatrolItem('${escapeHtml(p.id)}')">Verwijderen</button>
                        </div>
                    </div>
                `).join('')}
            </div>
        `;
    } else if (adminSubTab === 'program') {
        const currentPrograms = getActivePrograms();
        html += `
            <div class="card" style="margin-bottom:16px;">
                <h3 style="margin-top:0;">📋 Draaiboek Item Toevoegen</h3>
                <input id="progTitle" type="text" placeholder="Titel programma-onderdeel..." class="text-input">
                <div style="display:flex; gap:8px;">
                    <input id="progDate" type="date" class="text-input" style="flex:1;">
                    <input id="progStartTime" type="text" placeholder="Start (10:00)" class="text-input" style="flex:1;">
                    <input id="progEndTime" type="text" placeholder="Eind (11:30)" class="text-input" style="flex:1;">
                </div>
                <input id="progLocation" type="text" placeholder="Locatie (bijv. Staftent)..." class="text-input">
                <textarea id="progDesc" placeholder="Omschrijving..." class="textarea-input" rows="2"></textarea>
                <button class="btn-primary" onclick="adminAddProgramItem()">+ Programma Item Toevoegen</button>
            </div>

            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
                <h3 style="margin:0;">Draaiboek Items (${currentPrograms.length})</h3>
                <div style="display:flex; gap:8px;">
                    <button class="btn-outlined" style="padding:4px 10px; font-size:12px;" onclick="adminResetProgramToDefault()">Herstel Standaard</button>
                    <button class="btn-outlined" style="padding:4px 10px; font-size:12px; border-color:#C62828; color:#C62828;" onclick="adminClearAllPrograms()">Wis Alles</button>
                </div>
            </div>

            <div class="card-grid">
                ${currentPrograms.map(p => `
                    <div class="card">
                        <div style="display:flex; justify-content:space-between; align-items:center;">
                            <b>${escapeHtml(p.title)}</b>
                            <span style="font-size:12px; font-weight:bold; color:var(--gp-brand-text);" class="num-tabular">${escapeHtml(p.startTime || '')} - ${escapeHtml(p.endTime || '')}</span>
                        </div>
                        <div style="font-size:12px; color:var(--gp-muted); margin-top:4px;">${escapeHtml(p.date || '')} ${p.location ? '📍 ' + escapeHtml(p.location) : ''}</div>
                        <div style="font-size:13px; margin-top:6px;">${escapeHtml(p.description || '')}</div>
                        <button class="btn-outlined" style="margin-top:10px; padding:4px 8px; font-size:11px; border-color:#C62828; color:#C62828;" onclick="adminDeleteProgramItem('${escapeHtml(p.id)}')">Verwijderen</button>
                    </div>
                `).join('')}
            </div>
        `;
    } else if (adminSubTab === 'permissions') {
        html += `
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
                <h3 style="margin:0;">🔐 Rollen & Rechten Matrix</h3>
                <div style="display:flex; gap:8px;">
                    <button class="btn-outlined" style="padding:4px 10px; font-size:12px;" onclick="adminResetRolePermissionsToDefault()">Herstel Standaard Rechten</button>
                    <button class="btn-outlined" style="padding:4px 10px; font-size:12px;" onclick="adminResetCategoryWeightsToDefault()">Herstel Standaard Wegingen</button>
                </div>
            </div>
            <p style="font-size:13px; color:var(--gp-muted); margin-bottom:16px;">Stel per rol in welke schermen toegankelijk zijn.</p>
            <div class="card-grid">
                ${TEAM_ROLES.map(role => {
                    const p = rolePermissions.find(r => r.roleName === role) || {
                        roleName: role, canViewProgram: true, canViewPatrols: false,
                        canViewScoutDetailsAndAllergies: false, canViewMedicalNotes: false,
                        canViewJury: false, canViewAdmin: false
                    };
                    return `
                        <div class="card">
                            <b style="font-size:16px; color:var(--gp-brand-text);">${escapeHtml(role)}</b>
                            <div style="margin-top:10px; display:flex; flex-direction:column; gap:8px; font-size:13px;">
                                <label><input type="checkbox" id="perm_prog_${escapeHtml(role)}" ${p.canViewProgram ? 'checked' : ''}> Draaiboek inzien</label>
                                <label><input type="checkbox" id="perm_pat_${escapeHtml(role)}" ${p.canViewPatrols ? 'checked' : ''}> PaRoBa's inzien</label>
                                <label><input type="checkbox" id="perm_scout_${escapeHtml(role)}" ${p.canViewScoutDetailsAndAllergies ? 'checked' : ''}> Scout details & allergieën</label>
                                <label><input type="checkbox" id="perm_med_${escapeHtml(role)}" ${p.canViewMedicalNotes ? 'checked' : ''}> Medische bijzonderheden</label>
                                <label><input type="checkbox" id="perm_jury_${escapeHtml(role)}" ${p.canViewJury ? 'checked' : ''}> Scoren & Klassement</label>
                                <label><input type="checkbox" id="perm_adm_${escapeHtml(role)}" ${p.canViewAdmin ? 'checked' : ''}> Beheerderspaneel</label>
                            </div>
                            <button class="btn-primary" style="margin-top:12px; padding:6px 12px; font-size:12px;" onclick="adminSaveRolePermission('${escapeHtml(role)}')">Opslaan</button>
                        </div>
                    `;
                }).join('')}
            </div>
        `;
    } else if (adminSubTab === 'audit') {
        html += `
            <div class="card">
                <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:6px;">
                    <h3 style="margin:0;">📜 Score Logboek (Fraude Check)</h3>
                    <button class="btn-outlined" style="padding:4px 10px; font-size:12px;" onclick="loadAuditLogsWeb()">
                        <span class="material-icons" style="font-size:16px;">refresh</span> Verversen
                    </button>
                </div>
                <p style="font-size:13px; color:var(--gp-muted); margin-bottom:12px;">Alle scorewijzigingen die > 15 minuten na eerste opslag plaatsvonden.</p>
        `;
        if(auditLogs.length === 0) {
            html += `<div style="color:var(--gp-brand-text); font-weight:bold;">Geen anomalieën gedetecteerd.</div>`;
        } else {
            auditLogs.forEach(log => {
                html += `
                    <div class="card-red" style="border-radius:10px; padding:12px; margin-bottom:8px;">
                        <div style="display:flex; justify-content:space-between; margin-bottom:6px;">
                            <b style="color:var(--gp-red-text);">⚠️ Wijziging door ${escapeHtml(log.judgeName)}</b>
                            <span style="font-size:11px; color:var(--gp-red-text);">${new Date(log.newSavedTimestamp).toLocaleString('nl-NL')}</span>
                        </div>
                        <div style="font-size:13px;"><b>PaRoBa:</b> ${escapeHtml(log.patrolTitle)} | <b>Onderdeel:</b> ${escapeHtml(log.aspectName)}</div>
                        <div style="font-size:13px; margin-top:4px;"><b>Score aangepast:</b> ${escapeHtml(log.oldPoints)} ➔ <b style="color:var(--gp-red-text);">${escapeHtml(log.newPoints)} pt</b></div>
                    </div>
                `;
            });
        }
        html += `</div>`;
    } else if (adminSubTab === 'firebase') {
        const base64Config = safeBase64Encode(JSON.stringify(activeTenantConfig));
        const connectUrl = window.location.protocol + "//" + window.location.host + window.location.pathname + "?connect=" + encodeURIComponent(base64Config);

        const readsPct = Math.min(100, Math.round((totalWebReads / 50000) * 100));
        const writesPct = Math.min(100, Math.round((totalWebWrites / 20000) * 100));

        const getBarColor = (pct) => pct > 90 ? 'var(--gp-red-text)' : (pct > 70 ? 'var(--gp-amber-text)' : 'var(--gp-brand)');

        html += `
            <div class="card card-blue" style="margin-bottom:16px;">
                <h3 style="margin-top:0; color:var(--gp-blue-text);">🔗 Omgeving Delen & QR-Code</h3>
                <p style="font-size:13px; margin-bottom:8px;">Deel deze koppeling of laat de QR-code scannen zodat staf of juryleden direct in deze omgeving ('${escapeHtml(activeTenantConfig.name || activeTenantConfig.projectId)}') inloggen:</p>
                <div style="display:flex; gap:8px; align-items:center;">
                    <input type="text" readonly value="${escapeHtml(connectUrl)}" class="text-input" style="margin:0; flex:1; font-size:12px; font-family:monospace; background:var(--gp-surface-2);" id="connectUrlInput">
                    <button class="btn-primary" style="width:auto; padding:10px;" onclick="navigator.clipboard.writeText(document.getElementById('connectUrlInput').value).then(() => showToast('Koppel-link gekopieerd!', 'success'))" title="Kopieer link">
                        <span class="material-icons" style="font-size:18px;">content_copy</span>
                    </button>
                    <button class="btn-primary" style="width:auto; padding:10px;" onclick="toggleWebQrDisplay()" title="Toon QR-code">
                        <span class="material-icons" style="font-size:18px;">qr_code_2</span>
                    </button>
                </div>
                <div id="webQrCodeContainer" style="display:none; text-align:center; margin-top:12px; padding:16px; background:#ffffff; border-radius:12px; border:1px solid var(--gp-border);">
                    <img id="webQrImgElement" src="https://api.qrserver.com/v1/create-qr-code/?size=220x220&data=${encodeURIComponent(connectUrl)}" alt="QR-code Koppel-link" style="width:200px; height:200px; display:block; margin:0 auto;">
                    <div style="font-size:12px; color:#333; margin-top:8px; font-weight:bold;">Scan met GERTIE-PT QR-scanner op je telefoon</div>
                    <div style="margin-top:10px; display:flex; gap:8px; justify-content:center;">
                        <button class="btn-primary" style="width:auto; padding:6px 14px; font-size:12px;" onclick="copyWebQrImageToClipboard()">
                            <span class="material-icons" style="font-size:16px; vertical-align:middle;">content_copy</span> Kopieer QR Afbeelding
                        </button>
                    </div>
                </div>
            </div>

            <div class="card card-blue" style="margin-bottom:16px;">
                <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:6px;">
                    <h3 style="margin:0; color:var(--gp-blue-text);">🔥 Firebase Request Teller (${activeDevices} toestellen)</h3>
                    <div style="display:flex; gap:8px;">
                        <button class="btn-outlined" style="padding:4px 10px; font-size:12px;" onclick="refreshFirebaseStatsWeb()">
                            <span class="material-icons" style="font-size:16px;">refresh</span> Verversen
                        </button>
                        <button class="btn-outlined" style="padding:4px 10px; font-size:12px; border-color:#C62828; color:#C62828;" onclick="adminResetFirebaseCounters()">
                            <span class="material-icons" style="font-size:16px;">restart_alt</span> Resetten
                        </button>
                    </div>
                </div>
                <p style="font-size:12px; color:var(--gp-muted); margin-bottom:12px;">Livetelling van alle leesoopdrachten (Reads) en schrijfopdrachten (Writes) over álle actieve telefoons/webgebruikers samen.</p>

                <div style="margin-bottom:12px;">
                    <div style="display:flex; justify-content:space-between; font-size:13px; margin-bottom:4px;">
                        <span>📖 <b>Reads:</b> ${totalWebReads} / 50.000</span>
                        <b>${readsPct}%</b>
                    </div>
                    <div style="background:var(--gp-surface-2); height:8px; border-radius:4px; overflow:hidden;">
                        <div style="background:${getBarColor(readsPct)}; height:100%; width:${readsPct}%;"></div>
                    </div>
                </div>

                <div>
                    <div style="display:flex; justify-content:space-between; font-size:13px; margin-bottom:4px;">
                        <span>✏️ <b>Writes:</b> ${totalWebWrites} / 20.000</span>
                        <b>${writesPct}%</b>
                    </div>
                    <div style="background:var(--gp-surface-2); height:8px; border-radius:4px; overflow:hidden;">
                        <div style="background:${getBarColor(writesPct)}; height:100%; width:${writesPct}%;"></div>
                    </div>
                </div>
            </div>
        `;
    }

    wrapper.innerHTML += html;
}

function toggleWebQrDisplay() {
    const el = document.getElementById('webQrCodeContainer');
    if (el) el.style.display = el.style.display === 'none' ? 'block' : 'none';
}

async function copyWebQrImageToClipboard() {
    try {
        const img = document.getElementById('webQrImgElement');
        if (!img) return;
        const response = await fetch(img.src);
        const blob = await response.blob();
        await navigator.clipboard.write([
            new ClipboardItem({ [blob.type]: blob })
        ]);
        showToast('QR-code afbeelding gekopieerd naar klembord!', 'success');
    } catch (e) {
        showToast('Kopiëren van afbeelding mislukt. Gebruik rechtermuisklik -> Afbeelding kopiëren.', 'info');
    }
}

function openPatrolModal(patrolId) {
    const currentPatrols = getActivePatrols();
    const p = currentPatrols.find(item => item.id === patrolId);
    if (!p) return;
    const perms = getUserPermission();

    const modal = document.getElementById('modalContainer');
    const warnings = checkLswWarnings(p);
    const contact = p.contactPerson || {};
    const sortedMembers = [...(p.members || [])].sort((a, b) => {
        const getPriority = (role) => {
            const r = (role || "").toUpperCase();
            if (r.includes("APL") || r.includes("ASSISTENT")) return 2;
            if (r.includes("PL") || r.includes("PLOEGLEIDER")) return 1;
            return 3;
        };
        const pA = getPriority(a.role);
        const pB = getPriority(b.role);
        if (pA !== pB) return pA - pB;
        return (a.firstName || "").localeCompare(b.firstName || "", 'nl', { sensitivity: 'base' });
    });

    modal.innerHTML = `
        <div class="modal-overlay" onclick="closePatrolModal(event)">
            <div class="modal-body" onclick="event.stopPropagation()">
                <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:12px;">
                    <div>
                        <span class="badge badge-brand" style="margin-bottom:4px;">${escapeHtml(p.subcamp || 'Geen subkamp')}</span>
                        <h2 style="margin:2px 0 0 0;">#${escapeHtml(p.number || '')} ${escapeHtml(p.name)}</h2>
                        <div style="font-size:13px; color:var(--gp-muted);">${escapeHtml(p.scoutingGroup || '')} (${escapeHtml(p.city || '')})</div>
                    </div>
                    <button class="btn-icon" onclick="closePatrolModal(null)"><span class="material-icons">close</span></button>
                </div>

                <div style="display:flex; gap:8px; margin-bottom:12px; flex-wrap:wrap;">
                    <span class="badge badge-amber">📦 Box: ${escapeHtml(p.mealBox || 'N.v.t.')}</span>
                    <span class="badge badge-blue">👥 ${p.members ? p.members.length : (p.membersCount || 0)} Leden</span>
                </div>

                ${warnings.length > 0 ? `
                    <div class="card-red" style="padding:10px; border-radius:var(--gp-radius-sm); margin-bottom:12px; font-size:12px;">
                        <b>⚠️ LSW Aandachtspunten (${warnings.length}):</b>
                        <ul style="margin:4px 0 0 16px; padding:0;">
                            ${warnings.map(w => `<li>${escapeHtml(w)}</li>`).join('')}
                        </ul>
                    </div>
                ` : ''}

                ${contact.name ? `
                    <div class="card sub-box" style="padding:10px; margin-bottom:12px; font-size:12px;">
                        <b>📞 Contactpersoon:</b> ${escapeHtml(contact.name)} (${escapeHtml(contact.phone || 'Geen nr')})
                    </div>
                ` : ''}

                <h3 style="margin:16px 0 8px 0; font-size:15px;">Ledenlijst (${sortedMembers.length})</h3>
                <div style="display:flex; flex-direction:column; gap:6px;">
                    ${sortedMembers.map(m => `
                        <div class="sub-box" style="padding:8px 12px; border-radius:var(--gp-radius-sm); font-size:13px;">
                            <div style="display:flex; justify-content:space-between; align-items:center;">
                                <b>${escapeHtml(m.firstName || '')} ${escapeHtml(m.preposition || '')} ${escapeHtml(m.lastName || '')}</b>
                                <span class="badge badge-default">${escapeHtml(m.role || 'Lid')}</span>
                            </div>
                            ${perms.canViewScoutDetailsAndAllergies && m.dietNotes ? `<div style="color:var(--gp-amber-text); font-size:12px; margin-top:2px;">🥗 ${escapeHtml(m.dietNotes)}</div>` : ''}
                            ${perms.canViewMedicalNotes && m.medicalNotes ? `<div style="color:var(--gp-red-text); font-size:12px; margin-top:2px;">💊 ${escapeHtml(m.medicalNotes)}</div>` : ''}
                        </div>
                    `).join('')}
                </div>
            </div>
        </div>
    `;
    modal.style.display = 'flex';
}

function closePatrolModal(event) {
    if (!event || event.target.classList.contains('modal-overlay')) {
        const modal = document.getElementById('modalContainer');
        if (modal) {
            modal.style.display = 'none';
            modal.innerHTML = '';
        }
    }
}
