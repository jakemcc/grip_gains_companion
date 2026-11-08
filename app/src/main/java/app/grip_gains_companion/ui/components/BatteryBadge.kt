package app.grip_gains_companion.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun BatteryBadge(level: Int, modifier: Modifier = Modifier) {
    val percent = level.coerceIn(0, 100)
    val color = if (percent <= 20) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Device battery $percent percent"
        },
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
        contentColor = color
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Canvas(Modifier.size(width = 18.dp, height = 10.dp)) {
                val stroke = 1.dp.toPx()
                val bodyWidth = size.width - 2.dp.toPx()
                drawRoundRect(color, Offset(stroke / 2, stroke / 2),
                    Size(bodyWidth - stroke, size.height - stroke), CornerRadius(stroke), style = Stroke(stroke))
                drawRect(color, Offset(bodyWidth, size.height * 0.3f), Size(2.dp.toPx(), size.height * 0.4f))
                drawRect(color, Offset(2 * stroke, 2 * stroke),
                    Size((bodyWidth - 4 * stroke) * percent / 100f, size.height - 4 * stroke))
            }
            Text("$percent%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}
