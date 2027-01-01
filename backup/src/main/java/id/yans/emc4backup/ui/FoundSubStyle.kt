package id.yans.emc4backup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Text

object FoundSubColors {
    val Background = Color(0xFFF7F5FC)
    val Card = Color(0xFFE8E6FF)
    val CardSoft = Color(0xFFF1F0FA)
    val Text = Color(0xFF1C1B22)
    val Muted = Color(0xFF5E5A6B)
    val Accent = Color(0xFF0E8A84)
    val AccentSoft = Color(0xFFD7F3F1)
    val Pink = Color(0xFFFFD6E4)
    val Yellow = Color(0xFFFFE7A8)
    val Lilac = Color(0xFFE7D7FF)
    val Peach = Color(0xFFFFD8C2)
    val Rose = Color(0xFFFFD0D8)
    val Danger = Color(0xFFB3261E)
    val Ok = Color(0xFF0E8A84)
    val Line = Color(0xFFE2DEEE)
}

val FoundPanelShape = RoundedCornerShape(24.dp)

@Composable
fun FoundBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FoundSubColors.Background)
    ) {
        content()
    }
}

@Composable
fun FoundTopBar(
    title: String,
    subtitle: String = "",
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Text("←", color = FoundSubColors.Text, fontSize = 22.sp)
            }
            Spacer(Modifier.width(4.dp))
        } else {
            Spacer(Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = FoundSubColors.Text,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(text = subtitle, color = FoundSubColors.Muted, fontSize = 13.sp)
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun FoundPanel(
    modifier: Modifier = Modifier,
    color: Color = FoundSubColors.Card,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(FoundPanelShape)
            .background(color)
            .padding(contentPadding)
    ) {
        content()
    }
}
