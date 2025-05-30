package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.CustomApplicationNotificationListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.ApplicationNotificationModel
import com.yulys.jobsearch.model.apiResponse.ApplicationData

class ApplicationAdapter : ListAdapter<ApplicationData, ApplicationViewHolder>(DIFFUTIL_CALLBACK) {

    var itemClickListener: ItemClickListener? = null
    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<ApplicationData>() {
            override fun areItemsTheSame(oldItem: ApplicationData,
                                         newItem: ApplicationData
            ) = oldItem.id == newItem.id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: ApplicationData,
                                            newItem: ApplicationData
            ) = oldItem == newItem

            override fun getChangePayload(
                oldItem: ApplicationData,
                newItem: ApplicationData
            ): Any? {
                if (oldItem.status != newItem.status) {
                    return UpdatePayloads.Status(newItem.status!!)
                }

                return null
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApplicationViewHolder {
        val view = CustomApplicationNotificationListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = ApplicationViewHolder(view)
        holder.itemView.setOnClickListener {
            if (itemClickListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemClickListener!!.onClick(position)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: ApplicationViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }

    override fun onBindViewHolder(
        holder: ApplicationViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isEmpty()) {
            return super.onBindViewHolder(holder, position, payloads)
        }else if (payloads.all { it is UpdatePayloads }) {
            payloads.forEach { payload ->
                if (payload is UpdatePayloads) {
                    when (payload){
                        is UpdatePayloads.Status -> {
                            changeStatus(payload.status, holder)
                        }
                    }
                }
            }
        }else {
            getItem(position)?.let {
                bind(holder, it)
            }
        }
    }

    sealed class UpdatePayloads {
        data class Status(val status: String) : UpdatePayloads()
    }

}

private fun bind(holder: ApplicationViewHolder, applicationData: ApplicationData){
    val maxLength = 77
    val truncatedTitle = applicationData.jobs?.jobTitle?.let {
        if (it.length > maxLength) {
            it.substring(0, maxLength) + "…"
        } else {
            it
        }
    } ?: ""
    holder.name.text = truncatedTitle
//    holder.name.text = applicationData.jobs?.jobTitle
    holder.companyName.text = applicationData.jobs?.jobCompany
    if(applicationData.jobs?.job_type=="boost"){
        if(applicationData.jobs?.badgeStatus==true){
            holder.boost.visibility = View.GONE
            holder.hiring.visibility = View.VISIBLE
        }
        else{
            holder.boost.visibility = View.VISIBLE
            holder.hiring.visibility = View.GONE
        }
    }
    else{
        holder.boost.visibility = View.GONE
        holder.hiring.visibility = View.GONE
    }
    changeStatus(applicationData.status, holder)
}

private fun changeStatus(status: String?, holder: ApplicationViewHolder){
    when(status){
        "selected" -> {
            holder.status.text = "Shortlisted"
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_accepted))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_accepted))
        }
//        "pending_processing" -> {
//            holder.status.text = "Awaiting Review"
//            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_pending))
//            holder.status.backgroundTintList = ColorStateList.valueOf(
//                ContextCompat.getColor(holder.itemView.context, R.color.green_application_pending))
//        }
        "withdrawn" -> {
            holder.status.text = "Withdrawn"
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
        }"not_selected" -> {
            holder.status.text = "Declined"
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
        }
        else -> {
            holder.status.text = "Application Sent"
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.blue_btn))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.blue_btn))
//            when(status){
//                "rejected" -> holder.status.text = "Rejected"
//                "completed" -> holder.status.text = "Short Listed"
//            }
        }
    }
}

class ApplicationViewHolder(itemView: CustomApplicationNotificationListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val companyName: TextView = itemView.companyName
    val name: TextView = itemView.name
    val status: TextView = itemView.status
    val boost: ImageView = itemView.boostpic
    val hiring: ImageView = itemView.hiringbadepic
    val nextBtn: ImageView = itemView.nextBtn

}