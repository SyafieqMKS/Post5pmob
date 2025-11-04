package com.bian.post5

import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.Toast
import android.view.LayoutInflater
import androidx.activity.result.contract.ActivityResultContracts
import com.bian.post5.databinding.ActivityMainBinding
import com.bian.post5.databinding.DialogAddEditPostBinding

class MainActivity : AppCompatActivity() {

    private lateinit var tadap: Tadap
    private lateinit var hlAdap: HlAdap
    private lateinit var tlList: MutableList<Timen>
    private lateinit var binding: ActivityMainBinding
    private var imagePreview: android.widget.ImageView? = null
    private var selectedImageUri: Uri? = null

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            imagePreview?.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tlList = mutableListOf(
            Timen("Katarinabluu", R.drawable.pfp, R.drawable.lanes, "Bukan Ini My"),
            Timen("Katarinabluu", R.drawable.pfp2, R.drawable.lanes2, "Njirr my istri"),
            Timen("Katarinabluu", R.drawable.pfp3, R.drawable.lanes3, "Tampang Lo Karbit")
        )

        val hlList = listOf(
            IteH("Katarinabluu", R.drawable.pfp),
            IteH("Katarinabluu", R.drawable.pfp2),
            IteH("Katarinabluu", R.drawable.pfp3),
            IteH("Katarinabluu", R.drawable.lanes),
            IteH("Katarinabluu", R.drawable.lanes2)
        )

        tadap = Tadap(tlList,
            onEdit = { post -> showEditDialog(post) },
            onDelete = { post ->
                val index = tlList.indexOf(post)
                if (index != -1) {
                    tlList.removeAt(index)
                    tadap.notifyItemRemoved(index)
                    Toast.makeText(this, "Hapus ${post.username}", Toast.LENGTH_SHORT).show()
                }
            }
        )

        hlAdap = HlAdap(hlList)

        binding.apply {
            recyclerViewTl.adapter = tadap
            recyclerViewTl.layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.VERTICAL, false)

            recyclerViewHl.adapter = hlAdap
            recyclerViewHl.layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)

            btnAddPost.setOnClickListener { showAddDialog() }
        }
    }

    private fun showAddDialog() {
        val addBinding = DialogAddEditPostBinding.inflate(LayoutInflater.from(this))
        imagePreview = addBinding.imagePreview
        selectedImageUri = null

        val dialog = AlertDialog.Builder(this)
            .setTitle("Tambah Post Baru")
            .setView(addBinding.root)
            .create()

        addBinding.apply {
            imagePreview.setImageResource(R.drawable.lanes)
            btnSelectImage.setOnClickListener {
                galleryLauncher.launch("image/*")
            }
            btnSavePost.setOnClickListener {
                val username = inputUsername.text.toString().trim()
                val caption = inputCaption.text.toString().trim()

                if (username.isNotEmpty() && caption.isNotEmpty()) {
                    val newPost = Timen(
                        username = username,
                        profileImage = R.drawable.pfp,
                        postImage = R.drawable.lanes,
                        caption = caption,
                        postImageUri = selectedImageUri
                    )
                    tlList.add(0, newPost)
                    tadap.notifyItemInserted(0)
                    binding.recyclerViewTl.scrollToPosition(0)
                    dialog.dismiss()
                } else {
                    Toast.makeText(this@MainActivity, "Isi semua kolom terlebih dahulu!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun showEditDialog(post: Timen) {
        val editBinding = DialogAddEditPostBinding.inflate(LayoutInflater.from(this))
        imagePreview = editBinding.imagePreview
        editBinding.inputUsername.setText(post.username)
        editBinding.inputCaption.setText(post.caption)

        if (post.postImageUri != null) {
            imagePreview?.setImageURI(post.postImageUri)
        } else {
            imagePreview?.setImageResource(post.postImage)
        }

        selectedImageUri = null

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Post")
            .setView(editBinding.root)
            .create()

        editBinding.apply {
            btnSelectImage.setOnClickListener {
                galleryLauncher.launch("image/*")
            }
            btnSavePost.setOnClickListener {
                val newUsername = inputUsername.text.toString().trim()
                val newCaption = inputCaption.text.toString().trim()

                if (newUsername.isNotEmpty() && newCaption.isNotEmpty()) {
                    val index = tlList.indexOf(post)
                    if (index != -1) {
                        tlList[index] = post.copy(
                            username = newUsername,
                            caption = newCaption,
                            postImageUri = selectedImageUri ?: post.postImageUri
                        )
                        tadap.notifyItemChanged(index)
                        dialog.dismiss()
                        Toast.makeText(this@MainActivity, "Post diperbarui", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Isi semua kolom terlebih dahulu!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }
}
