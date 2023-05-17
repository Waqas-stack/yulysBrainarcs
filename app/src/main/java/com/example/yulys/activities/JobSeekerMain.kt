package com.example.yulys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.findNavController
import androidx.navigation.ui.NavigationUI.setupWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.yulys.R
import com.example.yulys.databinding.ActivityJobSeekerMainBinding
import com.example.yulys.utils.SessionManager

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