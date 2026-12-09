package com.scoutingnvf.gertiept.model

import androidx.annotation.Keep
import java.util.UUID

/**
 * Een subkamp op de RSW.
 */
@Keep
data class Subcamp(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val colorHex: Long = 0xFF1976D2
)

/**
 * Kleur per organisatie- of medewerkersteam.
 */
fun getTeamColorHex(teamName: String): Long {
    val clean = teamName.trim()
    return when {
        clean.contains("Organisatie", ignoreCase = true) -> 0xFFD32F2F // Rood
        clean.contains("Spel", ignoreCase = true) -> 0xFF7B1FA2 // Paars
        clean.contains("Theater", ignoreCase = true) -> 0xFFC2185B // Roze
        clean.contains("Hike", ignoreCase = true) -> 0xFF388E3C // Groen
        clean.contains("Jury", ignoreCase = true) -> 0xFF1565C0 // Blauw
        clean.contains("Subkamp", ignoreCase = true) -> 0xFFE65100 // Oranje
        clean.contains("Kook", ignoreCase = true) || clean.contains("Keuken", ignoreCase = true) -> 0xFF00796B // Teal
        clean.contains("Handjes", ignoreCase = true) || clean.contains("Hulp", ignoreCase = true) -> 0xFF5D4037 // Bruin
        clean.contains("PaRoBa", ignoreCase = true) -> 0xFFF57C00 // Amber
        else -> 0xFF4527A0 // Donker paars
    }
}

/**
 * Een jurylid of beheerder die het kamp/RSW beoordeelt.
 */
@Keep
data class JuryMember(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val email: String = "",
    val role: String = "JuryTeam",
    @field:JvmField val isAdmin: Boolean = false,
    @field:JvmField val isJury: Boolean = true,
    @field:JvmField val approved: Boolean = false,
    val avatarColorHex: Long = 0xFF1565C0
)

/**
 * Kleur per jurypost / onderdeel (Kampement, Hike, Maaltijd, Op/Afbouw, Thema, Spellen, Logboek, Uniform, Tijd, Rust).
 */
fun getOnderdeelColorHex(onderdeelName: String): Long {
    val clean = onderdeelName.trim().lowercase()
    return when {
        clean.contains("kampement") -> 0xFF2E7D32 // Groen
        clean.contains("hike") -> 0xFF795548 // Bruin / Aarde
        clean.contains("maaltijd") || clean.contains("keuken") || clean.contains("koken") -> 0xFF00796B // Teal
        clean.contains("op/afbouw") || clean.contains("afbouw") || clean.contains("opbouw") -> 0xFFE65100 // Oranje
        clean.contains("thema") -> 0xFF7B1FA2 // Paars
        clean.contains("spel") -> 0xFFC2185B // Magenta / Roze
        clean.contains("logboek") -> 0xFF1565C0 // Blauw
        clean.contains("uniform") -> 0xFF3F51B5 // Indigo / Marineblauw
        clean.contains("tijd") -> 0xFFD32F2F // Rood
        clean.contains("rust") -> 0xFF4527A0 // Donker paars / Nacht
        else -> 0xFF616161 // Neutraal grijs
    }
}

/**
 * Een te beoordelen onderdeel (bijv. Tent, Koken, Hike).
 */
@Keep
data class ScoringAspect(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "", // Onderwerp (bijv. "Materiaalzorg")
    val maxPoints: Int = 10,
    val category: String = "Algemeen", // Onderdeel (bijv. "Op/Afbouw", "Kampement", "Maaltijd", etc.)
    val description: String = "", // Uitleg
    val juryMoment: String = "", // Jurymoment (bijv. "Vrijdagavond", "Zaterdagochtend", "Zaterdagmiddag")
    val date: String = "" // Datum (bijv. "2027-04-09")
)

/**
 * Contactpersoon (leiding van de groep).
 */
@Keep
data class ContactPerson(
    val name: String = "",
    val phone: String = "",
    val email: String = ""
)

/**
 * Normaliseert geboortedatums naar dd-mm-yyyy indeling, ongeacht of ze als yyyy-mm-dd of dd-mm-yyyy in de CSV staan.
 */
