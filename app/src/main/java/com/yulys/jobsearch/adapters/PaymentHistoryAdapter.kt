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
        holder.tvJobTitle.text = "Lorem Ipsum is simply industry industry industry."
        holder.tvAmount.text = "$${payment.totalAmount ?: 0}"
        holder.tvDays.text = "Boost: ${payment.boostDays ?: 0} days | Badge: ${payment.badgeDays ?: 0} days"
        holder.tvLast4.text = "Visa **** 1234"
    }

    override fun getItemCount(): Int = paymentList.size

    fun addPayments(newPayments: List<PaymentHistory>) {
        val start = paymentList.size
        paymentList.addAll(newPayments)
        notifyItemRangeInserted(start, newPayments.size)
    }
}
