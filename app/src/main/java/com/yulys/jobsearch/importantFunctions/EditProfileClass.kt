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
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.viewModels.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MultipartBody
import okhttp3.RequestBody

@AndroidEntryPoint
class EditProfileClass(private val token: String,
                    private val userId: String, val email: RequestBody,
                       val first_name: RequestBody? = null, val last_name: RequestBody? = null, val gender: RequestBody? = null,
                       val country: RequestBody? = null, val state: RequestBody? = null, val city: RequestBody? = null, val address: RequestBody? = null,
                       val zipcode: RequestBody? = null, val race: RequestBody? = null, val vateran_status: RequestBody? = null, val disability: RequestBody? = null,
                       val mobile_code: RequestBody? = null, val mobile: RequestBody? = null, val current_password: RequestBody, val password: RequestBody,
                       val password_confirmation: RequestBody,
                       val documentUrl: MultipartBody.Part? = null,
                       val file_url: MultipartBody.Part? = null,
                       val isUserProfile: Boolean,
                       val myStatusListener: EditProfileListener?
): DialogFragment() {
    private lateinit var viewModel: ProfileViewModel
    private var statusListener: EditProfileListener? = null

    interface EditProfileListener{
        fun status(loginResponse: LoginResponse)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_logout_view, container, false)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        isCancelable = false
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]
        this.statusListener = myStatusListener
        initViewModel()
        if (isUserProfile) {
            viewModel.editProfile(
                token,
                userId,
                email,
                first_name!!,
                last_name!!,
                gender!!,
                country!!,
                state!!,
                city!!,
                address!!,
                zipcode!!,
                race!!,
                vateran_status!!,
                disability!!,
                mobile_code!!,
                mobile!!,
                current_password,
                password,
                password_confirmation,
                documentUrl,
                file_url
            )
        }else {
            viewModel.editProfile(
                token,
                userId,
                first_name!!,
                last_name!!,
                email,
                current_password,
                password,
                password_confirmation,
                file_url
            )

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
        viewModel.editProfileResponse.observe(viewLifecycleOwner) {
            statusListener?.status(it)
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) {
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
        viewModel.editProfileResponse.removeObservers(viewLifecycleOwner)
        viewModel.errorMessage.removeObservers(viewLifecycleOwner)
        viewModel.loading.removeObservers(viewLifecycleOwner)
    }

}