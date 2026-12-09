package com.scoutingnvf.gertiept.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scoutingnvf.gertiept.data.SampleData
import com.scoutingnvf.gertiept.model.CalculatedSummary
import com.scoutingnvf.gertiept.model.CategoryWeight
import com.scoutingnvf.gertiept.model.Patrol
import com.scoutingnvf.gertiept.model.ScoreEntry
import com.scoutingnvf.gertiept.model.ScoringAspect
import com.scoutingnvf.gertiept.model.getOnderdeelColorHex
import com.scoutingnvf.gertiept.ui.theme.GertieTheme
import java.util.Locale

@Composable
fun LeaderboardScreen(
    patrols: List<Patrol>,
    aspects: List<ScoringAspect>,
    scores: List<ScoreEntry>,
    categoryWeights: List<CategoryWeight> = SampleData.defaultCategoryWeights,
    calculatedSummary: CalculatedSummary = CalculatedSummary(),
    isCalculating: Boolean = false,
    isLeaderboardVisible: Boolean = true,
    userIsAdmin: Boolean = false,
    onRecalculateScores: () -> Unit = {},
    getPatrolTotalScore: (patrolId: String) -> Int = { patrolId ->
        scores.filter { it.patrolId == patrolId }.sumOf { it.points }
    },
    modifier: Modifier = Modifier
) {
    if (!userIsAdmin && !isLeaderboardVisible) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                androidx.compose.material3.Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Text(
                    text = "🏆 Het Klassement is Tijdelijk Verborgen",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Text(
                    text = "Het OrganisatieTeam maakt de uitslag later bekend tijdens de officiële prijsuitreiking van het kamp!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
        return
    }

    if (patrols.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Nog geen patrouilles geregistreerd.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val maxTotalPoints = 1337

    // Rangschikking berekenen
    val rankedPatrols = remember(patrols, scores, calculatedSummary) {
        patrols.map { patrol ->
            val patrolScores = scores.filter { it.patrolId == patrol.id }
            val liveTotal = getPatrolTotalScore(patrol.id)
            val cachedTotal = calculatedSummary.scoresMap[patrol.id]
            val totalPoints = if (calculatedSummary.timestamp > 0L && cachedTotal != null && cachedTotal > 0) {
                cachedTotal
            } else {
                liveTotal
            }
            val scoredCount = patrolScores.distinctBy { it.aspectId }.size
            PatrolRankingItem(
                patrol = patrol,
                totalPoints = totalPoints,
                scoredAspectsCount = scoredCount,
                scores = patrolScores
            )
        }.sortedByDescending { it.totalPoints }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tijdstempel header
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Totaalklassement",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Laatste berekening: ${calculatedSummary.formattedTimestamp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Podium top 3
        item {
            PodiumSection(topThree = rankedPatrols.take(3))
        }

        // Sectiekop
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Totaalklassement",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Van de $maxTotalPoints ptn",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Patrouillekaarten
        itemsIndexed(rankedPatrols, key = { _, item -> item.patrol.id }) { index, item ->
            RankedPatrolCard(
                rank = index + 1,
                item = item,
                aspects = aspects,
                categoryWeights = categoryWeights,
                maxPossiblePoints = maxTotalPoints
            )
        }
    }
}

data class PatrolRankingItem(
    val patrol: Patrol,
    val totalPoints: Int,
    val scoredAspectsCount: Int,
    val scores: List<ScoreEntry>
)

@Composable
fun PodiumSection(
    topThree: List<PatrolRankingItem>,
    modifier: Modifier = Modifier
) {
    if (topThree.isEmpty()) return

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFFFB300), // Goud
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kamppodium",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2e, 1e, 3e
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                // 2e Plaats (Zilver)
                if (topThree.size > 1) {
                    PodiumStep(
                        rank = 2,
                        item = topThree[1],
                        podiumColor = Color(0xFFC0C0C0),
                        height = 100
                    )
                }

                // 1e Plaats (Goud)
                PodiumStep(
                    rank = 1,
                    item = topThree[0],
                    podiumColor = Color(0xFFFFD700),
                    height = 130
                )

                // 3e Plaats (Brons)
                if (topThree.size > 2) {
                    PodiumStep(
                        rank = 3,
                        item = topThree[2],
                        podiumColor = Color(0xFFCD7F32),
                        height = 80
                    )
                }
            }
        }
    }
}

