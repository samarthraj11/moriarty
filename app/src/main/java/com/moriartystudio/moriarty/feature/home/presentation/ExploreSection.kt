package com.moriartystudio.moriarty.feature.home.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.moriartystudio.moriarty.R
import com.moriartystudio.moriarty.core.designsystem.categoryIcon
import com.moriartystudio.moriarty.core.designsystem.rememberDailyCountdown
import com.moriartystudio.moriarty.core.model.PuzzleCategory
import com.moriartystudio.moriarty.ui.theme.*

@Composable
internal fun ExploreSection(state: HomeState, onCategory: (PuzzleCategory) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Explore", style = MaterialTheme.typography.headlineMedium, color = Night, modifier = Modifier.weight(1f))
            ProgressRing(state.solvedCount, state.totalLevels)
        }
        PuzzleCategory.entries
            .map { category -> state.categoryProgress.firstOrNull { it.category == category } ?: CategoryProgress(category, 0, 0) }
            .chunked(2)
            .forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { CategoryTile(it, { onCategory(it.category) }, Modifier.weight(1f)) }
                }
            }
    }
}

/** "solved/total completed" inside a ring filled clockwise, with a medal pinned to it. */
@Composable
private fun ProgressRing(solved: Int, total: Int) {
    val fraction = if (total == 0) 0f else solved / total.toFloat()
    Box(Modifier.size(78.dp)) {
        Canvas(Modifier.fillMaxSize().padding(2.dp)) {
            val stroke = 5.dp.toPx()
            val arc = Size(size.width - stroke, size.height - stroke)
            val corner = Offset(stroke / 2, stroke / 2)
            drawArc(Frost, 0f, 360f, false, corner, arc, style = Stroke(stroke))
            drawArc(Gold, -90f, 360f * fraction, false, corner, arc, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$solved/$total", style = MaterialTheme.typography.titleMedium, color = Night, fontWeight = FontWeight.Bold)
            Text("Completed", style = MaterialTheme.typography.labelSmall, color = Night.copy(alpha = 0.55f))
        }
        Icon(Icons.Filled.WorkspacePremium, null, tint = Gold, modifier = Modifier.align(Alignment.BottomEnd).size(26.dp))
    }
}

/** A category card: tinted band on the left, the icon on a white disc, and how far along the player is. */
@Composable
private fun CategoryTile(progress: CategoryProgress, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // Spatial's plum looks grey when washed out, so its card uses a brighter violet.
    val color = if (progress.category == PuzzleCategory.Spatial) Violet else categoryColor(progress.category)
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .shadow(8.dp, shape, spotColor = color, ambientColor = color)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.16f).compositeOver(Color.White), color.copy(alpha = 0.08f).compositeOver(Color.White))))
            .border(1.5.dp, color.copy(alpha = 0.40f), shape)
            .clickable(onClick = onClick),
    ) {
        Box(Modifier.matchParentSize()) {
            Box(Modifier.fillMaxHeight().width(34.dp).background(color.copy(alpha = 0.30f)))
            Canvas(Modifier.align(Alignment.TopEnd).size(54.dp, 46.dp)) { decoration(progress.category, color.copy(alpha = 0.30f)) }
            if (progress.category == PuzzleCategory.Deduction) {
                Icon(Icons.Filled.Extension, null, tint = color.copy(alpha = 0.45f), modifier = Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 10.dp).size(28.dp).rotate(35f))
            }
        }
        Row(Modifier.padding(start = 10.dp, end = 10.dp, top = 18.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.shadow(4.dp, CircleShape).size(44.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                if (progress.category == PuzzleCategory.Spatial) Canvas(Modifier.size(26.dp)) { solidCube(color) }
                else Icon(categoryIcon(progress.category), null, tint = color, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(9.dp))
            Column {
                Text(progress.category.label, style = MaterialTheme.typography.titleMedium, color = Night, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${progress.solved} of ${progress.total}") }
                        append(" solved")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Night.copy(alpha = 0.6f),
                    maxLines = 1,
                )
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(color.copy(alpha = 0.18f))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(progress.fraction).background(color, CircleShape))
                }
            }
        }
    }
}

private val Violet = Color(0xFF7E52B8)

