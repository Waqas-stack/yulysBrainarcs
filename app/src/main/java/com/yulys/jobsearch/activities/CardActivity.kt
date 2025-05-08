package com.yulys.jobsearch.activities

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.CardAdapter
import com.yulys.jobsearch.databinding.ActivityCardBinding
import com.yulys.jobsearch.viewModels.CardViewModel
import com.yulys.jobsearch.viewModels.PostJobViewModel
import com.yulys.jobsearch.viewModels.ReportJobViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCardBinding
    private val cardViewModel: CardViewModel by viewModels()
    private lateinit var adapter: CardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.cardRecyclerView.layoutManager = LinearLayoutManager(this)

        val addCardBtn = findViewById<View>(R.id.addCardBtn)
        addCardBtn.visibility = View.VISIBLE
        Log.e("tttttttttttttttttttttttttttt", "onCreate: ---------------------------------------------------------")

        // Observe data from ViewModel
        cardViewModel.card.observe(this) { cardList ->
            if (cardList != null) {
                adapter = CardAdapter(cardList)
                binding.cardRecyclerView.adapter = adapter
            } else {
                Toast.makeText(this, "No cards found", Toast.LENGTH_SHORT).show()
            }
        }

        cardViewModel.error.observe(this) {
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }
        val token = "Bearer YOUR_ACCESS_TOKEN"
        cardViewModel.getCard(token)

    }





}