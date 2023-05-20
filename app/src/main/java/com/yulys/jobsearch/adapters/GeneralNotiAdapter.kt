package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomGeneralNotificationListViewBinding
import com.yulys.jobsearch.model.GeneralNotificationModel

class GeneralNotiAdapter : ListAdapter<GeneralNotificationModel, GeneralNotiViewHolder>(DIFFUTIL_CALLBACK) {

    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<GeneralNotificationModel>() {
            override fun areItemsTheSame(oldItem: GeneralNotificationModel,
                                         newItem: GeneralNotificationModel
            ) = oldItem.id == newItem.id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: GeneralNotificationModel,
                                            newItem: GeneralNotificationModel
            ) = oldItem == newItem

            override fun getChangePayload(
                oldItem: GeneralNotificationModel,
                newItem: GeneralNotificationModel
            ): Any? {
                if (oldItem.isNew != newItem.isNew) {
                    return UpdatePayloads.IsNew(newItem.isNew!!)
                }

                return null
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GeneralNotiViewHolder {
        val view = CustomGeneralNotificationListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = GeneralNotiViewHolder(view)

        return holder
    }

    override fun onBindViewHolder(holder: GeneralNotiViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }

    override fun onBindViewHolder(
        holder: GeneralNotiViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isEmpty()) {
            return super.onBindViewHolder(holder, position, payloads)
        }else if (payloads.all { it is UpdatePayloads }) {
            payloads.forEach { payload ->
                if (payload is UpdatePayloads) {
                    when (payload){
                        is UpdatePayloads.IsNew -> {
                            if (payload.isNew){
                                holder.isNewBtn.visibility = View.VISIBLE
                            }else {
                                holder.isNewBtn.visibility = View.GONE
                            }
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
        data class IsNew(val isNew: Boolean) : UpdatePayloads()
    }

}

private fun bind(holder: GeneralNotiViewHolder, generalNotificationModel: GeneralNotificationModel){
    holder.name.text = generalNotificationModel.name
    holder.desc.text = generalNotificationModel.desc
    holder.date.text = generalNotificationModel.date

    if (generalNotificationModel.isNew!!){
        holder.isNewBtn.visibility = View.VISIBLE
    }else {
        holder.isNewBtn.visibility = View.GONE
    }
}

class GeneralNotiViewHolder(itemView: CustomGeneralNotificationListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val image: ImageView = itemView.image
    val name: TextView = itemView.name
    val date: TextView = itemView.date
    val isNewBtn: TextView = itemView.isNewBtn
    val desc: TextView = itemView.desc

}