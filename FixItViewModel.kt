package com.fixit.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fixit.app.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class Session(
    val role: Role? = null,
    val name: String = "",
    val tower: String = "",
    val flat: String = "",
    val department: Department? = null
)

class FixItViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ComplaintRepository(AppDatabase.get(app).dao())
    private val prefs = app.getSharedPreferences("fixit_session", Context.MODE_PRIVATE)

    private val _session = MutableStateFlow(loadSession())
    val session: StateFlow<Session> = _session.asStateFlow()

    val allComplaints: StateFlow<List<Complaint>> =
        repo.complaints.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Complaints raised by the logged-in resident (same name or same flat). */
    val myComplaints: StateFlow<List<Complaint>> =
        combine(allComplaints, _session) { list, s ->
            list.filter {
                it.residentName.equals(s.name, ignoreCase = true) ||
                    (it.tower.equals(s.tower, ignoreCase = true) &&
                        it.flat.equals(s.flat, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Complaints assigned to the logged-in staff member's department. */
    val staffComplaints: StateFlow<List<Complaint>> =
        combine(allComplaints, _session) { list, s ->
            list.filter { it.department == s.department }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ---------- session ----------
    private fun loadSession(): Session {
        val role = prefs.getString("role", null)?.let { runCatching { Role.valueOf(it) }.getOrNull() }
        val dept = prefs.getString("dept", null)?.let { runCatching { Department.valueOf(it) }.getOrNull() }
        return Session(
            role = role,
            name = prefs.getString("name", "") ?: "",
            tower = prefs.getString("tower", "") ?: "",
            flat = prefs.getString("flat", "") ?: "",
            department = dept
        )
    }

    private fun save(s: Session) {
        _session.value = s
        prefs.edit()
            .putString("role", s.role?.name)
            .putString("name", s.name)
            .putString("tower", s.tower)
            .putString("flat", s.flat)
            .putString("dept", s.department?.name)
            .apply()
    }

    fun loginResident(name: String, tower: String, flat: String) =
        save(Session(Role.RESIDENT, name.trim(), tower.trim(), flat.trim(), null))

    fun loginStaff(department: Department) =
        save(Session(Role.STAFF, "${department.label} Team", "", "", department))

    fun loginAdmin() = save(Session(Role.ADMIN, "Administrator"))

    /** Clears the role but remembers resident details for convenience. */
    fun logout() = save(_session.value.copy(role = null, department = null))

    // ---------- complaints ----------
    fun complaint(id: Long) = repo.complaint(id)
    fun logs(id: Long) = repo.logs(id)

    fun submitComplaint(
        title: String,
        chosenDepartment: Department?,
        tower: String,
        flat: String,
        description: String,
        priority: Priority,
        onDone: (code: String, department: Department) -> Unit
    ) {
        viewModelScope.launch {
            val dept = chosenDepartment ?: Department.detect("$title $description")
            val id = repo.create(
                Complaint(
                    title = title,
                    department = dept,
                    tower = tower,
                    flat = flat,
                    description = description,
                    priority = priority,
                    residentName = _session.value.name
                )
            )
            onDone(Complaint.codeFor(id), dept)
        }
    }

    /** Moves a complaint to the next workflow status (Pending → Accepted → In Progress → Resolved). */
    fun advance(complaint: Complaint, note: String) {
        val next = complaint.status.next() ?: return
        viewModelScope.launch { repo.updateStatus(complaint, next, note.trim()) }
    }
}
