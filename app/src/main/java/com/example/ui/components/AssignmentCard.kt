package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.AssignmentListItem
import com.example.ui.theme.NhacHanThemeTokens
import com.example.util.DeadlineUrgency

@Composable
fun AssignmentCard(
    item: AssignmentListItem,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val entity = item.entity
    val status = item.status
    val statusColors = NhacHanThemeTokens.status

    val accentColor = when (status.urgency) {
        DeadlineUrgency.OVERDUE,
        DeadlineUrgency.URGENT_UNDER_1_DAY -> statusColors.urgentAccent
        DeadlineUrgency.SOON_UNDER_3_DAYS -> statusColors.soonAccent
        DeadlineUrgency.SAFE -> statusColors.safeAccent
        DeadlineUrgency.COMPLETED -> statusColors.doneAccent
    }
    val badgeBgColor = when (status.urgency) {
        DeadlineUrgency.OVERDUE,
        DeadlineUrgency.URGENT_UNDER_1_DAY -> statusColors.urgentContainer
        DeadlineUrgency.SOON_UNDER_3_DAYS -> statusColors.soonContainer
        DeadlineUrgency.SAFE -> statusColors.safeContainer
        DeadlineUrgency.COMPLETED -> statusColors.doneContainer
    }
    val badgeTextColor = when (status.urgency) {
        DeadlineUrgency.OVERDUE,
        DeadlineUrgency.URGENT_UNDER_1_DAY -> statusColors.onUrgentContainer
        DeadlineUrgency.SOON_UNDER_3_DAYS -> statusColors.onSoonContainer
        DeadlineUrgency.SAFE -> statusColors.onSafeContainer
        DeadlineUrgency.COMPLETED -> statusColors.onDoneContainer
    }

    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "accentColor",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (entity.isCompleted) 0.72f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "contentAlpha",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (entity.isCompleted) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "checkScale",
    )

    val cardBorder = if (
        !entity.isCompleted &&
        (status.urgency == DeadlineUrgency.OVERDUE || status.urgency == DeadlineUrgency.URGENT_UNDER_1_DAY)
    ) {
        BorderStroke(1.dp, statusColors.urgentAccent.copy(alpha = 0.35f))
    } else if (!entity.isCompleted && status.urgency == DeadlineUrgency.SOON_UNDER_3_DAYS) {
        BorderStroke(1.dp, statusColors.soonAccent.copy(alpha = 0.35f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    val toggleDescription = if (entity.isCompleted) {
        stringResource(R.string.cd_mark_incomplete)
    } else {
        stringResource(R.string.cd_mark_complete)
    }

    Surface(
        onClick = onEdit,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 0.dp,
        border = cardBorder,
        modifier = modifier
            .fillMaxWidth()
            .testTag("assignment_card_${entity.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // Left urgency accent strip
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(animatedAccent),
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 6.dp, end = 4.dp, top = 10.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                // 48dp touch target circular completion control
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Checkbox,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 24.dp),
                            onClick = onToggleComplete,
                        )
                        .semantics { contentDescription = toggleDescription }
                        .testTag("assignment_check_${entity.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .scale(checkScale)
                            .clip(CircleShape)
                            .background(
                                if (entity.isCompleted) statusColors.doneAccent else Color.Transparent
                            )
                            .let { base ->
                                if (entity.isCompleted) {
                                    base
                                } else {
                                    base.background(animatedAccent.copy(alpha = 0.12f))
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (entity.isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = BorderStroke(2.dp, animatedAccent),
                                modifier = Modifier.size(22.dp),
                            ) {}
                        }
                    }
                }

                // Main content column
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 6.dp)
                        .alpha(contentAlpha),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Subject pill + Urgency countdown badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Book,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = entity.subject,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeBgColor,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = when (status.urgency) {
                                        DeadlineUrgency.COMPLETED -> Icons.Rounded.CheckCircle
                                        DeadlineUrgency.OVERDUE,
                                        DeadlineUrgency.URGENT_UNDER_1_DAY -> Icons.Rounded.WarningAmber
                                        else -> Icons.Rounded.AccessTime
                                    },
                                    contentDescription = null,
                                    tint = badgeTextColor,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = status.badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // Assignment Title
                    Text(
                        text = entity.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (entity.isCompleted) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    // Deadline date/time row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = if (entity.isCompleted) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                animatedAccent
                            },
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = status.formattedDateTime,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Optional note preview
                    if (entity.note.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notes,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(14.dp),
                            )
                            Text(
                                text = entity.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Trailing delete action (48dp touch target)
                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.testTag("assignment_delete_${entity.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(
                            R.string.cd_delete_assignment,
                            entity.title,
                        ),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
