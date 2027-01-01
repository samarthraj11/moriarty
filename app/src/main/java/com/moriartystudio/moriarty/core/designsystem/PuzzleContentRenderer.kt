package com.moriartystudio.moriarty.core.designsystem

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.moriartystudio.moriarty.ui.theme.Lavender
import com.moriartystudio.moriarty.core.model.PuzzleContent
import com.moriartystudio.moriarty.core.model.PuzzleAnswerVisual
import com.moriartystudio.moriarty.core.model.ShapeKind
import com.moriartystudio.moriarty.core.model.VisualToken
import com.moriartystudio.moriarty.ui.theme.Amber
import com.moriartystudio.moriarty.ui.theme.Indigo
import com.moriartystudio.moriarty.ui.theme.IndigoDark
import com.moriartystudio.moriarty.ui.theme.Ink
import com.moriartystudio.moriarty.ui.theme.InkMuted
import com.moriartystudio.moriarty.ui.theme.Ivory
import com.moriartystudio.moriarty.ui.theme.Line
import com.moriartystudio.moriarty.ui.theme.Frost
import com.moriartystudio.moriarty.ui.theme.Paper
import com.moriartystudio.moriarty.ui.theme.Peach
import com.moriartystudio.moriarty.ui.theme.SoftAmber
import com.moriartystudio.moriarty.ui.theme.SoftPeach

/** Draws one tappable answer around [content], which is a part of the question itself. */
typealias ChoiceSlot = @Composable (label: String, modifier: Modifier, content: @Composable () -> Unit) -> Unit

/** The answers a puzzle shows inside its own question, so they are tapped there instead of repeated below. */
fun PuzzleContent.choiceLabels(): List<String> = when (this) {
    is PuzzleContent.OddOneOut -> List(groups.size) { ('A' + it).toString() }
    is PuzzleContent.Statements -> List(statements.size) { ('A' + it).toString() }
    else -> emptyList()
}

@Composable
fun PuzzleContentRenderer(
    content: PuzzleContent,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    choice: ChoiceSlot? = null,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (compact) 22.dp else 30.dp),
        color = Paper,
        tonalElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Frost)
                .padding(if (compact) 14.dp else 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (content) {
                is PuzzleContent.ShapeSequence -> ShrinkToFit { ShapeSequence(content, compact) }
                is PuzzleContent.NumberSequence -> ShrinkToFit { NumberSequence(content, compact) }
                is PuzzleContent.Matrix -> ShrinkToFit { ShapeMatrix(content, compact) }
                is PuzzleContent.RotationSequence -> ShrinkToFit { RotationSequence(content, compact) }
                is PuzzleContent.ClueList -> ClueList(content.clues, compact)
                is PuzzleContent.Equations -> ShrinkToFit { EquationList(content.rows, compact) }
                is PuzzleContent.OddOneOut -> ShrinkToFit { OddOneOut(content, compact, choice) }
                is PuzzleContent.RouteGrid -> RouteGrid(content, compact)
                is PuzzleContent.Statements -> ClueList(content.statements, compact, showLetters = true, choice = choice)
            }
        }
    }
}

/** Lays [content] out at its natural width, then scales all of it down if the screen is narrower than that. */
@Composable
private fun ShrinkToFit(content: @Composable () -> Unit) {
    Box(
        Modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(Constraints())
            val scale = if (placeable.width > constraints.maxWidth) constraints.maxWidth.toFloat() / placeable.width else 1f
            layout((placeable.width * scale).roundToInt(), (placeable.height * scale).roundToInt()) {
                placeable.placeWithLayer(0, 0) {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
            }
        },
    ) { content() }
}

@Composable
fun PuzzleAnswerVisualRenderer(
    visual: PuzzleAnswerVisual,
    modifier: Modifier = Modifier,
) {
    when (visual) {
        is PuzzleAnswerVisual.Token -> ShapeGlyph(visual.token, modifier)
        is PuzzleAnswerVisual.TokenGroup -> Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            visual.tokens.forEach { token -> ShapeGlyph(token, Modifier.weight(1f, fill = false).widthIn(max = 30.dp).aspectRatio(1f)) }
        }
    }
}

@Composable
private fun ShapeSequence(content: PuzzleContent.ShapeSequence, compact: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content.tokens.forEach { token -> TokenTile(token, if (compact) 44 else 54) }
    }
}

