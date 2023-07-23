package com.yulys.jobsearch.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomOptionsDialogListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.utils.JobItemClickType

class OptionsDialogAdapter(private var list: List<String>):
    RecyclerView.Adapter<OptionsDialogAdapter.OptionsDialogHolder>() {

    var statusListener: StatusListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OptionsDialogHolder {
        val view = CustomOptionsDialogListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = OptionsDialogHolder(view)

        holder.itemView.setOnClickListener {
            if (statusListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    statusListener!!.onStatus(Pair(list[position], ""))
            }
        }

        return holder
    }

    override fun onBindViewHolder(holder: OptionsDialogHolder, position: Int) {
        val model = list[position]

        holder.name.text = model
    }

    override fun getItemCount() = list.size


    class OptionsDialogHolder(itemView: CustomOptionsDialogListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val name: TextView = itemView.name

    }
}