@Composable
fun PodiumStep(
    rank: Int,
    item: PatrolRankingItem,
    podiumColor: Color,
    height: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(104.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(item.patrol.subcampColorHex)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (item.patrol.number.isNotBlank()) "#${item.patrol.number}" else item.patrol.name.take(2).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = item.patrol.name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "${item.totalPoints} ptn",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .width(76.dp)
                .height(height.dp)
                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                .background(podiumColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun RankedPatrolCard(
    rank: Int,
    item: PatrolRankingItem,
    aspects: List<ScoringAspect>,
    categoryWeights: List<CategoryWeight>,
    maxPossiblePoints: Int,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val progress = (item.totalPoints.toFloat() / maxPossiblePoints).coerceIn(0f, 1f)
    val subcampColor = Color(item.patrol.subcampColorHex)

    // Unieke categorieën / hoofdonderdelen met actieve jury-onderdelen
    val categories = remember(aspects) {
        aspects.map { it.category }
            .filter { cat ->
                cat.isNotBlank() && aspects.any { a -> a.category.equals(cat, ignoreCase = true) && a.maxPoints > 0 }
            }
            .distinct()
    }

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Positie
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            when (rank) {
                                1 -> Color(0xFFFFD700)
                                2 -> Color(0xFFC0C0C0)
                                3 -> Color(0xFFCD7F32)
                                else -> MaterialTheme.colorScheme.surfaceContainerHighest
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$rank",
                        fontWeight = FontWeight.Bold,
                        color = if (rank <= 3) Color.Black else MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    val displayName = if (item.patrol.number.isNotBlank()) "#${item.patrol.number} ${item.patrol.name}" else item.patrol.name
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    val groupText = listOf(item.patrol.scoutingGroup, item.patrol.city)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")

                    if (groupText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = groupText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${item.totalPoints} ptn",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Details inzien",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = subcampColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )

            // Uitgeklapte samenvatting per Hoofdonderdeel
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider()
                    Text(
                        text = "Samenvatting per Hoofdonderdeel:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    categories.forEach { category ->
                        val catAspects = aspects.filter { it.category.equals(category, ignoreCase = true) }
                        val catTotalCount = catAspects.size
                        val catScoredCount = catAspects.count { aspect -> item.scores.any { it.aspectId == aspect.id } }
                        val catRawEarned = catAspects.sumOf { aspect -> item.scores.find { it.aspectId == aspect.id }?.points ?: 0 }
                        val catRawMax = catAspects.sumOf { it.maxPoints }

                        val weightObj = categoryWeights.find { it.categoryName.equals(category, ignoreCase = true) }
                        val catPercentage = weightObj?.percentage ?: 10f
                        val catWeightedMax = (catPercentage / 100.0) * 1337.0
                        val catWeightedEarned = if (catRawMax > 0) (catRawEarned.toDouble() / catRawMax.toDouble()) * catWeightedMax else 0.0
                        val catFraction = if (catRawMax > 0) (catRawEarned.toFloat() / catRawMax).coerceIn(0f, 1f) else 0f
                        val onderdeelColor = Color(getOnderdeelColorHex(category))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(onderdeelColor)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = category,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "($catScoredCount/$catTotalCount vrg)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Text(
                                        text = String.format(Locale.US, "%.1f / %.1f ptn (%.0f%%)", catWeightedEarned, catWeightedMax, catFraction * 100),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = onderdeelColor
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { catFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = onderdeelColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LeaderboardScreenPreview() {
    val sampleAspects = SampleData.defaultAspects
    val samplePatrols = SampleData.defaultPatrols
    val sampleScores = listOf(
        ScoreEntry(
            patrolId = samplePatrols[0].id,
            aspectId = sampleAspects[0].id,
            judgeName = "Akela",
            points = 18,
            notes = "Super strakke tenten!"
        ),
        ScoreEntry(
            patrolId = samplePatrols[0].id,
            aspectId = sampleAspects[1].id,
            judgeName = "Kaa",
            points = 26,
            notes = "Heerlijke maaltijd"
        ),
        ScoreEntry(
            patrolId = samplePatrols[1].id,
            aspectId = sampleAspects[0].id,
            judgeName = "Akela",
            points = 15
        )
    )

    GertieTheme {
        LeaderboardScreen(
            patrols = samplePatrols,
            aspects = sampleAspects,
            scores = sampleScores
        )
    }
}
