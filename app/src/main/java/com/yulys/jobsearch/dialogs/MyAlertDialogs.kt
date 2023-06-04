package com.yulys.jobsearch.dialogs

import android.content.Context
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.yulys.jobsearch.R
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.RecommendedJobModel

object MyAlertDialogs {

    /**
     * show remove saved jobs bottoms sheet dialog with data
     * @param context activity context
     * */
    fun removedFromSavedDialog(context: Context, model: RecommendedJobModel, statusListener: StatusListener){
        val bottomSheetDialog = BottomSheetDialog(context)
        bottomSheetDialog.setContentView(R.layout.custom_remove_from_saved_bottom_dialog_view)

        val jobTitle: TextView? = bottomSheetDialog.findViewById(R.id.jobTitle)
        val companyName: TextView? = bottomSheetDialog.findViewById(R.id.companyName)
        val city: TextView? = bottomSheetDialog.findViewById(R.id.city)
        val salary: TextView? = bottomSheetDialog.findViewById(R.id.salary)
        val btnCancel: TextView? = bottomSheetDialog.findViewById(R.id.btnCancel)
        val btnRemove: TextView? = bottomSheetDialog.findViewById(R.id.btnRemove)

        jobTitle?.text = model.positionTitle
        companyName?.text = model.companyName
        city?.text = "${model.city}, ${model.country}"
        salary?.text = model.salary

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