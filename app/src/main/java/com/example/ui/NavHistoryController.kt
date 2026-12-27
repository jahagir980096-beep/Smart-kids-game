package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.i18n.tr

data class NavHistoryController(
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val onBack: () -> Unit = {},
    val onForward: () -> Unit = {},
)

/** Optional sub-screen navigation hook (e.g., Ludo Board <-> Ludo Setup). */
data class SubNavHandler(
    val canSubBack: Boolean = false,
    val canSubForward: Boolean = false,
    val onSubBack: () -> Boolean = { false },
    val onSubForward: () -> Boolean = { false },
)

val LocalNavHistoryController = compositionLocalOf { NavHistoryController() }
val LocalSubNavRegistrar = compositionLocalOf<(SubNavHandler?) -> Unit> { {} }

/**
 * Sleek Liquid Glass capsule containing accessible 48.dp Back and Forward buttons
 * for every top screen header in the app.
 */
@Composable
fun NavBackForwardButtons(
    modifier: Modifier = Modifier,
    controller: NavHistoryController = LocalNavHistoryController.current,
    onDarkHeader: Boolean = true,
) {
    val bgColor = if (onDarkHeader) Color.White.copy(alpha = 0.20f)
    else Color.Black.copy(alpha = 0.08f)
    val borderColor = if (onDarkHeader) Color.White.copy(alpha = 0.42f)
    else Color.Black.copy(alpha = 0.16f)
    val activeTint = if (onDarkHeader) Color.White else Color(0xFF281521)
    val disabledTint = activeTint.copy(alpha = 0.34f)
    val backLabel = tr("पछाडि जानुहोस्", "Go back")
    val forwardLabel = tr("अगाडि जानुहोस्", "Go forward")

    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("nav_back_button")
                    .semantics { contentDescription = backLabel }
                    .clickable(
                        enabled = controller.canGoBack,
                        role = Role.Button,
                        onClick = controller.onBack
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = if (controller.canGoBack) activeTint else disabledTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            VerticalDivider(
                modifier = Modifier.height(22.dp),
                thickness = 1.dp,
                color = borderColor
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("nav_forward_button")
                    .semantics { contentDescription = forwardLabel }
                    .clickable(
                        enabled = controller.canGoForward,
                        role = Role.Button,
                        onClick = controller.onForward
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = if (controller.canGoForward) activeTint else disabledTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
