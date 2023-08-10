package com.yulys.jobsearch.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.CustomCountryCodeListViewBinding
import com.yulys.jobsearch.interfaces.CountryCodeListener
import com.yulys.jobsearch.model.CountryCodeModel

class CountryCodePickerAdapter(val list: MutableList<CountryCodeModel>)
    : RecyclerView.Adapter<CountryCodePickerAdapter.CountryCodeHolder>() {

    var countryCodeListener: CountryCodeListener? = null

//    fun setOnClickListener(countryCodeListener: CountryCodeListener){
//        this.countryCodeListener = countryCodeListener
//    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CountryCodeHolder {
        val view = CustomCountryCodeListViewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val holder = CountryCodeHolder(view)
        holder.itemView.setOnClickListener {
            if (countryCodeListener != null){
                val position = holder.adapterPosition
                if (position != RecyclerView.NO_POSITION)
                    countryCodeListener!!.onCountrySelect(list[position])
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: CountryCodeHolder, position: Int) {
        val model = list[position]

        holder.countryName.text = "${model!!.flag} ${model.name} ${model.dialCode}"
    }

    override fun getItemCount() = list.size

    class CountryCodeHolder(itemView: CustomCountryCodeListViewBinding): RecyclerView.ViewHolder(itemView.root){

        val countryName: TextView = itemView.countryName
    }
}