package com.iprism.school.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.iprism.school.databinding.LinkItemBinding
import com.iprism.school.interfaces.LinkClickListener
import com.iprism.school.model.plannersandresources.Link
import com.iprism.school.viewholders.LinkViewHolder

class LinksAdapter(var links: List<Link>) :
    RecyclerView.Adapter<LinkViewHolder>() {

    private lateinit var listener: LinkClickListener

    fun setupListener(listener: LinkClickListener) {
        this.listener = listener
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LinkViewHolder {
        val binding =
            LinkItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LinkViewHolder(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(
        holder: LinkViewHolder,
        position: Int
    ) {
        val link = links[position]
        holder.binding.linkBtn.text = "Link ${position + 1}"
        holder.binding.linkBtn.setOnClickListener {
            listener.onLinkClick(link.link)
        }

    }

    override fun getItemCount(): Int {
        return links.size
    }
}