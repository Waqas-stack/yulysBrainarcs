package com.yulys.jobsearch.activities

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.PaymentHistoryAdapter
import com.yulys.jobsearch.databinding.ActivityPaymentHistoryBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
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
    private var searchQuery: String? = null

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


        // Enter key search
        binding.searchEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchQuery = binding.searchEditText.text.toString().trim()
                Log.d("SEARCH_QUERY", "User searched: $searchQuery")

                currentPage = 1
                isLastPage = false
                adapter = PaymentHistoryAdapter(mutableListOf())
                binding.paymentHistoryRecyclerView.adapter = adapter
                loadPage(currentPage)
                true
            } else false
        }


        loadPage(currentPage)

        binding.swipeRefreshLayout.setOnRefreshListener {
            currentPage = 1
            isLastPage = false
            adapter = PaymentHistoryAdapter(mutableListOf())
            binding.swipeRefreshLayout.isRefreshing = true
            binding.paymentHistoryRecyclerView.adapter = adapter
            loadPage(currentPage)
        }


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
                    binding.noDataFound.visibility = View.GONE
                }else{
                    binding.noDataFound.visibility = View.VISIBLE
                }

                if (it.data.size <= PAGE_SIZE  && it.pages?.nextPage == null) {
                    isLastPage = true
                }

                isLoading = false
                showloader()
            }
        })

        viewModel.errorMessage.observe(this) { error ->
            error?.let {
                isLoading = false
                showloader()
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadPage(page: Int) {
        isLoading = true
        showloader()
        viewModel.getPaymentHistory(token, searchQuery, page)
    }

    private fun showloader(){
        binding.swipeRefreshLayout.isRefreshing = false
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
        }
        catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
