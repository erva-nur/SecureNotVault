package com.ervanurtemel.securenotvault

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SecretNotesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var repository: NoteRepository
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_secret_notes)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        recyclerView = findViewById(R.id.recyclerViewSecret)
        repository = NoteRepository(this)

        recyclerView.layoutManager = GridLayoutManager(this, 2)

        adapter = NoteAdapter(emptyList())
        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadSecretNotesFromDatabase()
    }

    private fun loadSecretNotesFromDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            val secretNotes = repository.getAndDecryptSecretNotes()

            withContext(Dispatchers.Main) {
                adapter.updateList(secretNotes)
            }
        }
    }

    fun addSecretNote(view: View) {
        Toast.makeText(
            this,
            "Opening secret note creation page...",
            Toast.LENGTH_SHORT
        ).show()

        val intent = Intent(
            this,
            AddNoteActivity::class.java
        )

        intent.putExtra("IS_SECRET_NOTE", true)
        startActivity(intent)
    }

    fun editNote(view: View) {
        val itemView = view.rootView.findViewById<View>(R.id.item_root)
        val position = recyclerView.getChildAdapterPosition(itemView)

        if (position != RecyclerView.NO_POSITION) {
            CoroutineScope(Dispatchers.IO).launch {
                val currentNote =
                    repository.getAndDecryptSecretNotes()[position]

                withContext(Dispatchers.Main) {
                    val intent = Intent(
                        this@SecretNotesActivity,
                        AddNoteActivity::class.java
                    )

                    intent.putExtra("NOTE_ID", currentNote.id)
                    intent.putExtra("NOTE_TITLE", currentNote.title)
                    intent.putExtra("NOTE_CONTENT", currentNote.content)
                    intent.putExtra("IS_SECRET_NOTE", true)

                    startActivity(intent)
                }
            }
        }
    }

    fun deleteNote(view: View) {
        val itemView = view.rootView.findViewById<View>(R.id.item_root)
        val position = recyclerView.getChildAdapterPosition(itemView)

        if (position != RecyclerView.NO_POSITION) {
            CoroutineScope(Dispatchers.IO).launch {
                val currentNote =
                    repository.getAndDecryptSecretNotes()[position]

                withContext(Dispatchers.Main) {
                    val builder =
                        androidx.appcompat.app.AlertDialog.Builder(this@SecretNotesActivity)

                    builder.setTitle("Delete Secret Note")
                    builder.setMessage("Are you sure you want to permanently delete this note?")

                    builder.setPositiveButton("Yes") { _, _ ->
                        CoroutineScope(Dispatchers.IO).launch {
                            AppDatabase
                                .getDatabase(this@SecretNotesActivity)
                                .noteDao()
                                .deleteNote(currentNote)

                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    this@SecretNotesActivity,
                                    "Secret note deleted successfully.",
                                    Toast.LENGTH_SHORT
                                ).show()

                                loadSecretNotesFromDatabase()
                            }
                        }
                    }

                    builder.setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }

                    builder.show()
                }
            }
        }
    }
}