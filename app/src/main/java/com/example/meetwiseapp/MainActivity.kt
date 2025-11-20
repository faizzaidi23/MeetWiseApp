package com.example.meetwiseapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.meetwiseapp.ui.screens.*
import com.example.meetwiseapp.ui.theme.*
import com.example.meetwiseapp.viewmodel.MeetingViewModel
import com.example.meetwiseapp.viewmodel.NoteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MeetWiseAppTheme {
                MeetWiseApp()
            }
        }
    }
}

@Composable
fun MeetWiseApp() {
    val navController = rememberNavController()
    val meetingViewModel: MeetingViewModel = viewModel()
    val noteViewModel: NoteViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Hide bottom bar on detail screen
    val showBottomBar = currentRoute != "meeting_detail/{meetingId}"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = LightBackground,
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "meetings",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("meetings") {
                MeetingsPage(
                    viewModel = meetingViewModel,
                    onMeetingClick = { meetingId ->
                        navController.navigate("meeting_detail/$meetingId")
                    }
                )
            }
            composable("notes") {
                NotesPage(viewModel = noteViewModel)
            }
            composable("voice_notes") {
                VoiceNotesPage()
            }
            composable("meeting_detail/{meetingId}") { backStackEntry ->
                val meetingId = backStackEntry.arguments?.getString("meetingId")?.toLongOrNull()
                if (meetingId != null) {
                    MeetingDetailPage(
                        meetingId = meetingId,
                        viewModel = meetingViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem("Meetings", "meetings", Icons.Default.MeetingRoom, PrimaryBlue, MeetingCardBg),
        BottomNavItem("Notes", "notes", Icons.Default.NoteAlt, NotesIconColor, NotesCardBg),
        BottomNavItem("Voice Notes", "voice_notes", Icons.Default.Mic, VoiceIconColor, VoiceCardBg)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier.shadow(8.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                icon = {
                    Surface(
                        modifier = Modifier.padding(4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) item.backgroundColor else Color.Transparent
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = item.title,
                            modifier = Modifier.padding(8.dp),
                            tint = if (selected) item.color else TextSecondary
                        )
                    }
                },
                label = {
                    Text(
                        item.title,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 11.sp,
                        color = if (selected) item.color else TextSecondary
                    )
                },
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = item.color,
                    selectedTextColor = item.color,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

data class BottomNavItem(
    val title: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
    val backgroundColor: Color
)
