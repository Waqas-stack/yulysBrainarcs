package com.yulys.jobsearch.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.Visibility
import com.yulys.jobsearch.databinding.ItemCardBinding
import com.yulys.jobsearch.model.apiResponse.Card
import com.yulys.jobsearch.R
class CardAdapter(private val cardList: MutableList<Card>, private val onDeleteClick: (Card) -> Unit) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    class CardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        val cardType: TextView = itemView.findViewById(R.id.cardType)
        val last4: TextView = itemView.findViewById(R.id.last4)
        val exp: TextView = itemView.findViewById(R.id.expDate)
        val addedAtDate: TextView = itemView.findViewById(R.id.addedAtDate)
        val deleteIcon: ImageView = itemView.findViewById(R.id.delete_icon)
        val expireDate: TextView = itemView.findViewById(R.id.expireDateLabel)
        val cardTypeImage: ImageView = itemView.findViewById(R.id.cardTypeImage)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_card, parent, false)
        return CardViewHolder(view)
    }
    var paypalboost:Boolean=false

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        val card = cardList[position]

        holder.addedAtDate.text = "${card.createdAt}"
        holder.cardTypeImage.visibility= View.VISIBLE
        val cardname = card.cardType?.lowercase()
        val context = holder.itemView.context
        val resourceId = context.resources.getIdentifier(cardname, "drawable", context.packageName)
        holder.cardTypeImage.setImageResource(resourceId)

        if (card.cardType != "paypal"){
            holder.last4.text = "**** **** **** ${card.last4}"
//            holder.cardType.visibility= View.GONE

        }
        else{
//            holder.last4.text = "**** **** **** ${card.last4} (${card.paypalType})"
            holder.last4.text = "${card.last4}"
        }

        if (card.expMonth==null ){
            if(card.cardType == "paypal"){
                holder.exp.visibility = View.VISIBLE
                holder.expireDate.visibility = View.VISIBLE
                holder.expireDate.text = " Paypal Account"
                holder.exp.text = " ${card.paypalEmail}"
            }else{
                holder.expireDate.visibility = View.GONE
                holder.exp.visibility = View.GONE
            }
        }
        else{
            holder.exp.visibility = View.VISIBLE
            holder.expireDate.visibility = View.VISIBLE
            holder.expireDate.text = " Expire Date"
            holder.exp.text = " ${card.expMonth}/${card.expYear}"
        }


//        if (card.boostJob==true && card.cardType=="paypal"){
//            paypalboost=true
//        }

        if (card.boostJob==true  ){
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
    fun clearCards() {
        cardList.clear()
        notifyDataSetChanged()
    }

    fun addCards(newCards: List<Card>) {
        val oldSize = cardList.size
        cardList.addAll(0,newCards)
        paypalboost = newCards.any { it.boostJob == true && it.cardType == "paypal" }

        notifyItemRangeInserted(0, newCards.size)
    }


}
