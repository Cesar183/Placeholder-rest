package com.example.pruebaandroid

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.pruebaandroid.adapter.UserAdapter
import com.example.pruebaandroid.api.RetrofitInstance
import com.example.pruebaandroid.model.User
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorTextView: TextView
    private lateinit var userAdapter: UserAdapter
    private val users = mutableListOf<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.usersRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        errorTextView = findViewById(R.id.errorTextView)

        setupRecyclerView()
        loadUsers()
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        userAdapter = UserAdapter(users) { user ->
            openUserPosts(user)
        }
        recyclerView.adapter = userAdapter
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            try {
                progressBar.visibility = View.VISIBLE
                errorTextView.visibility = View.GONE
                recyclerView.visibility = View.GONE

                val userList = RetrofitInstance.api.getUsers()
                users.clear()
                users.addAll(userList)
                userAdapter.notifyDataSetChanged()

                progressBar.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                errorTextView.visibility = View.VISIBLE
                errorTextView.text = "Error al cargar usuarios: ${e.message}"
            }
        }
    }

    private fun openUserPosts(user: User) {
        val intent = Intent(this, PostsActivity::class.java)
        intent.putExtra("userId", user.id)
        intent.putExtra("userName", user.name)
        startActivity(intent)
    }
}