fun normalizeBirthDate(rawDate: String): String {
    val clean = rawDate.trim().removeSurrounding("\"").removeSurrounding("'")
    if (clean.isBlank()) return ""

    // 1. Excel serienummer datum (bijv. 40709 = 15-06-2011)
    val asInt = clean.toIntOrNull()
    if (asInt != null && asInt in 30000..60000) {
        try {
            val cal = java.util.Calendar.getInstance().apply {
                set(1899, java.util.Calendar.DECEMBER, 30, 0, 0, 0)
                add(java.util.Calendar.DAY_OF_YEAR, asInt)
            }
            val sdf = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault())
            return sdf.format(cal.time)
        } catch (_: Exception) {}
    }

    // 2. Format YYYY-MM-DD of YYYY/MM/DD
    val yyyyMmDd = Regex("^(\\d{4})[-/.](\\d{1,2})[-/.](\\d{1,2})$").find(clean)
    if (yyyyMmDd != null) {
        val (y, m, d) = yyyyMmDd.destructured
        return "${d.padStart(2, '0')}-${m.padStart(2, '0')}-$y"
    }

    // 3. Format DD-MM-YYYY of DD/MM/YYYY
    val ddMmYyyy = Regex("^(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{4})$").find(clean)
    if (ddMmYyyy != null) {
        val (d, m, y) = ddMmYyyy.destructured
        return "${d.padStart(2, '0')}-${m.padStart(2, '0')}-$y"
    }

    // 4. Format DD-MM-YY of DD/MM/YY
    val ddMmYy = Regex("^(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{2})$").find(clean)
    if (ddMmYy != null) {
        val (d, m, y) = ddMmYy.destructured
        val fullYear = if (y.toInt() in 0..30) "20$y" else "19$y"
        return "${d.padStart(2, '0')}-${m.padStart(2, '0')}-$fullYear"
    }

    // 5. 8-cijferige datums zonder scheidingsteken (bijv. 20120523 of 23052012)
    if (clean.length == 8 && clean.all { it.isDigit() }) {
        val first4 = clean.substring(0, 4).toIntOrNull() ?: 0
        val last4 = clean.substring(4, 8).toIntOrNull() ?: 0

        if (first4 in 1990..2030) {
            val y = clean.substring(0, 4)
            val m = clean.substring(4, 6)
            val d = clean.substring(6, 8)
            return "$d-$m-$y"
        } else if (last4 in 1990..2030) {
            val d = clean.substring(0, 2)
            val m = clean.substring(2, 4)
            val y = clean.substring(4, 8)
            return "$d-$m-$y"
        }
    }

    // 6. 6-cijferige datums zonder scheidingsteken (bijv. 120523 = YYMMDD of 230512 = DDMMYY)
    if (clean.length == 6 && clean.all { it.isDigit() }) {
        val p1 = clean.substring(0, 2).toIntOrNull() ?: 0
        val p2 = clean.substring(2, 4).toIntOrNull() ?: 0
        val p3 = clean.substring(4, 6).toIntOrNull() ?: 0

        if (p1 in 0..30 && p2 in 1..12 && p3 in 1..31 && p3 > 12) {
            val fullYear = "20${clean.substring(0, 2)}"
            val m = clean.substring(2, 4)
            val d = clean.substring(4, 6)
            return "$d-$m-$fullYear"
        }
        if (p3 in 0..30 && p2 in 1..12 && p1 in 1..31) {
            val fullYear = "20${clean.substring(4, 6)}"
            val d = clean.substring(0, 2)
            val m = clean.substring(2, 4)
            return "$d-$m-$fullYear"
        }
    }

    return clean
}

/**
 * Deelt opmerkingen slim in tussen Dieetwensen/Allergieën (voor Kookstaf) en Medicijnen/Medisch (voor Staf).
 * Herkent automatisch dieet- en medische trefwoorden zelfs als ze in het verkeerde CSV-veld staan.
 */
