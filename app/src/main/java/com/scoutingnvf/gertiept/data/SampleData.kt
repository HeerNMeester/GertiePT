package com.scoutingnvf.gertiept.data

import com.scoutingnvf.gertiept.model.CampEdition
import com.scoutingnvf.gertiept.model.CategoryWeight
import com.scoutingnvf.gertiept.model.ContactPerson
import com.scoutingnvf.gertiept.model.JuryMember
import com.scoutingnvf.gertiept.model.ParobaMember
import com.scoutingnvf.gertiept.model.Patrol
import com.scoutingnvf.gertiept.model.Program
import com.scoutingnvf.gertiept.model.RolePermission
import com.scoutingnvf.gertiept.model.ScoreEntry
import com.scoutingnvf.gertiept.model.ScoringAspect
import com.scoutingnvf.gertiept.model.Subcamp
import com.scoutingnvf.gertiept.model.getTeamColorHex
import com.scoutingnvf.gertiept.model.normalizeBirthDate

object SampleData {
    val standardTeamRoles = listOf(
        "OrganisatieTeam",
        "Spelteam",
        "Theaterteam",
        "Hiketeam",
        "JuryTeam",
        "Subkampleiding",
        "Kookstaf",
        "Handjes"
    )

    val defaultCategoryWeights = listOf(
        CategoryWeight("Kampement", 16.5f),
        CategoryWeight("Hike", 16.0f),
        CategoryWeight("Maaltijd", 16.0f),
        CategoryWeight("Op/Afbouw", 10.0f),
        CategoryWeight("Thema", 10.0f),
        CategoryWeight("Spellen", 17.0f),
        CategoryWeight("Logboek", 8.0f),
        CategoryWeight("Uniform", 2.0f),
        CategoryWeight("Tijd", 2.5f),
        CategoryWeight("Rust", 2.0f)
    )

    val defaultCampEditions: List<CampEdition> get() = listOf(
        CampEdition(
            id = "2027_RSW_2027",
            year = 2027,
            name = "RSW 2027 - De Schat van Flevoland",
            startDate = "2027-04-09",
            endDate = "2027-04-11",
            subcamps = defaultSubcamps,
            aspects = defaultAspects,
            programs = defaultPrograms,
            patrols = defaultPatrols,
            scores = emptyList(),
            categoryWeights = defaultCategoryWeights
        ),
        CampEdition(
            id = "2026_RSW_2026",
            year = 2026,
            name = "RSW 2026 - Ridderavontuur",
            startDate = "2026-04-10",
            endDate = "2026-04-12",
            subcamps = defaultSubcamps,
            aspects = defaultAspects,
            programs = defaultPrograms,
            patrols = defaultPatrols,
            scores = emptyList(),
            categoryWeights = defaultCategoryWeights
        )
    )

    val defaultRolePermissions = listOf(
        RolePermission(
            roleName = "OrganisatieTeam",
            canViewProgram = true,
            canViewPatrols = true,
            canViewScoutDetailsAndAllergies = true,
            canViewMedicalNotes = true,
            canViewJury = true,
            canViewAdmin = true,
            description = "Admin & OT mogen alles zien en beheren."
        ),
        RolePermission(
            roleName = "JuryTeam",
            canViewProgram = true,
            canViewPatrols = true,
            canViewScoutDetailsAndAllergies = false,
            canViewMedicalNotes = false,
            canViewJury = true,
            canViewAdmin = false,
            description = "Mag PaRoBa's en Jury-onderdelen zien, maar GEEN allergieën, scout-details en medicatie."
        ),
        RolePermission(
            roleName = "Subkampleiding",
            canViewProgram = true,
            canViewPatrols = true,
            canViewScoutDetailsAndAllergies = true,
            canViewMedicalNotes = true,
            canViewJury = false,
            canViewAdmin = false,
            description = "Mag alles van de PaRoBa op het subkamp zien inclusief medische bijzonderheden."
        ),
        RolePermission(
            roleName = "Kookstaf",
            canViewProgram = true,
            canViewPatrols = true,
            canViewScoutDetailsAndAllergies = true,
            canViewMedicalNotes = false, // STRIKT GEEN MEDICATIE / MEDISCH
            canViewJury = false,
            canViewAdmin = false,
            description = "Mag de aantallen scouts, maaltijdboxen en allergieën/dieetwensen zien (GEEN medicatie)."
        ),
        RolePermission(
            roleName = "Spelteam",
            canViewProgram = true,
            canViewPatrols = false,
            canViewScoutDetailsAndAllergies = false,
            canViewMedicalNotes = false,
            canViewJury = false,
            canViewAdmin = false,
            description = "Mag alleen het programma zien."
        ),
        RolePermission(
            roleName = "Theaterteam",
            canViewProgram = true,
            canViewPatrols = false,
            canViewScoutDetailsAndAllergies = false,
            canViewMedicalNotes = false,
            canViewJury = false,
            canViewAdmin = false,
            description = "Mag alleen het programma zien."
        ),
        RolePermission(
            roleName = "Hiketeam",
            canViewProgram = true,
            canViewPatrols = false,
            canViewScoutDetailsAndAllergies = false,
            canViewMedicalNotes = false,
            canViewJury = false,
            canViewAdmin = false,
            description = "Mag alleen het programma zien."
        ),
        RolePermission(
            roleName = "Handjes",
            canViewProgram = true,
            canViewPatrols = false,
            canViewScoutDetailsAndAllergies = false,
            canViewMedicalNotes = false,
            canViewJury = false,
            canViewAdmin = false,
            description = "Mag alleen het programma zien."
        )
    )

    val defaultSubcamps = listOf(
        Subcamp(id = "1", name = "Subkamp Rood", colorHex = 0xFFD32F2F),
        Subcamp(id = "2", name = "Subkamp Blauw", colorHex = 0xFF1976D2),
        Subcamp(id = "3", name = "Subkamp Groen", colorHex = 0xFF388E3C),
        Subcamp(id = "4", name = "Subkamp Oranje", colorHex = 0xFFE65100)
    )

    val defaultJuryMembers = listOf(
        JuryMember(
            id = "preview-admin",
            name = "Organisatie",
            email = "rsw@scoutingnvf.nl",
            role = "OrganisatieTeam",
            isAdmin = true,
            isJury = true,
            approved = true,
            avatarColorHex = getTeamColorHex("OrganisatieTeam")
        ),
        JuryMember(
            id = "preview-jury",
            name = "Akela",
            email = "akela@scoutingnvf.nl",
            role = "JuryTeam",
            isAdmin = false,
            isJury = true,
            approved = true,
            avatarColorHex = getTeamColorHex("JuryTeam")
        ),
        JuryMember(
            id = "preview-spel",
            name = "Baloo",
            email = "baloo@scoutingnvf.nl",
            role = "Spelteam",
            isAdmin = false,
            isJury = false,
            approved = true,
            avatarColorHex = getTeamColorHex("Spelteam")
        ),
        JuryMember(
            id = "preview-hike",
            name = "Bagheera",
            email = "bagheera@scoutingnvf.nl",
            role = "Hiketeam",
            isAdmin = false,
            isJury = false,
            approved = true,
            avatarColorHex = getTeamColorHex("Hiketeam")
        ),
        JuryMember(
            id = "preview-kook",
            name = "Kaa",
            email = "kaa@scoutingnvf.nl",
            role = "Kookstaf",
            isAdmin = false,
            isJury = false,
            approved = true,
            avatarColorHex = getTeamColorHex("Kookstaf")
        )
    )

