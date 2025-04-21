package com.yulys.jobsearch.dialogs

import android.app.Dialog
import android.content.Context
import android.view.WindowManager
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.yulys.jobsearch.R
import com.yulys.jobsearch.adapters.CountryCodePickerAdapter
import com.yulys.jobsearch.adapters.OptionsDialogAdapter
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.interfaces.CountryCodeListener
import com.yulys.jobsearch.interfaces.ItemClickListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.CountryCodeModel
import com.yulys.jobsearch.model.RecommendedJobModel
import com.yulys.jobsearch.model.apiResponse.SavedJobData
import com.yulys.jobsearch.utils.Constants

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

        jobTitle?.text = model.jobs.jobTitletrun
        companyName?.text = model.jobs.jobCompany
        city?.text = "${model.jobs.city}, ${model.jobs.country}"
        salary?.text = "$"+ model.jobs.minSalary +" - $"+ model.jobs.maxSalary +" /month"

        btnCancel?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        btnRemove?.setOnClickListener {
            bottomSheetDialog.dismiss()
            statusListener.onStatus(Pair("remove", ""))
        }


        bottomSheetDialog.show()
    }

    /**
     * show alert dialog with message, title & other options
     * @param context activity context
     * @param title title to show in dialog
     * @param msg message to show in dialog
     * @param positiveBtnMsg yes button option to show in dialog
     * @param negativeBtnMsg no button option to show in dialog
     * @param alertDialogListener listener for what user selected
     * */
    fun showDialog(context: Context, title: String, msg: String, positiveBtnMsg: String, negativeBtnMsg: String,
                   alertDialogListener: AlertDialogListener?){

        val dialog = Dialog(context)
        dialog.setContentView(R.layout.custom_alert_dialog_view)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)

        val alertTitle: TextView = dialog.findViewById(R.id.title)
        val message: TextView = dialog.findViewById(R.id.message)
        val noBtn: TextView = dialog.findViewById(R.id.noBtn)
        val yesBtn: TextView = dialog.findViewById(R.id.yesBtn)

        alertTitle.text = title
        message.text = msg
        yesBtn.text = positiveBtnMsg
        noBtn.text = negativeBtnMsg

        noBtn.setOnClickListener {
            dialog.dismiss()
            alertDialogListener?.onNegativeClick()
        }

        yesBtn.setOnClickListener {
            dialog.dismiss()
            alertDialogListener?.onPositiveClick()
        }

        dialog.show()

    }

    /**
     * show Options picker dialog
     * @param context activity context
     * @param list list of options
     * @param statusListener listener for status
     * */
    fun showOptionsPickerDialog(context: Context, list: List<String>,
                                statusListener: StatusListener){

        // custom dialog
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.custom_options_popup)
        dialog.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT)

        val recycler: RecyclerView = dialog.findViewById(R.id.recycler)
        val cancelBtn: TextView = dialog.findViewById(R.id.cancelBtn)
        cancelBtn.setOnClickListener {
            dialog.dismiss()
        }


        recycler.layoutManager = LinearLayoutManager(context)
        val optionAdapter = OptionsDialogAdapter(list)
        recycler.adapter = optionAdapter
        optionAdapter.statusListener = object: StatusListener {
            override fun onStatus(status: Pair<String, String>) {
                dialog.dismiss()
                statusListener.onStatus(Pair(status.first, ""))
            }
        }


        dialog.show()

    }

    /**
     * show country picker dialog
     * @param context activity context
     * @param list list of countries
     * */
    fun showCountryPickerDialog(context: Context, list: MutableList<CountryCodeModel>,
                                countryCodeListener: CountryCodeListener){

        // custom dialog
        val dialog = Dialog(context)
        dialog.setContentView(R.layout.custom_country_popup)
        dialog.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT)

        val countryList: RecyclerView = dialog.findViewById(R.id.countryList)
        val cancelBtn: TextView = dialog.findViewById(R.id.cancelBtn)
        cancelBtn.setOnClickListener {
            dialog.dismiss()
        }


        countryList.layoutManager = LinearLayoutManager(context)
        val countryAdapter = CountryCodePickerAdapter(list)
        countryList.adapter = countryAdapter
        countryAdapter.countryCodeListener = object: CountryCodeListener {

            override fun onCountrySelect(valueModel: CountryCodeModel?) {
                dialog.dismiss()
                countryCodeListener.onCountrySelect(valueModel)
            }
        }


        dialog.show()

    }

}