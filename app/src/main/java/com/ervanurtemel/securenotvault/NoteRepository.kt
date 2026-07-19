package com.ervanurtemel.securenotvault

import android.content.Context

class NoteRepository(context: Context) {


    private val noteDao =
        AppDatabase.getDatabase(context).noteDao()



    suspend fun getAndDecryptAllNotes(): List<NoteModel> {

        val encryptedNoteList =
            noteDao.getAllNotes()


        return encryptedNoteList.map { note ->

            val decryptedTitle =
                CryptoHelper.decrypt(note.title)

            val decryptedContent =
                CryptoHelper.decrypt(note.content)


            note.copy(
                title = decryptedTitle,
                content = decryptedContent
            )
        }
    }




    fun getAndDecryptSecretNotes(): List<NoteModel> {


        val encryptedSecretNoteList =
            noteDao.getSecretNotes()



        return encryptedSecretNoteList.map { secretNote ->


            NoteModel(

                id = secretNote.id,

                title =
                    CryptoHelper.decrypt(secretNote.title),

                content =
                    CryptoHelper.decrypt(secretNote.content),

                date =
                    secretNote.date,

                isSecret =
                    secretNote.isSecret
            )
        }
    }





    suspend fun insertNote(note: NoteModel) {

        noteDao.insertNote(note)
    }





    suspend fun updateNote(note: NoteModel) {

        noteDao.updateNote(note)
    }
}