    private val rawTemplateCsv = """
Datum;Starttijd;Eindtijd;Notificatie;Titel;Omschrijving;Locatie;PaRoBa's;OrganisatieTeam;Spelteam;Theaterteam;Hiketeam;JuryTeam;Subkampleiding;Kookstaf;Handjes
2026-04-10;10:00;16:00;;Opbouw terrein;Opbouwen gezamenlijk en keuken opbouwen;Subkampen;;X;X;X;X;X;X;X;X
2026-04-10;16:00;16:15;;Terrein autovrij;Auto's van het terrein verwijderen;Subkampen;;X;X;X;X;X;X;X;X
2026-04-10;16:15;16:45;;Briefing;Algemene briefing medewerkers;Huiskamer;;X;X;X;X;X;X;X;X
2026-04-10;16:45;17:30;;Medewerkersmaaltijd;Maaltijd voor vooraf aangemelde medewerkers;Huiskamer;;X;X;X;X;X;X;X;X
2026-04-10;17:30;18:00;;Ontvangst & Verkeer;Verkeersregelaars op positie en ontvangst deelnemers;Ingang terrein;X;X;;;;;X;;X
2026-04-10;18:00;19:00;;Aankomst & Opbouw;Aanmelden, betalen pin en start opbouw subkampen;Subkampen;X;X;;;;X;X;;
2026-04-10;19:00;19:15;;Opening RSW;Officiële opening, vlag en wet, wisselschild;Hoofdterrein;X;X;X;X;X;X;X;X;X
2026-04-10;19:15;20:30;;Voorbereiding spel;Verder met opbouw en voorbereiding avondprogramma;Subkampen;;;X;;;;;;
2026-04-10;21:00;21:30;;Subkamp & Jury Overleg;Subkampoverleg, uitleg thema en jury algemeen;Sk-tent / Staftent;X;;X;;;X;X;;
2026-04-10;21:30;22:00;;Thema-opening;Thema-opening met themafiguren bij decor;Theater;X;;;X;;X;X;;
2026-04-10;22:00;23:00;;Avondspel Vrijdag;Groot avondspel in het thema;Bos / Terrein;X;;X;;;;;;X
2026-04-10;23:00;23:59;;Nachtrust & Logboeken;Kamprust bewaken, logboeken innemen en jureren;Subkampen / Staftent;X;X;;;X;X;X;X;
2026-04-11;07:30;08:00;;Voorbereiding Ontbijt;Fouragekratten klaarmaken;Keuken;;;;;;;;X;
2026-04-11;08:00;08:45;;Ontbijt & Foerage;Foerage uitdelen bij keuken en ontbijt kader;Keuken / Subkampen;X;;;;;;X;X;
2026-04-11;08:45;09:30;;PL/APL-overleg;Instructie hike en logboeken teruggeven;Staftent;X;X;;;X;;X;;
2026-04-11;09:30;10:00;;Ochtendopening;Opening met themafiguren en vertrek naar posten;Theater;X;X;X;X;X;X;X;;X
2026-04-11;10:00;17:00;;Hike & Posten;Start hike vanaf Sk, uitrustingcheck en posten jureren;Hikeroute;X;X;;;;X;X;;
2026-04-11;12:00;13:00;;Snack & Lunch Kader;Snack rondbrengen en lunch voor kader;Huiskamer;;X;;;;;;X;
2026-04-11;17:00;17:30;;Einde Hike & Terugkomst;Afmelden eindpost, subkampspel en verwelkoming;Subkampen;X;X;;;;X;X;;
2026-04-11;17:30;18:00;;Bewaking & Overleg;Spelcie-overleg en bewaken subkampen;Subkampen / Staftent;;X;X;;;;X;;
2026-04-11;18:00;19:00;;Avondmaaltijd Koken;Start bereiden maaltijd op houtvuur & stafmaaltijd;Subkampen;X;X;X;;X;;X;X;
2026-04-11;19:00;20:30;;Jurering Maaltijd;Beoordeling van de kookkunst op de subkampen;Subkampen;X;;X;;;X;;;X
2026-04-11;20:30;22:00;;Avondspel Zaterdag;Themaspel in het donker;Bos / Terrein;X;;X;;;;;;X
2026-04-11;22:00;23:00;;Silent Disco;Feest en lekkers voor de deelnemers;Hoofdterrein;;;;;;;;X;
2026-04-11;23:00;23:59;;Logboeken Jureren;Innemen logboeken en bewaken kamprust;Subkampen / Staftent;X;;;;;X;X;;
2026-04-12;07:30;08:00;;Voorbereiding Ontbijt;Fouragekratten klaarmaken;Keuken;;;;;;;;X;
2026-04-12;08:00;08:30;;Foerage Uitdelen;Uitdelen ontbijt bij keuken;Keuken;X;;;;;;X;;
2026-04-12;08:30;09:00;;Ontbijt & Overleg;Ontbijt en Spelcie-overleg;Subkampen / Staftent;X;;X;;;;;X;X
2026-04-12;09:00;09:15;;Subkampmoment;Puntjes op de i en afspraken m.b.t. lunch;Subkampen;X;;;;;;X;X;
2026-04-12;09:15;09:30;;Zondagopening;Korte centrale opening;Hoofdterrein;X;X;X;;X;X;X;;X
2026-04-12;09:30;11:30;;Hak & Stook Technieken;Workshop en beoordeling hak- en stooktechnieken;Subkampen;X;;;;;;;;X
2026-04-12;11:30;12:00;;Subkamplunch;Gezamenlijke lunch voor deelnemers en staf;Subkampen / Keuken;X;X;X;;X;X;X;X;X
2026-04-12;12:00;13:00;;Zondagspel;Eindspel voor alle subkampen;Terrein;X;;X;;;;;;X
2026-04-12;13:00;13:10;;Themasluiting;Afsluiting van het kampthema;Hoofdterrein;X;;X;;;;;;
2026-04-12;13:10;14:00;;Start Afbouw;Begin afbreken kampement en voorbereiden geluid;Terrein;X;X;X;;;;;;
2026-04-12;14:00;14:30;;Sluiting & Prijsuitreiking;Bekendmaking uitslag via GERTIE, wisselschild;Hoofdterrein;X;X;X;;X;X;X;X;X
2026-04-12;14:30;17:00;;Afbouw & Evaluatie;Vertrek groepen, afbouw terrein en eindevaluatie;Subkampen;X;X;X;;X;X;X;X;X
    """.trimIndent()

    val defaultPrograms: List<Program> get() = parseProgramFromCsv(rawTemplateCsv)