fun classifyScoutNotes(
    rawDiet: String = "",
    rawMedical: String = "",
    rawSpecial: String = ""
): Pair<String, String> {
    val dietKeywords = listOf(
        "dieet", "allergie", "allergisch", "lactose", "intolerant", "intollerant",
        "gluten", "glutenvrij", "pinda", "noten", "notenallergie", "noten allergie",
        "noten-allergie", "varkensvlees", "geen varkensvlees", "halal", "vegetarisch",
        "vega", "vegan", "melk", "koemelk", "eivervanger", "ei-allergie", "visallergie",
        "soja", "suiker", "diabeet", "diabetes", "minder suiker", "vlees"
    )

    val medicalKeywords = listOf(
        "medicijn", "medicijnen", "medicatie", "pil", "pillen", "adhd", "add",
        "astma", "puffer", "migraine", "hoofdpijn", "epilepsie", "kunstoog",
        "bril", "opgehaald", "later", "eerder", "bedplassen", "slaapwandelen", "autisme"
    )

    val combinedParts = listOf(rawDiet, rawMedical, rawSpecial)
        .flatMap { it.split(",", ";", "|", "\n") }
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()

    if (combinedParts.isEmpty()) return Pair("", "")

    val dietList = mutableListOf<String>()
    val medicalList = mutableListOf<String>()

    combinedParts.forEach { part ->
        val partLower = part.lowercase()
        val matchesDiet = dietKeywords.any { partLower.contains(it) }
        val matchesMedical = medicalKeywords.any { partLower.contains(it) }

        if (matchesDiet) {
            dietList.add(part)
        } else if (matchesMedical) {
            medicalList.add(part)
        } else {
            if (rawDiet.contains(part, ignoreCase = true)) {
                dietList.add(part)
            } else {
                medicalList.add(part)
            }
        }
    }

    return Pair(
        dietList.distinct().joinToString(", "),
        medicalList.distinct().joinToString(", ")
    )
}

/**
 * Een deelnemende scout / lid van een PaRoBa.
 */
@Keep
data class ParobaMember(
    val id: String = UUID.randomUUID().toString(),
    val memberNumber: String = "",
    val firstName: String = "",
    val preposition: String = "",
    val lastName: String = "",
    val gender: String = "",
    val birthDate: String = "",
    val role: String = "Lid", // bijv. Ploegleider (PL), Assistent ploegleider (APL), Lid
    val phone: String = "",
    val emergencyPhone: String = "",
    val dietNotes: String = "", // Dieetwensen & Allergieën (voor Kookstaf & Staf)
    val medicalNotes: String = "", // Medicijnen & Medische bijzonderheden (ALLEEN voor Staf, NIET Kookstaf)
    val specialNotes: String = "" // Backwards compatibility
) {
    val fullName: String
        get() = when {
            preposition.isNotBlank() -> "$firstName $preposition $lastName".trim()
            else -> "$firstName $lastName".trim()
        }

    val normalizedBirthDate: String
        get() = normalizeBirthDate(birthDate)

    val effectiveDietNotes: String
        get() {
            val (classifiedDiet, _) = classifyScoutNotes(dietNotes, medicalNotes, specialNotes)
            return classifiedDiet
        }

    val effectiveMedicalNotes: String
        get() {
            val (_, classifiedMedical) = classifyScoutNotes(dietNotes, medicalNotes, specialNotes)
            return classifiedMedical
        }
}

/**
 * Een PaRoBa (Patrouille / Ronde / Bak) die deelneemt aan de RSW.
 */
@Keep
data class Patrol(
    val id: String = UUID.randomUUID().toString(),
    val number: String = "", // PaRoBa nummer (bijv. "01")
    val name: String = "",
    val scoutingGroup: String = "",
    val city: String = "",
    val subcamp: String = "", // Naam van het subkamp (bijv. "Oranje", "Noord")
    val subcampColorHex: Long = 0xFFE65100, // Kleur van het subkamp
    val mealBox: String = "",
    val contactPerson: ContactPerson? = null,
    val members: List<ParobaMember> = emptyList(),
    val colorHex: Long = subcampColorHex, // compatibiliteit
    val membersCount: Int = if (members.isNotEmpty()) members.size else 6,
    val motto: String = ""
) {
    val displayTitle: String
        get() = if (number.isNotBlank()) "#$number $name" else name

    val sortedMembers: List<ParobaMember>
        get() = sortParobaMembers(members)
}

