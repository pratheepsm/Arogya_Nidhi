package com.arogyanidhi.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arogyanidhi.data.model.Hospital
import com.arogyanidhi.data.model.HospitalType
import com.arogyanidhi.data.model.Scheme
import com.arogyanidhi.ui.components.ArogyaCard
import com.arogyanidhi.ui.components.ArogyaGradientBackground
import com.arogyanidhi.ui.components.BottomNavItem
import com.arogyanidhi.ui.components.DashboardScaffold
import com.arogyanidhi.ui.components.EmptyState
import com.arogyanidhi.ui.components.IconBubble
import com.arogyanidhi.ui.components.InfoBadge
import com.arogyanidhi.ui.components.LoadingState
import com.arogyanidhi.ui.navigation.Routes
import com.arogyanidhi.viewmodel.HospitalsViewModel

@Composable
fun HospitalsScreen(
    viewModel: HospitalsViewModel,
    bottomItems: List<BottomNavItem>,
    onBottomNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardScaffold(
        title = "Find Hospitals",
        subtitle = "Search by district or scheme",
        icon = Icons.Rounded.LocalHospital,
        speechText = "Search by district name, then filter by scheme to find sample empaneled hospitals.",
        currentRoute = Routes.Hospitals,
        bottomItems = bottomItems,
        onNavigate = onBottomNavigate
    ) { paddingValues ->
        ArogyaGradientBackground(modifier = Modifier.fillMaxSize()) {
            if (state.isLoading) {
                LoadingState(
                    message = "Loading hospital directory...",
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
                    item {
                        HospitalSearchPanel(
                            query = state.query,
                            schemes = state.schemes,
                            selectedSchemeId = state.selectedSchemeId,
                            onQueryChanged = viewModel::onQueryChanged,
                            onSchemeSelected = viewModel::onSchemeSelected
                        )
                    }
                    if (state.filteredHospitals.isEmpty()) {
                        item {
                            EmptyState(
                                title = "No hospitals found",
                                message = "Try another district such as Bengaluru, Mysuru, Mangaluru, Hubli, or Belagavi.",
                                icon = Icons.Rounded.Search
                            )
                        }
                    } else {
                        items(state.filteredHospitals, key = { it.id }) { hospital ->
                            HospitalCard(
                                hospital = hospital,
                                schemes = state.schemes
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HospitalSearchPanel(
    query: String,
    schemes: List<Scheme>,
    selectedSchemeId: String,
    onQueryChanged: (String) -> Unit,
    onSchemeSelected: (String) -> Unit
) {
    ArogyaCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search district") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                singleLine = true
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedSchemeId == "all",
                        onClick = { onSchemeSelected("all") },
                        label = { Text("All") }
                    )
                }
                items(schemes, key = { it.id }) { scheme ->
                    FilterChip(
                        selected = selectedSchemeId == scheme.id,
                        onClick = { onSchemeSelected(scheme.id) },
                        label = { Text(scheme.shortName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HospitalCard(
    hospital: Hospital,
    schemes: List<Scheme>
) {
    val schemeNames = hospital.schemes.mapNotNull { schemeId ->
        schemes.firstOrNull { it.id == schemeId }?.shortName
    }

    ArogyaCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBubble(
                    icon = Icons.Rounded.LocalHospital,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    background = MaterialTheme.colorScheme.primaryContainer
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hospital.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = hospital.district,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                InfoBadge(
                    text = if (hospital.type == HospitalType.GOVERNMENT) "Govt" else "Private",
                    color = if (hospital.type == HospitalType.GOVERNMENT) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    contentColor = if (hospital.type == HospitalType.GOVERNMENT) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    }
                )
            }
            HospitalInfoRow(icon = Icons.Rounded.Place, text = hospital.address)
            HospitalInfoRow(icon = Icons.Rounded.Phone, text = hospital.contactNumber)
            HospitalInfoRow(icon = Icons.Rounded.Business, text = "Schemes: ${schemeNames.joinToString(", ")}")
        }
    }
}

@Composable
private fun HospitalInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}
