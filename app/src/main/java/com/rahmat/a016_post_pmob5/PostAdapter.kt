package com.rahmat.a016_post_pmob5

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.rahmat.a016_post_pmob5.databinding.ItemFeedBinding
import java.io.File

class PostAdapter(
    private val items: List<Post>,
    private val onEditClicked: (Post) -> Unit,
    private val onRemoveClicked: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.VH>() {

    inner class VH(val binding: ItemFeedBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemFeedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val post = items[position]
        with(holder.binding) {
            tvAuthor.text = post.authorName
            tvBody.text = post.text

            try {
                when {
                    post.localImageUri != null -> {
                        val f = File(post.localImageUri.path ?: "")
                        if (f.exists()) {
                            imgContent.setImageURI(post.localImageUri)
                        } else {
                            imgContent.setImageResource(R.drawable.ic_profile_placeholder)
                        }
                    }
                    post.drawableImage != null -> imgContent.setImageResource(post.drawableImage)
                    else -> imgContent.setImageResource(R.drawable.ic_profile_placeholder)
                }
            } catch (se: SecurityException) {
                se.printStackTrace()
                imgContent.setImageResource(R.drawable.ic_profile_placeholder)
            }

            // Menu tiga titik
            btnMore.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)
                popup.menuInflater.inflate(R.menu.menu_feed_item, popup.menu)
                popup.setOnMenuItemClickListener { menuItem ->
                    when (menuItem.itemId) {
                        R.id.action_edit -> onEditClicked(post)
                        R.id.action_delete -> onRemoveClicked(post)
                    }
                    true
                }
                popup.show()
            }
        }
    }

    override fun getItemCount() = items.size
}
