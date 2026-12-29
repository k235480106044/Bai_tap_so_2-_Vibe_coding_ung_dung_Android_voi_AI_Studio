package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.AssignmentCounts
import com.example.ui.AssignmentFilter
import com.example.ui.theme.NhacHanThemeTokens

@Composable
fun SummaryMetricsRow(
    counts: AssignmentCounts,
    onSelectFilter: (AssignmentFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = NhacHanThemeTokens.status

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MetricCard(
            label = stringResource(R.string.summary_urgent),
            count = counts.urgentOrOverdue,
            accentColor = status.urgentAccent,
            containerColor = status.urgentContainer,
            contentColor = status.onUrgentContainer,
            onClick = { onSelectFilter(AssignmentFilter.PENDING) },
            modifier = Modifier
                .weight(1f)
                .testTag("summary_urgent_card"),
        )
        MetricCard(
            label = stringResource(R.string.summary_soon),
            count = counts.soonUnderThreeDays,
            accentColor = status.soonAccent,
            containerColor = status.soonContainer,
            contentColor = status.onSoonContainer,
            onClick = { onSelectFilter(AssignmentFilter.PENDING) },
            modifier = Modifier
                .weight(1f)
                .testTag("summary_soon_card"),
        )
        MetricCard(
            label = stringResource(R.string.summary_done),
            count = counts.completed,
            accentColor = status.doneAccent,
            containerColor = status.doneContainer,
            contentColor = status.onDoneContainer,
            onClick = { onSelectFilter(AssignmentFilter.COMPLETED) },
            modifier = Modifier
                .weight(1f)
                .testTag("summary_done_card"),
        )
    }
}

@Composable
private fun MetricCard(
    label: String,
    count: Int,
    accentColor: Color,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = containerColor.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                )
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun FilterSegmentedBar(
    selectedFilter: AssignmentFilter,
    counts: AssignmentCounts,
    onSelectFilter: (AssignmentFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilterTabItem(
                label = stringResource(R.string.filter_all),
                count = counts.all,
                selected = selectedFilter == AssignmentFilter.ALL,
                onClick = { onSelectFilter(AssignmentFilter.ALL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("filter_all_tab"),
            )
            FilterTabItem(
                label = stringResource(R.string.filter_pending),
                count = counts.pending,
                selected = selectedFilter == AssignmentFilter.PENDING,
                onClick = { onSelectFilter(AssignmentFilter.PENDING) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("filter_pending_tab"),
            )
            FilterTabItem(
                label = stringResource(R.string.filter_completed),
                count = counts.completed,
                selected = selectedFilter == AssignmentFilter.COMPLETED,
                onClick = { onSelectFilter(AssignmentFilter.COMPLETED) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("filter_completed_tab"),
            )
        }
    }
}

@Composable
private fun FilterTabItem(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }
    val textColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.84f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                },
            )
        }
    }
}
