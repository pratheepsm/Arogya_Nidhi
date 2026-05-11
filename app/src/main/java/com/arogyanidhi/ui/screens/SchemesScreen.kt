package com.arogyanidhi.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arogyanidhi.data.model.Scheme
import com.arogyanidhi.ui.components.ArogyaCard
import com.arogyanidhi.ui.components.ArogyaGradientBackground
import com.arogyanidhi.ui.components.BottomNavItem
import com.arogyanidhi.ui.components.DashboardScaffold
import com.arogyanidhi.ui.components.ExpandableBody
import com.arogyanidhi.ui.components.ExpandableHeader
import com.arogyanidhi.ui.components.InfoBadge
import com.arogyanidhi.ui.components.LoadingState
import com.arogyanidhi.ui.components.schemeTint
import com.arogyanidhi.ui.navigation.Routes
import com.arogyanidhi.viewmodel.SchemesViewModel

@Composable
fun SchemesScreen(
    viewModel: SchemesViewModel,
    bottomItems: List<BottomNavItem>,
    onBottomNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardScaffold(
        title = "Government Schemes",
        subtitle = "Benefits in simple language",
        icon = Icons.Rounded.MedicalServices,
        speechText = "This screen lists government healthcare schemes with eligibility, benefits, coverage amount, and application steps.",
        currentRoute = Routes.Schemes,
        bottomItems = bottomItems,
        onNavigate = onBottomNavigate
    ) { paddingValues ->
        ArogyaGradientBackground(modifier = Modifier.fillMaxSize()) {
            if (state.isLoading) {
                LoadingState(
                    message = "Loading schemes...",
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
                    itemsIndexed(state.schemes, key = { _, scheme -> scheme.id }) { index, scheme ->
                        SchemeInfoCard(
                            scheme = scheme,
                            expanded = state.expandedSchemeId == scheme.id,
                            onToggle = { viewModel.toggleScheme(scheme.id) },
                            index = index
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SchemeInfoCard(
    scheme: Scheme,
    expanded: Boolean,
    onToggle: () -> Unit,
    index: Int
) {
    ArogyaCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            ExpandableHeader(
                title = scheme.name,
                subtitle = scheme.coverageAmount,
                icon = Icons.Rounded.HealthAndSafety,
                expanded = expanded,
                onClick = onToggle
            )
            ExpandableBody(expanded = expanded) {
                InfoBadge(
                    text = scheme.shortName,
                    color = schemeTint(index).copy(alpha = 0.16f),
                    contentColor = schemeTint(index)
                )
                Text(
                    text = scheme.description,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Eligibility",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = scheme.eligibility,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Benefits",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                scheme.benefits.forEach { benefit ->
                    RowText(text = benefit)
                }
                Text(
                    text = "Apply",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                scheme.applyInstructions.forEach { instruction ->
                    RowText(text = instruction)
                }
            }
        }
    }
}

@Composable
private fun RowText(text: String) {
    androidx.compose.foundation.layout.Row(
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
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}
