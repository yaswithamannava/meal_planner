package com.example.nutritionlogger

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nutritionlogger.ui.theme.MyApplicationTheme
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class NotesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if user is authenticated
        val currentUser = Firebase.auth.currentUser
        if (currentUser == null) {
            // User not logged in, redirect to AuthActivity
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NotesScreen()
                }
            }
        }
    }
}

@Composable
fun NotesScreen() {
    val currentUser = Firebase.auth.currentUser
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar with user info and navigation
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "📝 Notes",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = currentUser?.email ?: "Unknown User",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Back to Meal Planner button (logout handled there)
                TextButton(
                    onClick = {
                        val intent = Intent(context, MealPlannerActivity::class.java)
                        context.startActivity(intent)
                        (context as ComponentActivity).finish()
                    }
                ) {
                    Text("← Back to Meal Planner")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Notes functionality
        NotesPage()
    }
}

// A note data class that stores id + text + user isolation
data class NoteItem(
    val id: String,
    val text: String,
    val uid: String = ""
)

@Composable
fun NotesPage() {
    val db = FirebaseFirestore.getInstance()
    val currentUser = Firebase.auth.currentUser
    val userUid = currentUser?.uid ?: ""

    var notesList by remember { mutableStateOf(listOf<NoteItem>()) }
    var noteText by remember { mutableStateOf("") }
    var editingNoteId by remember { mutableStateOf<String?>(null) } // null = adding new
    var showDeleteDialog by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<NoteItem?>(null) }

    // Load notes from Firebase - ONLY for current user
    LaunchedEffect(userUid) {
        if (userUid.isNotEmpty()) {
            db.collection("notes")
                .whereEqualTo("uid", userUid) // 🔒 User isolation
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        notesList = snapshot.documents.map {
                            NoteItem(
                                id = it.id,
                                text = it.getString("text") ?: "",
                                uid = it.getString("uid") ?: ""
                            )
                        }
                    }
                }
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = if (editingNoteId != null) {
                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            } else {
                CardDefaults.cardColors()
            }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (editingNoteId == null) "✍️ Add New Note" else "✏️ Editing Note",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (editingNoteId != null) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                )

                if (editingNoteId != null) {
                    Text(
                        text = "Make your changes below and click 'Update Note'",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(if (editingNoteId == null) "Enter a new note" else "Edit your note")
                    },
                    placeholder = {
                        Text(if (editingNoteId == null) "What's on your mind?" else "Update your note...")
                    },
                    minLines = 3,
                    maxLines = 5
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (noteText.isNotEmpty()) {

                        if (editingNoteId == null) {
                            // Add new note with user isolation
                            val noteMap = hashMapOf(
                                "text" to noteText,
                                "uid" to userUid, // 🔒 Associate with current user
                                "timestamp" to System.currentTimeMillis()
                            )

                            db.collection("notes")
                                .add(noteMap)
                                .addOnSuccessListener {
                                    println("✔ Note saved successfully")
                                }
                                .addOnFailureListener { e ->
                                    println("❌ FAILED to save note: ${e.message}")
                                }

                        } else {
                            // Update existing note - security check
                            val noteToUpdate = notesList.find { it.id == editingNoteId }
                            if (noteToUpdate?.uid == userUid) { // 🔒 Verify ownership
                                db.collection("notes")
                                    .document(editingNoteId!!)
                                    .update(
                                        mapOf(
                                            "text" to noteText,
                                            "lastUpdated" to System.currentTimeMillis()
                                        )
                                    )
                                    .addOnSuccessListener {
                                        println("✔ Note updated successfully")
                                    }
                                    .addOnFailureListener { e ->
                                        println("❌ FAILED to update note: ${e.message}")
                                    }
                            }
                        }

                        noteText = ""
                        editingNoteId = null
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (editingNoteId == null) "Save Note" else "Update Note")
            }

            if (editingNoteId != null) {
                OutlinedButton(
                    onClick = {
                        noteText = ""
                        editingNoteId = null
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Your Notes:", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${notesList.size} ${if (notesList.size == 1) "note" else "notes"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (notesList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📝",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No notes yet",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Create your first note above!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notesList) { note ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(2.dp),
                        colors = if (editingNoteId == note.id) {
                            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        } else {
                            CardDefaults.cardColors()
                        }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {

                            Text(
                                text = note.text,
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Edit Button
                                OutlinedButton(
                                    onClick = {
                                        // 🔒 Verify ownership before editing
                                        if (note.uid == userUid) {
                                            editingNoteId = note.id
                                            noteText = note.text
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Edit")
                                }

                                // Delete Button
                                Button(
                                    onClick = {
                                        // 🔒 Verify ownership before showing delete dialog
                                        if (note.uid == userUid) {
                                            noteToDelete = note
                                            showDeleteDialog = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("🗑️ Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && noteToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                noteToDelete = null
            },
            title = {
                Text(
                    text = "🗑️ Delete Note",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    Text("Are you sure you want to delete this note?")
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = noteToDelete?.text ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                            maxLines = 3
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "This action cannot be undone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        noteToDelete?.let { note ->
                            db.collection("notes")
                                .document(note.id)
                                .delete()
                                .addOnSuccessListener {
                                    println("✔ Note deleted successfully")
                                }
                                .addOnFailureListener { e ->
                                    println("❌ FAILED to delete note: ${e.message}")
                                }
                        }
                        showDeleteDialog = false
                        noteToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDeleteDialog = false
                        noteToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}