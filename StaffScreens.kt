package com.fixit.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fixit.app.data.Complaint
import com.fixit.app.data.Role
import com.fixit.app.data.Status
import com.fixit.app.ui.*
import com.fixit.app.viewmodel.FixItViewModel

/* ---------------------------- Staff Dashboard ---------------------------- */
@Composable
fun StaffDashboardScreen(vm: FixItViewModel, onOpen: (Long) -> Unit, onLogout: () -> Unit) {
    val session by vm.session.collectAsState()
    val list by vm.staffComplaints.collectAsState()
    var filter by remember { mutableStateOf<Status?>(null) }
    val dept = session.department

    val shown = list
        .filter { filter == null || it.status == filter }
        .sortedWith(
            compareBy<Complaint>(
                { it.status == Status.RESOLVED },
                { -it.priority.ordinal },
                { -it.createdAt }
            )
        )

    Scaffold(
        topBar = {
            FixItTopBar(
                "${dept?.emoji ?: ""} ${dept?.label ?: "Staff"}",
                actions = { TopBarAction("Switch role", onLogout) }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Row(
                Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("Pending", list.countOf(Status.PENDING).toString(), Status.PENDING.color, Modifier.weight(1f))
                StatCard(
                    "Active",
                    (list.countOf(Status.ACCEPTED) + list.countOf(Status.IN_PROGRESS)).toString(),
                    Status.IN_PROGRESS.color, Modifier.weight(1f)
                )
                StatCard("Resolved", list.countOf(Status.RESOLVED).toString(), Status.RESOLVED.color, Modifier.weight(1f))
            }
            StatusFilterRow(filter) { filter = it }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (shown.isEmpty()) item { EmptyState("No complaints assigned to your department.") }
                items(shown, key = { it.id }) { c -> ComplaintCard(c) { onOpen(c.id) } }
            }
        }
    }
}

/* ---------------------------- Complaint Details ---------------------------- */
@Composable
fun ComplaintDetailsScreen(id: Long, vm: FixItViewModel, onBack: () -> Unit) {
    val complaint by remember(id) { vm.complaint(id) }.collectAsState(initial = null)
    val logs by remember(id) { vm.logs(id) }.collectAsState(initial = emptyList())
    val session by vm.session.collectAsState()
    var note by remember { mutableStateOf("") }

    Scaffold(topBar = { FixItTopBar(complaint?.code ?: "Complaint", onBack) }) { pad ->
        val c = complaint
        if (c == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val canAct = session.role == Role.STAFF &&
            session.department == c.department &&
            c.status.next() != null

        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            c.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        StatusChip(c.status)
                    }
                    Spacer(Modifier.height(10.dp))
                    InfoRow("Department", "${c.department.emoji} ${c.department.label}")
                    InfoRow("Location", "Tower ${c.tower}, Flat ${c.flat}")
                    InfoRow("Priority", c.priority.label)
                    InfoRow("Reported by", c.residentName)
                    InfoRow("Reported on", formatTime(c.createdAt))
                    InfoRow("Last update", formatTime(c.updatedAt))
                    Spacer(Modifier.height(8.dp))
                    Text("Description", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(c.description, style = MaterialTheme.typography.bodyMedium)
                    if (c.staffNote.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Staff note", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(c.staffNote, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (canAct) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Update status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            note, { note = it },
                            label = { Text("Note for resident (optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                vm.advance(c, note)
                                note = ""
                            }
                        ) { Text(c.status.actionLabel() ?: "") }
                    }
                }
            }

            SectionTitle("Progress timeline")
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    logs.forEach { log ->
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier.padding(top = 5.dp).size(12.dp).clip(CircleShape)
                                    .background(log.status.color)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(log.status.label, fontWeight = FontWeight.Bold, color = log.status.color)
                                Text(log.note, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    formatTime(log.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
