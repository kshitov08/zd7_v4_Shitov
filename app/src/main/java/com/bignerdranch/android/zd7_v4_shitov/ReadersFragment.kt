package com.bignerdranch.android.zd7_v4_shitov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.zd7_v4_shitov.data.AppDatabase

class ReadersFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_readers, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvReaders = view.findViewById<RecyclerView>(R.id.rvReaders)
        val btnBack = view.findViewById<Button>(R.id.btnBack)
        rvReaders.layoutManager = LinearLayoutManager(requireContext())

        val db = AppDatabase.getDatabase(requireContext())
        val emails = db.dao().getAllReadersEmails()

        rvReaders.adapter = ReadersAdapter(emails) { email ->
            (activity as? MainActivity)?.goToReaderDetail(email)
        }

        btnBack.setOnClickListener {
            activity?.supportFragmentManager?.popBackStack()
        }
    }
}

class ReadersAdapter(
    private val emails: List<String>,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<ReadersAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvEmail: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val email = emails[position]
        holder.tvEmail.text = "👤 $email"
        holder.tvEmail.textSize = 16f
        holder.tvEmail.setPadding(16, 16, 16, 16)
        holder.itemView.setOnClickListener { onItemClick(email) }
    }

    override fun getItemCount() = emails.size
}