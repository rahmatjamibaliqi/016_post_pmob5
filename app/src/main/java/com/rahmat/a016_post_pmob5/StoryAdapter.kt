package com.rahmat.a016_post_pmob5

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rahmat.a016_post_pmob5.databinding.ItemStatusBinding

class StoryAdapter(private val items: List<Story>) :
    RecyclerView.Adapter<StoryAdapter.VH>() {

    inner class VH(val binding: ItemStatusBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemStatusBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val it = items[position]
        holder.binding.tvName.text = it.username
        holder.binding.imgAvatar.setImageResource(it.avatarRes)
    }

    override fun getItemCount() = items.size
}
