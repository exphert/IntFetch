package com.intsomnia.intfetch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.intsomnia.intfetch.ui.theme.IntFetchTheme
import com.intsomnia.intfetch.view.FetcherScreen
import com.intsomnia.intfetch.view.SavedScreen
import com.intsomnia.intfetch.view.SettingsScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntFetchTheme(darkTheme = true) {
                IntFetchApp()
            }
        }
    }
}

@Composable
fun IntFetchApp() {
    val destinations = AppDestinations.entries
    val coroutineScope = rememberCoroutineScope()

    // Initialize the pager state with the number of screens we have
    val pagerState = rememberPagerState(
        initialPage = AppDestinations.FETCHER.index,
        pageCount = { destinations.size }
    )

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            destinations.forEach { destination ->
                item(
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label
                        )
                    },
                    label = { Text(destination.label) },
                    selected = pagerState.currentPage == destination.index,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(destination.index)
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            // The main layout wrapper holding our horizontal pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { page ->
                // Render the screen corresponding to the exact active page index
                when (destinations[page]) {
                    AppDestinations.FETCHER -> FetcherScreen()
                    AppDestinations.DOWNLOADED -> SavedScreen()
                    AppDestinations.SETTINGS -> SettingsScreen()
                }
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
    val index: Int // Added index position
) {
    FETCHER("Fetcher", Icons.Default.Download, 0),
    DOWNLOADED("Saved", Icons.Default.VideoLibrary, 1),
    SETTINGS("Settings", Icons.Default.Settings, 2),
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    IntFetchTheme(darkTheme = true) {
        IntFetchApp()
    }
}