    val rawJuryTemplateCsv = """
Datum;Jurymoment;Onderdeel;Onderwerp;Max aantal Punten;Uitleg
2027-04-09;Vrijdagavond;Op/Afbouw;Materiaalzorg;8.0;Word er goed met de materialen omgegaan?
2027-04-09;Vrijdagavond;Op/Afbouw;Bagagezorg;8.0;Hoe wordt er met persoonlijke spullen omgegaan?
2027-04-09;Vrijdagavond;Op/Afbouw;Taakverdeling;8.0;Zijn er duidelijke taken verdeeld?
2027-04-09;Vrijdagavond;Op/Afbouw;Samenwerking;8.0;Wordt er goed samengewerkt?
2027-04-09;Vrijdagavond;Op/Afbouw;Aanmelden;8.0;Zijn alle patrouilleleden tijdig en compleet aangemeld bij de organisatie?
2027-04-09;Vrijdagavond;Op/Afbouw;Tijd;8.0;Zijn ze efficient bezig
2027-04-09;Vrijdagavond;Tijd;vr opening;8.0;Is de patrouille op tijd aanwezig bij de opening op vrijdagavond?
2027-04-09;Vrijdagavond;Tijd;vr briefing;8.0;Is de PL/APL op tijd aanwezig bij de briefing op vrijdagavond?
2027-04-09;Vrijdagavond;Tijd;Vr Thema;8.0;Is de patrouille op tijd aanwezig bij de thema-opening op vrijdagavond?
2027-04-09;Vrijdagavond;Uniform;netheid Vrijdag;5.0;Zijn de installatiescouthoofddoeken en het uniform schoon en ordelijk op vrijdag?
2027-04-09;Vrijdagavond;Uniform;Uniformiteit  Vrijdag;5.0;Draagt het gehele team het juiste en volledige scoutinguniform op vrijdag?
2027-04-09;Vrijdagavond;Rust;Kamprust vrijdag 23:00;10.0;Is het op het subkamp stil en bevindt iedereen zich in de tent om 23:00 uur?
2027-04-10;Zaterdagochtend;Logboek;Omslag;16.0;Is de omslag van het logboek creatief, stevig en passend binnen het kampthema?
2027-04-10;Zaterdagochtend;Logboek;Parobanummer, naam;4.0;Staan het patrouillenummer en de naam van de groep duidelijk op het logboek?
2027-04-10;Zaterdagochtend;Logboek;Voorstellen;8.0;Stelt de patrouille zich op een leuke en originele manier voor in het logboek?
2027-04-10;Zaterdagochtend;Logboek;Inhoud/voorbereiding;16.0;Is het logboek netjes uitgewerkt met verslagen, voorbereidingen en foto’s/tekeningen?
2027-04-10;Zaterdagochtend;Thema;Thema Logboek;8.0;In hoeverre is het kampthema creatief verwerkt in de stijl van het logboek?
2027-04-10;Zaterdagochtend;Tijd;za AP/PL ;8.0;Zijn de PL en APL op tijd aanwezig voor het ochtendoverleg op zaterdag?
2027-04-10;Zaterdagochtend;Tijd;za opening;16.0;Is de patrouille op tijd en opgesteld aanwezig bij de ochtendopening op zaterdag?
2027-04-10;Zaterdagochtend;Kampement;Terrein - Afval scheiding;8.0;Wordt afval op het terrein op de juiste manier gescheiden (PMD, rest, papier)?
2027-04-10;Zaterdagochtend;Kampement;Terrein - Afval van de grond;8.0;Is het terrein vrij van zwerfafval en ligt er niets los op het gras?
2027-04-10;Zaterdagochtend;Thema;Terrein - Thema;36.0;Is het keukenterrein en de aankleding sfeervol gedecoreerd volgens het kampthema?
2027-04-10;Zaterdagochtend;Kampement;Terrein - Netje en opgeruimd?;8.0;Oogst het gehele keukenterrein overzichtelijk, opgeruimd en ordelijk?
2027-04-10;Zaterdagochtend;Kampement;Keuken- Zitgelegenheid;8.0;Is er een deugdelijke en veilige zitgelegenheid/tafel gemaakt voor het team?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Keukenzeil;8.0;Hangt het keukenzeil strak, waterdicht en op voldoende hoogte boven de kookplaats?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Kwaliteit sjorringen;24.0;Zijn alle pioniersjorringen (kruissjorring, diagonaal) strak en correct gelegd?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Keukenkist dicht/opslot;8.0;Is de keukenkist gesloten als er niet gekookt wordt ter bescherming van spullen?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Kist netjes opgeruimd?;8.0;Is de inhoud van de keukenkist overzichtelijk, schoon en geordend ingericht?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Kist van de grond;8.0;Staat de keukenkist op balkjes/pionierhout vrij van de natte ondergrond?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Kookplaats schoon;8.0;Is de kookplek vrij van vetvlekken, etensresten en vuil?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Keukengerei schoon;8.0;Zijn de pannen, borden, bestek en kookgerei grondig schoongemaakt?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Tafelblad schoon;8.0;Is het werkblad/tafelblad van de keuken hygiënisch schoon en droog?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Gaskraan dicht?;8.0;Is de gaskraan van de kookstel/gasfles dichtgedraaid na gebruik?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Gasslangen niet ouder dan 5j;0.0;Voldoen de gasslangen aan de veiligheidsnorm (niet ouder dan 5 jaar)?
2027-04-10;Zaterdagochtend;Kampement;Keuken - Blusmiddelen voorhanden;0.0;Is er een goedgekeurde blusdeken en/of brandblusser direct grijpbaar bij de kookplek?
2027-04-10;Zaterdagochtend;Kampement;Tent - Tentdoek gespannen?;8.0;Staat het tentdoek strak gespannen zonder plooien of doorhangen?
2027-04-10;Zaterdagochtend;Kampement;Tent - Scheerlijnen goed?;8.0;Zijn alle scheerlijnen op de juiste hoek en spanning afgespannen?
2027-04-10;Zaterdagochtend;Kampement;Tent -Haringen op een lijn;8.0;Slaan alle haringen netjes in een strakke lijn en in een hoek van 45 graden in de grond?
2027-04-10;Zaterdagochtend;Kampement;Tent - Palen recht?;8.0;Staan de tentpalen kaarsrecht waterpas opgesteld?
2027-04-10;Zaterdagochtend;Kampement;Tent - Grondzeil schoon?;8.0;Is het grondzeil in de tent schoon, droog en vrij van modder/zand?
2027-04-10;Zaterdagochtend;Kampement;Tent - Bagage opgeruimd?;8.0;Ligt alle persoonlijke bagage netjes ingepakt in de tassen en opgeruimd?
2027-04-10;Zaterdagochtend;Kampement;Tent - Tentdoek vrij?;8.0;Raakt er geen bagage of kleding het tentdoek aan (voorkomen van lekkage)?
2027-04-10;Zaterdagmiddag;Maaltijd;Handen wassen;8.0;Wassen alle patrouilleleden aantoonbaar hun handen met zeep voor de voorbereiding?
2027-04-10;Zaterdagmiddag;Maaltijd;Geen los eten op tafel;8.0;Zijn ingredienten netjes in schalen or verpakkingen opgeborgen tijdens het koken?
2027-04-10;Zaterdagmiddag;Maaltijd;Geen afval op tafel;8.0;Wordt snijafval en verpakkingsmateriaal direct in de afvalzak gegooid?
2027-04-10;Zaterdagmiddag;Maaltijd;Kookgerei niet los op tafel;8.0;Ligt gebruikt kookgerei (messen, lepels) op een schone onderlegger of plank?
2027-04-10;Zaterdagmiddag;Maaltijd;Sfeer onderling;8.0;Is er een goede, gezellige sfeer en verdeling van taken tijdens het bereiden en eten?
2027-04-10;Zaterdagmiddag;Thema;tafel in thema;8.0;Is de eettafel sfeervol en herkenbaar aangekleed in de stijl van het kampthema?
2027-04-10;Zaterdagmiddag;Maaltijd;menukaart;8.0;Is er een creatieve menukaart aanwezig met daarop het maaltijdmenu vermeld?
2027-04-10;Zaterdagmiddag;Thema;verklarend verhaaltje;16.0;Presenteert het team het menu aan de jury met een origineel themaalibi of verhaal?
2027-04-10;Zaterdagmiddag;Thema;passende gerechten;0.0;Sluiten de namen en presentatie van de gerechten aan bij het kampthema?
2027-04-10;Zaterdagmiddag;Maaltijd;drinken bij maaltijd;4.0;Is er voldoende en passend drinken geserveerd tijdens de warme maaltijd?
2027-04-10;Zaterdagmiddag;Maaltijd;goed gaar;16.0;Zijn alle onderdelen van de maaltijd (vlees/groente/aardappels) goed en veilig gegaard?
2027-04-10;Zaterdagmiddag;Maaltijd;Samenstelling;8.0;Is de maaltijd evenwichtig samengesteld (voldoende groente, koolhydraten, eiwit)?
2027-04-10;Zaterdagmiddag;Maaltijd;alles tegelijk klaar;8.0;Worden alle onderdelen van het hoofdgerecht warm en gelijktijdig geserveerd?
2027-04-10;Zaterdagmiddag;Maaltijd;Complexiteit Box;4.0;In hoeverre heeft de patrouille uitdagende kooktechnieken toegepast met de ingrediënten?
2027-04-10;Zaterdagmiddag;Maaltijd;Inventiviteit;16.0;Hoe creatief en origineel is de patrouille omgegaan met de ingrediënten uit de kookbox?
2027-04-10;Zaterdagmiddag;Maaltijd;Alles goed droog;;Is al het afgewassen servies en keukengerei grondig afgedroogd voor opbergen?
2027-04-10;Zaterdagmiddag;Maaltijd;Netjes ingeruimd in kist;;Staat de afwas schoon en overzichtelijk op de vaste plek in de keukenkist?
2027-04-10;Zaterdagmiddag;Maaltijd;Theedoeken opgehangen;;Zijn de gebruikte theedoeken en vaatdoeken netjes te drogen gehangen?
2027-04-10;Zaterdagmiddag;Thema;Thuisopdracht;0.0;Is de vooraf gemaakte thuisopdracht tijdig ingeleverd en uitgewerkt conform de eisen?
2027-04-10;Zaterdagmiddag;Tijd;za afwas;;Is de afwas binnen de gestelde tijd na de maaltijd volledig afgerond?
    """.trimIndent()

