package com.yulys.jobsearch.fragments

import android.os.Bundle
import android.text.Html
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.FragmentApplicationBinding
import com.yulys.jobsearch.databinding.FragmentBottomSheetBinding

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [BottomSheetFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class BottomSheetFragment : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentBottomSheetBinding
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_bottom_sheet, container, false)
        binding = FragmentBottomSheetBinding.inflate(inflater, container, false)
        val view = binding.root
        binding.title.text = "Profile Completion Guide"
        val nestedScrollView = binding.itemView
        val textView = nestedScrollView.findViewById<TextView>(R.id.guidetext)

        textView.setText( Html.fromHtml(
            "<p style=\"text-align: center;\"><span style=\"font-size:100pt;\"><b>Completing Your Job Seeker Profile on Yulys</b></span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:8pt;\">Introduction</span></strong></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Welcome to Yulys! To increase your chances of finding the perfect job, it&apos;s essential to complete your profile. This guide will walk you through the step-by-step process of filling out your profile to ensure that you&apos;re well-prepared to apply for jobs. Remember, a complete profile makes a strong impression on potential employers and you will automatically receive relevant job notifications matching your skills and profile details. It also provides you with a ready-to-use resume built through Yulys Resume Builder.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:8pt;\">Step 1: Log In</span></strong></p>\n" +
                    "<p><br></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Open the Yulys app and log in to your account using your email and password.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:8pt;\">Step 2: Access Your Profile</span></strong></p>\n" +
                    "<p><span style=\"font-size:8pt;\">After logging in, tap on the Profile option in the bottom right-hand corner of the screen to access your profile.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:8pt;\">Step 3: Personal Information</span></strong></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Here you will see multiple fields, fill them with your details. The mandatory fields are:</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><span style=\"font-size:8pt;\">First Name</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Last Name</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Country</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Mobile Number</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Profile Photo</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:8pt;\">Step 4: Complete Profile Details</span></strong></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Enter your relevant details and tap the &lsquo;Update&rsquo; button at the bottom.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:8pt;\">Step 5: Build Your Resume</span></strong></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Tap on the &lsquo;Build Resume&rsquo; option available in the burger menu on the upper right-hand side of the Yulys app.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:8pt;\">Step 6: Educational Background</span></strong></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Here you will see multiple options used to build your professional resume (downloadable) within a few seconds. Enter your data in the following fields to complete your resume:</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Education*</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Work Experience*</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Certificates</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Projects</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Awards &amp; Publications</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Skills*</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Languages*</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Hobbies</span></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Social Profiles</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Once all details have been entered, simply tap the &lsquo;Download Resume&rsquo; button at the bottom.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:8pt;\">Step 7: Apply for Jobs</span></strong></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Now that your profile is complete, you&apos;re ready to start applying for jobs. You can browse job listings, select the ones that match your qualifications and interests, and submit your applications using your own resume or the one you created via Yulys Resume Builder.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:8pt;\">Why Completing Your Profile Matters</span></strong></p>\n" +
                    "<p><span style=\"font-size:8pt;\">Completing your profile is a crucial step in your job search journey. It helps employers to get a better understanding of your qualifications and experiences. A well-crafted profile can significantly increase your chances of landing your dream job. So, take the time to provide accurate and detailed information. Wishing you the best of luck with your job hunt/applications!</span></p>",
            Html.FROM_HTML_MODE_COMPACT
        ))
        return view
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment BottomSheetFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            BottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}