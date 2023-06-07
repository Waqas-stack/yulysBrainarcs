package com.yulys.jobsearch.dialogs

import android.content.Context
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.yulys.jobsearch.R
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.SavedJobData

object MyAlertDialogs {

    /**
     * show remove saved jobs bottoms sheet dialog with data
     * @param context activity context
     * */
    fun removedFromSavedDialog(context: Context, model: SavedJobData, statusListener: StatusListener){
        val bottomSheetDialog = BottomSheetDialog(context)
        bottomSheetDialog.setContentView(R.layout.custom_remove_from_saved_bottom_dialog_view)

        val jobTitle: TextView? = bottomSheetDialog.findViewById(R.id.jobTitle)
        val companyName: TextView? = bottomSheetDialog.findViewById(R.id.companyName)
        val city: TextView? = bottomSheetDialog.findViewById(R.id.city)
        val salary: TextView? = bottomSheetDialog.findViewById(R.id.salary)
        val btnCancel: TextView? = bottomSheetDialog.findViewById(R.id.btnCancel)
        val btnRemove: TextView? = bottomSheetDialog.findViewById(R.id.btnRemove)

        jobTitle?.text = model.jobs.jobTitle
        companyName?.text = model.jobs.jobCompany
        city?.text = "${model.jobs.city}, ${model.jobs.country}"
        salary?.text = "$"+ model.jobs.minSalary +" - $"+ model.jobs.maxSalary +" /month"

        btnCancel?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        btnRemove?.setOnClickListener {
            bottomSheetDialog.dismiss()
            statusListener.onStatus("remove")
        }


        bottomSheetDialog.show()
    }
}