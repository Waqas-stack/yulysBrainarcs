package com.yulys.jobsearch.importantFunctions

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.os.PersistableBundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import com.yulys.jobsearch.interfaces.CountryListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.utils.Countries
import com.yulys.jobsearch.viewModels.CountryAndStateViewModel

class CountryAndStateClass {
    var context: Context? = null
    var statusListener: CountryListener? = null
    private lateinit var countryAndStateViewModel: CountryAndStateViewModel

    constructor(context: Context, statusListener: CountryListener){
        this.context = context
        this.statusListener = statusListener
        val viewModelProvider = ViewModelProvider(context as ComponentActivity)
        countryAndStateViewModel = viewModelProvider[CountryAndStateViewModel::class.java]
        initViewModel()
    }

    fun callFor(isCountry: Boolean, token: String, countryCode: String?){
        when(isCountry){
            true -> countryAndStateViewModel.getCountries(token)
            false -> countryAndStateViewModel.getStates(token, countryCode!!)
        }
    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        countryAndStateViewModel.countryResponse.observe(context as LifecycleOwner) {
            if (it.status == 200){
                Countries.countriesList?.clear()
                Countries.countriesList?.addAll(it.data)
                statusListener?.onStatus("${it.status} country")
            }else {
                statusListener?.onStatus(it.message)
            }
        }

        countryAndStateViewModel.statesResponse.observe(context as LifecycleOwner) {
            if (it.status == 200){
                Countries.statesList?.clear()
                Countries.statesList?.addAll(it.data)
                statusListener?.onStatus("${it.status} state")
            }else {
                statusListener?.onStatus(it.message)
            }
        }

        countryAndStateViewModel.errorMessage.observe(context as LifecycleOwner) {
            statusListener?.onStatus(it)
            Toast.makeText(context, "$it", Toast.LENGTH_SHORT).show()
        }

        countryAndStateViewModel.loading.observe(context as LifecycleOwner) {

            statusListener?.onLoading(it)
        }
    }

    /**
     * function to remove view model listeners
     * */
    fun removeViewModelListener(){
        countryAndStateViewModel.countryResponse.removeObservers(context as LifecycleOwner)
        countryAndStateViewModel.statesResponse.removeObservers(context as LifecycleOwner)
        countryAndStateViewModel.errorMessage.removeObservers(context as LifecycleOwner)
        countryAndStateViewModel.loading.removeObservers(context as LifecycleOwner)
    }
}