package com.yulys.jobsearch.activities

import android.os.Bundle
import android.util.Log
import android.view.View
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
    private lateinit var token: String


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCardBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val addCardBtn = findViewById<View>(R.id.addCardBtn)
        addCardBtn.visibility = View.VISIBLE


        val sessionManager = SessionManager(this)
        token = sessionManager.getValue(SessionManager.tokenKey)
        binding.cardRecyclerView.layoutManager = LinearLayoutManager(this)
        viewModel.fetchCard(token)
//        viewModel.card.observe(this, Observer { cardList ->
//            cardList?.let {
//                val adapter = CardAdapter(it.data)
//                binding.cardRecyclerView.adapter = adapter
//            }
//        })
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
        viewModel.deleteCard(token, card.id.toString())
        Toast.makeText(this, "Deleting card...", Toast.LENGTH_SHORT).show()

        viewModel.deleteResult.observe(this) { result ->
            result?.let {
                Toast.makeText(this, "Card deleted", Toast.LENGTH_SHORT).show()
                adapter.removeCard(card)
            }
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let {
                Toast.makeText(this, "Failed to delete: $it", Toast.LENGTH_SHORT).show()
            }
        }
    }





}