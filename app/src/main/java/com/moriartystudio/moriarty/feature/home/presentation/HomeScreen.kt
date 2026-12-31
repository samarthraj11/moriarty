package com.moriartystudio.moriarty.feature.home.presentation

import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Close
import com.moriartystudio.moriarty.ui.theme.ErrorCoral
import com.moriartystudio.moriarty.ui.theme.SuccessGreen
import com.moriartystudio.moriarty.ui.theme.Lavender
import androidx.compose.ui.graphics.Path
import androidx.compose.foundation.Canvas
import com.moriartystudio.moriarty.core.designsystem.categoryIcon
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moriartystudio.moriarty.app.AppContainer
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import com.moriartystudio.moriarty.ui.theme.GoldLight
import com.moriartystudio.moriarty.ui.theme.IndigoDark
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moriartystudio.moriarty.app.navigation.RootDestination
import com.moriartystudio.moriarty.core.designsystem.MoriartyBottomBar
import com.moriartystudio.moriarty.core.designsystem.MoriartyMark
import com.moriartystudio.moriarty.core.designsystem.PuzzleContentRenderer
import com.moriartystudio.moriarty.core.model.Level
import com.moriartystudio.moriarty.core.model.PuzzleCategory
import com.moriartystudio.moriarty.ui.theme.Ivory
import com.moriartystudio.moriarty.ui.theme.Frost
import com.moriartystudio.moriarty.ui.theme.Gold
import com.moriartystudio.moriarty.ui.theme.Indigo
import com.moriartystudio.moriarty.ui.theme.IndigoLight
import com.moriartystudio.moriarty.ui.theme.Night
import com.moriartystudio.moriarty.ui.theme.categoryColor
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenPuzzle: (Int) -> Unit,
    onOpenAllLevels: () -> Unit,
    onRoot: (RootDestination) -> Unit,
    onProfile: () -> Unit,
    onOpenCategory: (PuzzleCategory) -> Unit,
) {
    val state by viewModel.collectAsState()
    val revision by AppContainer.cloud.revision.collectAsStateWithLifecycle()
    LaunchedEffect(revision) { viewModel.refresh() }
    viewModel.collectSideEffect { effect ->
        when (effect) {
            is HomeSideEffect.OpenPuzzle -> onOpenPuzzle(effect.level)
            HomeSideEffect.OpenAllLevels -> onOpenAllLevels()
            is HomeSideEffect.OpenCategory -> onOpenCategory(effect.category)
            HomeSideEffect.OpenDaily -> onRoot(RootDestination.Daily)
            HomeSideEffect.OpenProfile -> onProfile()
        }
    }
    HomeContent(
        state = state,
        onContinue = viewModel::continuePuzzle,
        onLevel = viewModel::openLevel,
        onAllLevels = viewModel::openAllLevels,
        onCategory = viewModel::openCategory,
        onDaily = viewModel::openDaily,
        onProfile = viewModel::openProfile,
        onRoot = onRoot,
    )
}

@Composable
internal fun HomeContent(
    state: HomeState,
    onContinue: () -> Unit,
    onLevel: (Int) -> Unit,
    onAllLevels: () -> Unit,
    onDaily: () -> Unit,
    onProfile: () -> Unit,
    onRoot: (RootDestination) -> Unit,
    onCategory: (PuzzleCategory) -> Unit = {},
) {
    Scaffold(
        containerColor = Ivory,
        bottomBar = { MoriartyBottomBar(RootDestination.Levels, onRoot) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(IndigoDark, Indigo, IndigoLight)))
                    .drawBehind {
                        drawRect(
                            Brush.radialGradient(
                                listOf(GoldLight.copy(alpha = 0.38f), Color.Transparent),
                                center = Offset(size.width * 0.9f, size.height * 0.08f),
                                radius = size.width * 0.8f,
                            )
                        )
                    }
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 52.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                HomeHeader(state, onProfile)
                HeroCard(state, onContinue)
            }
            // The white sheet rides up over the gradient, like the reference design.
            Column(
                modifier = Modifier
                    .offset(y = (-30).dp)
                    .fillMaxWidth()
                    .background(Ivory, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .padding(horizontal = 20.dp)
                    .padding(top = 24.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                ExploreSection(state, onCategory)
                DailyCard(onDaily)
                RecentSolves(state.nearbyLevels, onLevel, onAllLevels)
            }
            Spacer(Modifier.height(0.dp))
        }
    }
}

@Composable
private fun HomeHeader(state: HomeState, onProfile: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        MoriartyMark(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .clickable(onClick = onProfile),
            contentDescription = "Profile"
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Welcome back!",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                state.firstName ?: "Detective",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        StatPill {
            Icon(
                Icons.Outlined.LocalFireDepartment,
                null,
                tint = Color(0xFFE77C22),
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                state.streak.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = Night
            )
        }
        Spacer(Modifier.width(8.dp))
        StatPill {
            Text("\uD83C\uDFC6", fontSize = 15.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                state.points.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = Night
            )
        }
    }
}

