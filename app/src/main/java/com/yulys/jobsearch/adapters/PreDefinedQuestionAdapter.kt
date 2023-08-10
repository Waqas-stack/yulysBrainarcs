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
import com.yulys.jobsearch.model.apiResponse.Questions

class PreDefinedQuestionAdapter(private var list: MutableList<Questions>)
    : RecyclerView.Adapter<PreDefinedQuestionAdapter.PreDefinedQuestionViewHolder>() {

    var itemListener: ItemClickListener? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PreDefinedQuestionViewHolder {
        val view = CustomSkillsItemViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = PreDefinedQuestionViewHolder(view)

        holder.itemView.setOnClickListener {
            if (itemListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    itemListener!!.onClick(position)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: PreDefinedQuestionViewHolder, position: Int) {
        val model = list[position]
        holder.name.text = model.title
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Questions>){
        this.list = newList
        notifyDataSetChanged()
    }


    class PreDefinedQuestionViewHolder(itemView: CustomSkillsItemViewBinding) : RecyclerView.ViewHolder(itemView.root) {
        val name: TextView = itemView.name
        val crossIcon: ImageView = itemView.crossIcon
        val addIcon: ImageView = itemView.addIcon
        init {
            crossIcon.visibility = View.GONE
            addIcon.visibility = View.VISIBLE
        }

    }

}