package com.yulys.jobsearch.activities

import android.app.Activity
import android.content.Intent
import androidx.activity.viewModels
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.braintreepayments.api.BraintreeClient
import com.braintreepayments.api.PayPalAccountNonce
import com.braintreepayments.api.PayPalClient
import com.braintreepayments.api.PayPalVaultRequest
import com.braintreepayments.api.UserCanceledException
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
//import androidx.recyclerview.widget.LinearLayoutManager
import com.stripe.android.ApiResultCallback
import com.stripe.android.CardUtils
import com.stripe.android.PaymentConfiguration
import com.stripe.android.Stripe
import com.stripe.android.model.CardBrand
import com.stripe.android.model.CardParams
import com.stripe.android.model.PaymentMethod
import com.stripe.android.model.PaymentMethodCreateParams
//import com.stripe.android.view.CardInputWidget
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.CardActivity
import com.yulys.jobsearch.databinding.ActivityCardBinding
import com.yulys.jobsearch.databinding.ActivityStripeBinding
import com.yulys.jobsearch.fragments.PostedJobs
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.viewModels.StripeViewModel
import dagger.hilt.android.AndroidEntryPoint
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.viewModels.ClientToken
import com.yulys.jobsearch.viewModels.PaypalViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern
import com.braintreepayments.api.PayPalListener


