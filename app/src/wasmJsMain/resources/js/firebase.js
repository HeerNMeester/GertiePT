// Firebase Initialization & Global Constants/State

const DEFAULT_FIREBASE_CONFIG = {
    name: "Scouting NVF (Standaard)",
    apiKey: "AIzaSyDSJwl0eHfUnt5SYhJx5Or7sjdiSVfHNnA",
    authDomain: "gertie-rswnvf.firebaseapp.com",
    projectId: "gertie-rswnvf",
    storageBucket: "gertie-rswnvf.firebasestorage.app",
    appId: "1:726091366476:web:d80bf555996cc6856df4e9"
};

function safeBase64Decode(str) {
    try {
        const raw = str.replace(/-/g, '+').replace(/_/g, '/');
        const cleanStr = raw.padEnd(raw.length + (4 - raw.length % 4) % 4, '=');
        return decodeURIComponent(escape(atob(cleanStr)));
    } catch (e) {
        try {
            const raw = str.replace(/-/g, '+').replace(/_/g, '/');
            const cleanStr = raw.padEnd(raw.length + (4 - raw.length % 4) % 4, '=');
            return atob(cleanStr);
        } catch (err) {
            return "";
        }
    }
}

function safeBase64Encode(str) {
    try {
        return btoa(unescape(encodeURIComponent(str))).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
    } catch (e) {
        return btoa(str).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
    }
}

function resolveActiveFirebaseConfig() {
    try {
        const urlParams = new URLSearchParams(window.location.search);
        let connectParam = urlParams.get('connect');
        if (connectParam) {
            connectParam = connectParam.split('&')[0].split('#')[0];
            const decodedJson = safeBase64Decode(connectParam);
            if (decodedJson) {
                const parsedConfig = JSON.parse(decodedJson);
                if (parsedConfig && parsedConfig.projectId && parsedConfig.apiKey) {
                    localStorage.setItem('gertie_firebase_config', JSON.stringify(parsedConfig));
                    // Remove ?connect= from URL to clean it up
                    const newUrl = window.location.protocol + "//" + window.location.host + window.location.pathname;
                    window.history.replaceState({path:newUrl}, '', newUrl);
                    return parsedConfig;
                }
            }
        }

        const storedConfig = localStorage.getItem('gertie_firebase_config');
        if (storedConfig) {
            const parsed = JSON.parse(storedConfig);
            if (parsed && parsed.projectId && parsed.apiKey) return parsed;
        }
    } catch (e) {
        console.error("Fout bij inladen Firebase config:", e);
    }

    return DEFAULT_FIREBASE_CONFIG;
}

const activeTenantConfig = resolveActiveFirebaseConfig();
const firebaseConfig = {
    apiKey: activeTenantConfig.apiKey,
    authDomain: activeTenantConfig.authDomain || `${activeTenantConfig.projectId}.firebaseapp.com`,
    projectId: activeTenantConfig.projectId,
    storageBucket: activeTenantConfig.storageBucket || `${activeTenantConfig.projectId}.firebasestorage.app`,
    appId: activeTenantConfig.appId || ""
};

firebase.initializeApp(firebaseConfig);
const db = firebase.firestore();
db.enablePersistence({ synchronizeTabs: true }).catch(() => {});
const auth = firebase.auth();

let masterAdminUids = [];
let projectHasOwner = true;

const TEAM_ROLES = [
    'OrganisatieTeam',
    'Spelteam',
    'Theaterteam',
    'Hiketeam',
    'JuryTeam',
    'Subkampleiding',
    'Kookstaf',
    'Handjes'
];

const DEFAULT_RAW_MAX_MAP = {
    "Kampement": 237,
    "Hike": 510,
    "Maaltijd": 104,
    "Op/Afbouw": 76,
    "Thema": 68,
    "Spellen": 387,
    "Logboek": 84,
    "Uniform": 18,
    "Tijd": 64,
    "Rust": 28
};

