package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AuthenticatedSession
import com.example.data.model.PortalType
import com.example.data.model.UserRole
import com.example.domain.auth.LocalAuthManager
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun PortalAuthScreen(
    session: AuthenticatedSession,
    authError: String?,
    onSwitchDemoRole: (UserRole) -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, UserRole) -> Unit,
    onSignOutToDemo: () -> Unit,
    onEnterPortal: (PortalType) -> Unit
) {
    val sem = RoadTwinColors.semantic
    var activeTab by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf(UserRole.CITIZEN) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "RoadTwin-X Access & Portals",
                subtitle = "Role-based portals for authorities, drivers, and citizens",
                icon = Icons.Outlined.Security
            )
            GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${session.role.label} • ${session.portal.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = session.email,
                                style = MaterialTheme.typography.labelSmall,
                                color = sem.textMuted
                            )
                        }
                        if (session.isDemoAccount) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = sem.warningContainer,
                                border = BorderStroke(1.dp, sem.warning.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    "DEMO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sem.warning,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            OutlinedButton(onClick = onSignOutToDemo) {
                                Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sign Out")
                            }
                        }
                    }
                    Text(
                        text = session.localOnlyNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.textMuted
                    )
                }
            }
        }

        // Three Integrated User Portals
        item {
            SectionHeader("Integrated User Portals", "Switch directly into any tailored workspace")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PortalCard(
                    title = PortalType.GOVERNMENT.label,
                    subtitle = PortalType.GOVERNMENT.subtitle,
                    icon = Icons.Outlined.AdminPanelSettings,
                    isActive = session.portal == PortalType.GOVERNMENT,
                    tag = "portal_gov_card",
                    onClick = { onEnterPortal(PortalType.GOVERNMENT) }
                )
                PortalCard(
                    title = PortalType.DRIVER.label,
                    subtitle = PortalType.DRIVER.subtitle,
                    icon = Icons.Outlined.DirectionsCar,
                    isActive = session.portal == PortalType.DRIVER,
                    tag = "portal_driver_card",
                    onClick = { onEnterPortal(PortalType.DRIVER) }
                )
                PortalCard(
                    title = PortalType.CITIZEN.label,
                    subtitle = PortalType.CITIZEN.subtitle,
                    icon = Icons.Outlined.Groups,
                    isActive = session.portal == PortalType.CITIZEN,
                    tag = "portal_citizen_card",
                    onClick = { onEnterPortal(PortalType.CITIZEN) }
                )
            }
        }

        // Clearly Labeled Demo Accounts
        item {
            SectionHeader("Demonstration Accounts", "One-tap role switching (zero registration required)")
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LocalAuthManager.demoAccounts.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { acc ->
                                val selected = session.userId == acc.userId
                                OutlinedButton(
                                    onClick = { onSwitchDemoRole(acc.role) },
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("demo_role_${acc.role.name.lowercase()}")
                                ) {
                                    Text(
                                        text = acc.role.label.replace("Transportation ", "Transport ").replace("Infrastructure ", "Infra "),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Local Sign In / Public Registration Form
        item {
            SectionHeader("Account Sign In / Registration", "Local PBKDF2-SHA256 demo storage", Icons.Outlined.Lock)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TabRow(selectedTabIndex = activeTab) {
                        Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Sign In") })
                        Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Register") })
                    }
                    if (!authError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = sem.criticalContainer,
                            border = BorderStroke(1.dp, sem.critical.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                authError,
                                style = MaterialTheme.typography.bodySmall,
                                color = sem.critical,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (activeTab == 1) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("auth_name_input")
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (min 8 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                    )
                    if (activeTab == 1) {
                        Text(
                            "Public Role (Government/Admin provisioning requires authority verification):",
                            style = MaterialTheme.typography.labelSmall,
                            color = sem.textMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(UserRole.CITIZEN, UserRole.DRIVER).forEach { r ->
                                FilterChip(
                                    selected = regRole == r,
                                    onClick = { regRole = r },
                                    label = { Text(r.label) }
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            if (activeTab == 0) onLogin(email, password)
                            else onRegister(name, email, password, regRole)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("auth_submit_button")
                    ) {
                        Text(if (activeTab == 0) "Sign In" else "Create Public Account")
                    }
                }
            }
        }

        item {
            DecisionSupportBanner(
                "Security Transparency: Demo authentication uses salted PBKDF2-HMAC-SHA256 locally on-device for evaluation. Public registration strictly restricts self-assigned roles to Driver or Citizen. Production deployments require server-side identity & RBAC."
            )
        }
    }
}

@Composable
private fun PortalCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    GlassCard(
        accentBorder = if (isActive) MaterialTheme.colorScheme.primary else null,
        modifier = Modifier
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) MaterialTheme.colorScheme.primary else sem.textMuted,
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
            }
            if (isActive) {
                Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = "Active portal",
                    tint = sem.positive,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
