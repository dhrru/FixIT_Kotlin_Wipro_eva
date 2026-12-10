package com.fixit.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fixit.app.data.Department
import com.fixit.app.data.Status
import com.fixit.app.ui.*
import com.fixit.app.viewmodel.FixItViewModel

/* ---------------------------- Admin Dashboard ---------------------------- */
@Composable
fun AdminDashboardScreen(
    vm: FixItViewModel,
    onAll: () -> Unit,
    onDepartments: () -> Unit,
    onOpen: (Long) -> Unit,
    onLogout: () -> Unit
) {
    val all by vm.allComplaints.collectAsState()
    val resolved = all.countOf(Status.RESOLVED)
    val inProgress = all.countOf(Status.ACCEPTED) + all.countOf(Status.IN_PROGRESS)
    val rate = if (all.isEmpty()) 0f else resolved.toFloat() / all.size

    Scaffold(
        topBar = { FixItTopBar("Admin Dashboard", actions = { TopBarAction("Switch role", onLogout) }) }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Total", all.size.toString(), Color(0xFF1976D2), Modifier.weight(1f))
                    StatCard("Pending", all.countOf(Status.PENDING).toString(), Status.PENDING.color, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("In progress", inProgress.toString(), Status.IN_PROGRESS.color, Modifier.weight(1f))
                    StatCard("Resolved", resolved.toString(), Status.RESOLVED.color, Modifier.weight(1f))
                }
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Resolution rate: ${(rate * 100).toInt()}%", fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(progress = { rate }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            item {
                SectionTitle("Department-wise complaints")
            }
            items(Department.entries.toList()) { d ->
                val n = all.count { it.department == d }
                val open = all.count { it.department == d && it.status != Status.RESOLVED }
                Row(Modifier.fillMaxWidth()) {
                    Text("${d.emoji} ${d.label}", modifier = Modifier.weight(1f))
                    Text("$n total • $open open", style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onAll, modifier = Modifier.weight(1f)) { Text("All Complaints") }
                    OutlinedButton(onClick = onDepartments, modifier = Modifier.weight(1f)) { Text("Departments") }
                }
            }
            item { SectionTitle("Latest complaints") }
            if (all.isEmpty()) item { EmptyState("No complaints have been reported yet.") }
            items(all.take(5), key = { it.id }) { c -> ComplaintCard(c) { onOpen(c.id) } }
        }
    }
}

/* ----------------------------- All Complaints ----------------------------- */
@Composable
fun AllComplaintsScreen(vm: FixItViewModel, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val all by vm.allComplaints.collectAsState()
    var query by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<Status?>(null) }
    var dept by remember { mutableStateOf<Department?>(null) }

    val shown = all.filter { c ->
        (status == null || c.status == status) &&
            (dept == null || c.department == dept) &&
            (query.isBlank() ||
                c.title.contains(query, true) ||
                c.code.contains(query, true) ||
                c.flat.contains(query, true) ||
                c.tower.contains(query, true) ||
                c.residentName.contains(query, true))
    }

    Scaffold(topBar = { FixItTopBar("All Complaints", onBack) }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            OutlinedTextField(
                query, { query = it },
                label = { Text("Search by ID, title, flat or resident") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            StatusFilterRow(status) { status = it }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = dept == null, onClick = { dept = null }, label = { Text("All depts") })
                Department.entries.forEach { d ->
                    FilterChip(selected = dept == d, onClick = { dept = d }, label = { Text("${d.emoji} ${d.label}") })
                }
            }
            Text(
                "${shown.size} result(s)",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (shown.isEmpty()) item { EmptyState("No complaints match your filters.") }
                items(shown, key = { it.id }) { c -> ComplaintCard(c) { onOpen(c.id) } }
            }
        }
    }
}

/* --------------------------- Department Overview --------------------------- */
@Composable
fun DepartmentOverviewScreen(vm: FixItViewModel, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val all by vm.allComplaints.collectAsState()
    var expanded by remember { mutableStateOf<Department?>(null) }

    Scaffold(topBar = { FixItTopBar("Department Overview", onBack) }) { pad ->
        LazyColumn(
            Modifier.padding(pad).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(Department.entries.toList(), key = { it.name }) { d ->
                val list = all.filter { it.department == d }
                val resolved = list.countOf(Status.RESOLVED)
                val progress = if (list.isEmpty()) 0f else resolved.toFloat() / list.size

                Card(
                    onClick = { expanded = if (expanded == d) null else d },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "${d.emoji} ${d.label}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Total ${list.size}")
                            Text("Pending ${list.countOf(Status.PENDING)}", color = Status.PENDING.color)
                            Text(
                                "Active ${list.countOf(Status.ACCEPTED) + list.countOf(Status.IN_PROGRESS)}",
                                color = Status.IN_PROGRESS.color
                            )
                            Text("Done $resolved", color = Status.RESOLVED.color)
                        }
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        if (expanded == d) {
                            Spacer(Modifier.height(4.dp))
                            if (list.isEmpty()) {
                                Text("No complaints for this department.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    list.forEach { c -> ComplaintCard(c) { onOpen(c.id) } }
                                }
                            }
                        } else {
                            Text("Tap to view complaints", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
