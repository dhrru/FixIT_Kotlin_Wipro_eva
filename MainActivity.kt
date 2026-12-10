package com.fixit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fixit.app.data.Role
import com.fixit.app.ui.screens.*
import com.fixit.app.ui.theme.FixItTheme
import com.fixit.app.viewmodel.FixItViewModel

class MainActivity : ComponentActivity() {
    private val vm: FixItViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FixItTheme {
                Surface(Modifier.fillMaxSize()) { FixItNav(vm) }
            }
        }
    }
}

@Composable
fun FixItNav(vm: FixItViewModel) {
    val nav = rememberNavController()
    val start = remember {
        when (vm.session.value.role) {
            Role.RESIDENT -> "resident"
            Role.STAFF -> "staff"
            Role.ADMIN -> "admin"
            null -> "welcome"
        }
    }

    fun logout() {
        vm.logout()
        nav.navigate("welcome") { popUpTo(nav.graph.id) { inclusive = true } }
    }
    val open: (Long) -> Unit = { id -> nav.navigate("details/$id") }
    val back: () -> Unit = { nav.popBackStack() }

    NavHost(navController = nav, startDestination = start) {
        composable("welcome") {
            WelcomeScreen(vm) { role ->
                val route = when (role) {
                    Role.RESIDENT -> "resident"
                    Role.STAFF -> "staff"
                    Role.ADMIN -> "admin"
                }
                nav.navigate(route) { popUpTo("welcome") { inclusive = true } }
            }
        }
        // Resident
        composable("resident") {
            ResidentDashboardScreen(
                vm,
                onReport = { nav.navigate("report") },
                onMyComplaints = { nav.navigate("myComplaints") },
                onOpen = open,
                onLogout = ::logout
            )
        }
        composable("report") { ReportIssueScreen(vm, back) }
        composable("myComplaints") { MyComplaintsScreen(vm, back, open) }
        // Staff
        composable("staff") { StaffDashboardScreen(vm, open, ::logout) }
        composable(
            "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            ComplaintDetailsScreen(entry.arguments!!.getLong("id"), vm, back)
        }
        // Admin
        composable("admin") {
            AdminDashboardScreen(
                vm,
                onAll = { nav.navigate("allComplaints") },
                onDepartments = { nav.navigate("departments") },
                onOpen = open,
                onLogout = ::logout
            )
        }
        composable("allComplaints") { AllComplaintsScreen(vm, back, open) }
        composable("departments") { DepartmentOverviewScreen(vm, back, open) }
    }
}
