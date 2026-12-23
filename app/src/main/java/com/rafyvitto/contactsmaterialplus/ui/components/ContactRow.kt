package com.rafyvitto.contactsmaterialplus.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rafyvitto.contactsmaterialplus.data.Contact
import com.rafyvitto.contactsmaterialplus.data.PhoneNumbers
import com.rafyvitto.contactsmaterialplus.ui.theme.ExpressiveSegmentedRow
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.contactsmaterialplus.ui.theme.M3ExpressivePolygons

/**
 * A contact in a list: avatar (a check mark when selected), name and a short subtitle. Grouped
 * rows use the M3 Expressive segmented shape ([index] of [count]).
 */
@Composable
fun ContactRow(
    contact: Contact,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    subtitle: String? = defaultSubtitle(contact),
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {
        if (contact.starred) Icon(Icons.Filled.Star, contentDescription = "Favorite", tint = MaterialTheme.colorScheme.tertiary)
    },
) {
    ExpressiveSegmentedRow(
        index = index,
        count = count,
        selected = selected,
        onClick = onClick,
        onLongClick = onLongClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = modifier.padding(bottom = 2.dp),
    ) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = { scaleIn(M3ExpressiveMotion.fastSpatial()) togetherWith scaleOut(M3ExpressiveMotion.fastSpatial()) },
            label = "avatarSelect",
        ) { sel ->
            if (sel) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(M3ExpressivePolygons.Cookie9Sided)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.onPrimary)
                }
            } else {
                ContactAvatar(contact.name, contact.thumbnailUri, size = 44.dp)
            }
        }
        Column(
            Modifier
                .weight(1f)
                .padding(start = 14.dp),
        ) {
            Text(contact.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailing()
    }
}

@Composable
private fun defaultSubtitle(contact: Contact): String? {
    val context = LocalContext.current
    val n = contact.primaryNumber
    return when {
        n != null -> "${n.typeLabel} · ${PhoneNumbers.format(context, n.number)}"
        contact.emails.isNotEmpty() -> contact.emails.first()
        else -> null
    }
}
