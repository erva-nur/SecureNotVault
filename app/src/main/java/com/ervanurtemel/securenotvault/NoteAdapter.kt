package com.ervanurtemel.securenotvault

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class NoteAdapter(
    private var noteList: List<NoteModel>
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {


    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val itemTitleTextView: TextView =
            view.findViewById(R.id.txt_item_title)

        val itemContentTextView: TextView =
            view.findViewById(R.id.txt_item_content)

        val itemDateTextView: TextView =
            view.findViewById(R.id.txt_item_date)
    }



    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NoteViewHolder {

        val view =
            LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.item_note,
                    parent,
                    false
                )

        return NoteViewHolder(view)
    }



    override fun onBindViewHolder(
        holder: NoteViewHolder,
        position: Int
    ) {

        val currentNote = noteList[position]

        holder.itemTitleTextView.text =
            currentNote.title

        holder.itemContentTextView.text =
            currentNote.content

        holder.itemDateTextView.text =
            currentNote.date
    }



    override fun getItemCount(): Int {

        return noteList.size
    }



    fun updateList(newNotes: List<NoteModel>) {

        this.noteList = newNotes

        notifyDataSetChanged()
    }
}