package com.yulys.jobsearch.adapters

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.fragments.RequestRefund
import com.yulys.jobsearch.fragments.RequestRefund.OnRefundSubmittedListener
import com.yulys.jobsearch.model.apiResponse.PaymentHistory
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone


class PaymentHistoryAdapter(
    private val paymentList: MutableList<PaymentHistory>
) : RecyclerView.Adapter<PaymentHistoryAdapter.PaymentViewHolder>() {

    inner class PaymentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvJobTitle: TextView = itemView.findViewById(R.id.tvJobTitle)
        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        val tvDays: TextView = itemView.findViewById(R.id.tvDays)
        val tvLast4: TextView = itemView.findViewById(R.id.tvLast4)
        val tvTimeDate: TextView = itemView.findViewById(R.id.timetxt) // NEW
        val getRefundBtn: TextView = itemView.findViewById(R.id.getRefund)
        val requestedBtn: TextView = itemView.findViewById(R.id.requested)
        val refundedBtn: TextView = itemView.findViewById(R.id.refunded)
        val rejectedBtn: TextView = itemView.findViewById(R.id.getRejected)
        val acceptedBtn: TextView = itemView.findViewById(R.id.getAccepted)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.payment, parent, false)
        return PaymentViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        val payment = paymentList[position]
        holder.tvJobTitle.text = "${payment.jobTitle}"
        val maxLength = 44
        val title = payment.jobTitle ?: "Unknown Job"
        holder.tvJobTitle.text = if (title.length > maxLength) {
            "${title.take(maxLength)}.."
        } else {
            title
        }

        if(payment.refundStatus=="Refunded"){
            holder.tvAmount.text = "+ $${(payment.totalAmount ?: 0)/100}"
        }else{
            holder.tvAmount.text = "- $${(payment.totalAmount ?: 0)/100}"
        }
//        holder.tvDays.text = "Boost: ${payment.boostDays ?: 0} days | Badge: ${payment.badgeDays ?: 0} days ${payment.refundStatus}"
        holder.tvDays.text = "Boost: ${payment.boostDays ?: 0} days | Badge: ${payment.badgeDays ?: 0} days "
        holder.tvLast4.text = "**** ${payment.cardNumber} ( ${payment.cardType?.uppercase()} )"

        holder.getRefundBtn.visibility = View.GONE
        holder.refundedBtn.visibility = View.GONE
        holder.requestedBtn.visibility = View.GONE
        holder.rejectedBtn.visibility = View.GONE
        holder.acceptedBtn.visibility = View.GONE
        when (payment.refundStatus) {
            "Refunded" -> holder.refundedBtn.visibility = View.VISIBLE
            "Rejected" -> holder.rejectedBtn.visibility = View.VISIBLE
            "Accepted" -> holder.acceptedBtn.visibility = View.VISIBLE
            "Not Requested" -> holder.getRefundBtn.visibility = View.VISIBLE
            "Requested" -> holder.requestedBtn.visibility = View.VISIBLE
        }

        Log.d("PAYMENT_DATE", "raw created_at: ${payment.timeDate}")




//        payment.timeDate?.let { rawDate ->
//            try {
//                // Server format = MM/dd/yyyy HH:mm:ss
//                val inputFormat = SimpleDateFormat("MM/dd/yyyy HH:mm:ss", Locale.getDefault())
//                // ❌ yeh line hata do
//                // inputFormat.timeZone = TimeZone.getTimeZone("UTC")
//
//                val date = inputFormat.parse(rawDate)
//
//                // Output in 12hr format without seconds
//                val outputFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
//                // ✅ Device ke timezone me hi rakho
//                outputFormat.timeZone = TimeZone.getDefault()
//
//                holder.tvTimeDate.text = outputFormat.format(date ?: rawDate)
//            } catch (e: Exception) {
//                holder.tvTimeDate.text = rawDate
//            }
//        } ?: run {
//            holder.tvTimeDate.text = "N/A"
//        }


