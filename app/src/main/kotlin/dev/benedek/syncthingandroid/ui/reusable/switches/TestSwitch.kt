package dev.benedek.syncthingandroid.ui.reusable.switches

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls

@Composable
fun TestSwitch(
	label: String,
	checked: Boolean,
	onCheckedChange: (Boolean) -> Unit,
	modifier: Modifier = Modifier.Companion
) {
	Row(
		modifier = modifier
			.fillMaxWidth()
			.toggleable(
				value = checked,
				role = Role.Switch,
				onValueChange = onCheckedChange
			)
			.padding(54.dp, 12.dp, 16.dp, 12.dp)
	) {
		Text(
			text = label,
			modifier = Modifier.weight(1f),
			color = MaterialTheme.colorScheme.onBackground
		)
		// Row's toggleable modifier handles the switch
		Switch(checked = checked, onCheckedChange = null)
	}
}

@Preview(showBackground = true, uiMode = ThemeControls.UI_MODE)
@Composable
fun TestSwitchPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface { TestSwitch("Test Switch", true, {}) }
	}
}