@Composable
private fun NumberSequence(content: PuzzleContent.NumberSequence, compact: Boolean) {
    val isLongSequence = content.values.size >= 6
    val tileSize = when {
        compact && isLongSequence -> 32.dp
        compact -> 43.dp
        isLongSequence -> 38.dp
        else -> 54.dp
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            if (isLongSequence) 2.dp else if (compact) 6.dp else 9.dp,
            Alignment.CenterHorizontally,
        ),
    ) {
        content.values.forEachIndexed { index, value ->
            Box(
                modifier = Modifier
                    .defaultMinSize(tileSize, tileSize)
                    .background(if (value == "?") Frost else Ivory, RoundedCornerShape(14.dp))
                    .border(1.dp, if (value == "?") Indigo else Line, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    value,
                    style = when {
                        isLongSequence -> MaterialTheme.typography.bodyMedium
                        compact -> MaterialTheme.typography.titleMedium
                        else -> MaterialTheme.typography.titleLarge
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
            if (index < content.values.lastIndex) Text("·", color = InkMuted, modifier = Modifier.align(Alignment.CenterVertically))
        }
    }
}

@Composable
private fun ShapeMatrix(content: PuzzleContent.Matrix, compact: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp)) {
        content.tokens.chunked(content.columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp)) {
                row.forEach { token -> TokenTile(token, if (compact) 42 else 56) }
            }
        }
    }
}

@Composable
private fun RotationSequence(content: PuzzleContent.RotationSequence, compact: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 12.dp)) {
        content.rotations.forEach { rotation ->
            TokenTile(rotation?.let { VisualToken(ShapeKind.Arrow, it) }, if (compact) 48 else 62)
        }
    }
}

@Composable
private fun ClueList(clues: List<String>, compact: Boolean, showLetters: Boolean = false, choice: ChoiceSlot? = null) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 10.dp),
    ) {
        clues.forEachIndexed { index, clue ->
            val label = if (showLetters) ('A' + index).toString() else "${index + 1}"
            val row: @Composable () -> Unit = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 13.dp, vertical = if (compact) 9.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(28.dp).background(Frost, CircleShape), contentAlignment = Alignment.Center) {
                        Text(label, color = IndigoDark, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(clue, style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge, color = Ink)
                }
            }
            if (choice != null) choice(label, Modifier.fillMaxWidth(), row)
            else Box(Modifier.fillMaxWidth().background(Ivory, RoundedCornerShape(14.dp))) { row() }
        }
    }
}

// An equation row mixes shapes and words ("● + ▲ = 11"). The shapes are drawn as real shapes rather than
// text, so every row has even padding, and all rows take the width of the widest one.
private val equationShapes = mapOf(
    '●' to VisualToken(ShapeKind.Circle, accentIndex = 0),
    '▲' to VisualToken(ShapeKind.Triangle, accentIndex = 1),
    '■' to VisualToken(ShapeKind.Square, accentIndex = 2),
    '◆' to VisualToken(ShapeKind.Diamond, accentIndex = 3),
)

private sealed interface EquationPart {
    data class Shape(val token: VisualToken) : EquationPart
    data class Words(val text: String) : EquationPart
}

private fun equationParts(row: String): List<EquationPart> {
    val parts = mutableListOf<EquationPart>()
    val buffer = StringBuilder()
    fun flush() {
        buffer.toString().trim().takeIf { it.isNotEmpty() }?.let { parts += EquationPart.Words(it) }
        buffer.clear()
    }
    row.forEach { char ->
        val token = equationShapes[char]
        if (token != null) {
            flush()
            parts += EquationPart.Shape(token)
        } else {
            buffer.append(char)
        }
    }
    flush()
    return parts
}