//
//        payment.timeDate?.let { rawDate ->
//            try {
//                // Backend ka format (MM/dd/yyyy HH:mm:ss)
//                val inputFormat = SimpleDateFormat("MM/dd/yyyy HH:mm:ss", Locale.getDefault())
////                inputFormat.timeZone = TimeZone.getTimeZone("UTC")
//
//                val date = inputFormat.parse(rawDate)
//
//                // Output format (12hr without seconds)
//                val outputFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
//                outputFormat.timeZone = TimeZone.getDefault()
//
//                holder.tvTimeDate.text = outputFormat.format(date ?: rawDate)
//            } catch (e: Exception) {
//                holder.tvTimeDate.text = rawDate // fallback
//            }
//        } ?: run {
//            holder.tvTimeDate.text = "N/A"
//        }




//        payment.timeDate?.let { rawDate ->
//            try {
//                // Server format: MM/dd/yyyy HH:mm:ss
//                val inputFormat = SimpleDateFormat("MM/dd/yyyy HH:mm:ss", Locale.getDefault())
//                // ⚠️ Don't set inputFormat.timeZone (server ka already local hai)
//
//                val date = inputFormat.parse(rawDate)
//
//                // Output format: 12hr, no seconds → "02 Sep 2025, 01:05 PM"
//                val outputFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
//                outputFormat.timeZone = TimeZone.getDefault()
//
//                holder.tvTimeDate.text = outputFormat.format(date ?: return@let)
//            } catch (e: Exception) {
//                holder.tvTimeDate.text = rawDate // fallback if parsing fails
//            }
//        } ?: run {
//            holder.tvTimeDate.text = "N/A"
//        }




        payment.timeDate?.let { rawDate ->
            try {
                // Server format: ISO 8601 UTC
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
//                inputFormat.timeZone = TimeZone.getTimeZone("UTC") // parse as UTC

                val date = inputFormat.parse(rawDate)

                // Desired output: local time, 12hr format, no seconds
                val outputFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                outputFormat.timeZone = TimeZone.getDefault() // convert to device timezone

                holder.tvTimeDate.text = outputFormat.format(date ?: return@let)
            } catch (e: Exception) {
                holder.tvTimeDate.text = rawDate // fallback if parsing fails
            }
        } ?: run {
            holder.tvTimeDate.text = "N/A"
        }



        holder.getRefundBtn.setOnClickListener {
            val context = holder.itemView.context
            val fragment = RequestRefund()
            val bundle = Bundle().apply {
                putString("action", "Refund Reason")
                putString("payment_id", payment.id.toString())
            }
            fragment.arguments = bundle

            fragment.setOnRefundSubmittedListener(object : RequestRefund.OnRefundSubmittedListener {
                override fun onRefundSubmitted(paymentId: String) {
                    val index = paymentList.indexOfFirst { it.id.toString() == paymentId }
                    if (index != -1) {
                        paymentList[index].refundStatus = "Requested"
                        notifyItemChanged(index)
                    }
                }
            })

            val activity = context as? AppCompatActivity
            activity?.supportFragmentManager?.let { fm ->
                fragment.show(fm, fragment.tag)
            }
        }

        holder.rejectedBtn.setOnClickListener {
            val context = holder.itemView.context
            val fragment = RequestRefund()
            val bundle = Bundle().apply {
                putString("action", "Rejection Reason")
                putString("payment_id", payment.id.toString())
                putString("response", payment.responseDes.toString())
            }
            fragment.arguments = bundle

            val activity = context as? AppCompatActivity
            activity?.supportFragmentManager?.let { fm ->
                fragment.show(fm, fragment.tag)
            }
        }

    }

    override fun getItemCount(): Int = paymentList.size

    fun addPayments(newPayments: List<PaymentHistory>) {
        val start = paymentList.size
        paymentList.addAll(newPayments)
        notifyItemRangeInserted(start, newPayments.size)
    }
}