/**
 * Sorteert PaRoBa's altijd eerst op nummer (numeriek, bijv. 01, 02, 10),
 * en als er geen nummer is alfabetisch op naam.
 */
fun sortPatrols(patrols: List<Patrol>): List<Patrol> {
    return patrols.sortedWith(
        compareBy<Patrol> { patrol ->
            val digits = patrol.number.filter { it.isDigit() }
            if (digits.isNotBlank()) digits.toInt() else Int.MAX_VALUE
        }.thenBy { patrol ->
            patrol.number.trim().lowercase()
        }.thenBy { patrol ->
            patrol.name.trim().lowercase()
        }
    )
}

/**
 * Sorteert jurymomenten alfabetisch waarbij nummers eerst komen,
 * en "Alle jurymomenten" aan het einde blijft staan.
 */
fun sortJuryMoments(moments: List<String>): List<String> {
    val (allMoments, regularMoments) = moments.partition { it.equals("Alle jurymomenten", ignoreCase = true) }

    val sortedRegular = regularMoments.sortedWith { m1, m2 ->
        val num1 = Regex("^(\\d+)").find(m1.trim())?.value?.toIntOrNull()
        val num2 = Regex("^(\\d+)").find(m2.trim())?.value?.toIntOrNull()

        when {
            num1 != null && num2 != null && num1 != num2 -> num1.compareTo(num2)
            else -> m1.trim().compareTo(m2.trim(), ignoreCase = true)
        }
    }

    return if (allMoments.isNotEmpty()) sortedRegular + allMoments else sortedRegular
}

/**
 * Gebundelde score voor een PaRoBa op één specifiek jurymoment (bevat alle onderdelen van dat moment).
 */
@Keep
data class PatrolMomentScore(
    val id: String = "",
    val patrolId: String = "",
    val juryMoment: String = "",
    val judgeName: String = "",
    val pointsMap: Map<String, Int> = emptyMap(),
    val notesMap: Map<String, String> = emptyMap(),
    val firstSavedTimestampsMap: Map<String, Long> = emptyMap(),
    val timestamp: Long = System.currentTimeMillis(),
    val firstSavedTimestamp: Long = timestamp
)

/**
 * Een ingevulde score voor een PaRoBa op een specifiek onderdeel.
 */
@Keep
data class ScoreEntry(
    val id: String = UUID.randomUUID().toString(),
    val patrolId: String = "",
    val aspectId: String = "",
    val judgeName: String = "",
    val points: Int = 0,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val firstSavedTimestamp: Long = timestamp
)

/**
 * Logboek-item voor score-wijzigingen die meer dan 15 minuten na eerste opslag plaatsvinden.
 */
@Keep
data class ScoreAuditLog(
    val id: String = UUID.randomUUID().toString(),
    val patrolId: String = "",
    val patrolTitle: String = "",
    val aspectId: String = "",
    val aspectName: String = "",
    val judgeName: String = "",
    val oldPoints: Int = 0,
    val newPoints: Int = 0,
    val firstSavedTimestamp: Long = System.currentTimeMillis(),
    val newSavedTimestamp: Long = System.currentTimeMillis()
) {
    val displayTimeFirst: String
        get() {
            val sdf = java.text.SimpleDateFormat("dd-MM-yyyy HH:mm", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(firstSavedTimestamp))
        }

    val displayTimeNew: String
        get() {
            val sdf = java.text.SimpleDateFormat("dd-MM-yyyy HH:mm", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(newSavedTimestamp))
        }
}

/**
 * Totaalscores samenvatting met tijdstempel van laatste herberekening.
 */
@Keep
data class CalculatedSummary(
    val id: String = "summary",
    val scoresMap: Map<String, Int> = emptyMap(),
    val timestamp: Long = 0L
) {
    val formattedTimestamp: String
        get() {
            if (timestamp <= 0L) return "Nog niet berekend (klik op herberekenen)"
            val sdf = java.text.SimpleDateFormat("EEEE d MMMM 'om' HH:mm 'uur'", java.util.Locale.forLanguageTag("nl-NL"))
            return sdf.format(java.util.Date(timestamp))
        }
}

