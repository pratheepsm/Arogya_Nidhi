package com.arogyanidhi.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arogyanidhi.data.model.AuthUser
import com.arogyanidhi.ui.components.ArogyaCard
import com.arogyanidhi.ui.components.ArogyaGradientBackground
import com.arogyanidhi.ui.components.BottomNavItem
import com.arogyanidhi.ui.components.DashboardScaffold
import com.arogyanidhi.ui.components.IconBubble
import com.arogyanidhi.ui.components.InfoBadge
import com.arogyanidhi.ui.navigation.Routes
import com.arogyanidhi.utils.LanguageSupport

@Composable
fun AboutScreen(
    currentUser: AuthUser?,
    bottomItems: List<BottomNavItem>,
    onBottomNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    DashboardScaffold(
        title = "Profile",
        subtitle = "About Arogya-Nidhi",
        icon = Icons.Rounded.AccountCircle,
        speechText = "Arogya-Nidhi helps rural families understand health schemes, documents, hospitals, and helpline numbers.",
        currentRoute = Routes.About,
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
                    UserProfileCard(
                        currentUser = currentUser,
                        onLogout = onLogout
                    )
                }
                item {
                    AboutInfoCard(
                        title = "Mission",
                        icon = Icons.Rounded.HealthAndSafety
                    ) {
                        Text(
                            text = "Arogya-Nidhi is built to make healthcare scheme information easier to understand for rural families in Karnataka. It works offline with sample data, saves checklist progress, and guides families before they approach official offices or hospital helpdesks.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item {
                    AboutInfoCard(
                        title = "Healthcare Awareness",
                        icon = Icons.Rounded.Info
                    ) {
                        Text(
                            text = "Knowing eligibility, required documents, and empaneled hospitals can reduce repeat visits and help families prepare with confidence.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item {
                    AboutInfoCard(
                        title = "Emergency Helplines",
                        icon = Icons.Rounded.Phone
                    ) {
                        HelplineRow(label = "Ambulance", number = "108")
                        HelplineRow(label = "Karnataka Health Helpline", number = "104")
                        HelplineRow(label = "Women Helpline", number = "181")
                        HelplineRow(label = "Child Helpline", number = "1098")
                    }
                }
                item {
                    AboutInfoCard(
                        title = "App Details",
                        icon = Icons.Rounded.AccountCircle
                    ) {
                        InfoBadge(text = "Version 1.0")
                        Text(
                            text = "Language-ready: ${LanguageSupport.supportedLanguages.joinToString { it.displayName }}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "This app is an educational guide. Final eligibility and enrollment must be confirmed through official government channels.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserProfileCard(
    currentUser: AuthUser?,
    onLogout: () -> Unit
) {
    AboutInfoCard(
        title = "Family Account",
        icon = Icons.Rounded.AccountCircle
    ) {
        if (currentUser == null) {
            Text(
                text = "No active account found.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = currentUser.fullName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Phone: ${currentUser.phone}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "District: ${currentUser.district}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Logout, contentDescription = null)
                Text("Logout")
            }
        }
    }
}

@Composable
private fun AboutInfoCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    ArogyaCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBubble(icon = icon, contentDescription = null)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
private fun HelplineRow(
    label: String,
    number: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
        InfoBadge(text = number)
    }
}
