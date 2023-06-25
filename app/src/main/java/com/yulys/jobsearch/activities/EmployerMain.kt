package com.yulys.jobsearch.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.navigation.ui.setupWithNavController
import com.yulys.jobsearch.R
import com.yulys.jobsearch.databinding.ActivityEmployerMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EmployerMain : AppCompatActivity() {
    private lateinit var binding: ActivityEmployerMainBinding
    private lateinit var navController: NavController
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmployerMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        init()
    }

    private fun init(){
        navController = Navigation.findNavController(this, R.id.employer_main_nav_host_fragment)
        binding.bottomNavigationView.setupWithNavController(navController)

        binding.postJobBtn.setOnClickListener {
            val intent = Intent(this@EmployerMain, PostJob::class.java)
            startActivity(intent)
        }

    }

}