package com.yulys.jobsearch.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomAnswerListViewBinding
import com.yulys.jobsearch.databinding.CustomQuestionAnswerListViewBinding
import com.yulys.jobsearch.model.apiResponse.Answers

class AnswersAdapter(private var list: MutableList<Answers>): RecyclerView.Adapter<AnswersAdapter.AnswerHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnswerHolder {
        val view = CustomAnswerListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = AnswerHolder(view)

        return holder
    }

    override fun onBindViewHolder(holder: AnswerHolder, position: Int) {
        val model = list[position]

        holder.question.text = "Q${position+1}: ${model.question}"
        holder.answer.text = model.body
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(newList: MutableList<Answers>){
        this.list = newList
        notifyDataSetChanged()
    }

    class AnswerHolder(itemView: CustomAnswerListViewBinding): RecyclerView.ViewHolder(itemView.root){
        val question: TextView = itemView.question
        val answer: TextView = itemView.editAnswer
    }
}