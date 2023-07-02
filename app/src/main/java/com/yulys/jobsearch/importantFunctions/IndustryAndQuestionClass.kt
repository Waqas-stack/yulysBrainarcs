package com.yulys.jobsearch.importantFunctions

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.yulys.jobsearch.R
import com.yulys.jobsearch.interfaces.IndustryAndQuestionListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.apiResponse.IndustriesFull
import com.yulys.jobsearch.model.apiResponse.Questions
import com.yulys.jobsearch.viewModels.BookMarkViewModel
import com.yulys.jobsearch.viewModels.IndustryAndQuestionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class IndustryAndQuestionClass(private val token: String,
                    private val myStatusListener: IndustryAndQuestionListener
): DialogFragment() {
    private lateinit var industryViewModel: IndustryAndQuestionViewModel
    private var statusListener: IndustryAndQuestionListener? = null
    private var industryList: MutableList<IndustriesFull>? = mutableListOf()
    private var questionList: MutableList<Questions>? = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_logout_view, container, false)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        industryViewModel = ViewModelProvider(this)[IndustryAndQuestionViewModel::class.java]
        this.statusListener = myStatusListener
        initViewModel()
        industryViewModel.industryAndQuestion(token)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListener()
    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        industryViewModel.industryResponse.observe(viewLifecycleOwner) {
            if (it.status == 200){
                try {
                    industryList?.addAll(it.data[1] as Collection<IndustriesFull>)
                    questionList?.addAll(it.data[3] as Collection<Questions>)
                    statusListener?.onStatus(industryList!!, questionList!!)
                }catch (e: Exception){
                    Log.d("industryAndQuestion", e.message.toString())
                }
            }else {
                Toast.makeText(context, "${it.message}", Toast.LENGTH_SHORT).show()
            }
        }

        industryViewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(context, "$it", Toast.LENGTH_SHORT).show()
        }

        industryViewModel.loading.observe(viewLifecycleOwner) {
            if (!it) {
                dismiss()
            }
        }
    }

    /**
     * function to remove view model listeners
     * */
    fun removeViewModelListener(){
        industryViewModel.industryResponse.removeObservers(viewLifecycleOwner)
        industryViewModel.errorMessage.removeObservers(viewLifecycleOwner)
        industryViewModel.loading.removeObservers(viewLifecycleOwner)
    }

}