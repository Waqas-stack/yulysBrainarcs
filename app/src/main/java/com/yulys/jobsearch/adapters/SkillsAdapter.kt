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
import com.yulys.jobsearch.model.apiResponse.JobData

class SkillsAdapter(private var list: MutableList<String>, private val showCross: Boolean) : RecyclerView.Adapter<SkillsAdapter.SkillsViewHolder>() {

    var itemListener: ItemClickListener? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SkillsViewHolder {
        val view = CustomSkillsItemViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = SkillsViewHolder(view)

        holder.crossIcon.setOnClickListener {
            if (itemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemListener!!.onClick(position)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: SkillsViewHolder, position: Int) {
        holder.name.text = list[position]

        holder.crossIcon.visibility = if (showCross) View.VISIBLE else View.GONE
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<String>){
        this.list = newList
        notifyDataSetChanged()
    }


    class SkillsViewHolder(itemView: CustomSkillsItemViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val name: TextView = itemView.name
        val crossIcon: ImageView = itemView.crossIcon

    }

}
