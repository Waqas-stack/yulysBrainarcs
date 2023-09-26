package com.yulys.jobsearch.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomJobTypeListViewBinding
import com.yulys.jobsearch.databinding.CustomQuestionAnswerListViewBinding
import com.yulys.jobsearch.model.apiResponse.Questions

class QuestionAnswerAdapter(private val list: MutableList<Questions>): RecyclerView.Adapter<QuestionAnswerAdapter.QuestionAnswerHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionAnswerHolder {
        val view = CustomQuestionAnswerListViewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false)
        val holder = QuestionAnswerHolder(view)

        return holder
    }

    override fun onBindViewHolder(holder: QuestionAnswerHolder, position: Int) {
        val model = list[position]

        holder.question.text = "Q${position+1}: ${model.title}"
    }

    override fun getItemCount() = list.size

    class QuestionAnswerHolder(itemView: CustomQuestionAnswerListViewBinding): RecyclerView.ViewHolder(itemView.root){
        val question: TextView = itemView.question
        val editAnswer: EditText = itemView.editAnswer
    }
}