/**
 * Rechten per medewerkersrol.
 */
@Keep
data class RolePermission(
    val roleName: String = "",
    @field:JvmField val canViewProgram: Boolean = true,
    @field:JvmField val canViewPatrols: Boolean = true,
    @field:JvmField val canViewScoutDetailsAndAllergies: Boolean = true,
    @field:JvmField val canViewMedicalNotes: Boolean = false, // NEU: Medische informatie (medicatie, astma, ADHD, etc.)
    @field:JvmField val canViewJury: Boolean = false,
    @field:JvmField val canViewAdmin: Boolean = false,
    val description: String = ""
)

/**
 * Gewichtspercentage per onderdeel voor de berekening van de maximale eindscore van 1337 punten.
 */
@Keep
data class CategoryWeight(
    val categoryName: String = "",
    val percentage: Float = 10f
)

@Keep
data class DeviceStats(
    val id: String = "",
    val deviceName: String = "",
    val readsCount: Long = 0L,
    val writesCount: Long = 0L,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis()
)

@Keep
data class SubcampsBundle(val list: List<Subcamp> = emptyList())

@Keep
data class AspectsBundle(val list: List<ScoringAspect> = emptyList())

@Keep
data class ProgramsBundle(val list: List<Program> = emptyList())

@Keep
data class WeightsBundle(val list: List<CategoryWeight> = emptyList())

@Keep
data class PatrolsBundle(val list: List<Patrol> = emptyList())

/**
 * Een kamp-editie (bijv. RSW 2027) met eigen data & datums.
 */
@Keep
data class CampEdition(
    val id: String = UUID.randomUUID().toString(),
    val year: Int = 2027,
    val name: String = "RSW $year",
    val startDate: String = "2027-04-09", // YYYY-MM-DD
    val endDate: String = "2027-04-11",   // YYYY-MM-DD
    val badgeImageUrl: String = "",       // URL / Afbeelding van het kamp-embleem / badge
    val isLeaderboardVisible: Boolean = false, // Vlag om het klassement openbaar te tonen
    val subcamps: List<Subcamp> = emptyList(),
    val aspects: List<ScoringAspect> = emptyList(),
    val programs: List<Program> = emptyList(),
    val patrols: List<Patrol> = emptyList(),
    val scores: List<ScoreEntry> = emptyList(),
    val categoryWeights: List<CategoryWeight> = emptyList(),
    val patrolsCount: Int = 0,
    val aspectsCount: Int = 0,
    val programsCount: Int = 0,
    val scoresCount: Int = 0
) {
    val displayTitle: String
        get() = if (name.contains(year.toString())) name else "$name ($year)"

    val effectivePatrolsCount: Int
        get() = if (patrolsCount > 0) patrolsCount else patrols.size

    val effectiveAspectsCount: Int
        get() = if (aspectsCount > 0) aspectsCount else aspects.size

    val effectiveProgramsCount: Int
        get() = if (programsCount > 0) programsCount else programs.size

    val effectiveScoresCount: Int
        get() = if (scoresCount > 0) scoresCount else scores.size
}

/**
 * Berekent de eerste dag van de LSW (Pinksterzaterdag) voor een gegeven RSW-jaartal.
 * Pinksteren is 49 dagen na Eerste Paasdag. Pinksterzaterdag is 48 dagen na Eerste Paasdag.
 */
fun getLswFirstDay(year: Int): java.util.Calendar {
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = b / 4
    val e = b % 4
    val f = (b + 8) / 25
    val g = (b - f + 1) / 3
    val h = (19 * a + b - d - g + 15) % 30
    val i = c / 4
    val k = c % 4
    val l = (32 + 2 * e + 2 * i - h - k) % 7
    val m = (a + 11 * h + 22 * l) / 451
    val month = (h + l - 7 * m + 114) / 31
    val day = ((h + l - 7 * m + 114) % 31) + 1

    val easter = java.util.Calendar.getInstance().apply {
        set(year, month - 1, day, 0, 0, 0)
    }
    easter.add(java.util.Calendar.DAY_OF_YEAR, 48)
    return easter
}

/**
 * Berekent de leeftijd in volle jaren van een scout op een doeldatum.
 */
