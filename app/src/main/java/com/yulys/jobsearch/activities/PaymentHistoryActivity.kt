package com.yulys.jobsearch.activities

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.PaymentHistoryAdapter
import com.yulys.jobsearch.databinding.ActivityPaymentHistoryBinding
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.PaymentHistoryViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PaymentHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentHistoryBinding
    private val viewModel: PaymentHistoryViewModel by viewModels()
    private lateinit var adapter: PaymentHistoryAdapter
    private var token: String = ""
    private var currentPage = 1
    private var isLoading = false
    private var isLastPage = false
    private val PAGE_SIZE = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sessionManager = SessionManager(this)
        token = sessionManager.getValue(SessionManager.tokenKey)

        val backBtn = findViewById<ImageView>(R.id.backBtn)
        backBtn.setOnClickListener { onBackPressed() }

        val headerTitle = findViewById<TextView>(R.id.title)
        headerTitle.text = "Payment History"

        adapter = PaymentHistoryAdapter(mutableListOf())
        binding.paymentHistoryRecyclerView.adapter = adapter
        binding.paymentHistoryRecyclerView.layoutManager = LinearLayoutManager(this)

        loadPage(currentPage)

        binding.paymentHistoryRecyclerView.addOnScrollListener(object :
            RecyclerView.OnScrollListener() {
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
                        loadPage(++currentPage)
                    }
                }
            }
        })

        viewModel.paymentHistory.observe(this, Observer { response ->
            response?.let {
                if (it.data.isNotEmpty()) {
                    adapter.addPayments(it.data)
                }

                if (it.data.size < PAGE_SIZE) {
                    isLastPage = true
                }

                isLoading = false
            }
        })

        viewModel.errorMessage.observe(this) { error ->
            Log.e("PAYMENT_HISTORY_ERROR", error)
        }
    }

    private fun loadPage(page: Int) {
        isLoading = true
        viewModel.getPaymentHistory(token, null, page)
    }
}
