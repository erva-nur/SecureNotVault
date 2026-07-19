package com.ervanurtemel.securenotvault

import androidx.room.*


// Database access object.
@Dao
interface NoteDao {


    // Reads normal notes from the database.
    // Results are ordered from newest to oldest.
    @Query("SELECT * FROM notes_table WHERE isSecret=0")
    fun getAllNotes(): List<NoteModel>



    // Reads only secret notes from the database.
    // Results are ordered from newest to oldest.
    @Query("SELECT * FROM notes_table WHERE isSecret=1 ")
    fun getSecretNotes(): List<NoteModel>



    // Adds a new note to the database.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertNote(note: NoteModel)



    // Updates an existing note.
    @Update
    fun updateNote(note: NoteModel)



    // Deletes a note from the database.
    @Delete
    fun deleteNote(note: NoteModel)

}