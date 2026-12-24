package com.example.customphone.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class CalcTheme { NEON, IOS, RETRO, GLASS }

private enum class BtnKind { DIGIT, OP, UTIL }

private data class ThemeSpec(
    val bg: List<Color>,
    val display: Color,
    val digitBtn: Color,
    val digitText: Color,
    val opBtn: Color,
    val opText: Color,
    val utilBtn: Color,
    val utilText: Color,
    val shape: Shape,
    val font: FontFamily = FontFamily.Default,
    val glowOps: Boolean = false
)

private val themes: Map<CalcTheme, ThemeSpec> = mapOf(
    CalcTheme.NEON to ThemeSpec(
        bg = listOf(Color(0xFF020024), Color(0xFF0D0D2B)),
        display = Color(0xFF00E5FF),
        digitBtn = Color(0xFF16162E),
        digitText = Color.White,
        opBtn = Color(0xFF00E5FF),
        opText = Color(0xFF001018),
        utilBtn = Color(0xFF2A2A4A),
        utilText = Color(0xFFFF2E9A),
        shape = RoundedCornerShape(20.dp),
        glowOps = true
    ),
    CalcTheme.IOS to ThemeSpec(
        bg = listOf(Color(0xFFF2F2F7), Color(0xFFDCDCE1)),
        display = Color(0xFF1C1C1E),
        digitBtn = Color.White,
        digitText = Color(0xFF1C1C1E),
        opBtn = Color(0xFFFF9500),
        opText = Color.White,
        utilBtn = Color(0xFFD4D4D9),
        utilText = Color(0xFF1C1C1E),
        shape = CircleShape
    ),
    CalcTheme.RETRO to ThemeSpec(
        bg = listOf(Color(0xFF041004), Color(0xFF000000)),
        display = Color(0xFF39FF39),
        digitBtn = Color(0xFF0A1F0A),
        digitText = Color(0xFF39FF39),
        opBtn = Color(0xFF123512),
        opText = Color(0xFFFFD500),
        utilBtn = Color(0xFF0A1F0A),
        utilText = Color(0xFF7CFF7C),
        shape = RoundedCornerShape(6.dp),
        font = FontFamily.Monospace
    ),
    CalcTheme.GLASS to ThemeSpec(
        bg = listOf(Color(0xFF2A1B5E), Color(0xFF5E1B4D), Color(0xFF0B1035)),
        display = Color.White,
        digitBtn = Color.White.copy(alpha = 0.14f),
        digitText = Color.White,
        opBtn = Color(0xFFFF9FF3).copy(alpha = 0.55f),
        opText = Color(0xFF2A0A2E),
        utilBtn = Color.White.copy(alpha = 0.08f),
        utilText = Color.White.copy(alpha = 0.85f),
        shape = RoundedCornerShape(28.dp)
    )
)

private val themeNames = listOf(
    "Неон" to CalcTheme.NEON,
    "iOS" to CalcTheme.IOS,
    "Ретро" to CalcTheme.RETRO,
    "Glass" to CalcTheme.GLASS
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen() {
    val engine = remember { CalculatorEngine() }
    var themeName by rememberSaveable { mutableStateOf(CalcTheme.NEON.name) }
    val spec = themes.getValue(CalcTheme.valueOf(themeName))
    var current by remember { mutableStateOf(engine.display) }

    fun key(k: String) {
        when (k) {
            "C" -> engine.clear()
            "±" -> engine.toggleSign()
            "%" -> engine.percent()
            "⌫" -> engine.delete()
            "=" -> engine.equals()
            "+", "-", "×", "÷" -> engine.setOperation(k)
            else -> engine.inputDigit(k)
        }
        current = engine.display
    }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(spec.bg))) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                themeNames.forEach { (name, t) ->
                    FilterChip(
                        selected = themeName == t.name,
                        onClick = { themeName = t.name },
                        label = { Text(name) }
                    )
                }
            }
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 24.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Text(
                    text = current,
                    fontSize = 64.sp,
                    color = spec.display,
                    fontFamily = spec.font,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                val rows = listOf(
                    listOf("C" to BtnKind.UTIL, "±" to BtnKind.UTIL, "%" to BtnKind.UTIL, "÷" to BtnKind.OP),
                    listOf("7" to BtnKind.DIGIT, "8" to BtnKind.DIGIT, "9" to BtnKind.DIGIT, "×" to BtnKind.OP),
                    listOf("4" to BtnKind.DIGIT, "5" to BtnKind.DIGIT, "6" to BtnKind.DIGIT, "-" to BtnKind.OP),
                    listOf("1" to BtnKind.DIGIT, "2" to BtnKind.DIGIT, "3" to BtnKind.DIGIT, "+" to BtnKind.OP),
                    listOf("0" to BtnKind.DIGIT, "." to BtnKind.DIGIT, "⌫" to BtnKind.UTIL, "=" to BtnKind.OP)
                )
                rows.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        row.forEach { (symbol, kind) ->
                            CalcButton(
                                text = symbol,
                                spec = spec,
                                kind = kind,
                                onClick = { key(symbol) },
                                modifier = Modifier.weight(1f).aspectRatio(1.1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcButton(
    text: String,
    spec: ThemeSpec,
    kind: BtnKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (kind) {
        BtnKind.DIGIT -> spec.digitBtn to spec.digitText
        BtnKind.OP -> spec.opBtn to spec.opText
        BtnKind.UTIL -> spec.utilBtn to spec.utilText
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .padding(5.dp)
            .clip(spec.shape)
            .background(bg)
            .then(
                if (spec.glowOps && kind == BtnKind.OP) {
                    Modifier.border(1.dp, fg.copy(alpha = 0.8f), spec.shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
    ) {
        Text(text, color = fg, fontSize = 26.sp, fontFamily = spec.font)
    }
}
