package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AssignmentEntity
import com.example.data.ThemeMode
import com.example.ui.components.AssignmentCard
import com.example.ui.components.AssignmentEditorSheet
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterSegmentedBar
import com.example.ui.components.SummaryMetricsRow

@Composable
fun NhacHanScreen(
    viewModel: AssignmentViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    var showEditorSheet by remember { mutableStateOf(false) }
    var editingEntity by remember { mutableStateOf<AssignmentEntity?>(null) }
    var pendingDeleteEntity by remember { mutableStateOf<AssignmentEntity?>(null) }
    var showThemeMenu by remember { mutableStateOf(false) }

    val isFabExpanded by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 80
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    val message = if (event.arg != null) {
                        context.getString(event.messageRes, event.arg)
                    } else {
                        context.getString(event.messageRes)
                    }
                    val actionLabel = if (event.undoAction != null) {
                        context.getString(R.string.action_undo)
                    } else {
                        null
                    }
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                        message = message,
                        actionLabel = actionLabel,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed && event.undoAction != null) {
                        viewModel.performUndo(event.undoAction)
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingEntity = null
                    showEditorSheet = true
                },
                expanded = isFabExpanded,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.action_add_assignment),
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("fab_add_assignment"),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        val subtitle = when {
                            uiState.counts.all == 0 -> stringResource(R.string.app_subtitle_empty)
                            uiState.counts.pending == 0 -> stringResource(R.string.app_subtitle_all_done)
                            else -> stringResource(
                                R.string.app_subtitle_pending,
                                uiState.counts.pending,
                            )
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    IconButton(
                        onClick = { viewModel.toggleSearch(!uiState.isSearchActive) },
                        modifier = Modifier.testTag("toggle_search_button"),
                    ) {
                        Icon(
                            imageVector = if (uiState.isSearchActive) {
                                Icons.Rounded.Close
                            } else {
                                Icons.Rounded.Search
                            },
                            contentDescription = if (uiState.isSearchActive) {
                                stringResource(R.string.action_close_search)
                            } else {
                                stringResource(R.string.action_search)
                            },
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showThemeMenu = true },
                            modifier = Modifier.testTag("toggle_theme_button"),
                        ) {
                            Icon(
                                imageVector = when (uiState.themeMode) {
                                    ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                                    ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                    ThemeMode.DARK -> Icons.Rounded.DarkMode
                                },
                                contentDescription = stringResource(R.string.action_toggle_theme),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        DropdownMenu(
                            expanded = showThemeMenu,
                            onDismissRequest = { showThemeMenu = false },
                        ) {
                            ThemeMenuItem(
                                label = stringResource(R.string.theme_mode_system),
                                icon = Icons.Rounded.BrightnessAuto,
                                selected = uiState.themeMode == ThemeMode.SYSTEM,
                                onClick = {
                                    viewModel.setThemeMode(ThemeMode.SYSTEM)
                                    showThemeMenu = false
                                },
                            )
                            ThemeMenuItem(
                                label = stringResource(R.string.theme_mode_light),
                                icon = Icons.Rounded.LightMode,
                                selected = uiState.themeMode == ThemeMode.LIGHT,
                                onClick = {
                                    viewModel.setThemeMode(ThemeMode.LIGHT)
                                    showThemeMenu = false
                                },
                            )
                            ThemeMenuItem(
                                label = stringResource(R.string.theme_mode_dark),
                                icon = Icons.Rounded.DarkMode,
                                selected = uiState.themeMode == ThemeMode.DARK,
                                onClick = {
                                    viewModel.setThemeMode(ThemeMode.DARK)
                                    showThemeMenu = false
                                },
                            )
                        }
                    }
                }

                // Expandable inline search field
                AnimatedVisibility(
                    visible = uiState.isSearchActive,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        placeholder = { Text(stringResource(R.string.search_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { viewModel.updateSearchQuery("") },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_clear_search),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("search_input"),
                    )
                }

                // Summary & Filter list
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 10.dp,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item(key = "summary_metrics") {
                        SummaryMetricsRow(
                            counts = uiState.counts,
                            onSelectFilter = viewModel::selectFilter,
                        )
                    }

                    item(key = "filter_bar") {
                        FilterSegmentedBar(
                            selectedFilter = uiState.filter,
                            counts = uiState.counts,
                            onSelectFilter = viewModel::selectFilter,
                        )
                    }

                    if (!uiState.isLoading && uiState.visibleItems.isEmpty()) {
                        item(key = "empty_state") {
                            EmptyStateView(
                                filter = uiState.filter,
                                hasSearchQuery = uiState.searchQuery.isNotBlank(),
                                onAddClick = {
                                    editingEntity = null
                                    showEditorSheet = true
                                },
                            )
                        }
                    } else {
                        items(
                            items = uiState.visibleItems,
                            key = { it.entity.id },
                        ) { item ->
                            AssignmentCard(
                                item = item,
                                onToggleComplete = { viewModel.toggleCompletion(item.entity) },
                                onEdit = {
                                    editingEntity = item.entity
                                    showEditorSheet = true
                                },
                                onRequestDelete = { pendingDeleteEntity = item.entity },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    if (showEditorSheet) {
        AssignmentEditorSheet(
            editingEntity = editingEntity,
            recentSubjects = uiState.recentSubjects,
            onDismiss = { showEditorSheet = false },
            onSave = { title, subject, dueAtMillis, note ->
                val current = editingEntity
                if (current == null) {
                    viewModel.addAssignment(
                        title = title,
                        subject = subject,
                        dueAtMillis = dueAtMillis,
                        note = note,
                    )
                } else {
                    viewModel.updateAssignment(
                        existing = current,
                        title = title,
                        subject = subject,
                        dueAtMillis = dueAtMillis,
                        note = note,
                    )
                }
                showEditorSheet = false
            },
            onRequestDelete = { entity ->
                showEditorSheet = false
                pendingDeleteEntity = entity
            },
        )
    }

    pendingDeleteEntity?.let { entityToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteEntity = null },
            title = { Text(stringResource(R.string.dialog_delete_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.dialog_delete_message,
                        entityToDelete.title,
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAssignment(entityToDelete)
                        pendingDeleteEntity = null
                    },
                    modifier = Modifier.testTag("confirm_delete_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_confirm_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteEntity = null },
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun ThemeMenuItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            null
        },
        onClick = onClick,
    )
}
