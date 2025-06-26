package com.yulys.jobsearch.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.model.apiResponse.PaymentHistory

class PaymentHistoryAdapter(
    private val paymentList: MutableList<PaymentHistory>
) : RecyclerView.Adapter<PaymentHistoryAdapter.PaymentViewHolder>() {

    inner class PaymentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvJobTitle: TextView = itemView.findViewById(R.id.tvJobTitle)
        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        val tvDays: TextView = itemView.findViewById(R.id.tvDays)
        val tvLast4: TextView = itemView.findViewById(R.id.tvLast4)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.payment, parent, false)
        return PaymentViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        val payment = paymentList[position]

//        holder.tvJobTitle.text = payment.jobs.firstOrNull()?.title ?: "Unknown Job"
        holder.tvJobTitle.text = "${payment.jobTitle}"
        val maxLength = 44
        val title = payment.jobTitle ?: "Unknown Job"
        holder.tvJobTitle.text = if (title.length > maxLength) {
            "${title.take(maxLength)}.."
        } else {
            title
        }
        holder.tvAmount.text = "$${(payment.totalAmount ?: 0)/100}"
        holder.tvDays.text = "Boost: ${payment.boostDays ?: 0} days | Badge: ${payment.badgeDays ?: 0} days"
//        if (payment.cardType=="paypal"){
//            holder.tvLast4.text = "${payment.cardType?.uppercase()} -> ${payment.cardNumber}"
//        }else{
            holder.tvLast4.text = "**** **** ${payment.cardNumber} ( ${payment.cardType?.uppercase()} )"

//        }

    }

    override fun getItemCount(): Int = paymentList.size

    fun addPayments(newPayments: List<PaymentHistory>) {
        val start = paymentList.size
        paymentList.addAll(newPayments)
        notifyItemRangeInserted(start, newPayments.size)
    }
}
