package com.yulys.jobsearch.activities

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityFullSizeImageBinding
import com.yulys.jobsearch.databinding.ActivityIntroBinding

class FullSizeImage : AppCompatActivity() {
    private lateinit var binding: ActivityFullSizeImageBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFullSizeImageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.backBtn.visibility = View.INVISIBLE
        binding.toolbar.rightCrossIcon.visibility = View.VISIBLE
        binding.toolbar.title.visibility = View.INVISIBLE



        binding.toolbar.rightCrossIcon.setOnClickListener{
            finish()
        }

        val imageUri = intent.getParcelableExtra<Uri>("imageUri")
        Log.d("imageUri", imageUri.toString())

        Glide.with(this)
            .load(imageUri)
            .placeholder(R.drawable.profile)
            .into(binding.fullSizeImageView)
    }
}