@Composable
private fun EquationList(rows: List<String>, compact: Boolean) {
    val style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
    val shapeSize = if (compact) 20.dp else 26.dp
    Column(
        // Every row stretches to the widest row.
        modifier = Modifier.width(IntrinsicSize.Max),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Ivory, RoundedCornerShape(14.dp))
                    .padding(horizontal = 22.dp, vertical = if (compact) 8.dp else 12.dp)
                    .heightIn(min = shapeSize),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                equationParts(row).forEach { part ->
                    when (part) {
                        is EquationPart.Shape -> ShapeGlyph(part.token, Modifier.size(shapeSize))
                        is EquationPart.Words -> Text(part.text, style = style, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun OddOneOut(content: PuzzleContent.OddOneOut, compact: Boolean, choice: ChoiceSlot?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        content.groups.chunked(2).forEachIndexed { rowIndex, groups ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                groups.forEachIndexed { columnIndex, group ->
                    val label = ('A'.code + rowIndex * 2 + columnIndex).toChar().toString()
                    val tile: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier.padding(if (compact) 8.dp else 11.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(label, color = InkMuted, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(5.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                group.forEach { ShapeGlyph(it, Modifier.size(if (compact) 27.dp else 34.dp)) }
                            }
                        }
                    }
                    if (choice != null) choice(label, Modifier, tile)
                    else Box(Modifier.background(Ivory, RoundedCornerShape(16.dp))) { tile() }
                }
            }
        }
    }
}

@Composable
private fun TokenTile(token: VisualToken?, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(if (token == null) Frost else Ivory, RoundedCornerShape(16.dp))
            .border(1.dp, if (token == null) Indigo else Line, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (token == null) Text("?", style = MaterialTheme.typography.titleLarge, color = Indigo, fontWeight = FontWeight.Bold)
        else ShapeGlyph(token, Modifier.size((size * .58f).dp))
    }
}

@Composable
private fun ShapeGlyph(token: VisualToken, modifier: Modifier) {
    val colors = listOf(Indigo, Peach, Amber, Lavender)
    val color = colors[token.accentIndex.mod(colors.size)]
    Canvas(modifier) {
        rotate(token.rotationDegrees) {
            val center = Offset(size.width / 2f, size.height / 2f)
            when (token.shape) {
                ShapeKind.Circle -> drawCircle(color, size.minDimension * .38f, center)
                ShapeKind.Square -> drawRoundRect(
                    color,
                    Offset(size.width * .17f, size.height * .17f),
                    Size(size.width * .66f, size.height * .66f),
                    CornerRadius(size.minDimension * .12f),
                )
                ShapeKind.Triangle -> drawPath(Path().apply {
                    moveTo(center.x, size.height * .10f)
                    lineTo(size.width * .90f, size.height * .84f)
                    lineTo(size.width * .10f, size.height * .84f)
                    close()
                }, color)
                ShapeKind.Diamond -> drawPath(Path().apply {
                    moveTo(center.x, size.height * .07f)
                    lineTo(size.width * .93f, center.y)
                    lineTo(center.x, size.height * .93f)
                    lineTo(size.width * .07f, center.y)
                    close()
                }, color)
                ShapeKind.Arrow -> {
                    drawLine(color, Offset(center.x, size.height * .86f), Offset(center.x, size.height * .17f), size.width * .16f, StrokeCap.Round)
                    drawLine(color, Offset(center.x, size.height * .17f), Offset(size.width * .24f, size.height * .43f), size.width * .14f, StrokeCap.Round)
                    drawLine(color, Offset(center.x, size.height * .17f), Offset(size.width * .76f, size.height * .43f), size.width * .14f, StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun RouteGrid(content: PuzzleContent.RouteGrid, compact: Boolean) {
    Canvas(Modifier.fillMaxWidth().height(if (compact) 140.dp else 220.dp).padding(8.dp)) {
        val cell = minOf(size.width / content.columns, size.height / content.rows)
        val gridWidth = cell * content.columns
        val gridHeight = cell * content.rows
        val origin = Offset((size.width - gridWidth) / 2f, (size.height - gridHeight) / 2f)

        repeat(content.rows) { row ->
            repeat(content.columns) { column ->
                val index = row * content.columns + column
                val topLeft = origin + Offset(column * cell, row * cell)
                drawRoundRect(
                    color = when (index) {
                        in content.blockedCells -> Ink.copy(alpha = .13f)
                        content.startCell -> Frost
                        content.endCell -> SoftPeach
                        else -> Ivory
                    },
                    topLeft = topLeft + Offset(4f, 4f),
                    size = Size(cell - 8f, cell - 8f),
                    cornerRadius = CornerRadius(cell * .14f),
                )
                drawRoundRect(
                    color = Line,
                    topLeft = topLeft + Offset(4f, 4f),
                    size = Size(cell - 8f, cell - 8f),
                    cornerRadius = CornerRadius(cell * .14f),
                    style = Stroke(2f),
                )
                val center = topLeft + Offset(cell / 2f, cell / 2f)
                if (index == content.startCell) drawCircle(Indigo, cell * .18f, center)
                if (index == content.endCell) {
                    drawPath(Path().apply {
                        moveTo(center.x, center.y - cell * .20f)
                        lineTo(center.x + cell * .20f, center.y)
                        lineTo(center.x, center.y + cell * .20f)
                        lineTo(center.x - cell * .20f, center.y)
                        close()
                    }, Peach)
                }
            }
        }
    }
}