    val defaultAspects: List<ScoringAspect> get() = parseAspectsFromCsv(rawJuryTemplateCsv)

    val defaultPatrols = listOf(
        Patrol(
            number = "01",
            name = "De Vallende Sterren",
            scoutingGroup = "Ascanengroep",
            city = "Lelystad",
            subcamp = "Subkamp Oranje",
            subcampColorHex = 0xFFE65100, // Oranje
            mealBox = "De Schaduw van de Spaghettischim",
            colorHex = 0xFFE65100,
            contactPerson = ContactPerson(
                name = "Sverre van der Kleij",
                phone = "0683899414",
                email = "Sverre.vanderkleij@ascanen.nl"
            ),
            members = listOf(
                ParobaMember(
                    memberNumber = "604488775",
                    firstName = "Hannah",
                    lastName = "Wessels",
                    gender = "Vrouw",
                    birthDate = "29-09-2012",
                    role = "Ploegleider (PL)",
                    phone = "+31 6 555 333 11",
                    emergencyPhone = "+31 6 555 333 11",
                    specialNotes = ""
                ),
                ParobaMember(
                    memberNumber = "603570847",
                    firstName = "Casper",
                    lastName = "Vermeulen",
                    gender = "Man",
                    birthDate = "14-09-2011",
                    role = "Assistent ploegleider (APL)",
                    phone = "+31 6 555 333 11",
                    emergencyPhone = "",
                    medicalNotes = "Diverse medicatie",
                    specialNotes = "Diverse medicatie"
                ),
                ParobaMember(
                    memberNumber = "603671981",
                    firstName = "Erik",
                    lastName = "Zwiers",
                    gender = "Man",
                    birthDate = "19-05-2013",
                    role = "Lid"
                ),
                ParobaMember(
                    memberNumber = "603698095",
                    firstName = "Gijs",
                    lastName = "Maatman",
                    gender = "Man",
                    birthDate = "18-02-2014",
                    role = "Lid",
                    medicalNotes = "hoofdpijn - astma - migraine",
                    specialNotes = "hoofdpijn - astma - migraine"
                ),
                ParobaMember(
                    memberNumber = "604554797",
                    firstName = "Skyler",
                    preposition = "den",
                    lastName = "Braver",
                    gender = "Man",
                    birthDate = "11-03-2011",
                    role = "Lid"
                ),
                ParobaMember(
                    memberNumber = "604486014",
                    firstName = "Erwin",
                    lastName = "Adamus",
                    gender = "Man",
                    birthDate = "11-01-2013",
                    role = "Lid"
                )
            ),
            membersCount = 6,
            motto = "Stralend door de nacht!"
        ),
        Patrol(
            number = "02",
            name = "Wolven",
            scoutingGroup = "Scouting Flevo",
            city = "Almere",
            subcamp = "Subkamp Rood",
            subcampColorHex = 0xFFD32F2F, // Rood
            colorHex = 0xFFD32F2F,
            membersCount = 6,
            motto = "Samen staan we sterk!"
        ),
        Patrol(
            number = "03",
            name = "Valken",
            scoutingGroup = "De Zwervers",
            city = "Dronten",
            subcamp = "Subkamp Blauw",
            subcampColorHex = 0xFF1976D2, // Blauw
            colorHex = 0xFF1976D2,
            membersCount = 7,
            motto = "Vliegensvlug en scherp!"
        ),
        Patrol(
            number = "04",
            name = "Beren",
            scoutingGroup = "Polaris",
            city = "Harderwijk",
            subcamp = "Subkamp Groen",
            subcampColorHex = 0xFF388E3C, // Groen
            colorHex = 0xFF388E3C,
            membersCount = 8,
            motto = "Kracht door vriendschap!"
        ),
        Patrol(
            number = "05",
            name = "Uilen",
            scoutingGroup = "St. Joris",
            city = "Zeewolde",
            subcamp = "Subkamp Oranje",
            subcampColorHex = 0xFFE65100, // Oranje
            colorHex = 0xFFE65100,
            membersCount = 6,
            motto = "Wijs in het bos!"
        )
    )

