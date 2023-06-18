package com.yulys.jobsearch.importantFunctions

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.yulys.jobsearch.R
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.viewModels.BookMarkViewModel
import com.yulys.jobsearch.viewModels.LogoutViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BookMarkClass(private val token: String,
                    private val slug: String,
                    private val isRemoveBookMark: Boolean,
                    private val myStatusListener: StatusListener): DialogFragment() {
    private lateinit var viewModel: BookMarkViewModel
    private var statusListener: StatusListener? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_logout_view, container, false)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT));
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[BookMarkViewModel::class.java]
        this.statusListener = myStatusListener
        initViewModel()
        if (isRemoveBookMark){
            viewModel.removeBookMark(token, slug)
        }else {
            viewModel.bookMark(token, slug)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeViewModelListener()
    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        viewModel.bookMarkResponse.observe(viewLifecycleOwner) {
            if (it.status == 200){
                statusListener?.onStatus(it.message!!)
            }else {
                statusListener?.onStatus(it.message!!)
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) {
            statusListener?.onStatus(it)
            Toast.makeText(context, "$it", Toast.LENGTH_SHORT).show()
        }

        viewModel.loading.observe(viewLifecycleOwner) {
            if (!it) {
                dismiss()
            }
        }
    }

    /**
     * function to remove view model listeners
     * */
    fun removeViewModelListener(){
        viewModel.bookMarkResponse.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

}