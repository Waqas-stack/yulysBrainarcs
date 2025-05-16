package com.yulys.jobsearch.activities

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.CardAdapter
import com.yulys.jobsearch.databinding.ActivityCardBinding
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.CardViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import com.yulys.jobsearch.model.apiResponse.Card


@AndroidEntryPoint
class CardActivity : AppCompatActivity(){

    private lateinit var binding: ActivityCardBinding
    private val viewModel: CardViewModel by viewModels()


    private lateinit var adapter: CardAdapter
    private var token: String =""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCardBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val addCardBtn = findViewById<View>(R.id.addCardBtn)
        addCardBtn.visibility = View.VISIBLE

        val backBtn = findViewById<ImageView>(R.id.backBtn)
        backBtn.setOnClickListener {
            onBackPressed()
        }

        val header_title = findViewById<TextView>(R.id.title)
        header_title.text = "Cards"

        val sessionManager = SessionManager(this)
        token = sessionManager.getValue(SessionManager.tokenKey)
        binding.cardRecyclerView.layoutManager = LinearLayoutManager(this)

        showCards()
    }

    private fun showCards(){
        viewModel.fetchCard(token)
        viewModel.card.observe(this, Observer { response ->
            response?.let {
                adapter = CardAdapter(it.data.toMutableList()) { card ->
                    deleteCard(card)
                }
                binding.cardRecyclerView.adapter = adapter
            }
        })

        // Observe error messages
        viewModel.errorMessage.observe(this, Observer { error ->
            error?.let {
                Toast.makeText(this@CardActivity, it, Toast.LENGTH_SHORT).show()
            }
        })
    }


    private fun deleteCard(card: Card) {
        AlertDialog.Builder(this)
            .setTitle("Confirmation")
            .setMessage("Do you want to delete Card ")
            .setPositiveButton("Yes") { _, _ ->
                // Call the function only after confirmation
                viewModel.deleteCard(token, card.id.toString())
                viewModel.deleteResult.observe(this) { result ->
                    result?.let {
                        Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                        adapter.removeCard(card)
                    }
                }
            }
            .setNegativeButton("No", null)
            .show()
    }





}