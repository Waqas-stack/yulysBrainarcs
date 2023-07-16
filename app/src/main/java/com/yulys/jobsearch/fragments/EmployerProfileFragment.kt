package com.yulys.jobsearch.fragments

import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.Toast
import com.google.gson.Gson
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.FragmentEmployerProfileBinding
import com.yulys.jobsearch.databinding.FragmentProfileBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.EditProfileClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.CountryCodeListener
import com.yulys.jobsearch.model.CountryCodeModel
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import javax.inject.Inject

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class EmployerProfileFragment : Fragment(), OnClickListener {
    private lateinit var binding: FragmentEmployerProfileBinding
    private var param1: String? = null
    private var param2: String? = null
    @Inject
    lateinit var sessionManager: SessionManager

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment EmployerProfileFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            EmployerProfileFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEmployerProfileBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        setOnClick()
        return view
    }

    /**
     * function to initialize items
     * */
    private fun init() {
        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
        binding.toolbar.rightMostBtn.visibility = View.VISIBLE
        binding.toolbar.rightMostBtn.setImageResource(R.drawable.setting_icon)
        binding.toolbar.title.text = resources.getString(R.string.profile)

        binding.editEmail.setText(sessionManager.getValue(SessionManager.emailKey))

    }

    /**
     * function to set on Click Listeners
     * */
    private fun setOnClick(){
        binding.btnUpdate.setOnClickListener(this)
    }

    private fun editProfile(){
        if (binding.editEmail.text.isEmpty()){
            binding.editEmail.error = "Please enter email"
            binding.editEmail.requestFocus()
            return
        }
        if (binding.editCurrentPassword.text.isEmpty()){
            binding.editCurrentPassword.error = "Please enter password"
            binding.editCurrentPassword.requestFocus()
            return
        }
        if (binding.editNewPassword.text.isEmpty()){
            binding.editNewPassword.error = "Please enter new password"
            binding.editNewPassword.requestFocus()
            return
        }
        if (binding.editConfirmPassword.text.isEmpty()){
            binding.editConfirmPassword.error = "Please enter confirm password"
            binding.editConfirmPassword.requestFocus()
            return
        }
        if (binding.editNewPassword.text.toString() != binding.editConfirmPassword.text.toString()){
            binding.editConfirmPassword.error = "Password doesn't match with confirmation password"
            binding.editConfirmPassword.requestFocus()
            return
        }

        val paramsMap: MutableMap<String, Any> = HashMap()
        val userMap: MutableMap<String, Any> = HashMap()
        userMap["email"] = binding.editEmail.text.trim().toString()
        userMap["current_password"] = binding.editCurrentPassword.text.toString()
        userMap["password"] = binding.editNewPassword.text.toString()
        userMap["password_confirmation"] = binding.editConfirmPassword.text.toString()

        paramsMap["user"] = userMap
        val json = Gson().toJson(paramsMap)
        val requestBody: RequestBody = RequestBody.create("application/json".toMediaTypeOrNull(), json)

        EditProfileClass(sessionManager.getValue(SessionManager.tokenKey),
            sessionManager.getIntValue(SessionManager.userIdKey).toString(),
            requestBody, object : EditProfileClass.EditProfileListener {
                override fun status(loginResponse: LoginResponse) {
                    if (loginResponse.status == 200) {
                        Toast.makeText(requireContext(), loginResponse.message, Toast.LENGTH_SHORT).show()
                        loginResponse.data!![0].let { user ->
                            sessionManager.createUserSession(
                                user.id,
                                user.first_name,
                                user.last_name,
                                user.email,
                                user.role,
                                sessionManager.getValue(SessionManager.tokenKey),
                                false,
                                user.mobile_code,
                                user.mobile,
                                user.country,
                                user.state,
                                user.gender,
                                user.city,
                                user.address,
                                user.zipcode,
                                user.race,
                                user.vateran_status,
                                user.disability
                            )
                        }

                    } else {
                        Toast.makeText(requireContext(), loginResponse.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }).show(childFragmentManager, "EditProfile")

    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.btnUpdate -> {
                editProfile()
            }
        }
    }

}