@AndroidEntryPoint
class StripeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStripeBinding

    private val viewModel: StripeViewModel by viewModels()
    private val clientViewModel: ClientToken by viewModels()

    private lateinit var stripe: Stripe
    private var token: String = ""
    private var isLoading = false
    private var date_4_boost = ""
    private var jobId = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStripeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sessionManager = SessionManager(this)
        token = sessionManager.getValue(SessionManager.tokenKey)

        jobId = intent.getIntExtra("job_id", 0)
        // for stripe initialize
        PaymentConfiguration.init(applicationContext, Constants.publishableKey)
        stripe = Stripe(applicationContext, Constants.publishableKey)

        binding.toolbar.title.text="Add Card"
        binding.toolbar.backBtn.setOnClickListener {
            onBackPressed()
        }


        if (jobId>0) {
            clientViewModel.getClientToken(token)
            binding.dateRangePicker.visibility = View.VISIBLE
            binding.dateRangePickerTitle.visibility = View.VISIBLE
        }
        else {
            binding.dateRangePickerTitle.visibility = View.GONE
            binding.dateRangePicker.visibility = View.GONE
            binding.paypalButton.visibility= View.GONE
            binding.orText.visibility= View.GONE
        }

        setupDateRangePicker()
        // when ADD CARD button
        binding.payBtn.setOnClickListener { addCard() }

        initViewModel()
        setupCardNumberWatcher()
        setupExpiryDateWatcher()
    }

    private fun setupCardNumberWatcher() {
        val etCardNumber = binding.etCardNumber
        val cardIcon = binding.cardIcon

        etCardNumber.addTextChangedListener(object : TextWatcher {
            private var current = ""

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s.toString() == current) return

                val formatted = formatCardNumber(s.toString())
                current = formatted
                etCardNumber.removeTextChangedListener(this)
                etCardNumber.setText(formatted)
                etCardNumber.setSelection(formatted.length)
                etCardNumber.addTextChangedListener(this)

                val brand = CardUtils.getPossibleCardBrand(s.toString().replace(" ", ""))
                etCardNumber.filters = arrayOf(InputFilter.LengthFilter(getCardMaxLength(brand)))

                // Card brand detection
                when (detectCardBrand(formatted)) {
                    CardBrand.Visa -> cardIcon.setImageResource(R.drawable.visa)
                    CardBrand.MasterCard -> cardIcon.setImageResource(R.drawable.mastercard)
                    CardBrand.AmericanExpress -> cardIcon.setImageResource(R.drawable.amex)
                    CardBrand.Discover -> cardIcon.setImageResource(R.drawable.discover)
                    CardBrand.JCB -> cardIcon.setImageResource(R.drawable.jcb)
                    CardBrand.UnionPay -> cardIcon.setImageResource(R.drawable.unionpay)
                    CardBrand.DinersClub -> cardIcon.setImageResource(R.drawable.diners)
                    else -> cardIcon.setImageResource(R.drawable.defaultcard)
                }


            }
        })
    }

    private fun setupExpiryDateWatcher() {
        val etExpiryDate = binding.etExpiryDate
        var isEditing = false

        etExpiryDate.addTextChangedListener(object : TextWatcher {
            private var isDeleting = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                isDeleting = count > after
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isEditing) return

                s?.let {
                    val raw = it.toString().replace("/", "")
                    if (raw.length >= 2 && raw.length <= 4) {
                        val mm = raw.take(2)
                        if (mm.toIntOrNull() != null && (mm.toInt() < 1 || mm.toInt() > 12)) {
                            etExpiryDate.error = "Invalid month"
                            return
                        }
                    }

                    if (raw.length >= 4) {
                        val mm = raw.take(2)
                        val yy = raw.drop(2).take(2)
                        val currentYear = Calendar.getInstance().get(Calendar.YEAR) % 100

                        if (yy.toIntOrNull() != null && yy.toInt() < currentYear) {
                            etExpiryDate.error = "Year cannot be in the past"
                            return
                        }

                    }

                    // Auto-format
                    if (raw.length == 2 && !isDeleting) {
                        isEditing = true
                        etExpiryDate.setText("${raw}/")
                        etExpiryDate.setSelection(etExpiryDate.text.length)
                        isEditing = false
                    }
                }
            }
        })
    }

    private fun formatCardNumber(input: String): String {
        return input.replace(" ", "").chunked(4).joinToString(" ")
    }

    private fun getCardMaxLength(brand: CardBrand): Int {
        return when (brand) {
            CardBrand.UnionPay -> 23
            CardBrand.AmericanExpress -> 18  // 15 digits + 2 spaces
            else -> 19                        // 16 digits + 3 spaces
        }
    }

    private fun detectCardBrand(cardNumber: String): CardBrand {
        return CardUtils.getPossibleCardBrand(cardNumber.replace(" ", ""))
    }

    private fun addCard() {
        val cardNumber = binding.etCardNumber.text.toString().trim()
        val expiryDate = binding.etExpiryDate.text.toString().trim()
        val cvc = binding.etCVC.text.toString().trim()


        // Parse expiryDate "MM/YY"
        val expiryPattern = Pattern.compile("^(0[1-9]|1[0-2])/([0-9]{2})$")
        val matcher = expiryPattern.matcher(expiryDate)

        if (cardNumber.isNotEmpty() && matcher.matches() && cvc.isNotEmpty()) {
            val expMonth = matcher.group(1)?.toIntOrNull()
            val expYearSuffix = matcher.group(2)?.toIntOrNull()
            val expYear = if (expYearSuffix != null) 2000 + expYearSuffix else null

            if (expMonth != null && expYear != null) {
                isLoading = true
                showloader()
                val card = PaymentMethodCreateParams.Card(
                    number = cardNumber,
                    expiryMonth = expMonth,
                    expiryYear = expYear,
                    cvc = cvc
                )
                val paymentMethodParams = PaymentMethodCreateParams.create(card)
                lifecycleScope.launch {
                    try {
                        val paymentMethod = withContext(Dispatchers.IO) {
                            stripe.createPaymentMethodSynchronous(paymentMethodParams)
                        }
                        if(jobId==0){
                            viewModel.createCard(token, paymentMethod?.id ?: "", null, null )
                        }
                        else{
                            viewModel.createCard(token, paymentMethod?.id ?: "", jobId, date_4_boost )
                        }
                    }
                    catch (e: Exception) {
                        Toast.makeText(this@StripeActivity,"${e.localizedMessage}",Toast.LENGTH_SHORT).show()
                        isLoading = false
                        showloader()
                    }
                }
            }
            else {
                binding.etExpiryDate.error = "Expiry date is require"
            }
        }
        else {
            if(cardNumber.isEmpty()){ binding.etCardNumber.error = "Card Number is required" }
            if(expiryDate.isEmpty()){ binding.etExpiryDate.error = "Expiry date is require" }
            if(cvc.isEmpty()){ binding.etCVC.error = "CVC is require" }

        }


    }

    private fun initViewModel() {
        viewModel.cardResponse.observe(this, Observer { response ->
            response?.let {
                isLoading = false
                showloader()
                Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show()
                onBackPressed()
            }
        })

        viewModel.errorMessage.observe(this, Observer { error ->
            error?.let {
                isLoading = false
                showloader()
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupDateRangePicker() {
        val constraintsBuilder = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointForward.now()) // disables all dates before today

        val dateRangePicker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Start date - End date")
            .setCalendarConstraints(constraintsBuilder.build())
            .build()

        val dateRangePickerText: TextView = findViewById(R.id.dateRangePicker)
        dateRangePickerText.setOnClickListener {
            if (!dateRangePicker.isAdded) {
                dateRangePicker.show(supportFragmentManager, "date_range_picker")
            }
        }

        dateRangePicker.addOnPositiveButtonClickListener { selection ->
            val formatter = SimpleDateFormat("YYYY-MM-dd", Locale.US)
            val startDate = formatter.format(Date(selection.first))
            val endDate = formatter.format(Date(selection.second))
            dateRangePickerText.text = "$startDate to $endDate"
            date_4_boost = "$startDate to $endDate"
        }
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
