package com.example.quizapp.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.quizapp.adapter.SimpleListAdapter
import com.example.quizapp.adapter.SimpleRow
import com.example.quizapp.data.AppDatabase
import com.example.quizapp.databinding.ActivityManageAccountsBinding
import kotlinx.coroutines.launch

class ManageAccountsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManageAccountsBinding
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManageAccountsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerAccounts.layoutManager = LinearLayoutManager(this)

        loadAccounts()
    }

    private fun loadAccounts() {
        lifecycleScope.launch {
            val users = db.userDao().getAll()
            val rows = users.map {
                SimpleRow(
                    title = "${it.fullName}  (${it.role.name})",
                    subtitle = "username: ${it.username}"
                )
            }
            binding.recyclerAccounts.adapter = SimpleListAdapter(rows)
            binding.textEmpty.visibility = if (rows.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
}