const DEFAULT_SAMPLE_PROGRAMS = [
    { id: "prog_1", date: "2027-04-09", startTime: "19:00", endTime: "20:00", title: "Aankomst & Tenten Opbouwen", location: "Subkampen", description: "Alle patrouilles bouwen hun kampement op.", requiredTeams: ["OrganisatieTeam", "Subkampleiding"] },
    { id: "prog_2", date: "2027-04-09", startTime: "20:30", endTime: "21:30", title: "Thema Opening", location: "Hoofdterrein", description: "Spectaculaire opening van de RSW 2027!", requiredTeams: ["Spelteam", "Theaterteam"] },
    { id: "prog_3", date: "2027-04-10", startTime: "08:00", endTime: "09:00", title: "Ochtendoverleg PL/APL", location: "Staftent", description: "Briefing over de hike en logboekopdrachten.", requiredTeams: ["Hiketeam", "JuryTeam"] },
    { id: "prog_4", date: "2027-04-10", startTime: "09:15", endTime: "16:00", title: "RSW Hike & Posten", location: "Route", description: "Hike met uitdagende routetechnieken en posten.", requiredTeams: ["Hiketeam", "Spelteam"] },
    { id: "prog_5", date: "2027-04-10", startTime: "17:30", endTime: "19:30", title: "Koken uit de Maaltijdbox", location: "Subkampen", description: "Bereiden van de warme maaltijd volgens het kampthema.", requiredTeams: ["Kookstaf", "JuryTeam"] },
    { id: "prog_6", date: "2027-04-11", startTime: "14:00", endTime: "15:00", title: "Prijsuitreiking & Sluiting", location: "Hoofdterrein", description: "Bekendmaking van het gewogen totaalklassement!", requiredTeams: ["OrganisatieTeam", "JuryTeam"] }
];

const DEFAULT_SAMPLE_PATROLS = [
    {
        id: "patrol_01", number: "01", name: "De Bosuilen", scoutingGroup: "Scouting Zeewolde", city: "Zeewolde",
        subcamp: "Subkamp Oranje", subcampColorHex: 0xFFE65100, mealBox: "Box 1", membersCount: 6,
        members: [
            { id: "m1", memberNumber: "101", firstName: "Hannah", lastName: "Wessels", role: "Ploegleider (PL)", birthDate: "29-09-2012", phone: "0612345678" },
            { id: "m2", memberNumber: "102", firstName: "Casper", lastName: "Vermeulen", role: "Assistent ploegleider (APL)", birthDate: "14-09-2011", dietNotes: "Glutenvrij" },
            { id: "m3", memberNumber: "103", firstName: "Erik", lastName: "Zwiers", role: "Lid", birthDate: "19-05-2013" },
            { id: "m4", memberNumber: "104", firstName: "Gijs", lastName: "Maatman", role: "Lid", birthDate: "18-02-2014" },
            { id: "m5", memberNumber: "105", firstName: "Skyler", lastName: "den Braver", role: "Lid", birthDate: "11-03-2011" },
            { id: "m6", memberNumber: "106", firstName: "Erwin", lastName: "Adamus", role: "Lid", birthDate: "11-01-2013" }
        ]
    },
    {
        id: "patrol_02", number: "02", name: "Wolven", scoutingGroup: "Scouting Flevo", city: "Almere",
        subcamp: "Subkamp Rood", subcampColorHex: 0xFFD32F2F, mealBox: "Box 2", membersCount: 6,
        members: [
            { id: "m7", memberNumber: "201", firstName: "Lars", lastName: "Jansen", role: "Ploegleider (PL)", birthDate: "05-04-2012" },
            { id: "m8", memberNumber: "202", firstName: "Sanne", lastName: "Bakker", role: "Assistent ploegleider (APL)", birthDate: "12-10-2012", dietNotes: "Vegetarisch" },
            { id: "m9", memberNumber: "203", firstName: "Daan", lastName: "Visser", role: "Lid", birthDate: "22-01-2013" }
        ]
    },
    {
        id: "patrol_03", number: "03", name: "Valken", scoutingGroup: "De Zwervers", city: "Dronten",
        subcamp: "Subkamp Blauw", subcampColorHex: 0xFF1976D2, mealBox: "Box 3", membersCount: 6,
        members: [
            { id: "m10", memberNumber: "301", firstName: "Milan", lastName: "de Boer", role: "Ploegleider (PL)", birthDate: "18-08-2011" },
            { id: "m11", memberNumber: "302", firstName: "Emma", lastName: "Smit", role: "Assistent ploegleider (APL)", birthDate: "30-03-2012" }
        ]
    }
];

