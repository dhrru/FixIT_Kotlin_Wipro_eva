package com.fixit.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role as UiRole
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fixit.app.data.Department
import com.fixit.app.data.Role
import com.fixit.app.viewmodel.FixItViewModel

@Composable
fun WelcomeScreen(vm: FixItViewModel, onEnter: (Role) -> Unit) {
    val session by vm.session.collectAsState()
    var dialog by remember { mutableStateOf<Role?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(32.dp))
        Text("🛠️", fontSize = 56.sp)
        Text(
            "FixIt",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Apartment Maintenance & Issue Management",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(12.dp))
        Text("Continue as", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        RoleCard("🏠", "Resident", "Report issues and track their progress") { dialog = Role.RESIDENT }
        RoleCard("👷", "Department Staff", "Accept, update and resolve assigned complaints") { dialog = Role.STAFF }
        RoleCard("📊", "Admin", "Monitor all complaints and departments") {
            vm.loginAdmin()
            onEnter(Role.ADMIN)
        }
    }

    when (dialog) {
        Role.RESIDENT -> ResidentDialog(
            initialName = session.name,
            initialTower = session.tower,
            initialFlat = session.flat,
            onDismiss = { dialog = null },
            onConfirm = { n, t, f ->
                vm.loginResident(n, t, f)
                dialog = null
                onEnter(Role.RESIDENT)
            }
        )
        Role.STAFF -> StaffDialog(
            onDismiss = { dialog = null },
            onConfirm = { d ->
                vm.loginStaff(d)
                dialog = null
                onEnter(Role.STAFF)
            }
        )
        else -> Unit
    }
}

@Composable
private fun RoleCard(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(3.dp)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 34.sp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ResidentDialog(
    initialName: String,
    initialTower: String,
    initialFlat: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var tower by remember { mutableStateOf(initialTower) }
    var flat by remember { mutableStateOf(initialFlat) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Resident details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Your name") }, singleLine = true)
                OutlinedTextField(tower, { tower = it }, label = { Text("Tower (e.g. B)") }, singleLine = true)
                OutlinedTextField(flat, { flat = it }, label = { Text("Flat number (e.g. 204)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && tower.isNotBlank() && flat.isNotBlank(),
                onClick = { onConfirm(name, tower, flat) }
            ) { Text("Continue") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun StaffDialog(onDismiss: () -> Unit, onConfirm: (Department) -> Unit) {
    var selected by remember { mutableStateOf(Department.PLUMBING) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select your department") },
        text = {
            Column {
                Department.entries.forEach { d ->
                    Row(
                        Modifier.fillMaxWidth()
                            .selectable(selected = selected == d, role = UiRole.RadioButton) { selected = d }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected == d, onClick = null)
                        Spacer(Modifier.width(10.dp))
                        Text("${d.emoji}  ${d.label}")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(selected) }) { Text("Continue") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