/** A cube seen from a corner: three faces in three shades. */
private fun DrawScope.solidCube(color: Color) {
    val w = size.width
    val h = size.height
    fun face(shade: Float, vararg points: Pair<Float, Float>) {
        val path = Path().apply {
            points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * w, y * h) else lineTo(x * w, y * h) }
            close()
        }
        drawPath(path, color.copy(alpha = shade).compositeOver(Color.White))
        drawPath(path, IndigoDark, style = Stroke(1.5.dp.toPx(), join = StrokeJoin.Round))
    }
    face(0.35f, 0.5f to 0.04f, 0.92f to 0.27f, 0.5f to 0.50f, 0.08f to 0.27f)
    face(0.65f, 0.08f to 0.27f, 0.5f to 0.50f, 0.5f to 0.96f, 0.08f to 0.73f)
    face(0.90f, 0.5f to 0.50f, 0.92f to 0.27f, 0.92f to 0.73f, 0.5f to 0.96f)
}

/** The faint shapes in a card's top corner. */
private fun DrawScope.decoration(category: PuzzleCategory, color: Color) {
    val w = size.width
    val h = size.height
    val line = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun path(vararg points: Pair<Float, Float>, close: Boolean = false) = Path().apply {
        points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * w, y * h) else lineTo(x * w, y * h) }
        if (close) close()
    }
    fun sparkle(x: Float, y: Float, r: Float) = drawPath(
        Path().apply {
            moveTo(x, y - r)
            quadraticTo(x, y, x + r, y)
            quadraticTo(x, y, x, y + r)
            quadraticTo(x, y, x - r, y)
            quadraticTo(x, y, x, y - r)
        },
        color,
    )
    when (category) {
        PuzzleCategory.Pattern -> {
            drawArc(color, 0f, 180f, false, Offset(w * 0.08f, -h * 0.14f), Size(w * 0.28f, w * 0.28f), style = line)
            drawPath(path(0.55f to 0.22f, 0.74f to 0.48f, 0.46f to 0.52f, close = true), color)
            drawArc(color, 80f, 250f, false, Offset(w * 0.72f, h * 0.45f), Size(w * 0.30f, w * 0.30f), style = line)
            drawCircle(color, 2.5.dp.toPx(), Offset(w * 0.84f, h * 0.20f))
            drawPath(path(0.42f to 0.70f, 0.54f to 0.84f), color, style = line)
            drawPath(path(0.54f to 0.70f, 0.42f to 0.84f), color, style = line)
        }
        PuzzleCategory.Spatial -> {
            drawPath(path(0.58f to 0.16f, 0.82f to 0.32f, 0.82f to 0.64f, 0.58f to 0.80f, 0.34f to 0.64f, 0.34f to 0.32f, close = true), color, style = line)
            drawPath(path(0.34f to 0.32f, 0.58f to 0.48f, 0.82f to 0.32f), color, style = line)
            drawPath(path(0.58f to 0.48f, 0.58f to 0.80f), color, style = line)
            drawCircle(color, 2.5.dp.toPx(), Offset(w * 0.14f, h * 0.24f))
        }
        PuzzleCategory.Deduction -> {
            drawCircle(color, 2.5.dp.toPx(), Offset(w * 0.14f, h * 0.20f))
            drawPath(path(0.70f to 0.86f, 0.88f to 0.86f), color, style = line)
            drawPath(path(0.79f to 0.75f, 0.79f to 0.97f), color, style = line)
        }
        PuzzleCategory.Logic -> {
            sparkle(w * 0.55f, h * 0.38f, w * 0.18f)
            sparkle(w * 0.78f, h * 0.70f, w * 0.10f)
        }
    }
}

@Composable
internal fun DailyCard(onClick: () -> Unit) {
    val reset = rememberDailyCountdown()
    val shape = RoundedCornerShape(26.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(10.dp, shape, spotColor = Indigo, ambientColor = Indigo)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(Color(0xFFE4DAF4), Color(0xFFF8F5FD))))
            .border(2.dp, Color.White, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(R.drawable.daily_box), null, Modifier.size(70.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Daily Challenge", style = MaterialTheme.typography.titleMedium, color = Night)
            Text("One puzzle. One attempt.", style = MaterialTheme.typography.bodyMedium, color = Night.copy(alpha = 0.6f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, null, tint = Night.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    buildAnnotatedString {
                        append("Resets in ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Night)) { append(reset) }
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Night.copy(alpha = 0.6f),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Row(
            Modifier
                .shadow(6.dp, CircleShape, spotColor = Indigo, ambientColor = Indigo)
                .background(Brush.verticalGradient(listOf(IndigoLight, Indigo)), CircleShape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Play", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}