    fun parseProgramFromCsv(csvContent: String): List<Program> {
        val cleanCsv = csvContent.replace("\uFEFF", "") // Verwijder verborgen Excel BOM karakters
        val lines = cleanCsv.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val headerTokens = splitCsvLine(lines.first()).map { it.trim().removeSurrounding("\"") }
        val hasTemplateHeader = headerTokens.any { it.equals("Datum", ignoreCase = true) || it.equals("Starttijd", ignoreCase = true) }

        if (hasTemplateHeader) {
            val datumIdx = headerTokens.indexOfFirst { it.equals("Datum", ignoreCase = true) }
            val startIdx = headerTokens.indexOfFirst { it.equals("Starttijd", ignoreCase = true) }
            val eindIdx = headerTokens.indexOfFirst { it.equals("Eindtijd", ignoreCase = true) }
            val notifIdx = headerTokens.indexOfFirst { it.equals("Notificatie", ignoreCase = true) }
            val titelIdx = headerTokens.indexOfFirst { it.equals("Titel", ignoreCase = true) }
            val omschIdx = headerTokens.indexOfFirst { it.equals("Omschrijving", ignoreCase = true) }
            val locIdx = headerTokens.indexOfFirst { it.equals("Locatie", ignoreCase = true) }

            val knownTeams = listOf("OrganisatieTeam", "OT", "Spelteam", "Theaterteam", "Hiketeam", "JuryTeam", "Subkampleiding", "Kookstaf", "Handjes")
            val teamHeaders = headerTokens.mapIndexedNotNull { idx, name ->
                val cleanName = name.trim()
                val isKnownTeam = knownTeams.any { it.equals(cleanName, ignoreCase = true) }
                if ((idx > locIdx && locIdx != -1) || isKnownTeam) {
                    val normalizedName = when {
                        cleanName.equals("OT", ignoreCase = true) -> "OrganisatieTeam"
                        else -> cleanName
                    }
                    idx to normalizedName
                } else null
            }

            val results = mutableListOf<Program>()
            for ((lineIdx, line) in lines.drop(1).withIndex()) {
                val tokens = splitCsvLine(line)
                val title = tokens.getOrNull(if (titelIdx >= 0) titelIdx else 4)?.trim() ?: ""
                if (title.isBlank()) continue

                val date = if (datumIdx >= 0) tokens.getOrNull(datumIdx)?.trim() ?: "" else ""
                val startTime = if (startIdx >= 0) tokens.getOrNull(startIdx)?.trim() ?: "" else ""
                val endTime = if (eindIdx >= 0) tokens.getOrNull(eindIdx)?.trim() ?: "" else ""
                val notification = if (notifIdx >= 0) tokens.getOrNull(notifIdx)?.trim() ?: "" else ""
                val description = if (omschIdx >= 0) tokens.getOrNull(omschIdx)?.trim() ?: "" else ""
                val location = if (locIdx >= 0) tokens.getOrNull(locIdx)?.trim() ?: "" else ""

                val requiredTeams = mutableListOf<String>()
                for ((teamIdx, teamName) in teamHeaders) {
                    val valAtIdx = tokens.getOrNull(teamIdx)?.trim()
                    if (valAtIdx?.equals("X", ignoreCase = true) == true) {
                        requiredTeams.add(teamName)
                    }
                }

                results.add(
                    Program(
                        id = (lineIdx + 1).toString(),
                        date = date,
                        startTime = startTime,
                        endTime = endTime,
                        notification = notification,
                        title = title,
                        description = description,
                        location = location,
                        requiredTeams = requiredTeams
                    )
                )
            }
            return results
        }

        val results = mutableListOf<Program>()
        val hasHeader = lines.first().contains("titel", ignoreCase = true) ||
                lines.first().contains("title", ignoreCase = true) ||
                lines.first().contains("omschrijving", ignoreCase = true) ||
                lines.first().contains("description", ignoreCase = true) ||
                lines.first().contains("tijd", ignoreCase = true) ||
                lines.first().contains("time", ignoreCase = true) ||
                lines.first().contains("programma", ignoreCase = true)

        val dataLines = if (hasHeader) lines.drop(1) else lines

        for ((index, line) in dataLines.withIndex()) {
            val tokens = splitCsvLine(line)
            if (tokens.isNotEmpty()) {
                val title = tokens.getOrNull(0)?.trim() ?: continue
                if (title.isBlank()) continue
                val description = tokens.getOrNull(1)?.trim() ?: ""
                val time = tokens.getOrNull(2)?.trim() ?: ""
                val location = tokens.getOrNull(3)?.trim() ?: ""

                results.add(
                    Program(
                        id = (index + 1).toString(),
                        title = title,
                        description = description,
                        time = time,
                        location = location
                    )
                )
            }
        }
        return results
    }

    data class ParsedAspectsAndScoresResult(
        val aspects: List<ScoringAspect>,
        val scores: List<ScoreEntry>,
        val patrols: List<Patrol>
    )

    fun extractPatrolNumberFromHeader(headerToken: String): String? {
        val clean = headerToken.trim()
        if (clean.isBlank()) return null

        if (clean.startsWith("#")) {
            val num = clean.removePrefix("#").trim()
            if (num.isNotBlank() && num.all { it.isDigit() }) {
                return num
            }
        }

        val match = Regex("(?:paroba|patrouille|ronde|bak)\\s*#?\\s*(\\d+)", RegexOption.IGNORE_CASE).find(clean)
        if (match != null) {
            return match.groupValues[1]
        }

        return null
    }

