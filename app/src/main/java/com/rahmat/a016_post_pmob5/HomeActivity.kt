package com.rahmat.a016_post_pmob5

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.rahmat.a016_post_pmob5.databinding.ActivityMainBinding
import com.rahmat.a016_post_pmob5.databinding.DialogPostBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapterPosts: PostAdapter
    private val localPosts = mutableListOf<Post>()
    private var currentSelectedUri: Uri? = null
    private lateinit var db: LocalDatabase
    private var dialogBinding: DialogPostBinding? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { srcUri ->
                try {
                    val file = File(filesDir, "post_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(srcUri)?.use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (file.exists()) {
                        val localUri = Uri.fromFile(file)
                        currentSelectedUri = localUri
                        dialogBinding?.apply {
                            imgPreview.setImageURI(localUri)
                            imgPreview.visibility = View.VISIBLE
                        }
                    } else {
                        Toast.makeText(this, "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show()
                    }
                } catch (ex: Exception) {
                    ex.printStackTrace()
                    Toast.makeText(this, "gagal memuat gambar", Toast.LENGTH_SHORT).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = LocalDatabase.getInstance(this)

        val storyList = listOf(
            Story("Aqua", R.drawable.profil1),
            Story("Messi", R.drawable.profil2),
            Story("Penaldo", R.drawable.profil3)
        )

        binding.rvStories.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = StoryAdapter(storyList)
        }

        adapterPosts = PostAdapter(
            items = localPosts,
            onEditClicked = { post -> openEditDialog(post) },
            onRemoveClicked = { post -> removePost(post) }
        )

        binding.rvPosts.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = adapterPosts
        }

        loadPostsFromDb()
        binding.fabCreate.setOnClickListener { openAddPostDialog() }
    }

    private fun loadPostsFromDb() {
        lifecycleScope.launch(Dispatchers.IO) {
            val posts = db.postDao().fetchAllPosts()
            withContext(Dispatchers.Main) {
                localPosts.clear()
                localPosts.addAll(
                    posts.map {
                        Post(
                            authorName = it.authorName,
                            text = it.text,
                            localImageUri = it.imageUri?.let { uri -> Uri.parse(uri) },
                            drawableImage = it.imageRes
                        )
                    }
                )
                adapterPosts.notifyDataSetChanged()
            }
        }
    }

    private fun openAddPostDialog() {
        dialogBinding = DialogPostBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding!!.root)
            .create()

        dialogBinding!!.btnPickImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        dialogBinding!!.btnSave.setOnClickListener {
            val author = dialogBinding!!.etAuthor.text.toString()
            val caption = dialogBinding!!.etCaption.text.toString()

            if (author.isNotEmpty() && caption.isNotEmpty() && currentSelectedUri != null) {
                val uriStr = currentSelectedUri.toString()
                val entity = PostEntity(authorName = author, text = caption, imageUri = uriStr)

                lifecycleScope.launch(Dispatchers.IO) {
                    db.postDao().insertPost(entity)
                    withContext(Dispatchers.Main) { loadPostsFromDb() }
                }

                Toast.makeText(this, " tersimpan!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                currentSelectedUri = null
                dialogBinding!!.imgPreview.visibility = View.GONE

            } else {
                Toast.makeText(this, "Mohon isi semua kolom!", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun openEditDialog(post: Post) {
        dialogBinding = DialogPostBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding!!.root)
            .create()

        dialogBinding!!.etAuthor.setText(post.authorName)
        dialogBinding!!.etCaption.setText(post.text)

        if (post.localImageUri != null) {
            dialogBinding!!.imgPreview.setImageURI(post.localImageUri)
            dialogBinding!!.imgPreview.visibility = View.VISIBLE
        } else if (post.drawableImage != null) {
            dialogBinding!!.imgPreview.setImageResource(post.drawableImage)
            dialogBinding!!.imgPreview.visibility = View.VISIBLE
        }

        dialogBinding!!.btnPickImage.text = "Perbarui Gambar"
        dialogBinding!!.btnPickImage.setOnClickListener { pickImage.launch("image/*") }

        dialogBinding!!.btnSave.text = "Perbarui"
        dialogBinding!!.btnSave.setOnClickListener {
            val author = dialogBinding!!.etAuthor.text.toString()
            val caption = dialogBinding!!.etCaption.text.toString()

            if (author.isNotEmpty() && caption.isNotEmpty()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    val all = db.postDao().fetchAllPosts()
                    val match = all.find { it.authorName == post.authorName && it.text == post.text }

                    match?.let {
                        it.authorName = author
                        it.text = caption
                        it.imageUri = currentSelectedUri?.toString() ?: it.imageUri
                        db.postDao().updatePost(it)
                    }

                    withContext(Dispatchers.Main) { loadPostsFromDb() }
                }
                dialog.dismiss()
                Toast.makeText(this, "Unggahan diperbarui", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Mohon isi semua kolom!", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun removePost(post: Post) {
        lifecycleScope.launch(Dispatchers.IO) {
            val all = db.postDao().fetchAllPosts()
            val target = all.find { it.authorName == post.authorName && it.text == post.text }
            target?.let {
                db.postDao().removePost(it)
                withContext(Dispatchers.Main) { loadPostsFromDb() }
            }
        }
        Toast.makeText(this, "Menghapus: ${post.authorName}", Toast.LENGTH_SHORT).show()
    }
}
