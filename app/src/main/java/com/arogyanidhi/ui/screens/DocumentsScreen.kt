package com.arogyanidhi.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arogyanidhi.data.model.Scheme
import com.arogyanidhi.ui.components.ArogyaCard
import com.arogyanidhi.ui.components.ArogyaGradientBackground
import com.arogyanidhi.ui.components.ExpandableBody
import com.arogyanidhi.ui.components.ExpandableHeader
import com.arogyanidhi.ui.components.InfoBadge
import com.arogyanidhi.ui.components.LoadingState
import com.arogyanidhi.ui.components.VoiceAssistButton
import com.arogyanidhi.viewmodel.DocumentsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    viewModel: DocumentsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(
                        text = "Required Documents",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    VoiceAssistButton(
                        speechText = "Mark each document as ready. Your progress is saved on this device.",
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        ArogyaGradientBackground(modifier = Modifier.fillMaxSize()) {
            if (state.isLoading) {
                LoadingState(
                    message = "Preparing checklist...",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(state.schemes, key = { it.id }) { scheme ->
                        DocumentSchemeCard(
                            scheme = scheme,
                            progress = state.progress,
                            expanded = state.expandedSchemeId == scheme.id,
                            onToggle = { viewModel.toggleScheme(scheme.id) },
                            onCheckedChange = { document, checked ->
                                viewModel.setDocumentChecked(scheme.id, document, checked)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentSchemeCard(
    scheme: Scheme,
    progress: Map<String, Boolean>,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCheckedChange: (String, Boolean) -> Unit
) {
    val completedCount = scheme.documents.count { progress[DocumentsViewModel.key(scheme.id, it)] == true }
    val totalCount = scheme.documents.size.coerceAtLeast(1)

    ArogyaCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            ExpandableHeader(
                title = scheme.name,
                subtitle = "$completedCount of ${scheme.documents.size} documents ready",
                icon = Icons.Rounded.Description,
                expanded = expanded,
                onClick = onToggle
            )
            ExpandableBody(expanded = expanded) {
                InfoBadge(text = "Saved offline")
                LinearProgressIndicator(
                    progress = { completedCount / totalCount.toFloat() },
                    modifier = Modifier.fillMaxWidth()
                )
                scheme.documents.forEach { document ->
                    val checked = progress[DocumentsViewModel.key(scheme.id, document)] == true
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onCheckedChange(document, it) }
                        )
                        Text(
                            text = document,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (checked) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Ready",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}
