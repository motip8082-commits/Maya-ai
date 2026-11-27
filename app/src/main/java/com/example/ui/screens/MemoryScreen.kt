package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.ChatMessageDoc
import com.example.domain.model.MemoryDoc
import com.example.domain.model.UiState
import com.example.ui.components.MayaGlassCard
import com.example.ui.theme.MayaAmberWarn
import com.example.ui.theme.MayaCardElevated
import com.example.ui.theme.MayaElectricBlue
import com.example.ui.theme.MayaErrorRed
import com.example.ui.theme.MayaNavyDeep
import com.example.ui.theme.MayaTextPrimary
import com.example.ui.theme.MayaTextSecondary
import com.example.ui.theme.MayaVioletGlow

@Composable
fun MemoryScreen(
    memoriesState: UiState<List<MemoryDoc>>,
    messagesState: UiState<List<ChatMessageDoc>>,
    onBack: () -> Unit,
    onAddMemory: (String, String, String, Boolean) -> Unit,
    onUpdateMemory: (MemoryDoc, String, String, String, Boolean) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onClearAllMemories: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingMemory by remember { mutableStateOf<MemoryDoc?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val filters = listOf(
        "all" to "Saved Info",
        "history" to "Chat History",
        "favourite" to "Favourites",
        "personal" to "Personal",
        "preference" to "Learning",
        "journal" to "Journal"
    )

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MayaTextPrimary)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Maya Memory", style = MaterialTheme.typography.headlineSmall, color = MayaTextPrimary)
                }

                IconButton(
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_memory_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear Memory", tint = MayaErrorRed)
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Search memories, notes & replies...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                filters.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (selectedFilter == "history") {
                val messages = (messagesState as? UiState.Success)?.data.orEmpty()
                    .filter { searchQuery.isBlank() || it.text.contains(searchQuery, ignoreCase = true) }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    if (messages.isEmpty()) {
                        item {
                            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text("No conversation history found.", color = MayaTextSecondary)
                            }
                        }
                    } else {
                        items(messages.reversed(), key = { it.id.ifBlank { it.hashCode().toString() } }) { msg ->
                            MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text("${msg.sender.uppercase()} • ${msg.characterId}", style = MaterialTheme.typography.labelSmall, color = MayaElectricBlue)
                                Spacer(Modifier.height(4.dp))
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = MayaTextPrimary)
                            }
                        }
                    }
                }
            } else {
                when (memoriesState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            CircularProgressIndicator(color = MayaElectricBlue, modifier = Modifier.align(Alignment.Center))
                        }
                    }
                    is UiState.Error -> {
                        MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(memoriesState.message, color = MayaErrorRed)
                        }
                    }
                    is UiState.Success -> {
                        val filtered = memoriesState.data.filter { mem ->
                            val matchesFilter = when (selectedFilter) {
                                "all" -> true
                                "favourite" -> mem.favourite || mem.category == "favourite"
                                else -> mem.category == selectedFilter
                            }
                            val matchesQuery = searchQuery.isBlank() ||
                                mem.title.contains(searchQuery, ignoreCase = true) ||
                                mem.content.contains(searchQuery, ignoreCase = true)
                            matchesFilter && matchesQuery
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (filtered.isEmpty()) {
                                item {
                                    MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "No memories in this section yet. Tap + to save personal details, learning preferences, or notes!",
                                            color = MayaTextSecondary
                                        )
                                    }
                                }
                            } else {
                                items(filtered, key = { it.id }) { mem ->
                                    MayaGlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(mem.title, style = MaterialTheme.typography.titleSmall, color = MayaTextPrimary)
                                                Text(mem.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MayaVioletGlow)
                                            }
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        onUpdateMemory(mem, mem.title, mem.content, mem.category, !mem.favourite)
                                                    },
                                                    modifier = Modifier.size(40.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (mem.favourite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                                        contentDescription = "Toggle favourite",
                                                        tint = if (mem.favourite) MayaAmberWarn else MayaTextSecondary
                                                    )
                                                }
                                                IconButton(onClick = { editingMemory = mem }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit memory", tint = MayaElectricBlue)
                                                }
                                                IconButton(onClick = { onDeleteMemory(mem.id) }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Delete memory", tint = MayaErrorRed)
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(mem.content, style = MaterialTheme.typography.bodyMedium, color = MayaTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MayaElectricBlue,
            contentColor = MayaNavyDeep,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_memory_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add memory")
        }
    }

    if (showAddDialog || editingMemory != null) {
        val current = editingMemory
        var title by remember(current) { mutableStateOf(current?.title ?: "") }
        var content by remember(current) { mutableStateOf(current?.content ?: "") }
        var category by remember(current) { mutableStateOf(current?.category ?: "personal") }
        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                editingMemory = null
            },
            containerColor = MayaCardElevated,
            titleContentColor = MayaTextPrimary,
            textContentColor = MayaTextSecondary,
            title = { Text(if (current == null) "Save New Memory" else "Edit Memory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Details") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("personal", "preference", "fact", "note", "journal").forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            if (current == null) {
                                onAddMemory(title, content, category, false)
                            } else {
                                onUpdateMemory(current, title, content, category, current.favourite)
                            }
                            showAddDialog = false
                            editingMemory = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaElectricBlue, contentColor = MayaNavyDeep)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; editingMemory = null }) { Text("Cancel") }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = MayaCardElevated,
            titleContentColor = MayaTextPrimary,
            textContentColor = MayaTextSecondary,
            title = { Text("Clear All Memories?") },
            text = { Text("This will delete all saved personal details, notes, and favourites from local and cloud memory.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllMemories()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaErrorRed, contentColor = Color.White)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
