package com.example.ia4_1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*
import com.example.ia4_1.ui.theme.Ia4_1Theme

class MainActivity : ComponentActivity(), LifecycleObserver {
    private val viewModel by viewModels<LifeTrackerViewModel>()
    private var showSnackbars by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(this)
        viewModel.addEvent("onCreate")
        setContent {
            LifeTrackerApp(viewModel, showSnackbars) { showSnackbars = it }
        }
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    fun onStarted() = viewModel.addEvent("onStart")

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun onResumed() = viewModel.addEvent("onResume")

    @OnLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    fun onPaused() = viewModel.addEvent("onPause")

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun onStopped() = viewModel.addEvent("onStop")

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun onDestroyed() = viewModel.addEvent("onDestroy")
}

data class LifeCycleEvent(
    val event: String,
    val timestamp: String,
    val color: Color
)

class LifeTrackerViewModel : ViewModel() {
    private val _logs = MutableStateFlow<List<LifeCycleEvent>>(emptyList())
    val logs = _logs.asStateFlow()

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun addEvent(event: String) {
        val color = when (event) {
            "onCreate" -> Color(0xFF81C784)
            "onStart" -> Color(0xFF64B5F6)
            "onResume" -> Color(0xFFFFF176)
            "onPause" -> Color(0xFFFFB74D)
            "onStop" -> Color(0xFFE57373)
            "onDestroy" -> Color(0xFFBA68C8)
            else -> Color.Gray
        }
        val log = LifeCycleEvent(event, timeFormat.format(Date()), color)
        _logs.value = listOf(log) + _logs.value
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeTrackerApp(viewModel: LifeTrackerViewModel, showSnackbars: Boolean, onToggleSnackbar: (Boolean) -> Unit) {
    val logs by viewModel.logs.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(logs) {
        if (logs.isNotEmpty() && showSnackbars) {
            snackbarHostState.showSnackbar("Lifecycle: ${logs.first().event}")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lifecycle-Aware Activity Logger") },
                actions = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Snackbars", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = showSnackbars, onCheckedChange = { onToggleSnackbar(it) })
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF0F0F0))
        ) {
            Text(
                text = if (logs.isNotEmpty()) "current state: ${logs.first().event}" else "no events yet",
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp),
                fontWeight = FontWeight.Bold
            )

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(logs) { log ->
                    LifeCycleEventItem(log)
                }
            }
        }
    }
}

@Composable
fun LifeCycleEventItem(log: LifeCycleEvent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .background(log.color.copy(alpha = 0.15f)),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = log.event,
            fontWeight = FontWeight.Bold,
            color = log.color,
            modifier = Modifier.padding(8.dp)
        )
        Text(
            text = log.timestamp,
            modifier = Modifier.padding(8.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
}