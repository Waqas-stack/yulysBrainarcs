package com.yulys.jobsearch.activities

import android.app.AlertDialog
import android.content.Intent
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
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.CardAdapter
import com.yulys.jobsearch.databinding.ActivityCardBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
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

    private var token: String = ""
    private var d_card: Card? = null
    private var currentPage = 1
    private var isLoading = false
    private var isLastPage = false
    private val PAGE_SIZE = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val addCardBtn = findViewById<View>(R.id.addCardBtn)
        addCardBtn.visibility = View.VISIBLE
        addCardBtn.setOnClickListener {
            val intent = Intent(this, StripeActivity::class.java)
            startActivity(intent)
        }

        val backBtn = findViewById<ImageView>(R.id.backBtn)
        backBtn.setOnClickListener {
            onBackPressed()
        }

        val header_title = findViewById<TextView>(R.id.title)
        header_title.text = "Cards"

        val sessionManager = SessionManager(this)
        token = sessionManager.getValue(SessionManager.tokenKey)

        // ✅ Initialize adapter here with an empty list
        adapter = CardAdapter(mutableListOf()) { card ->
            deleteCard(card)
        }
        binding.cardRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.cardRecyclerView.adapter = adapter

        initViewModel()
        showCards(currentPage)

        binding.cardRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                if (!isLoading && !isLastPage) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                        && firstVisibleItemPosition >= 0
                        && totalItemCount >= PAGE_SIZE
                    ) {
                        showCards(++currentPage)
                    }
                }
            }
        })
    }

    private fun initViewModel() {
        viewModel.deleteResult.observe(this) { result ->
            result?.let {
                isLoading = false
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                d_card?.let { adapter.removeCard(it) }
                showloader()
                d_card = null
            }
        }

        viewModel.card.observe(this) { response ->
            response?.let {
                if (it.data.isNotEmpty()) {
                    adapter.addCards(it.data)
                }
                if (it.data.size <= PAGE_SIZE && it.pages?.nextPage == null) {
                    isLastPage = true
                }

                isLoading = false
                showloader()
            }
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let {
                isLoading = false
                showloader()
                Toast.makeText(this@CardActivity, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCards(page: Int) {
        isLoading = true
        showloader()
        viewModel.fetchCard(token, page)
    }

    private fun deleteCard(card: Card) {
        AlertDialog.Builder(this)
            .setTitle("Confirmation")
            .setMessage("Do you want to delete Card ")
            .setPositiveButton("Yes") { _, _ ->
                d_card = card
                isLoading = true
                showloader()
                viewModel.deleteCard(token, card.id.toString())
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showloader() {
        val tag = "LoadingDialog"
        val fragment = supportFragmentManager.findFragmentByTag(tag) as? LoadingDialog
        try {
            if (isLoading) {
                if (fragment == null || !fragment.isAdded) {
                    if (!supportFragmentManager.isStateSaved) {
                        val loadingDialog = LoadingDialog()
                        loadingDialog.show(supportFragmentManager, tag)
                    }
                }
            } else {
                fragment?.let {
                    if (it.isVisible && !supportFragmentManager.isStateSaved) {
                        it.dismissAllowingStateLoss()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