    fun parseAspectsAndScoresFromCsv(
        csvContent: String,
        existingPatrols: List<Patrol> = emptyList()
    ): ParsedAspectsAndScoresResult {
        val lines = csvContent.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return ParsedAspectsAndScoresResult(emptyList(), emptyList(), emptyList())

        val headerTokens = splitCsvLine(lines.first()).map { it.trim() }

        val datumIdx = headerTokens.indexOfFirst { it.equals("Datum", ignoreCase = true) }
        val momentIdx = headerTokens.indexOfFirst { it.equals("Jurymoment", ignoreCase = true) }
        val onderdeelIdx = headerTokens.indexOfFirst { it.equals("Onderdeel", ignoreCase = true) }
        val onderwerpIdx = headerTokens.indexOfFirst {
            it.equals("Onderwerp", ignoreCase = true) ||
            it.equals("Onderdeel/Onderwerp", ignoreCase = true) ||
            it.equals("Naam", ignoreCase = true) ||
            it.equals("Aspect", ignoreCase = true)
        }
        val pointsIdx = headerTokens.indexOfFirst {
            it.contains("Max Punten", ignoreCase = true) ||
            it.contains("MaxPunten", ignoreCase = true) ||
            it.contains("Punten", ignoreCase = true)
        }
        val uitlegIdx = headerTokens.indexOfFirst {
            it.equals("Uitleg", ignoreCase = true) ||
            it.contains("Omschrijving", ignoreCase = true) ||
            it.equals("Description", ignoreCase = true)
        }

        val patrolHeaderCols = headerTokens.mapIndexedNotNull { idx, token ->
            val numStr = extractPatrolNumberFromHeader(token)
            if (numStr != null) idx to numStr else null
        }

        val aspects = mutableListOf<ScoringAspect>()
        val scores = mutableListOf<ScoreEntry>()
        val newPatrols = mutableListOf<Patrol>()

        val patrolNumberToIdMap = mutableMapOf<String, String>()
        val colors = listOf(0xFF1976D2, 0xFF388E3C, 0xFFD32F2F, 0xFFF57C00, 0xFF7B1FA2, 0xFF00796B)

        for ((_, rawNumStr) in patrolHeaderCols) {
            val paddedNum = rawNumStr.padStart(2, '0')
            val existing = existingPatrols.find { p ->
                val pNum = p.number.trim()
                pNum == rawNumStr ||
                pNum.padStart(2, '0') == paddedNum ||
                pNum.filter { it.isDigit() } == rawNumStr.filter { it.isDigit() }
            }

            if (existing != null) {
                patrolNumberToIdMap[rawNumStr] = existing.id
            } else {
                val existingInNew = newPatrols.find { p -> p.number == paddedNum }
                if (existingInNew != null) {
                    patrolNumberToIdMap[rawNumStr] = existingInNew.id
                } else {
                    val generatedId = "patrol_num_$paddedNum"
                    val createdPatrol = Patrol(
                        id = generatedId,
                        number = paddedNum,
                        name = "PaRoBa $paddedNum",
                        colorHex = colors[newPatrols.size % colors.size]
                    )
                    newPatrols.add(createdPatrol)
                    patrolNumberToIdMap[rawNumStr] = generatedId
                }
            }
        }

        val isJuryTemplate = headerTokens.any {
            it.equals("Jurymoment", ignoreCase = true) || it.equals("Onderwerp", ignoreCase = true)
        }

        val dataLines = lines.drop(1)

        for (line in dataLines) {
            val tokens = splitCsvLine(line)
            if (tokens.isEmpty()) continue

            val nameIdx = if (onderwerpIdx >= 0) onderwerpIdx else 0
            val name = tokens.getOrNull(nameIdx)?.trim() ?: ""
            if (name.isBlank()) continue

            val date = if (datumIdx >= 0) tokens.getOrNull(datumIdx)?.trim() ?: "" else ""
            val juryMoment = if (momentIdx >= 0) tokens.getOrNull(momentIdx)?.trim() ?: "" else ""
            val category = if (onderdeelIdx >= 0) tokens.getOrNull(onderdeelIdx)?.trim()?.ifBlank { "Algemeen" } ?: "Algemeen" else if (tokens.size >= 3 && !isJuryTemplate) tokens.getOrNull(2)?.trim()?.ifBlank { "Algemeen" } ?: "Algemeen" else "Algemeen"
            val rawPoints = if (pointsIdx >= 0) tokens.getOrNull(pointsIdx)?.trim() ?: "" else if (!isJuryTemplate) tokens.getOrNull(1)?.trim() ?: "" else ""
            val maxPoints = rawPoints.toDoubleOrNull()?.toInt() ?: 10
            val description = if (uitlegIdx >= 0) tokens.getOrNull(uitlegIdx)?.trim() ?: "" else if (!isJuryTemplate) tokens.getOrNull(3)?.trim() ?: "" else ""

            val aspect = ScoringAspect(
                name = name,
                maxPoints = maxPoints,
                category = category,
                description = description,
                juryMoment = juryMoment,
                date = date
            )
            aspects.add(aspect)

            for ((colIdx, rawNumStr) in patrolHeaderCols) {
                val cellValue = tokens.getOrNull(colIdx)?.trim() ?: ""
                val pointsGiven = cellValue.toDoubleOrNull()?.toInt()
                if (pointsGiven != null) {
                    val patrolId = patrolNumberToIdMap[rawNumStr] ?: continue
                    val scoreId = "${patrolId}_${aspect.id}"
                    scores.add(
                        ScoreEntry(
                            id = scoreId,
                            patrolId = patrolId,
                            aspectId = aspect.id,
                            judgeName = "CSV Import",
                            points = pointsGiven,
                            notes = "Geïmporteerd uit CSV"
                        )
                    )
                }
            }
        }

        return ParsedAspectsAndScoresResult(aspects, scores, newPatrols)
    }

    fun parseAspectsFromCsv(csvContent: String): List<ScoringAspect> {
        return parseAspectsAndScoresFromCsv(csvContent).aspects
    }

    /**
     * Parst categorieën en sleutel-percentages uit een CSV string.
     * Verwacht kolommen zoals: Naam Categorie; Standaard Sleutel Percentage
     */
    fun parseCategoryWeightsFromCsv(csvContent: String): List<CategoryWeight> {
        val cleanCsv = csvContent.replace("\uFEFF", "")
        val lines = cleanCsv.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val results = mutableListOf<CategoryWeight>()

        val firstLine = lines.first()
        val headerTokens = splitCsvLine(firstLine).map { it.trim().removeSurrounding("\"").lowercase() }

        var categoryIdx = headerTokens.indexOfFirst { it.contains("categorie") || it.contains("onderdeel") || it.contains("naam") }
        var percentageIdx = headerTokens.indexOfFirst { it.contains("percentage") || it.contains("sleutel") || it.contains("gewicht") || it.contains("%") || it.contains("gewenst") }

        val hasHeader = categoryIdx >= 0 || percentageIdx >= 0
        val dataLines = if (hasHeader) lines.drop(1) else lines

        if (categoryIdx < 0) categoryIdx = 0
        if (percentageIdx < 0) percentageIdx = 1

        for (line in dataLines) {
            val tokens = splitCsvLine(line).map { it.trim().removeSurrounding("\"") }
            if (tokens.size <= categoryIdx) continue

            val catName = tokens[categoryIdx]
            if (catName.isBlank() || catName.equals("totaal", ignoreCase = true) || catName.equals("categorie", ignoreCase = true) || catName.equals("naam categorie", ignoreCase = true)) continue

            val rawPctStr = if (tokens.size > percentageIdx) tokens[percentageIdx] else ""
            val cleanPctStr = rawPctStr.replace("%", "").replace(",", ".").trim()
            val pctFloat = cleanPctStr.toFloatOrNull() ?: 0f

            results.add(CategoryWeight(categoryName = catName, percentage = pctFloat))
        }

        return results
    }

