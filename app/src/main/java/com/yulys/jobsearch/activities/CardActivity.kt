package com.yulys.jobsearch.activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.braintreepayments.api.BraintreeClient
import com.braintreepayments.api.PayPalAccountNonce
import com.braintreepayments.api.PayPalClient
import com.braintreepayments.api.PayPalListener
import com.braintreepayments.api.PayPalVaultRequest
import com.braintreepayments.api.UserCanceledException
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.CardAdapter
import com.yulys.jobsearch.databinding.ActivityCardBinding
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.CardViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import com.yulys.jobsearch.model.apiResponse.Card
import com.yulys.jobsearch.viewModels.ClientToken
import com.yulys.jobsearch.viewModels.PaypalViewModel
import com.yulys.jobsearch.viewModels.UserDefaulterViewModel

//import com.braintreepayments.api.PayPalFlowCallback


@AndroidEntryPoint
class CardActivity : AppCompatActivity(), PayPalListener {

    private lateinit var binding: ActivityCardBinding
    private val viewModel: CardViewModel by viewModels()
    private val clientViewModel: ClientToken by viewModels()
    private val paypalViewModel: PaypalViewModel by viewModels()
    private val userDefaulterViewModel: UserDefaulterViewModel by viewModels()
    private lateinit var adapter: CardAdapter


    private var paypalClientToken: String = ""
    private var token: String = ""
    private var d_card: Card? = null
    private var selectedCarda: Card? = null
    var userDeafulter: Boolean? = null

    private var currentPage = 1
    private var isLoading = false
    private var isLastPage = false
    private val PAGE_SIZE = 10
    private lateinit var braintreeClient: BraintreeClient
    private lateinit var payPalClient: PayPalClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCardBinding.inflate(layoutInflater)
        setContentView(binding.root)


        binding.toolbar.addCardBtn.visibility = View.VISIBLE
        binding.toolbar.addCardBtn.setOnClickListener {
            val intent = Intent(this, StripeActivity::class.java)
            startActivity(intent)
        }
        binding.toolbar.backBtn.setOnClickListener {
            onBackPressed()
        }
        binding.toolbar.title.text = "Cards"

        val sessionManager = SessionManager(this)
        token = sessionManager.getValue(SessionManager.tokenKey)
        userDefaulterViewModel.checkIfUserIsDefaulter(sessionManager.getValue(SessionManager.tokenKey))




        // ✅ Initialize adapter here with an empty list
        adapter = CardAdapter(mutableListOf()) { card ->
            deleteCard(card)
        }
        binding.cardRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.cardRecyclerView.adapter = adapter




