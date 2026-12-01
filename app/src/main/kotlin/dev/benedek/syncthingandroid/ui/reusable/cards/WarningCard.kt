package dev.benedek.syncthingandroid.ui.reusable.cards

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.benedek.syncthingandroid.R
import dev.benedek.syncthingandroid.ui.reusable.layout.ThemedHorizontalDivider
import dev.benedek.syncthingandroid.ui.theme.SyncthingandroidTheme
import dev.benedek.syncthingandroid.util.ThemeControls

@Composable
fun WarningCard(
	description: String,
	modifier: Modifier = Modifier.Companion,
	isError: Boolean = false,
	options: @Composable (() -> Unit)? = null,
	advancedDescription: String? = null,
	advancedOptions: @Composable (() -> Unit)? = null,

	) {

	val darkMode = ThemeControls.useDarkMode ?: isSystemInDarkTheme()
	val errorColor = Color(0xFFC83D2A)
	val warningColor = if (darkMode) {
		Color(0xFFefcd2f)
	} else {
		Color(0xFFefcd2f)
	}

	val cardColor = if (isError) errorColor else warningColor

	Box(modifier) {
		val darkFactor = 0.15f
		val whiteFactor = 0.25f
		val descriptionStyle = MaterialTheme.typography.bodyMedium
		MaterialTheme(
			MaterialTheme.colorScheme.copy(
				primary = if (isError) Color(0xFFD0282F) else cardColor,
				onPrimary = cardColor.copy(
					red = cardColor.red * darkFactor,
					green = cardColor.green * darkFactor,
					blue = cardColor.blue * darkFactor
				)
			)
		) {
			Surface(
				modifier = Modifier
					.clip(MaterialTheme.shapes.extraLarge)
					.fillMaxWidth(),
				color = cardColor.copy(if (darkMode) darkFactor else whiteFactor),
				contentColor = if (darkMode) {
					if (isError) Color(0xFFD0282F) else cardColor
				} else MaterialTheme.colorScheme.onSurface
			) {
				Column(Modifier.padding(16.dp)) {
					val text =
						stringResource(if (isError) R.string.error else R.string.warning)
					Text(
						text,
						fontWeight = FontWeight.Bold,
						style = MaterialTheme.typography.titleMedium
					)
					Spacer(Modifier
						.fillMaxWidth()
						.height(8.dp))
					ThemedHorizontalDivider(Modifier
						.fillMaxWidth()
						.padding(bottom = 8.dp))
					Text(description, style = descriptionStyle)
					Row(Modifier.fillMaxWidth(), Arrangement.End) {
						options?.invoke()
					}

					if (advancedOptions != null) {
						var expanded by remember { mutableStateOf(false) }

						Row(Modifier.fillMaxWidth(), Arrangement.End) {
							IconButton({ expanded = !expanded }) {
								Icon(
									Icons.Outlined.KeyboardArrowDown,
									if (expanded) stringResource(R.string.collapse) else stringResource(
										R.string.expand
									), // FIXME: use string resource
									Modifier.rotate(if (expanded) 180f else 0f)
								)
							}
						}

						AnimatedVisibility(visible = expanded) {
							Column(Modifier.fillMaxWidth()) {
								advancedDescription?.let { Text(it, style = descriptionStyle) }
								Row(Modifier.fillMaxWidth(), Arrangement.End) {
									advancedOptions()
								}
							}
						}
					}
				}
			}
		}
	}
}

@Preview(uiMode = ThemeControls.UI_MODE)
@Composable
fun WarningCardPreview() {
	SyncthingandroidTheme(ThemeControls.PREVIEW_DARK_THEME, ThemeControls.isMonetEnabled) {
		Surface() {
			WarningCard(
				"MAO",
				Modifier
					.fillMaxWidth()
					.padding(16.dp),
				true,
				{ Button({}) { Text("Mao") } },
				null,
				{ Button({}) { Text("Mao") } },
			)
		}
	}
}
