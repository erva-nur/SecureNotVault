package com.ervanurtemel.securenotvault

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddNoteActivity : AppCompatActivity() {

    private lateinit var header: EditText
    private lateinit var entered_note: EditText
    private lateinit var repository: NoteRepository

    private var isEditMode = false
    private var noteId = -1
    private var isSecretNote = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_note)

        header = findViewById(R.id.note_title_input)
        entered_note = findViewById(R.id.note_content_input)

        repository = NoteRepository(this)

        noteId = intent.getIntExtra("NOTE_ID", -1)
        val noteTitle = intent.getStringExtra("NOTE_TITLE")
        val noteContent = intent.getStringExtra("NOTE_CONTENT")
        isSecretNote = intent.getBooleanExtra("IS_SECRET_NOTE", false)

        if (noteId != -1) {
            isEditMode = true
            header.setText(noteTitle)
            entered_note.setText(noteContent)
        }
    }

    fun saveEnteredNote(view: View) {

        val title = header.text.toString().trim()
        val content = entered_note.text.toString().trim()

        if (title.isNotEmpty() && content.isNotEmpty()) {

            val currentDate =
                SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

            CoroutineScope(Dispatchers.IO).launch {

                try {

                    val encryptedTitle = CryptoHelper.encrypt(title)
                    val encryptedContent = CryptoHelper.encrypt(content)

                    if (isEditMode) {

                        repository.updateNote(
                            NoteModel(
                                id = noteId,
                                title = encryptedTitle,
                                content = encryptedContent,
                                date = currentDate,
                                isSecret = isSecretNote
                            )
                        )

                    } else {

                        repository.insertNote(
                            NoteModel(
                                title = encryptedTitle,
                                content = encryptedContent,
                                date = currentDate,
                                isSecret = isSecretNote
                            )
                        )
                    }

                    withContext(Dispatchers.Main) {

                        Toast.makeText(
                            this@AddNoteActivity,
                            "Note saved successfully!",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()
                    }

                } catch (e: Exception) {

                    Log.e(
                        "SAVE_ERROR",
                        "Note could not be saved: ${e.message}"
                    )

                    withContext(Dispatchers.Main) {

                        Toast.makeText(
                            this@AddNoteActivity,
                            "Save error: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

        } else {

            Toast.makeText(
                this,
                "Please do not leave title and note fields empty!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}