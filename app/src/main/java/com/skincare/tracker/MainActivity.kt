package com.skincare.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.skincare.tracker.ui.ViewModelFactory
import com.skincare.tracker.ui.nav.SkincareNavHost
import com.skincare.tracker.ui.theme.SkincareTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val container = (application as SkincareTrackerApplication).container
        val viewModelFactory = ViewModelFactory(container.repository)

        setContent {
            SkincareTrackerTheme {
                Surface {
                    SkincareTrackerApp(viewModelFactory)
                }
            }
        }
    }
}

@Composable
fun SkincareTrackerApp(viewModelFactory: ViewModelFactory) {
    SkincareNavHost(viewModelFactory)
}
