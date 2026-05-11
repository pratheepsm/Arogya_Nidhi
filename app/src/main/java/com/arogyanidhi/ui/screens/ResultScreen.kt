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
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arogyanidhi.data.model.EligibleSchemeResult
import com.arogyanidhi.ui.components.ArogyaCard
import com.arogyanidhi.ui.components.ArogyaGradientBackground
import com.arogyanidhi.ui.components.EmptyState
import com.arogyanidhi.ui.components.ExpandableBody
import com.arogyanidhi.ui.components.ExpandableHeader
import com.arogyanidhi.ui.components.InfoBadge
import com.arogyanidhi.ui.components.VoiceAssistButton
import com.arogyanidhi.viewmodel.EligibilityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    viewModel: EligibilityViewModel,
    onBack: () -> Unit,
    onDocuments: () -> Unit,
    onNewCheck: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var expandedId by remember(state.results) {
        mutableStateOf(state.results.firstOrNull()?.scheme?.id)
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
                        text = "Eligibility Result",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    VoiceAssistButton(
                        speechText = "Your eligibility result is ready. Open each scheme card to read benefits, coverage, and how to apply.",
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        }
    ) { paddingValues ->
        ArogyaGradientBackground(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.results.isEmpty()) {
                    item {
                        EmptyState(
                            title = "No matching scheme found yet",
                            message = "Please contact the nearest government hospital helpdesk or call 104 for Karnataka health guidance. Eligibility rules can change, and officials can guide you with local options.",
                            icon = Icons.Rounded.Phone
                        )
                    }
                    item {
                        Button(
                            onClick = onNewCheck,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Check Again")
                        }
                    }
                } else {
                    item {
                        ArogyaCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InfoBadge(text = "${state.results.size} scheme(s) matched")
                                Text(
                                    text = "Your family may be eligible",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Review each card and confirm final eligibility at the official helpdesk before applying.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    items(state.results, key = { it.scheme.id }) { result ->
                        EligibilityResultCard(
                            result = result,
                            expanded = expandedId == result.scheme.id,
                            onToggle = {
                                expandedId = if (expandedId == result.scheme.id) null else result.scheme.id
                            }
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onNewCheck,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("New Check")
                            }
                            Button(
                                onClick = onDocuments,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Description, contentDescription = null)
                                Text("Documents")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EligibilityResultCard(
    result: EligibleSchemeResult,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    ArogyaCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            ExpandableHeader(
                title = result.scheme.name,
                subtitle = result.scheme.coverageAmount,
                icon = Icons.Rounded.HealthAndSafety,
                expanded = expanded,
                onClick = onToggle
            )
            ExpandableBody(expanded = expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InfoBadge(
                        text = "Eligible",
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = result.scheme.shortName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = result.scheme.description,
                    style = MaterialTheme.typography.bodyLarge
                )
                ResultSection(title = "Why eligible", items = result.reasons)
                ResultSection(title = "Benefits", items = result.scheme.benefits)
                ResultSection(title = "How to apply", items = result.scheme.applyInstructions)
            }
        }
    }
}

@Composable
private fun ResultSection(
    title: String,
    items: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        items.forEach { item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
