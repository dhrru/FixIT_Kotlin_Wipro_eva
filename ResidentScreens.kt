package com.fixit.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fixit.app.data.Department
import com.fixit.app.data.Priority
import com.fixit.app.data.Status
import com.fixit.app.ui.*
import com.fixit.app.viewmodel.FixItViewModel

/* ------------------------- Resident Dashboard ------------------------- */
@Composable
fun ResidentDashboardScreen(
    vm: FixItViewModel,
    onReport: () -> Unit,
    onMyComplaints: () -> Unit,
    onOpen: (Long) -> Unit,
    onLogout: () -> Unit
) {
    val session by vm.session.collectAsState()
    val mine by vm.myComplaints.collectAsState()
    val open = mine.count { it.status != Status.RESOLVED }

    Scaffold(
        topBar = {
            FixItTopBar("Hello, ${session.name}", actions = { TopBarAction("Switch role", onLogout) })
        }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Tower ${session.tower}, Flat ${session.flat}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Total", mine.size.toString(), Color(0xFF1976D2), Modifier.weight(1f))
                    StatCard("Open", open.toString(), Color(0xFFF57C00), Modifier.weight(1f))
                    StatCard("Resolved", mine.countOf(Status.RESOLVED).toString(), Color(0xFF2E7D32), Modifier.weight(1f))
                }
            }
            item {
                Button(onClick = onReport, modifier = Modifier.fillMaxWidth()) { Text("➕  Report an Issue") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onMyComplaints, modifier = Modifier.fillMaxWidth()) { Text("📋  My Complaints") }
            }
            item { SectionTitle("Recent complaints") }
            if (mine.isEmpty()) {
                item { EmptyState("No complaints yet. Tap “Report an Issue” to raise one.") }
            } else {
                items(mine.take(3), key = { it.id }) { c -> ComplaintCard(c) { onOpen(c.id) } }
            }
        }
    }
}

/* ---------------------------- Report an Issue ---------------------------- */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportIssueScreen(vm: FixItViewModel, onBack: () -> Unit) {
    val session by vm.session.collectAsState()
    var title by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf<Department?>(null) } // null = auto-detect
    var tower by remember { mutableStateOf(session.tower) }
    var flat by remember { mutableStateOf(session.flat) }
    var desc by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var submittedInfo by remember { mutableStateOf<String?>(null) }

    val routedTo = dept ?: Department.detect("$title $desc")
    val valid = title.isNotBlank() && tower.isNotBlank() && flat.isNotBlank() && desc.isNotBlank()

    Scaffold(topBar = { FixItTopBar("Report an Issue", onBack) }) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                title, { title = it }, label = { Text("Title") },
                placeholder = { Text("e.g. Water leakage in bathroom") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )

            SectionTitle("Category")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = dept == null, onClick = { dept = null },
                    label = { Text("✨ Auto-detect") }
                )
                Department.entries.forEach { d ->
                    FilterChip(
                        selected = dept == d, onClick = { dept = d },
                        label = { Text("${d.emoji} ${d.label}") }
                    )
                }
            }
            Text(
                "Will be sent to: ${routedTo.emoji} ${routedTo.label}" +
                    if (dept == null) "  (auto)" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    tower, { tower = it }, label = { Text("Tower") },
                    singleLine = true, modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    flat, { flat = it }, label = { Text("Flat No.") },
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                desc, { desc = it }, label = { Text("Description") },
                minLines = 4, modifier = Modifier.fillMaxWidth()
            )

            SectionTitle("Priority")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Priority.entries.forEach { p ->
                    FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.label) })
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                enabled = valid,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    vm.submitComplaint(
                        title.trim(), dept, tower.trim(), flat.trim(), desc.trim(), priority
                    ) { code, assigned ->
                        submittedInfo = "Complaint ID: $code\nAssigned to: ${assigned.emoji} ${assigned.label}"
                    }
                }
            ) { Text("Submit Complaint") }
        }
    }

    submittedInfo?.let { info ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("✅ Complaint submitted") },
            text = { Text(info) },
            confirmButton = { TextButton(onClick = onBack) { Text("Done") } }
        )
    }
}

/* ----------------------------- My Complaints ----------------------------- */
@Composable
fun MyComplaintsScreen(vm: FixItViewModel, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val mine by vm.myComplaints.collectAsState()
    var filter by remember { mutableStateOf<Status?>(null) }
    val shown = mine.filter { filter == null || it.status == filter }

    Scaffold(topBar = { FixItTopBar("My Complaints", onBack) }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Spacer(Modifier.height(8.dp))
            StatusFilterRow(filter) { filter = it }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (shown.isEmpty()) item { EmptyState("No complaints found.") }
                items(shown, key = { it.id }) { c -> ComplaintCard(c) { onOpen(c.id) } }
            }
        }
    }
}