const DEFAULT_SAMPLE_ASPECTS = [
    { id: "asp_1", juryMoment: "Vrijdagavond", category: "Op/Afbouw", name: "Materiaalzorg & Tentopbouw", maxPoints: 8, description: "Wordt er zorgvuldig en veilig omgegaan met tenten en pionierhout?" },
    { id: "asp_2", juryMoment: "Vrijdagavond", category: "Op/Afbouw", name: "Aanmelden & Complete Ploeg", maxPoints: 8, description: "Zijn alle patrouilleleden tijdig en compleet aangemeld bij de organisatie?" },
    { id: "asp_3", juryMoment: "Vrijdagavond", category: "Tijd", name: "Op Tijd bij Opening", maxPoints: 8, description: "Is de patrouille op tijd en compleet opgesteld bij de vrijdagavondopening?" },
    { id: "asp_4", juryMoment: "Zaterdagochtend", category: "Logboek", name: "Omslag & Creativiteit Logboek", maxPoints: 16, description: "Is de omslag creatief en passend binnen het kampthema?" },
    { id: "asp_5", juryMoment: "Zaterdagochtend", category: "Kampement", name: "Keuken & Blusmiddelen Aanwezig", maxPoints: 8, description: "Is de kookplek veilig en zijn er goedgekeurde blusmiddelen grijpbaar?" },
    { id: "asp_6", juryMoment: "Zaterdagmiddag", category: "Maaltijd", name: "Hygiëne & Handen Wassen", maxPoints: 8, description: "Wassen alle patrouilleleden hun handen met zeep voor de maaltijdbereiding?" },
    { id: "asp_7", juryMoment: "Zaterdagmiddag", category: "Maaltijd", name: "Smaak, Gaarheid & Presentatie", maxPoints: 16, description: "Zijn de gerechten goed gegaard, smakelijk en origineel gepresenteerd?" }
];

// Global Application State
let authState = 'loading'; // 'loading' | 'signedOut' | 'needsVerification' | 'pendingApproval' | 'authenticated'
let firebaseUser = null;
let authMode = 'login'; // 'login' | 'register'
let authError = '';
let authInfo = '';
let authBusy = false;

let currentUser = null;
let activeEditionId = "";
let users = [];
let rolePermissions = [];
let allEditions = [];

let patrols = [];
let aspects = [];
let legacyScoresList = [];
let momentScoresList = [];
let scores = [];
let programs = [];
let subcamps = [];
let categoryWeights = [];
let auditLogs = [];
let allDeviceStats = [];
let calculatedSummary = { scoresMap: {}, timestamp: 0 };

let currentTab = 'program';
let hasSetInitialTab = false;
let selectedMoment = null;
let selectedPatrolIdWeb = null;
let isKeyEditing = false;
let draftWeights = {};

// Filters State
let programDayFilter = 'Alle';
let programTeamFilter = 'Alle';
let patrolSearchQuery = '';
let patrolSubcampFilter = 'Alle';
let kitchenSearchQuery = '';
let kitchenSubcampFilter = 'Alle';
let kitchenOnlyDiets = false;
let adminSubTab = 'editions';

let notifiedProgramIds = [];
let latestReminder = null;
let notifInterval = null;

let userDocUnsub = null;
let globalUnsubs = [];
let editionUnsubs = [];
let lastGlobalIsAdmin = null;
let lastEditionListeningId = null;
let lastEditionListeningUid = null;
let lastEditionPermsKey = null;

// Telemetry Counters
let webReadsCount = 0;
let webWritesCount = 0;
let lastWebStatsSync = 0;
let lastSyncedWebReads = -1;
let lastSyncedWebWrites = -1;