        initViewModel()
//        showCards(currentPage)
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
        binding.toolbar.paypalbutton.setOnClickListener {
            if (!paypalClientToken.isNullOrEmpty()) {

                if (userDeafulter == true){
                    val layout = layoutInflater.inflate(R.layout.custom_toast, null)
                    val text = layout.findViewById<TextView>(R.id.toast_text)

                    text.text = "Account cannot be switched because this PayPal account is currently linked to an active job boost."

                    val toast = Toast(applicationContext)
                    toast.duration = Toast.LENGTH_LONG
                    toast.view = layout
                    toast.setGravity(Gravity.BOTTOM, 0, 200) // You can adjust position if needed
                    toast.show()

//                    Toast.makeText(this, "Account cannot be switched because this PayPal account is currently linked to an active job boost.", Toast.LENGTH_SHORT).show()

                }else{
                    startPayPalVaultFlow()
                }

            } else {
                Toast.makeText(this, "PayPal client token is not available yet. Please try again shortly.", Toast.LENGTH_SHORT).show()
            }
        }



//        binding.toolbar.paypalbutton.setOnClickListener {
////            userDefaulterViewModel.checkIfUserIsDefaulter(sessionManager.getValue(SessionManager.tokenKey))
//
//            if (!paypalClientToken.isNullOrEmpty()) {
//                if (userDeafulter == false) {
//                    Toast.makeText(this, "account cannot be switched because this PayPal account is currently linked to an active job boost", Toast.LENGTH_SHORT).show()
//
//                } else {
//                    startPayPalVaultFlow()
////                    Toast.makeText(this, " ${userDeafulter}  switched because this PayPal account is currently linked to an active job boost.", Toast.LENGTH_SHORT).show()
//
//                }
//            } else {
//                Toast.makeText(this, "PayPal client token is not available yet. Please try again shortly.", Toast.LENGTH_SHORT).show()
//            }
//        }

    }

    override fun onResume() {
        super.onResume()
        // ✅ Called every time the activity comes to foreground
        currentPage = 1
        isLastPage = false
        adapter.clearCards() // 👈 you'll need to add this method
        showCards(currentPage)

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
                    binding.noDataFound.visibility = View.GONE
                }else{
                    binding.noDataFound.visibility = View.VISIBLE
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


        // For paypal token
        clientViewModel.paypalToken.observe(this) { response ->
            response?.let {
                paypalClientToken = it.clientTok ?: ""
                braintreeClient = BraintreeClient(this, paypalClientToken)
                payPalClient = PayPalClient(this, braintreeClient)
                payPalClient.setListener(this)
                isLoading = false
                showloader()
            }
        }



        userDefaulterViewModel.userDeaulter.observe(this) { response ->
            response?.let {
                userDeafulter = it.isDefaulter ?: false

                if (userDeafulter == true) {
                    // Change text, background, and text color
//                    binding.toolbar.paypalbutton.text = "Disable"
                    binding.toolbar.paypalbutton.setBackgroundResource(R.drawable.paypal_changen)
                } else {
//                    // Reset to normal PayPal button
//                    binding.toolbar.paypalbutton.text = "Paypal"
                    binding.toolbar.paypalbutton.setBackgroundResource(R.drawable.paypal_btn)
                }
            }
        }


        clientViewModel.errorMessage.observe(this) { error ->
            error?.let {
                isLoading = false
                 showloader()
                Toast.makeText(this@CardActivity, it, Toast.LENGTH_SHORT).show()
            }
        }

        // create paypalAccount
        paypalViewModel.paypalCreate.observe(this) { response ->
            response?.let {
//                if (it.data.isNotEmpty()) {
//                    adapter.addCards(it.data)
//                }
                if (it.data.isNotEmpty()) {
                    adapter.addCards(it.data)
                    binding.noDataFound.visibility = View.GONE
                }else{
                    binding.noDataFound.visibility = View.VISIBLE
                }

                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                isLoading = false
                showloader()
            }
        }
        paypalViewModel.errorMessage.observe(this) { error ->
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
        clientViewModel.getClientToken(token)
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




    private fun startPayPalVaultFlow() {
        val request = PayPalVaultRequest()
        payPalClient.tokenizePayPalAccount(this, request)
        isLoading = true
        showloader()
    }
    // ✅ Braintree PayPalListener Callbacks
    override fun onPayPalSuccess(payPalAccountNonce: PayPalAccountNonce) {
        val nonce = payPalAccountNonce.string // This line should work
        Log.e("PayPal ✅", "✅ PayPal Got PayPal nonce: $nonce")
        isLoading = true
        showloader()
        paypalViewModel.createPaypal(token, nonce, "")
    }
    override fun onPayPalFailure(error: Exception) {
        if (error is UserCanceledException) {
//            Toast.makeText(this, "⚠️ cancelled", Toast.LENGTH_SHORT).show()
            Log.w("PayPal", "⚠️ User cancelled")
        } else {
//            Toast.makeText(this, "❌ PayPal erro", Toast.LENGTH_SHORT).show()
            Log.e("PayPal", "❌ PayPal error: ${error.message}")
        }
    }





}
