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
import com.yulys.jobsearch.databinding.CustomGeneralNotificationListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.ApplicationNotificationModel
import com.yulys.jobsearch.model.GeneralNotificationModel

class ApplicationNotiAdapter : ListAdapter<ApplicationNotificationModel, ApplicationNotiViewHolder>(DIFFUTIL_CALLBACK) {

    var itemClickListener: ItemClickListener? = null
    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<ApplicationNotificationModel>() {
            override fun areItemsTheSame(oldItem: ApplicationNotificationModel,
                                         newItem: ApplicationNotificationModel
            ) = oldItem.id == newItem.id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: ApplicationNotificationModel,
                                            newItem: ApplicationNotificationModel
            ) = oldItem == newItem

            override fun getChangePayload(
                oldItem: ApplicationNotificationModel,
                newItem: ApplicationNotificationModel
            ): Any? {
                if (oldItem.status != newItem.status) {
                    return UpdatePayloads.Status(newItem.status!!)
                }

                return null
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApplicationNotiViewHolder {
        val view = CustomApplicationNotificationListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = ApplicationNotiViewHolder(view)
        holder.itemView.setOnClickListener {
            if (itemClickListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemClickListener!!.onClick(position)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: ApplicationNotiViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }

    override fun onBindViewHolder(
        holder: ApplicationNotiViewHolder,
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

private fun bind(holder: ApplicationNotiViewHolder, applicationNotificationModel: ApplicationNotificationModel){
    holder.name.text = applicationNotificationModel.name
    holder.companyName.text = applicationNotificationModel.companyName

    changeStatus(applicationNotificationModel.status, holder)
}

private fun changeStatus(status: String?, holder: ApplicationNotiViewHolder){
    holder.status.text = status
    when(status){
        "Application Accepted" -> {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_accepted))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_accepted))
        }
        "Application Pending" -> {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_pending))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_pending))
        }
        "Application Rejected" -> {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.green_application_rejected))
        }
        else -> {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.blue_btn))
            holder.status.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(holder.itemView.context, R.color.blue_btn))
        }
    }
}

class ApplicationNotiViewHolder(itemView: CustomApplicationNotificationListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val companyName: TextView = itemView.companyName
    val name: TextView = itemView.name
    val status: TextView = itemView.status
    val nextBtn: ImageView = itemView.nextBtn

}