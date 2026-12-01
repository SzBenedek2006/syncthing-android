package dev.benedek.syncthingandroid.ui.reusable.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls

@Composable
fun ThemedHorizontalDivider(
	modifier: Modifier = Modifier.Companion,
	thickness: Dp = ThemeControls.dividerThickness.dp,
	color: Color = DividerDefaults.color,
) {
	if (ThemeControls.showDividers) {
		HorizontalDivider(modifier, thickness, color)
	}
}


@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun ThemedHorizontalDividerPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface(Modifier.padding(16.dp)) { ThemedHorizontalDivider() }
	}
}