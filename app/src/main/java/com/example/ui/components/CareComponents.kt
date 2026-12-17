package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CareRouteTheme

/**
 * Clean CareRoute card with rounded corners and calm hairline border.
 */
@Composable
fun CareCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CareRouteTheme.colors.surface,
    borderColor: Color = CareRouteTheme.colors.border,
    cornerRadius: Dp = 20.dp,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

/**
 * Primary CareRoute action pill matching Indian Navy + Saffron brand contrast.
 */
@Composable
fun CarePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CareRouteTheme.colors.navy,
    contentColor: Color = Color.White,
    badgeColor: Color = CareRouteTheme.colors.accent,
    icon: ImageVector = Icons.AutoMirrored.Rounded.ArrowForward
) {
    val effectiveContent = if (CareRouteTheme.colors.isDark && containerColor == CareRouteTheme.colors.navy) {
        CareRouteTheme.colors.background
    } else {
        contentColor
    }
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        contentColor = effectiveContent,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = effectiveContent,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Accessible >= 48.dp rounded chip for schemes, urgency, slots, and department routing.
 */
@Composable
fun CareChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedContainerColor: Color = CareRouteTheme.colors.navy,
    selectedContentColor: Color = if (CareRouteTheme.colors.isDark) CareRouteTheme.colors.background else Color.White,
    unselectedContainerColor: Color = CareRouteTheme.colors.inset,
    unselectedContentColor: Color = CareRouteTheme.colors.ink,
    borderColor: Color = if (selected) selectedContainerColor else CareRouteTheme.colors.border
) {
    val shape = RoundedCornerShape(12.dp)
    val bg = if (selected) selectedContainerColor else unselectedContainerColor
    val fg = if (selected) selectedContentColor else unselectedContentColor

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(bg, shape)
            .border(BorderStroke(1.dp, borderColor), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 1
        )
    }
}

/**
 * Two-tone "CareRoute" wordmark echoing the uploaded brand logo (Navy + Saffron).
 */
@Composable
fun CareRouteWordmark(
    style: TextStyle = MaterialTheme.typography.titleLarge,
    modifier: Modifier = Modifier
) {
    val colors = CareRouteTheme.colors
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.Bold)) {
                append("Care")
            }
            withStyle(SpanStyle(color = colors.accent, fontWeight = FontWeight.Bold)) {
                append("Route")
            }
        },
        style = style,
        modifier = modifier
    )
}

/**
 * Cropped CareRoute mandala emblem badge framed cleanly on Ivory.
 */
@Composable
fun CareRouteEmblemBadge(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val colors = CareRouteTheme.colors
    Surface(
        shape = CircleShape,
        color = Color(0xFFF8F9F1),
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_careroute_emblem),
            contentDescription = stringResource(R.string.logo_emblem_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .padding(2.dp)
                .clip(CircleShape)
        )
    }
}

/**
 * Smooth rounded bed occupancy meter.
 */
@Composable
fun CareCapacityBar(
    progress: Float,
    modifier: Modifier = Modifier,
    activeColor: Color = CareRouteTheme.colors.emerald,
    trackColor: Color = CareRouteTheme.colors.background
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(0.75.dp, CareRouteTheme.colors.border, CircleShape)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped.coerceAtLeast(0.06f))
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(activeColor)
            )
        }
    }
}

@Composable
fun CareDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = CareRouteTheme.colors.border
    )
}
