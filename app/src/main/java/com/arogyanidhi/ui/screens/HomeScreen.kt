package com.arogyanidhi.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arogyanidhi.ui.components.ArogyaCard
import com.arogyanidhi.ui.components.ArogyaGradientBackground
import com.arogyanidhi.ui.components.BottomNavItem
import com.arogyanidhi.ui.components.DashboardScaffold
import com.arogyanidhi.ui.components.IconBubble
import com.arogyanidhi.ui.components.InfoBadge
import com.arogyanidhi.ui.navigation.Routes
import com.arogyanidhi.ui.theme.ArogyaAmber
import com.arogyanidhi.ui.theme.ArogyaBlue
import com.arogyanidhi.ui.theme.ArogyaGreen
import com.arogyanidhi.ui.theme.ArogyaTeal

private data class DashboardAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    bottomItems: List<BottomNavItem>,
    onBottomNavigate: (String) -> Unit,
    onStartEligibility: () -> Unit,
    onSchemes: () -> Unit,
    onDocuments: () -> Unit,
    onHospitals: () -> Unit,
    onAbout: () -> Unit
) {
    val actions = listOf(
        DashboardAction(
            "Start Eligibility Check",
            "Find schemes for your family in simple steps.",
            Icons.Rounded.FactCheck,
            ArogyaBlue,
            onStartEligibility
        ),
        DashboardAction(
            "Government Schemes",
            "Read benefits, coverage, and eligibility.",
            Icons.Rounded.MedicalServices,
            ArogyaGreen,
            onSchemes
        ),
        DashboardAction(
            "Required Documents",
            "Track documents needed before applying.",
            Icons.Rounded.Description,
            ArogyaAmber,
            onDocuments
        ),
        DashboardAction(
            "Find Hospitals",
            "Search district-wise empaneled hospitals.",
            Icons.Rounded.LocalHospital,
            ArogyaTeal,
            onHospitals
        ),
        DashboardAction(
            "About App",
            "Mission, helplines, and app version.",
            Icons.Rounded.Info,
            Color(0xFF7B61FF),
            onAbout
        )
    )

    DashboardScaffold(
        title = "Namaste",
        subtitle = "How can we help your family today?",
        icon = Icons.Rounded.HealthAndSafety,
        speechText = "Welcome to Arogya-Nidhi. You can check eligibility, read schemes, prepare documents, and find hospitals.",
        currentRoute = Routes.Home,
        bottomItems = bottomItems,
        onNavigate = onBottomNavigate
    ) { paddingValues ->
        ArogyaGradientBackground(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    WelcomePanel()
                }
                items(actions) { action ->
                    DashboardActionCard(action = action)
                }
            }
        }
    }
}

@Composable
private fun WelcomePanel() {
    ArogyaCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoBadge(text = "Offline-first guidance")
            Text(
                text = "Healthcare help, explained clearly",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Use this app as a friendly guide before visiting a Gram Panchayat office, hospital helpdesk, or official scheme portal.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DashboardActionCard(
    action: DashboardAction
) {
    ArogyaCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = action.onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IconBubble(
                icon = action.icon,
                contentDescription = action.title,
                tint = action.color,
                background = action.color.copy(alpha = 0.14f)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = action.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = action.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
