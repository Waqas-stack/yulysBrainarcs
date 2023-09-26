package com.yulys.jobsearch.activities

import android.os.Bundle
import android.text.Html
import android.text.method.ScrollingMovementMethod
import androidx.appcompat.app.AppCompatActivity
import com.yulys.jobsearch.databinding.ActivityProfileCompletionGuideBinding

class ProfileCompletionGuide: AppCompatActivity() {
    private lateinit var binding: ActivityProfileCompletionGuideBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileCompletionGuideBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.title.text = "Profile Completion Guide"

        binding.guideText.text = Html.fromHtml(
            "<p style=\"text-align: center;\"><span style=\"font-size:250pt;\"><b>Completing Your Job Seeker Profile on Yulys</b></span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:11pt;\">Introduction</span></strong></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Welcome to Yulys! To increase your chances of finding the perfect job, it&apos;s essential to complete your profile. This guide will walk you through the step-by-step process of filling out your profile to ensure that you&apos;re well-prepared to apply for jobs. Remember, a complete profile makes a strong impression on potential employers and you will automatically receive relevant job notifications matching your skills and profile details. It also provides you with a ready-to-use resume built through Yulys Resume Builder.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:11pt;\">Step 1: Log In</span></strong></p>\n" +
                    "<p><br></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Open the Yulys app and log in to your account using your email and password.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:11pt;\">Step 2: Access Your Profile</span></strong></p>\n" +
                    "<p><span style=\"font-size:11pt;\">After logging in, tap on the Profile option in the bottom right-hand corner of the screen to access your profile.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:11pt;\">Step 3: Personal Information</span></strong></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Here you will see multiple fields, fill them with your details. The mandatory fields are:</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><span style=\"font-size:11pt;\">First Name</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Last Name</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Country</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Mobile Number</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Profile Photo</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:11pt;\">Step 4: Complete Profile Details</span></strong></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Enter your relevant details and tap the &lsquo;Update&rsquo; button at the bottom.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:11pt;\">Step 5: Build Your Resume</span></strong></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Tap on the &lsquo;Build Resume&rsquo; option available in the burger menu on the upper right-hand side of the Yulys app.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:11pt;\">Step 6: Educational Background</span></strong></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Here you will see multiple options used to build your professional resume (downloadable) within a few seconds. Enter your data in the following fields to complete your resume:</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Education*</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Work Experience*</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Certificates</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Projects</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Awards &amp; Publications</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Skills*</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Languages*</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Hobbies</span></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Social Profiles</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Once all details have been entered, simply tap the &lsquo;Download Resume&rsquo; button at the bottom.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:11pt;\">Step 7: Apply for Jobs</span></strong></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Now that your profile is complete, you&apos;re ready to start applying for jobs. You can browse job listings, select the ones that match your qualifications and interests, and submit your applications using your own resume or the one you created via Yulys Resume Builder.</span></p>\n" +
                    "<p><br></p>\n" +
                    "<p><strong><span style=\"font-size:11pt;\">Why Completing Your Profile Matters</span></strong></p>\n" +
                    "<p><span style=\"font-size:11pt;\">Completing your profile is a crucial step in your job search journey. It helps employers to get a better understanding of your qualifications and experiences. A well-crafted profile can significantly increase your chances of landing your dream job. So, take the time to provide accurate and detailed information. Wishing you the best of luck with your job hunt/applications!</span></p>",
            Html.FROM_HTML_MODE_COMPACT
        )

        binding.toolbar.backBtn.setOnClickListener {
            finish()
        }
    }
}