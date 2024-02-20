package com.yulys.jobsearch.adapters

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Filter

class SearchDropdownAdapter (context: Context, resource: Int, private val items: List<String>) :
    ArrayAdapter<String>(context, resource, ArrayList(items)) {

    private val filter = ItemFilter()

    override fun getFilter(): Filter {
        return filter
    }

    private inner class ItemFilter : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults()
            val filteredList = mutableListOf<String>()

            if (constraint != null) {
                for (item in items) {
                    if (item.toLowerCase().contains(constraint.toString().toLowerCase())) {
                        filteredList.add(item)
                    }
                }
            }

            results.values = filteredList
            results.count = filteredList.size
            return results
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            if (results != null && results.values != null) {
                val filteredList = results.values as List<String>
                clear()
                addAll(filteredList)
                notifyDataSetChanged()
            }
        }
    }
}