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

class Notes : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var repository: NoteRepository
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notes)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        recyclerView = findViewById(R.id.recyclerView)
        repository = NoteRepository(this)

        recyclerView.layoutManager = GridLayoutManager(this, 2)

        adapter = NoteAdapter(emptyList())
        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadNotesFromDatabase()
    }

    private fun loadNotesFromDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            val noteList = repository.getAndDecryptAllNotes()

            withContext(Dispatchers.Main) {
                adapter.updateList(noteList)
            }
        }
    }

    fun addNote(view: View) {
        val intent = Intent(this, AddNoteActivity::class.java)
        startActivity(intent)
    }

    fun accountDetails(view: View) {
        val popupMenu = androidx.appcompat.widget.PopupMenu(this, view)

        popupMenu.menuInflater.inflate(
            R.menu.menu_account,
            popupMenu.menu
        )

        popupMenu.setOnMenuItemClickListener { item ->

            when (item.itemId) {

                R.id.menu_logout -> {
                    Toast.makeText(
                        this,
                        "Secure logout completed.",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(Intent(this, WelcomePage::class.java))
                    finish()
                    true
                }

                R.id.menu_reset_vault -> {
                    showResetDialog()
                    true
                }

                R.id.menu_secret_notes -> {
                    val executor =
                        androidx.core.content.ContextCompat.getMainExecutor(this)

                    val biometricPrompt =
                        androidx.biometric.BiometricPrompt(
                            this,
                            executor,
                            object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {

                                override fun onAuthenticationSucceeded(
                                    result: androidx.biometric.BiometricPrompt.AuthenticationResult
                                ) {
                                    super.onAuthenticationSucceeded(result)

                                    startActivity(
                                        Intent(
                                            this@Notes,
                                            SecretNotesActivity::class.java
                                        )
                                    )
                                }
                            }
                        )

                    val promptInfo =
                        androidx.biometric.BiometricPrompt.PromptInfo.Builder()
                            .setTitle("Access Secret Vault")
                            .setNegativeButtonText("Cancel")
                            .setAllowedAuthenticators(
                                androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
                            )
                            .build()

                    biometricPrompt.authenticate(promptInfo)
                    true
                }

                else -> false
            }
        }

        popupMenu.show()
    }

    private fun showResetDialog() {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)

        builder.setTitle("Reset Vault")
        builder.setMessage("All secret notes will be deleted. Are you sure?")

        builder.setPositiveButton("Yes") { _, _ ->
            getSharedPreferences(
                "secure_vault_prefs",
                MODE_PRIVATE
            ).edit().clear().apply()

            CoroutineScope(Dispatchers.IO).launch {
                AppDatabase
                    .getDatabase(this@Notes)
                    .clearAllTables()

                withContext(Dispatchers.Main) {
                    val intent = Intent(
                        this@Notes,
                        RegisterPage::class.java
                    )

                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                    finish()
                }
            }
        }

        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }

    fun editNote(view: View) {
        val itemView = view.rootView.findViewById<View>(R.id.item_root)
        val position = recyclerView.getChildAdapterPosition(itemView)
        if (position != RecyclerView.NO_POSITION) {
            CoroutineScope(Dispatchers.IO).launch {
                val currentNote =
                    repository.getAndDecryptAllNotes()[position]

                withContext(Dispatchers.Main) {
                    val intent =
                        Intent(
                            this@Notes,
                            AddNoteActivity::class.java
                        )

                    intent.putExtra("NOTE_ID", currentNote.id)
                    intent.putExtra("NOTE_TITLE", currentNote.title)
                    intent.putExtra("NOTE_CONTENT", currentNote.content)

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
                    repository.getAndDecryptAllNotes()[position]

                withContext(Dispatchers.Main) {
                    val builder =
                        androidx.appcompat.app.AlertDialog.Builder(this@Notes)

                    builder.setTitle("Delete Note")

                    builder.setPositiveButton("Yes") { _, _ ->
                        CoroutineScope(Dispatchers.IO).launch {
                            AppDatabase
                                .getDatabase(this@Notes)
                                .noteDao()
                                .deleteNote(currentNote)

                            withContext(Dispatchers.Main) {
                                loadNotesFromDatabase()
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