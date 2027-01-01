package id.yans.emc4backup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Text

object FoundSubColors {
    val Void = Color(0xFF07060F)
    val Deep = Color(0xFF100E1C)
    val Panel = Color(0xFF171428)
    val PanelRaised = Color(0xFF211C38)
    val Line = Color(0x663DF0FF)
    val Cyan = Color(0xFF3DF0FF)
    val Magenta = Color(0xFFFF4FD8)
    val Violet = Color(0xFF8B7CFF)
    val Text = Color(0xFFF6F2FF)
    val Muted = Color(0xFFB7ADD4)
    val Danger = Color(0xFFFF6B8A)
    val Ok = Color(0xFF5CFFC2)
}

val FoundPanelShape = RoundedCornerShape(22.dp)

@Composable
fun FoundBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF12081C), FoundSubColors.Void, Color(0xFF071018))
                )
            )
    ) {
        content()
    }
}

@Composable
fun FoundHeader(
    title: String,
    subtitle: String,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "FOUND SUB",
                color = FoundSubColors.Cyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                color = FoundSubColors.Text,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = FoundSubColors.Muted,
                fontSize = 13.sp
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun FoundPanel(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(FoundPanelShape)
            .background(FoundSubColors.Panel)
            .border(1.dp, FoundSubColors.Line, FoundPanelShape)
            .padding(contentPadding)
    ) {
        content()
    }
}
