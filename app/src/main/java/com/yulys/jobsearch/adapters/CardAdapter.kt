package com.yulys.jobsearch.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yulys.jobsearch.databinding.ItemCardBinding
import com.yulys.jobsearch.model.apiResponse.Card
import com.yulys.jobsearch.R
class CardAdapter(private val cardList: MutableList<Card>, private val onDeleteClick: (Card) -> Unit) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardType: TextView = itemView.findViewById(R.id.cardType)
        val last4: TextView = itemView.findViewById(R.id.last4)
        val exp: TextView = itemView.findViewById(R.id.expDate)
        val addedAtDate: TextView = itemView.findViewById(R.id.addedAtDate)
        val deleteIcon: ImageView = itemView.findViewById(R.id.delete_icon)
        val expireDate: TextView = itemView.findViewById(R.id.expireDateLabel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        val card = cardList[position]
        holder.cardType.text = card.cardType?.uppercase()
        holder.addedAtDate.text = "${card.createdAt}"

        if (card.cardType != "paypal"){
            holder.last4.text = "**** **** **** ${card.last4}"
        }
        else{
            holder.last4.text = "${card.last4}"
        }

        if (card.expMonth==null ){
            holder.expireDate.visibility = View.GONE
            holder.exp.visibility = View.GONE
        }
        else{
            holder.exp.visibility = View.VISIBLE
            holder.expireDate.visibility = View.VISIBLE
            holder.exp.text = "${card.expMonth}/${card.expYear}"
        }

        if (card.boostJob==true ){
            holder.deleteIcon.visibility = View.GONE
        }
        else{
            holder.deleteIcon.visibility = View.VISIBLE
        }

        holder.deleteIcon.setOnClickListener {
            onDeleteClick(card)
        }


    }

    override fun getItemCount() = cardList.size

    fun removeCard(card: Card) {
        val position = cardList.indexOf(card)
        if (position != -1) {
            cardList.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun addCards(newCards: List<Card>) {
        val oldSize = cardList.size
        cardList.addAll(newCards)
        notifyItemRangeInserted(oldSize, newCards.size)
    }

}
