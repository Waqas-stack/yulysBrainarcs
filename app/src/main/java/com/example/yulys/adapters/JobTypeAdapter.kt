package com.example.yulys.adapters

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.yulys.R
import com.example.yulys.databinding.CustomJobTypeListViewBinding
import com.example.yulys.model.JobTypeModel

class JobTypeAdapter(private var list: ArrayList<JobTypeModel>) : RecyclerView.Adapter<JobTypeAdapter.JobTypeViewHolder>() {

    var itemListener: ItemClickListener? = null

    interface ItemClickListener {
        fun onClick(position: Int, jobTypeModel: JobTypeModel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobTypeViewHolder {
        val view = CustomJobTypeListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = JobTypeViewHolder(view)

        holder.itemView.setOnClickListener {
            if (itemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemListener!!.onClick(position, list[position])
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: JobTypeViewHolder, position: Int) {
        holder.setIsRecyclable(false)
        val model = list[position]

        holder.name.text = model.name

        if (model.isSelected){
            holder.name.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.context, R.color.blue_btn))
            holder.name.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.white))
        }else {
            holder.name.background = ContextCompat.getDrawable(holder.itemView.context, R.drawable.job_type_list_bg)
        }
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: ArrayList<JobTypeModel>){
        list = newList
        notifyDataSetChanged()
    }

    class JobTypeViewHolder(itemView: CustomJobTypeListViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val name: TextView = itemView.name

    }

}

