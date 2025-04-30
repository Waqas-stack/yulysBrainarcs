package com.yulys.jobsearch.importantFunctions

import android.content.Context
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import com.yulys.jobsearch.interfaces.CountryListener
import com.yulys.jobsearch.model.apiResponse.CountryData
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

    fun callFor(type: String, token: String, countryCode: String?, stateCode: String?){
        when(type){
            "country" -> countryAndStateViewModel.getCountries(token)
            "state" -> countryAndStateViewModel.getStates(token, countryCode!!)
            "city" -> countryAndStateViewModel.getCity(token, countryCode!!, stateCode!!)
        }
    }

    /**
     * function to initialize view model listeners
     * */
    fun initViewModel(){
        if (!::countryAndStateViewModel.isInitialized) {
            return
        }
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
                Countries.statesList?.add(0, CountryData("00","Select State"))
                Countries.statesList?.addAll(it.data)
                statusListener?.onStatus("${it.status} state")
            }else {
                statusListener?.onStatus(it.message)
            }
        }

        countryAndStateViewModel.cityResponse.observe(context as LifecycleOwner) {
            if (it.status == 200){
                Countries.cityList?.clear()
                Countries.cityList?.add(0, CountryData("00","Select City"))
                Countries.cityList?.addAll(it.data)
                statusListener?.onStatus("${it.status} city")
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
        countryAndStateViewModel.cityResponse.removeObservers(context as LifecycleOwner)
        countryAndStateViewModel.errorMessage.removeObservers(context as LifecycleOwner)
        countryAndStateViewModel.loading.removeObservers(context as LifecycleOwner)
    }
}