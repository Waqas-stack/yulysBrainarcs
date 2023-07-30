package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomSkillsItemViewBinding
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.model.apiResponse.Languages

class LanguageAdapter(private var list: MutableList<Languages>, private val showCrossIcon: Boolean)
    : RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder>() {

    var itemListener: ItemClickListener? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LanguageViewHolder {
        val view = CustomSkillsItemViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = LanguageViewHolder(view)

        holder.crossIcon.setOnClickListener {
            if (itemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemListener!!.onClick(position)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: LanguageViewHolder, position: Int) {
        holder.name.text = list[position].name

        holder.crossIcon.visibility = if (showCrossIcon) View.VISIBLE else View.GONE
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Languages>){
        this.list = newList
        notifyDataSetChanged()
    }


    class LanguageViewHolder(itemView: CustomSkillsItemViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val name: TextView = itemView.name
        val crossIcon: ImageView = itemView.crossIcon

    }

}