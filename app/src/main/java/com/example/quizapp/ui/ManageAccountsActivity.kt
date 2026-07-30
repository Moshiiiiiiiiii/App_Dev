package com.example.quizapp.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.SimpleListAdapter
import com.example.quizapp.adapter.SimpleRow
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.data.Role
import com.example.quizapp.databinding.ActivityManageAccountsBinding
import kotlinx.coroutines.launch

class ManageAccountsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageAccountsBinding
    private val db by lazy { AppDatabase.getInstance(this) }
    private var filterRole: Role? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageAccountsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val roleStr = intent.getStringExtra("role")
        if (roleStr != null) {
            filterRole = Role.valueOf(roleStr)
            binding.textTitle.text = when(filterRole) {
                Role.TEACHER -> "Manage Teachers"
                Role.STUDENT -> "Manage Students"
                else -> "Manage Accounts"
            }
        }

        binding.recyclerAccounts.layoutManager = LinearLayoutManager(this)

        loadAccounts()
    }

    private fun loadAccounts() {
        lifecycleScope.launch {
            val users = if (filterRole != null) {
                db.userDao().getByRole(filterRole!!)
            } else {
                db.userDao().getAll()
            }
            val rows = users.map {
                SimpleRow(
                    title = it.fullName,
                    subtitle = "Username: ${it.username}",
                    tag = it
                )
            }
            binding.recyclerAccounts.adapter = SimpleListAdapter(rows)
            binding.textEmpty.visibility = if (rows.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
}
