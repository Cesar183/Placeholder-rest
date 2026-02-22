package com.example.pruebaandroid

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pruebaandroid.adapter.PostAdapter
import com.example.pruebaandroid.api.RetrofitInstance
import com.example.pruebaandroid.model.Post
import com.example.pruebaandroid.model.PostRequest
import kotlinx.coroutines.launch

class PostsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorTextView: TextView
    private lateinit var userNameTextView: TextView
    private lateinit var createPostButton: Button
    private lateinit var postAdapter: PostAdapter
    private val posts = mutableListOf<Post>()

    private var userId: Int = 0
    private var userName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_posts)

        userId = intent.getIntExtra("userId", 0)
        userName = intent.getStringExtra("userName") ?: "Usuario"

        recyclerView = findViewById(R.id.postsRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        errorTextView = findViewById(R.id.errorTextView)
        userNameTextView = findViewById(R.id.userNameTextView)
        createPostButton = findViewById(R.id.createPostButton)

        userNameTextView.text = "Posts de $userName"

        setupRecyclerView()
        setupCreateButton()
        loadPosts()
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        postAdapter = PostAdapter(posts, { post ->
            editPost(post)
        }, { post ->
            deletePost(post)
        })
        recyclerView.adapter = postAdapter
    }

    private fun setupCreateButton() {
        createPostButton.setOnClickListener {
            showPostDialog("Crear Post", null)
        }
    }

    private fun loadPosts() {
        lifecycleScope.launch {
            try {
                progressBar.visibility = View.VISIBLE
                errorTextView.visibility = View.GONE
                recyclerView.visibility = View.GONE

                val postList = RetrofitInstance.api.getPostsByUserId(userId)
                posts.clear()
                posts.addAll(postList)
                postAdapter.notifyDataSetChanged()

                progressBar.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                errorTextView.visibility = View.VISIBLE
                errorTextView.text = "Error al cargar posts: ${e.message}"
            }
        }
    }

    private fun editPost(post: Post) {
        if (post.isLocallyCreated) {
            showError("Este post no se puede editar porque fue creado recientemente")
            return
        }
        showPostDialog("Editar Post", post)
    }

    private fun deletePost(post: Post) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Post")
            .setMessage("¿Está seguro de que desea eliminar este post?")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    try {
                        RetrofitInstance.api.deletePost(post.id)
                        postAdapter.removePost(post)
                    } catch (e: Exception) {
                        showError("Error al eliminar post: ${e.message}")
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showPostDialog(title: String, post: Post?) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_post, null)
        val titleEditText = dialogView.findViewById<EditText>(R.id.postTitleEditText)
        val bodyEditText = dialogView.findViewById<EditText>(R.id.postBodyEditText)

        if (post != null) {
            titleEditText.setText(post.title)
            bodyEditText.setText(post.body)
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton(if (post == null) "Crear" else "Actualizar") { _, _ ->
                val newTitle = titleEditText.text.toString()
                val newBody = bodyEditText.text.toString()

                if (newTitle.isBlank() || newBody.isBlank()) {
                    showError("Por favor complete todos los campos")
                    return@setPositiveButton
                }

                if (post == null) {
                    createNewPost(newTitle, newBody)
                } else {
                    updatePost(post, newTitle, newBody)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun createNewPost(title: String, body: String) {
        lifecycleScope.launch {
            try {
                val newPost = PostRequest(title = title, body = body, userId = userId)
                val createdPost = RetrofitInstance.api.createPost(newPost)
                val localPost = createdPost.copy(isLocallyCreated = true)
                posts.add(0, localPost)
                postAdapter.notifyItemInserted(0)
                showSuccess("Post creado exitosamente")
            } catch (e: Exception) {
                showError("Error al crear post: ${e.message}")
            }
        }
    }

    private fun updatePost(post: Post, title: String, body: String) {
        lifecycleScope.launch {
            try {
                val updatedPost = PostRequest(title = title, body = body, userId = post.userId)
                val response = RetrofitInstance.api.updatePost(post.id, updatedPost)
                postAdapter.updatePost(response)
                showSuccess("Post actualizado exitosamente")
            } catch (e: Exception) {
                showError("Error al actualizar post: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    private fun showError(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showSuccess(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Éxito")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}
