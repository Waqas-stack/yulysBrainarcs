package com.yulys.jobsearch.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI.setupWithNavController
import androidx.navigation.ui.setupWithNavController
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityJobSeekerMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class JobSeekerMain : AppCompatActivity() {
    private lateinit var binding: ActivityJobSeekerMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJobSeekerMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
    }

    private fun init(){
        navController = Navigation.findNavController(this, R.id.jo_seeker_main_nav_host_fragment)
        binding.bottomNavigationView.setupWithNavController(navController)

    }
}