    /**
     * Parst patrouilles / PaRoBa's uit een CSV string.
     * Ondersteunt zowel het officiële RSW Inschrijfformulier als eenvoudige CSV lijsten.
     */
    fun parsePatrolsFromCsv(csvContent: String): List<Patrol> {
        val cleanCsv = csvContent.replace("\uFEFF", "")
        val lines = cleanCsv.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        // 1. Controleer of dit een officieel RSW Inschrijfformulier (verticaal format) is
        val isRswForm = lines.any {
            it.contains("Inschrijfformulier", ignoreCase = true) ||
            it.contains("Paroba naam", ignoreCase = true) ||
            it.contains("Deelnemer informatie", ignoreCase = true)
        }

        if (isRswForm) {
            val rswParoba = parseRswRegistrationForm(lines)
            if (rswParoba != null) {
                return listOf(rswParoba)
            }
        }

        // 2. Controleer of dit een tabel-CSV is met een header (bijv. Subkamp;Ploegnr;Ploegnaam;...;ScoutTel;...)
        val firstLine = lines.first()
        val headerTokens = splitCsvLine(firstLine).map { it.trim().removeSurrounding("\"") }

        val subkampIdx = headerTokens.indexOfFirst { it.equals("Subkamp", ignoreCase = true) }
        val ploegnrIdx = headerTokens.indexOfFirst { it.equals("Ploegnr", ignoreCase = true) || it.equals("PloegNummer", ignoreCase = true) || it.equals("Ploeg_nr", ignoreCase = true) }
        val ploegnaamIdx = headerTokens.indexOfFirst { it.equals("Ploegnaam", ignoreCase = true) || it.equals("ParobaNaam", ignoreCase = true) || it.equals("Naam", ignoreCase = true) }
        val groepsnaamIdx = headerTokens.indexOfFirst { it.equals("Groepsnaam", ignoreCase = true) || it.equals("ScoutingGroep", ignoreCase = true) }
        val plaatsIdx = headerTokens.indexOfFirst { it.equals("Plaats", ignoreCase = true) || it.equals("Stad", ignoreCase = true) }
        val maaltijdboxIdx = headerTokens.indexOfFirst { it.equals("Maaltijdbox", ignoreCase = true) || it.equals("Box", ignoreCase = true) }
        val contactNaamIdx = headerTokens.indexOfFirst { it.equals("ContactNaam", ignoreCase = true) || it.equals("ContactPersoon", ignoreCase = true) }
        val contactTelIdx = headerTokens.indexOfFirst { it.equals("ContactTel", ignoreCase = true) || it.equals("ContactTelefoon", ignoreCase = true) }
        val contactEmailIdx = headerTokens.indexOfFirst { it.equals("ContactEmail", ignoreCase = true) || it.equals("ContactMail", ignoreCase = true) }

        val voornaamIdx = headerTokens.indexOfFirst { it.equals("Voornaam", ignoreCase = true) }
        val achternaamIdx = headerTokens.indexOfFirst { it.equals("Achternaam", ignoreCase = true) }
        val rolIdx = headerTokens.indexOfFirst { it.equals("Rol", ignoreCase = true) || it.equals("Functie", ignoreCase = true) }
        val geboortedatumIdx = headerTokens.indexOfFirst { it.equals("Geboortedatum", ignoreCase = true) || it.equals("GebDatum", ignoreCase = true) }
        val scoutTelIdx = headerTokens.indexOfFirst { it.equals("ScoutTel", ignoreCase = true) || it.equals("ScoutTelefoon", ignoreCase = true) || it.equals("DeelnemerTel", ignoreCase = true) || it.equals("Tel", ignoreCase = true) }
        val dieetIdx = headerTokens.indexOfFirst { it.contains("Dieet", ignoreCase = true) || it.contains("Voeding", ignoreCase = true) }
        val medischIdx = headerTokens.indexOfFirst { it.contains("Medisch", ignoreCase = true) || it.contains("Allergie", ignoreCase = true) }

        val isTabularCsv = ploegnaamIdx >= 0 || (voornaamIdx >= 0 && achternaamIdx >= 0)

        if (isTabularCsv) {
            val dataLines = lines.drop(1)
            val patrolMap = mutableMapOf<String, Patrol>()
            val colors = listOf(0xFFE65100, 0xFF1976D2, 0xFF388E3C, 0xFFD32F2F, 0xFF7B1FA2, 0xFF00796B)

            for (line in dataLines) {
                val tokens = splitCsvLine(line).map { it.trim().removeSurrounding("\"") }
                if (tokens.isEmpty()) continue

                val ploegnaam = if (ploegnaamIdx >= 0) tokens.getOrNull(ploegnaamIdx) ?: "" else ""
                val rawPloegnr = if (ploegnrIdx >= 0) tokens.getOrNull(ploegnrIdx) ?: "" else ""
                val ploegnr = rawPloegnr.filter { it.isDigit() }.padStart(2, '0').ifBlank { rawPloegnr }

                val key = if (ploegnr.isNotBlank()) "nr_$ploegnr" else if (ploegnaam.isNotBlank()) "name_$ploegnaam" else continue

                val subkamp = if (subkampIdx >= 0) tokens.getOrNull(subkampIdx)?.ifBlank { "Subkamp Oranje" } ?: "Subkamp Oranje" else "Subkamp Oranje"
                val groepsnaam = if (groepsnaamIdx >= 0) tokens.getOrNull(groepsnaamIdx) ?: "" else ""
                val plaats = if (plaatsIdx >= 0) tokens.getOrNull(plaatsIdx) ?: "" else ""
                val maaltijdbox = if (maaltijdboxIdx >= 0) tokens.getOrNull(maaltijdboxIdx) ?: "" else ""

                val cNaam = if (contactNaamIdx >= 0) tokens.getOrNull(contactNaamIdx) ?: "" else ""
                val cTel = if (contactTelIdx >= 0) tokens.getOrNull(contactTelIdx) ?: "" else ""
                val cEmail = if (contactEmailIdx >= 0) tokens.getOrNull(contactEmailIdx) ?: "" else ""

                val existingPatrol = patrolMap[key] ?: Patrol(
                    number = ploegnr,
                    name = ploegnaam.ifBlank { "PaRoBa $ploegnr" },
                    scoutingGroup = groepsnaam,
                    city = plaats,
                    subcamp = if (subkamp.startsWith("Subkamp", ignoreCase = true)) subkamp else "Subkamp $subkamp",
                    subcampColorHex = colors[patrolMap.size % colors.size],
                    mealBox = maaltijdbox,
                    contactPerson = ContactPerson(name = cNaam, phone = cTel, email = cEmail),
                    members = emptyList()
                )

                val voornaam = if (voornaamIdx >= 0) tokens.getOrNull(voornaamIdx) ?: "" else ""
                val achternaam = if (achternaamIdx >= 0) tokens.getOrNull(achternaamIdx) ?: "" else ""
                val rol = if (rolIdx >= 0) tokens.getOrNull(rolIdx)?.ifBlank { "Lid" } ?: "Lid" else "Lid"
                val birth = if (geboortedatumIdx >= 0) tokens.getOrNull(geboortedatumIdx) ?: "" else ""
                val scoutTel = if (scoutTelIdx >= 0) tokens.getOrNull(scoutTelIdx) ?: "" else ""
                val dieet = if (dieetIdx >= 0) tokens.getOrNull(dieetIdx) ?: "" else ""
                val medisch = if (medischIdx >= 0) tokens.getOrNull(medischIdx) ?: "" else ""

                if (voornaam.isNotBlank() || achternaam.isNotBlank()) {
                    val member = ParobaMember(
                        firstName = voornaam,
                        lastName = achternaam,
                        role = rol,
                        birthDate = normalizeBirthDate(birth),
                        phone = scoutTel,
                        dietNotes = dieet,
                        medicalNotes = medisch,
                        specialNotes = if (dieet.isNotBlank() && medisch.isNotBlank()) "$dieet | Med: $medisch" else dieet.ifBlank { medisch }
                    )
                    patrolMap[key] = existingPatrol.copy(
                        members = existingPatrol.members + member,
                        membersCount = (existingPatrol.members.size + 1)
                    )
                } else {
                    patrolMap[key] = existingPatrol
                }
            }

            if (patrolMap.isNotEmpty()) {
                return patrolMap.values.toList()
            }
        }

        // 3. Fallback: reguliere eenvoudige CSV lijst van patrouilles
        val cleanLines = lines.filter { it.isNotBlank() }
        val results = mutableListOf<Patrol>()
        val hasHeader = cleanLines.firstOrNull()?.let {
            it.contains("naam", ignoreCase = true) ||
            it.contains("patrouille", ignoreCase = true) ||
            it.contains("paroba", ignoreCase = true)
        } ?: false

        val dataLines = if (hasHeader) cleanLines.drop(1) else cleanLines
        val colors = listOf(0xFF1976D2, 0xFF388E3C, 0xFFD32F2F, 0xFFF57C00, 0xFF7B1FA2, 0xFF00796B)

        for ((index, line) in dataLines.withIndex()) {
            val tokens = splitCsvLine(line)
            if (tokens.isNotEmpty()) {
                val name = tokens.getOrNull(0)?.trim() ?: continue
                if (name.isBlank()) continue
                val membersCount = tokens.getOrNull(1)?.trim()?.toIntOrNull() ?: 6
                val motto = tokens.getOrNull(2)?.trim() ?: ""

                results.add(
                    Patrol(
                        name = name,
                        colorHex = colors[index % colors.size],
                        membersCount = membersCount,
                        motto = motto
                    )
                )
            }
        }
        return results
    }

