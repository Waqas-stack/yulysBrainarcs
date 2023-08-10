package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomFilterOptionListViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.FilterOptionModel


class FilterOptionAdapter(private var list: MutableList<FilterOptionModel>): RecyclerView.Adapter<FilterOptionAdapter.FilterOptionHolder>() {

    var clickListener: ItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilterOptionHolder {
        val view = CustomFilterOptionListViewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val holder = FilterOptionHolder(view)
        holder.itemView.setOnClickListener {
            if (clickListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION){
                    clickListener!!.onClick(position)
                }

            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: FilterOptionHolder, position: Int) {
        val model = list[position]

        holder.name.text = model.name
        holder.checkBox.isChecked = model.isSelected
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<FilterOptionModel>){
        list = newList
        notifyDataSetChanged()
    }


    class FilterOptionHolder(itemView: CustomFilterOptionListViewBinding): RecyclerView.ViewHolder(itemView.root){

        val checkBox: CheckBox = itemView.checkbox
        val name: TextView = itemView.name
    }
}