@Composable
private fun StatPill(content: @Composable () -> Unit) {
    Row(
        Modifier
            .background(Color.White, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

/** Frosted-glass card holding the next puzzle itself, so one tap starts playing. */
@Composable
private fun HeroCard(state: HomeState, onContinue: () -> Unit) {
    val next = state.currentLevel?.categoryLevel ?: 1
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color.White.copy(alpha = 0.10f)
                    )
                )
            )
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(GoldLight, Color.White.copy(alpha = 0.15f), Gold)),
                RoundedCornerShape(28.dp),
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Level $next",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                state.currentLevel?.category?.let { SectionTag(it) }
            }
            Text(
                state.currentPuzzle?.title ?: "Start playing",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium
            )
        }
        state.currentPuzzle?.let { puzzle ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onContinue),
            ) {
                PuzzleContentRenderer(
                    content = puzzle.content,
                    compact = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(54.dp)
                .shadow(10.dp, RoundedCornerShape(50), spotColor = Gold, ambientColor = Gold)
                .clip(RoundedCornerShape(50))
                .background(Brush.verticalGradient(listOf(GoldLight, Gold)))
                .clickable(onClick = onContinue),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Outlined.PlayArrow, null, tint = Night, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                "Play",
                color = Night,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}


/** Which of the four sections the previewed puzzle belongs to: its icon and name in that section's colour. */
@Composable
private fun SectionTag(category: PuzzleCategory) {
    Row(
        Modifier
            .background(Color.White, RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            categoryIcon(category),
            null,
            tint = categoryColor(category),
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(2.dp))
        Text(
            category.label,
            style = MaterialTheme.typography.labelMedium,
            color = categoryColor(category)
        )
    }
}

@Composable
private fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = Night,
            modifier = Modifier.weight(1f)
        )
        if (action != null && onAction != null) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(action, style = MaterialTheme.typography.labelLarge, color = Indigo)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = Indigo, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun RecentSolves(levels: List<Level>, onLevel: (Int) -> Unit, onAllLevels: () -> Unit) {
    val solved = levels.filter { it.isSolved }.sortedByDescending { it.number }.take(3)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader("Recent solves", "View all", onAllLevels)
        if (solved.isEmpty()) {
            Text(
                "Solve your first puzzle and it will show up here.",
                style = MaterialTheme.typography.bodyMedium,
                color = Night.copy(alpha = 0.55f),
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }
        solved.forEach { level -> SolveCard(level) { onLevel(level.number) } }
        if (solved.isNotEmpty()) SparkleDivider()
    }
}

@Composable
private fun SolveCard(level: Level, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    // Points only go negative when the first answer was wrong.
    val wrong = (level.points ?: 0) < 0
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(8.dp, shape, spotColor = Lavender, ambientColor = Lavender)
            .clip(shape)
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(58.dp)) {
            Box(Modifier.size(52.dp).background(Frost, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Icon(categoryIcon(level.category), null, tint = Indigo, modifier = Modifier.size(28.dp))
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .background(if (wrong) ErrorCoral else SuccessGreen, CircleShape)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (wrong) Icons.Outlined.Close else Icons.Outlined.Check, if (wrong) "Wrong first answer" else "Solved", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.width(1.5.dp).height(52.dp).background(Lavender.copy(alpha = 0.6f)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Level ${level.categoryLevel} · ${level.title}", style = MaterialTheme.typography.titleMedium, color = Night)
            Row(
                Modifier.background(Frost, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(categoryIcon(level.category), null, tint = Indigo, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text(level.category.label, style = MaterialTheme.typography.labelMedium, color = Indigo)
            }
        }
        level.points?.let {
            Spacer(Modifier.width(8.dp))
            Row(
                Modifier.background(Frost, RoundedCornerShape(16.dp)).padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (it > 0) "+$it" else if (it < 0) "\u2212${-it}" else "0",
                    style = MaterialTheme.typography.titleMedium,
                    color = Indigo,
                )
            }
        }
    }
}

/** A thin rule with a four-point star in the middle, closing the list. */
@Composable
private fun SparkleDivider() {
    Canvas(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(22.dp)) {
        val y = size.height / 2
        val x = size.width / 2
        val r = size.height / 2
        val gap = 26.dp.toPx()
        drawLine(Lavender, Offset(0f, y), Offset(x - gap, y), 1.5.dp.toPx())
        drawLine(Lavender, Offset(x + gap, y), Offset(size.width, y), 1.5.dp.toPx())
        drawPath(
            Path().apply {
                moveTo(x, y - r)
                quadraticTo(x, y, x + r, y)
                quadraticTo(x, y, x, y + r)
                quadraticTo(x, y, x - r, y)
                quadraticTo(x, y, x, y - r)
            },
            IndigoLight,
        )
    }
}
