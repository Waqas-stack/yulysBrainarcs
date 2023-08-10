package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomMessengerListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.MessengerData

class MessengerAdapter : ListAdapter<MessengerData, MessengerViewHolder>(DIFFUTIL_CALLBACK) {

    var itemClickListener: ItemClickListener? = null
    companion object {
        val DIFFUTIL_CALLBACK = object : DiffUtil.ItemCallback<MessengerData>() {
            override fun areItemsTheSame(oldItem: MessengerData,
                                         newItem: MessengerData
            ) = oldItem.id == newItem.id

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldItem: MessengerData,
                                            newItem: MessengerData
            ) = oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessengerViewHolder {
        val view = CustomMessengerListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = MessengerViewHolder(view)
        holder.itemView.setOnClickListener {
            if (itemClickListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemClickListener!!.onClick(position)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: MessengerViewHolder, position: Int) {
        getItem(position)?.let {
            bind(holder, it)
        }
    }

    sealed class UpdatePayloads {
        data class Status(val status: String) : UpdatePayloads()
    }

}

private fun bind(holder: MessengerViewHolder, messengerModel: MessengerData){
    holder.name.text = messengerModel.name
//    holder.lastMessage.text = messengerModel.lastMessage
//    if (messengerModel.messageCount!! > 0){
//        holder.messageCount.visibility = View.VISIBLE
//        holder.messageCount.text = messengerModel.messageCount.toString()
//    }else {
//        holder.messageCount.visibility = View.INVISIBLE
//    }
//    holder.time.text = messengerModel.time
}

class MessengerViewHolder(itemView: CustomMessengerListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
    val name: TextView = itemView.name
    val lastMessage: TextView = itemView.lastMessage
    val messageCount: TextView = itemView.messageCount
    val time: TextView = itemView.time

}