    private fun parseRswRegistrationForm(lines: List<String>): Patrol? {
        var scoutingGroup = ""
        var city = ""
        var parobaName = ""
        var mealBox = ""
        var contactName = ""
        var contactPhone = ""
        var contactEmail = ""
        val members = mutableListOf<ParobaMember>()

        var inContactSection = false
        var inMembersSection = false

        for (rawLine in lines) {
            val clean = rawLine.replace("\uFFFD", "").replace("", "").trim()
            if (clean.isBlank()) continue

            val tokens = splitCsvLine(clean).map { it.trim() }
            if (tokens.isEmpty()) continue

            // Zoek sleutel-waarde paren
            for (i in 0 until tokens.size - 1) {
                val key = tokens[i].lowercase()
                val value = tokens[i + 1]

                when {
                    key.contains("scouting groep") -> scoutingGroup = value
                    key.contains("plaats") -> city = value
                    key.contains("paroba naam") -> parobaName = value
                    key.contains("maaltijdbox") -> mealBox = value
                    key.contains("contact persoon") -> {
                        inContactSection = true
                        inMembersSection = false
                    }
                    key.contains("deelnemer informatie") -> {
                        inContactSection = false
                        inMembersSection = true
                    }
                }
            }

            // Contactpersoon velden
            if (inContactSection) {
                for (i in 0 until tokens.size - 1) {
                    val key = tokens[i].lowercase()
                    val value = tokens[i + 1]
                    when {
                        key == "naam" -> contactName = value
                        key.contains("telefoon") -> contactPhone = value
                        key.contains("mail") -> contactEmail = value
                    }
                }
            }

            // Deelnemers rijen (beginnen met een volgnummer 1, 2, 3...)
            if (inMembersSection) {
                val firstToken = tokens.firstOrNull()?.trim()
                val rowNum = firstToken?.toIntOrNull()
                if (rowNum != null && rowNum in 1..25) {
                    val firstName = tokens.getOrNull(2) ?: ""
                    val lastName = tokens.getOrNull(4) ?: ""

                    if (firstName.isNotBlank() || lastName.isNotBlank()) {
                        val rawBirth = tokens.getOrNull(6) ?: ""
                        val diet = tokens.getOrNull(10)?.trim() ?: ""
                        val medical = tokens.getOrNull(11)?.trim() ?: ""

                        members.add(
                            ParobaMember(
                                memberNumber = tokens.getOrNull(1) ?: "",
                                firstName = firstName,
                                preposition = tokens.getOrNull(3) ?: "",
                                lastName = lastName,
                                gender = tokens.getOrNull(5) ?: "",
                                birthDate = normalizeBirthDate(rawBirth),
                                role = tokens.getOrNull(7)?.ifBlank { "Lid" } ?: "Lid",
                                phone = tokens.getOrNull(8) ?: "",
                                emergencyPhone = tokens.getOrNull(9) ?: "",
                                dietNotes = diet,
                                medicalNotes = medical,
                                specialNotes = if (diet.isNotBlank() && medical.isNotBlank()) "$diet | Med: $medical" else diet.ifBlank { medical }
                            )
                        )
                    }
                }
            }
        }

        if (parobaName.isBlank()) {
            parobaName = if (scoutingGroup.isNotBlank()) "PaRoBa $scoutingGroup" else "Nieuwe PaRoBa"
        }

        val trailingNumber = Regex("\\b(\\d{1,2})\\b").find(parobaName)?.value
        val number = trailingNumber?.padStart(2, '0') ?: ""

        return Patrol(
            number = number,
            name = parobaName,
            scoutingGroup = scoutingGroup,
            city = city,
            subcamp = "Subkamp Oranje",
            subcampColorHex = 0xFFE65100,
            mealBox = mealBox,
            contactPerson = ContactPerson(
                name = contactName,
                phone = contactPhone,
                email = contactEmail
            ),
            members = members,
            membersCount = members.size.coerceAtLeast(1),
            colorHex = 0xFFE65100
        )
    }

    private fun splitCsvLine(line: String): List<String> {
        val delimiter = if (line.contains(";")) ';' else ','
        val tokens = mutableListOf<String>()
        var inQuotes = false
        val sb = StringBuilder()

        for (ch in line) {
            if (ch == '\"') {
                inQuotes = !inQuotes
            } else if (ch == delimiter && !inQuotes) {
                tokens.add(sb.toString().trim().removeSurrounding("\""))
                sb.clear()
            } else {
                sb.append(ch)
            }
        }
        tokens.add(sb.toString().trim().removeSurrounding("\""))
        return tokens
    }
}