fun getAgeOnDate(birthDateStr: String, targetDate: java.util.Calendar): Int? {
    try {
        val clean = normalizeBirthDate(birthDateStr)
        if (clean.isBlank()) return null
        val sdf = java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault())
        val birthDate = sdf.parse(clean) ?: return null
        val birthCal = java.util.Calendar.getInstance().apply { time = birthDate }

        var age = targetDate.get(java.util.Calendar.YEAR) - birthCal.get(java.util.Calendar.YEAR)
        val targetMonth = targetDate.get(java.util.Calendar.MONTH)
        val birthMonth = birthCal.get(java.util.Calendar.MONTH)
        val targetDay = targetDate.get(java.util.Calendar.DAY_OF_MONTH)
        val birthDay = birthCal.get(java.util.Calendar.DAY_OF_MONTH)

        if (targetMonth < birthMonth || (targetMonth == birthMonth && targetDay < birthDay)) {
            age--
        }
        return age
    } catch (_: Exception) {
        return null
    }
}

/**
 * Controleert de LSW-deelname eisen voor een PaRoBa:
 * 1. Ploeggrootte: Minimaal 5, maximaal 7 personen.
 * 2. Leeftijd op 1e dag LSW (Pinksteren): Minimaal 11 jaar, maximaal 15 jaar.
 * 3. Maximaal aantal 15-jarigen:
 *    - Bij 5 personen: maximaal 2 leden van 15 jaar.
 *    - Bij 6 of 7 personen: maximaal 3 leden van 15 jaar.
 */
fun checkLswCompliance(patrol: Patrol, rswYear: Int = 2027): List<String> {
    val warnings = mutableListOf<String>()
    val members = patrol.members
    val count = if (members.isNotEmpty()) members.size else patrol.membersCount

    if (count < 5) {
        warnings.add("Ploeg telt te weinig leden ($count personen, minimaal 5 vereist voor LSW).")
    } else if (count > 7) {
        warnings.add("Ploeg telt te veel leden ($count personen, maximaal 7 toegestaan voor LSW).")
    }

    if (members.isNotEmpty()) {
        val lswStart = getLswFirstDay(rswYear)
        val sdfDate = java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale.forLanguageTag("nl-NL"))
        val lswDateStr = sdfDate.format(lswStart.time)

        var fifteenYearOldsCount = 0

        members.forEach { member ->
            val age = getAgeOnDate(member.birthDate, lswStart)
            if (age != null) {
                if (age < 11) {
                    warnings.add("${member.fullName} is te jong ($age jaar op LSW $lswDateStr, minimaal 11 jaar vereist).")
                } else if (age > 15) {
                    warnings.add("${member.fullName} is te oud ($age jaar op LSW $lswDateStr, maximaal 15 jaar toegestaan).")
                } else if (age == 15) {
                    fifteenYearOldsCount++
                }
            }
        }

        if (count == 5 && fifteenYearOldsCount > 2) {
            warnings.add("Ploeg van 5 personen heeft $fifteenYearOldsCount leden van 15 jaar (maximaal 2 toegestaan voor LSW).")
        } else if ((count == 6 || count == 7) && fifteenYearOldsCount > 3) {
            warnings.add("Ploeg van $count personen heeft $fifteenYearOldsCount leden van 15 jaar (maximaal 3 toegestaan voor LSW).")
        }
    }

    return warnings
}

/**
 * Sorteert de leden van een PaRoBa op basis van hun rol (PL > APL > Lid)
 * en daarna alfabetisch op voornaam en achternaam.
 */
fun sortParobaMembers(members: List<ParobaMember>): List<ParobaMember> {
    if (members.size <= 1) return members
    return members.sortedWith(
        compareBy<ParobaMember> { member ->
            val role = member.role
            when {
                role.contains("APL", ignoreCase = true) || role.contains("Assistent", ignoreCase = true) -> 2
                role.contains("PL", ignoreCase = true) || role.contains("Ploegleider", ignoreCase = true) -> 1
                else -> 3
            }
        }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.firstName.trim() }
         .thenBy(String.CASE_INSENSITIVE_ORDER) { it.lastName.trim() }
    )
}
