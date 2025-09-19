package com.yulys.jobsearch.fragments

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.text.InputType
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.view.Window
import android.widget.AdapterView
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.yulys.jobsearch.BuildConfig
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.FullSizeImage
import com.yulys.jobsearch.activities.LoginOption
import com.yulys.jobsearch.adapters.MySpinnerAdapter
import com.yulys.jobsearch.databinding.FragmentProfileBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.CountryAndStateClass
import com.yulys.jobsearch.importantFunctions.EditProfileClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.interfaces.CountryCodeListener
import com.yulys.jobsearch.interfaces.CountryListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.CountryCodeModel
import com.yulys.jobsearch.model.apiResponse.Certification
import com.yulys.jobsearch.model.apiResponse.CountryData
import com.yulys.jobsearch.model.apiResponse.Education
import com.yulys.jobsearch.model.apiResponse.Experience
import com.yulys.jobsearch.model.apiResponse.Hobbies
import com.yulys.jobsearch.model.apiResponse.Languages
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.model.apiResponse.Profile
import com.yulys.jobsearch.model.apiResponse.Projects
import com.yulys.jobsearch.model.apiResponse.Publications
import com.yulys.jobsearch.model.apiResponse.Skills
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.Countries
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.PostJobViewModel
import com.yulys.jobsearch.viewModels.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import de.hdodenhof.circleimageview.CircleImageView
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.regex.Pattern
import javax.inject.Inject


private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class ProfileFragment : Fragment(), OnClickListener, CountryListener {
    private lateinit var binding: FragmentProfileBinding
    private var param1: String? = null
    private var param2: String? = null
    private val userViewModel: UserViewModel by viewModels()
    private val postedViewModel: PostJobViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private val countriesAndState by lazy { CountryAndStateClass(requireActivity(), this) }
    private var countryCodeList: MutableList<CountryCodeModel> = mutableListOf()
    private var countryCode = ""
    private var myPdfPath: String = ""
    private var myImagePath: String = ""
    private var cameraImageUri: Uri? = null
    private lateinit var gender: String
    private lateinit var race: String
    private lateinit var veteranStatus: String
    private lateinit var disablity: String
    private lateinit var selectedCountry: String
    private lateinit var selectedStates: String
    private lateinit var selectedCity: String
    private var isLoadingDialogShowing = false
    private val csLoadingDialog by lazy { LoadingDialog() }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ProfileFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
//        fun newInstance(param1: String, param2: String) =
//            ProfileFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }

        fun newInstance(param1: String, param2: String): ProfileFragment {
            return ProfileFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
        }
    }

    private val pdfLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let {
                val pdfUri: Uri? = it.data
                pdfUri?.let { uri ->
                    val fileName = Utils.getPdfFileName(requireContext(), uri)
                    val fileExtension = Utils.getFileExtension(fileName)
                    if (fileExtension == "doc" || fileExtension == "docx" || fileExtension == "pdf") {
                        binding.resumeName.text = fileName
                        myPdfPath = Utils.getPathFromUri(requireContext(), uri, fileExtension).toString()
                    }else {
                        Toast.makeText(requireContext(), "please select document only", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private val imageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let {
                val imageUri: Uri? = it.data
                imageUri?.let { uri ->
                    myImagePath = Utils.getPathFromUri(requireContext(),uri,"image").toString()
                    binding.userImg.setImageURI(uri)
                }
            }
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { isSuccess ->
        if (isSuccess) {
            cameraImageUri?.let { uri ->
                myImagePath = Utils.getPathFromUri(requireContext(),uri,"image").toString()
                binding.userImg.setImageURI(uri)
            }
        } else {
            Log.d("ProfileFragment", "picture taken is cancelled or failed")
        }
    }

    private val requestStoragePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                selectPDF()
            } else {
                Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                openCamera()
            } else {
                Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestStoragePermissionLauncherForImage =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                selectImage()
            } else {
                Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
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
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        val view = binding.root

        init()
        setOnClick()
        setSpinners()
        setFromSession()
        callCountriesApi()
        initUserViewModel()
        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countriesAndState.removeViewModelListener()
        removeUserModelListeners()
    }

    /**
     * function to initialize items
     * */
    private fun init() {
        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
        binding.toolbar.title.text = resources.getString(R.string.profile)

        countryCodeList = Utils.loadJSONFromAsset(requireContext()) as MutableList<CountryCodeModel>

        if (sessionManager.getBooleanValue(SessionManager.isSocialKey)){
            binding.passwordLay.visibility = View.GONE

            //Show Email not editable when social login
            binding.emailTitle.text = "Email"
            binding.editEmail.isFocusable = false
            binding.editEmail.isFocusableInTouchMode = false
            binding.editEmail.setTypeface(null, Typeface.BOLD)
            binding.editEmail.setBackgroundResource(android.R.color.transparent)
        }

    }

    /**
     * function to set values from shared preference
     * */
    private fun setFromSession(){

        binding.editFirstName.setText(sessionManager.getValue(SessionManager.firstNameKey))
        binding.editLastName.setText(sessionManager.getValue(SessionManager.lastNameKey))
        binding.editEmail.setText(sessionManager.getValue(SessionManager.emailKey))
        binding.editPhone.setText(sessionManager.getValue(SessionManager.mobileKey))
        binding.editAddress.setText(sessionManager.getValue(SessionManager.addressKey))
        binding.editZipCode.setText(sessionManager.getValue(SessionManager.zipCodeKey))
        binding.resumeName.text = Utils.getFileNameFromLink(sessionManager.getValue(SessionManager.documentKey))

            if (sessionManager.getValue(SessionManager.imageKey) != ""){
            sessionManager.getValue(SessionManager.imageKey).let{
                Glide.with(requireContext())
                    .load(it)
                    .placeholder(R.drawable.profile)
                    .into(binding.userImg)
            }
        }

        ///// get the selected country code
        countryCodeList.find { it.dialCode == "+"+sessionManager.getValue(SessionManager.mobileCodeKey) }?.apply {
            binding.countryFlag.text = "${this.flag} ${this.dialCode}"
            countryCode = this.dialCode.toString().replace("+", "")
        }
        if (sessionManager.getValue(SessionManager.genderKey) != "") { // set old data from preference
            sessionManager.getValue(SessionManager.genderKey).let { gend ->
                gender = gend
                val selectedIndex: Int = Constants.genderList.indexOfFirst { it.lowercase() == gender.lowercase() }
                if (selectedIndex > -1) {
                    binding.spinnerGender.setSelection(selectedIndex)
                }
            }
        }
        if (sessionManager.getValue(SessionManager.raceKey) != "") { // set old data from preference
            sessionManager.getValue(SessionManager.raceKey).let { rac ->
                race = rac
                if (rac == "no_answer") {
                    binding.spinnerEthnicity.setSelection(6)
                } else {
                    val selectedIndex: Int = Constants.raceTypes.indexOfFirst { it.lowercase() == race.lowercase() }
                    if (selectedIndex > -1) {
                        binding.spinnerEthnicity.setSelection(selectedIndex)
                    }
                }
            }
        }
        if (sessionManager.getValue(SessionManager.veteranStatusKey) != "") { // set old data from preference
            sessionManager.getValue(SessionManager.veteranStatusKey).let { veteranStat ->
                veteranStatus = veteranStat
                if (veteranStat == "no_answer") {
                    binding.spinnerVeteran.setSelection(2)
                } else {
                    val selectedIndex: Int = Constants.veteranStatusTypes.indexOfFirst { it.lowercase() == veteranStatus.lowercase() }
                    if (selectedIndex > -1) {
                        binding.spinnerVeteran.setSelection(selectedIndex)
                    }
                }
            }
        }
        if (sessionManager.getValue(SessionManager.disabilityKey) != "") { // set old data from preference
            sessionManager.getValue(SessionManager.disabilityKey).let { disabi ->
                disablity = disabi
                if (disabi == "nothing") {
                    binding.spinnerDisability.setSelection(1)
                } else if(disabi == "no_choice"){
                    binding.spinnerDisability.setSelection(2)
                } else {
                    val selectedIndex: Int = Constants.veteranStatusTypes.indexOfFirst { it.lowercase() == disablity.lowercase() }
                    if (selectedIndex > -1) {
                        binding.spinnerDisability.setSelection(selectedIndex)
                    }
                }
            }
        }
    }

    /**
     * function to set on Click Listeners
     * */
    private fun setOnClick(){
        binding.countryFlag.setOnClickListener(this)
        binding.btnUpdate.setOnClickListener(this)
        binding.btnDelete.setOnClickListener(this)
        binding.resumeName.setOnClickListener(this)
        binding.userImg.setOnClickListener(this)
        binding.cameraIconContainer.setOnClickListener(this)
        binding.showPasswordBtn.setOnClickListener(this)
        binding.shownewPasswordBtn.setOnClickListener(this)
        binding.showconfirmPasswordBtn.setOnClickListener(this)
        binding.userImg.setOnClickListener(this)
    }



    private fun showImageOptions(includeViewOption: Boolean = true) {
        val options = if (includeViewOption) {
            Constants.imageSelectOptionsList
        } else {
            Constants.imageSelectOptionsList.take(2) // Camera + Gallery only
        }

        MyAlertDialogs.showOptionsPickerDialog(requireContext(), options, object : StatusListener {
            override fun onStatus(status: Pair<String, String>) {
                when (status.first) {
                    Constants.imageSelectOptionsList[0] -> { // Camera
                        if (Utils.checkCameraPermissions(requireContext())) {
                            openCamera()
                        } else {
                            requestCameraPermission()
                        }
                    }
                    Constants.imageSelectOptionsList[1] -> { // Gallery
                        selectImage()
                    }
                    Constants.imageSelectOptionsList[2] -> { // View Image
                        if (includeViewOption) {
                            val intent = Intent(requireContext(), FullSizeImage::class.java)
                            val img = sessionManager.getValue(SessionManager.imageKey)
                            if (img.isNotEmpty()) {
                                intent.putExtra("imageUri", Uri.parse(img))
                            } else {
                                intent.putExtra(
                                    "imageUri",
                                    Uri.parse("android.resource://${requireContext().packageName}/${R.drawable.profile}")
                                )
                            }
                            startActivity(intent)
                        }
                    }
                }
            }
        })
    }

    /**
     * function to set on spinners
     * */
    private fun setSpinners(){
        val customAdapter = MySpinnerAdapter(requireContext(), Constants.getSpinnerModel("genderList", null, null))
        binding.spinnerGender.adapter = customAdapter
        gender = Constants.genderList[0]
        binding.spinnerGender.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerGender.selectedItemPosition >= 0){
                    when(Constants.genderList[p2]){
                        "Male" -> gender = "male"
                        "Female" -> gender = "female"
                        "None Binary" -> gender = "none_binary"
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerEthnicity.adapter = MySpinnerAdapter(requireContext(), Constants.getSpinnerModel("raceTypes", null, null))
        race = Constants.raceTypes[0]
        binding.spinnerEthnicity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerEthnicity.selectedItemPosition >= 0){
                    when(Constants.raceTypes[p2]){
                        "Asian" -> race = "asian"
                        "American" -> race = "american"
                        "African American" -> race = "african_american"
                        "African" -> race = "african"
                        "European" -> race = "european"
                        "Other" -> race = "other"
                        "I don't wish to answer" -> race = "no_answer"
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerVeteran.adapter = MySpinnerAdapter(requireContext(), Constants.getSpinnerModel("veteranStatusTypes", null, null))
        veteranStatus = "no"
        binding.spinnerVeteran.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerVeteran.selectedItemPosition >= 0){
                    when(Constants.veteranStatusTypes[p2]){
                        "None" -> veteranStatus = "no"
                        "Yes" -> veteranStatus = "yes"
                        "No" -> veteranStatus = "no"
                        "I don't wish to answer" -> veteranStatus = "no_answer"
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerDisability.adapter = MySpinnerAdapter(requireContext(), Constants.getSpinnerModel("disabilityTypes", null, null))
        disablity = "nothing"
        binding.spinnerDisability.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerDisability.selectedItemPosition >= 0){
                    when(Constants.disabilityTypes[p2]){
                        "None" -> disablity = "nothing"
                        "Yes" -> disablity = "Yes"
                        "No" -> disablity = "nothing"
                        "I don't wish to answer" -> disablity = "no_choice"
                    }
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    /**
     * function to call country api if the singleton country list is empty
     * */
    private fun callCountriesApi(){
        if (Countries.countriesList!!.isEmpty()){ // call countries api
            countriesAndState.callFor("country", sessionManager.getValue(SessionManager.tokenKey), null, null)
        }else {
            setCountrySpinner()
        }
    }

    /**
     * function to set country spinner after api call
     * */
    private fun setCountrySpinner(){
        binding.spinnerCountry.adapter = MySpinnerAdapter(requireContext(), Constants.getSpinnerModel("country", null, Countries.countriesList))
        selectedCountry = Countries.countriesList!![0].code
        binding.spinnerCountry.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                if(binding.spinnerCountry.selectedItemPosition >= 0){
                    selectedCountry = Countries.countriesList!![p2].code
                    callStatesApi()
                }

            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
        if (sessionManager.getValue(SessionManager.countryKey) != "") { // set old data for update when coming from edit
            sessionManager.getValue(SessionManager.countryKey).let { country ->
                selectedCountry = country
                val selectedCountryIndex: Int = Countries.countriesList!!.indexOfFirst { it.code == country }
                if (selectedCountryIndex > -1) {
                    binding.spinnerCountry.setSelection(selectedCountryIndex)
                }
            }
        }else {
            callStatesApi()
        }
    }

    /**
     * function to call states api
     * */
    private fun callStatesApi(){
        countriesAndState.callFor("state", sessionManager.getValue(SessionManager.tokenKey), selectedCountry, null)
    }

    /**
     * function to set states spinner after selecting country
     * */
    private fun setStatesSpinner(){
        binding.spinnerState.adapter = MySpinnerAdapter(requireContext(), Constants.getSpinnerModel("states", null, Countries.statesList))
        if (Countries.statesList!!.size > 0){
            selectedStates = Countries.statesList!![0].code
            binding.spinnerState.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
                override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                    if(binding.spinnerState.selectedItemPosition >= 0){
                        selectedStates = Countries.statesList!![p2].code

                        if (Countries.statesList!![p2].code != "00"
                            && Countries.statesList!![p2].name != "Select State"){
                            callCityApi()
                        }
                    }

                }

                override fun onNothingSelected(p0: AdapterView<*>?) {}
            }
        }

        if (sessionManager.getValue(SessionManager.stateKey) != "") { // set old data for update when coming from edit
            sessionManager.getValue(SessionManager.stateKey).let { state ->
                selectedStates = state
                val selectedStateIndex: Int = Countries.statesList!!.indexOfFirst { it.code == state }
                if (selectedStateIndex > -1) {
                    binding.spinnerState.setSelection(selectedStateIndex)
                }

                if (::selectedStates.isInitialized && selectedStates == "N/A"){
                    Countries.cityList?.clear()
                    Countries.cityList?.add(0, CountryData("00","Select City"))
                    setCitySpinner()
                }
            }
        }else {
            if (Countries.statesList!!.size > 1) {
                selectedStates = Countries.statesList!![1].code
                callCityApi()
            }else {
                Toast.makeText(requireContext(), "states not found", Toast.LENGTH_SHORT).show()
                Countries.cityList?.clear()
                Countries.cityList?.add(0, CountryData("00","Select City"))
                setCitySpinner()
            }
            selectedStates = Countries.statesList!![0].code // set this method to handle first option of spinner as select state
        }
    }

    /**
     * function to call city api
     * */
    private fun callCityApi(){
        countriesAndState.callFor("city", sessionManager.getValue(SessionManager.tokenKey), selectedCountry, selectedStates)
    }

    /**
     * function to set city spinner after selecting state
     * */
    private fun setCitySpinner(){
        binding.spinnerCity.adapter = MySpinnerAdapter(requireContext(), Constants.getSpinnerModel("city", null, Countries.cityList))
        if (Countries.cityList!!.size > 0){
            selectedCity = Countries.cityList!![0].name
            binding.spinnerCity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
                override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {

                    if(binding.spinnerCity.selectedItemPosition >= 0){
                        selectedCity = Countries.cityList!![p2].name

                    }

                }

                override fun onNothingSelected(p0: AdapterView<*>?) {}
            }
        }
    }

    private fun editProfile(){
        if (binding.editEmail.text.isEmpty()){
            binding.editEmail.error = "Please enter email"
            binding.editEmail.requestFocus()
            return
        }
        if (binding.editFirstName.text.isEmpty()){
            binding.editFirstName.error = "Please enter first name"
            binding.editFirstName.requestFocus()
            return
        }
        if (binding.editLastName.text.isEmpty()){
            binding.editLastName.error = "Please enter last name"
            binding.editLastName.requestFocus()
            return
        }

        if (binding.countryFlag.text.isEmpty()){
            binding.editPhone.error = "Please Select Your Country"
            binding.editPhone.requestFocus()
            return
        }
        if (binding.editPhone.text.isEmpty()){
            binding.editPhone.error = "Please Enter Your Mobile Number"
            binding.editPhone.requestFocus()
            return
        }
        if (binding.editAddress.text.isEmpty()){
            binding.editAddress.error = "Please enter address"
            binding.editAddress.requestFocus()
            return
        }
        if (!sessionManager.getBooleanValue(SessionManager.isSocialKey)) {
            if (binding.editCurrentPassword.text.isEmpty()) {
                binding.editCurrentPassword.error = "Please enter password"
                binding.editCurrentPassword.requestFocus()
                return
            }
        }
        if (!::selectedStates.isInitialized || !::selectedCity.isInitialized) {
            Toast.makeText(requireContext(),"please select State & City",Toast.LENGTH_SHORT).show()
            return
        }
        if (selectedStates == "00"){
            selectedStates = "N/A"
        }
        if (selectedCity == "Select City"){
            selectedCity = "N/A"
        }

        var nPass: RequestBody = "".toRequestBody("text/plain".toMediaTypeOrNull())
        var conPass: RequestBody = "".toRequestBody("text/plain".toMediaTypeOrNull())
        if (!sessionManager.getBooleanValue(SessionManager.isSocialKey)){ // if not social login
            if (binding.editNewPassword.text.isEmpty() && binding.editConfirmPassword.text.isEmpty()){

                val reqBody = binding.editCurrentPassword.text.trim().toString().toRequestBody("text/plain".toMediaTypeOrNull())
                nPass = reqBody
                conPass = reqBody

            }else {
                if (binding.editNewPassword.text.isNotEmpty()){
                    val capitalLetterPattern = Pattern.compile(".*[A-Z].*")
                    val numberPattern = Pattern.compile(".*[0-9].*")
                    val specialCharacterPattern = Pattern.compile(".*[@#$%^&+=!].*")

                    when {

                        binding.editNewPassword.text.length < 8 ->{
                            binding.editNewPassword.error = "Password must include at least 8 characters, a capital letter, a number, and a special character"
                            binding.editNewPassword.requestFocus()
                            return
                        }
                        !capitalLetterPattern.matcher(binding.editNewPassword.text).matches() -> {
                            binding.editNewPassword.error = "Password must include at least 8 characters, a capital letter, a number, and a special character"
                            binding.editNewPassword.requestFocus()
                            return
                        }
                        !numberPattern.matcher(binding.editNewPassword.text).matches() -> {
                            binding.editNewPassword.error = "Password must include at least 8 characters, a capital letter, a number, and a special character"
                            binding.editNewPassword.requestFocus()
                            return
                        }
                        !specialCharacterPattern.matcher(binding.editNewPassword.text).matches() -> {
                            binding.editNewPassword.error = "Password must include at least 8 characters, a capital letter, a number, and a special character"
                            binding.editNewPassword.requestFocus()
                            return
                        }
                    }
                }

                if (binding.editNewPassword.text.toString() != binding.editConfirmPassword.text.toString()){
                    binding.editConfirmPassword.error = "Password doesn't match with confirmation password"
                    binding.editConfirmPassword.requestFocus()
                    return
                }
                nPass = binding.editNewPassword.text.trim().toString().toRequestBody("text/plain".toMediaTypeOrNull())
                conPass = binding.editConfirmPassword.text.trim().toString().toRequestBody("text/plain".toMediaTypeOrNull())

            }
        }

        val email: RequestBody = binding.editEmail.text.trim().toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val firstName: RequestBody = binding.editFirstName.text.trim().toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val lastName: RequestBody = binding.editLastName.text.trim().toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val genderR: RequestBody = gender.toRequestBody("text/plain".toMediaTypeOrNull())
        val country: RequestBody = selectedCountry.toRequestBody("text/plain".toMediaTypeOrNull())
        val state: RequestBody = selectedStates.toRequestBody("text/plain".toMediaTypeOrNull())
        val city: RequestBody = selectedCity.toRequestBody("text/plain".toMediaTypeOrNull())
        val address: RequestBody = binding.editAddress.text.trim().toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val zip: RequestBody = binding.editZipCode.text.trim().toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val raceR: RequestBody = race.toRequestBody("text/plain".toMediaTypeOrNull())
        val veteran: RequestBody = veteranStatus.toRequestBody("text/plain".toMediaTypeOrNull())
        val disablityR: RequestBody = disablity.toRequestBody("text/plain".toMediaTypeOrNull())
        val countryCodeR: RequestBody = countryCode.toRequestBody("text/plain".toMediaTypeOrNull())
        val mobile: RequestBody = binding.editPhone.text.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val cPass: RequestBody = binding.editCurrentPassword.text.toString().toRequestBody("text/plain".toMediaTypeOrNull())

//        var imagePart: MultipartBody.Part? = null
//        if (myImagePath != "") {
//            val imageRequestBody = File(myImagePath).asRequestBody("image/*".toMediaTypeOrNull())
//            imagePart = MultipartBody.Part.createFormData("user[file]", File(myImagePath).name, imageRequestBody)
//        }

        var imagePart: MultipartBody.Part? = null
        if (!myImagePath.isNullOrEmpty()) {
            val file = File(myImagePath)
            if (file.exists() && file.length() > 0) {  // ensure file is valid
                val imageRequestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
                imagePart = MultipartBody.Part.createFormData("user[file]", file.name, imageRequestBody)
            } else {
                Log.e("ProfileFragment", "Invalid image file: $myImagePath")
            }
        }


        var filePart: MultipartBody.Part? = null
        if (myPdfPath != ""){
            val fileRequestBody = File(myPdfPath).asRequestBody("application/*".toMediaTypeOrNull())
            filePart = MultipartBody.Part.createFormData("user[document]", File(myPdfPath).name, fileRequestBody)
        }
        EditProfileClass(sessionManager.getValue(SessionManager.tokenKey),
            sessionManager.getIntValue(SessionManager.userIdKey).toString(),
            email, firstName, lastName, genderR, country, state, city, address,zip,
            raceR, veteran, disablityR, countryCodeR, mobile, cPass, nPass, conPass,null, imagePart,true,
            object : EditProfileClass.EditProfileListener {
                override fun status(loginResponse: LoginResponse) {
                    if (loginResponse.status == 200) {
                        binding.editCurrentPassword.setText("")
                        binding.editNewPassword.setText("")
                        binding.editConfirmPassword.setText("")
                        Toast.makeText(requireContext(), loginResponse.message, Toast.LENGTH_SHORT).show()
                        loginResponse.data!![0].let { user ->
                            sessionManager.createUserSession(
                                user.id,
                                user.first_name,
                                user.last_name,
                                user.email,
                                user.role,
                                sessionManager.getValue(SessionManager.tokenKey),
                                sessionManager.getBooleanValue(SessionManager.isSocialKey),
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
                                user.disability,
                                user.file_url,
                                user.document_url
                            )
                        }

                    } else {
                        Toast.makeText(requireContext(), loginResponse.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }).show(childFragmentManager, "EditProfile")

    }

    /**
     * function to initialize user detail view model listeners
     * */
    private fun initUserViewModel(){
        userViewModel.userResponse.observe(viewLifecycleOwner) {
            if (it.status == 200) {
                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                sessionManager.logoutUser()
            } else {
                Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
            }
        }

        userViewModel.errorMessage.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }

        userViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
//            if (isLoading) {
//                loadingDialog.show(childFragmentManager, "LoadingDialogChat")
//            } else {
//                loadingDialog.dismiss()
//            }
            val tag = "LoadingDialogChat"
            val fragment = childFragmentManager.findFragmentByTag(tag) as? LoadingDialog

            try {
                if (isLoading) {
                    if (fragment == null || !fragment.isAdded) {
                        if (!childFragmentManager.isStateSaved) {
                            val loadingDialog = LoadingDialog()
                            loadingDialog.show(childFragmentManager, tag)
                        }
                    }
                } else {
                    fragment?.let {
                        if (it.isVisible && !childFragmentManager.isStateSaved) {
                            it.dismissAllowingStateLoss()
                        }
                    }
                }
            } catch (e: Exception) {
                // Handle exceptions to avoid crashes
                e.printStackTrace()
                // Optionally log the exception or show a user-friendly message
            }

        }
    }

    /**
     * function to remove user detail view model callback listeners
     * */
    private fun removeUserModelListeners(){
        userViewModel.userResponse.removeObservers(viewLifecycleOwner)
        userViewModel.errorMessage.removeObservers(viewLifecycleOwner)
        userViewModel.loading.removeObservers(viewLifecycleOwner)
    }

    private fun selectPDF() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "application/*"
        pdfLauncher.launch(intent)
    }

//    private fun selectImage() {
//        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
//        intent.type = "image/*"
//        imageLauncher.launch(intent)
//    }

    private fun selectImage() {
        val intent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            // ✅ Android 13+ → Photo Picker
            Intent(MediaStore.ACTION_PICK_IMAGES)
        } else {
            // ✅ Android 12 and below → Standard gallery picker
            Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        }
        imageLauncher.launch(intent)
    }

//    private fun openCamera(){
//        val imageFile = Utils.createTempImageFile(requireContext())
//        cameraImageUri = FileProvider.getUriForFile(requireContext(),  "${BuildConfig.APPLICATION_ID}.provider", imageFile)
//        takePictureLauncher.launch(cameraImageUri)
//    }

    private fun openCamera() {
        val imageFile = Utils.createTempImageFile(requireContext())
        cameraImageUri = FileProvider.getUriForFile(
            requireContext(),
            "${BuildConfig.APPLICATION_ID}.provider",
            imageFile
        )
        takePictureLauncher.launch(cameraImageUri)
    }

    private fun requestStoragePermission(type: String) {
        if (Utils.shouldShowRequestPermissionRational(requireActivity())) {
            MyAlertDialogs.showDialog(requireContext(),
                "Permission Needed",
                "Storage Permission is needed to get pdf document from your phone",
                "ok", "", object : AlertDialogListener {
                    override fun onNegativeClick() {}
                    override fun onPositiveClick() {
                        when(type){
                            "pdf" -> requestStoragePermissionLauncher.launch(Utils.storagePermissions()[0])
                            "image" -> requestStoragePermissionLauncherForImage.launch(Utils.storagePermissions()[0])
                        }
                    }
                })

        } else {
            when(type){
                "pdf" -> requestStoragePermissionLauncher.launch(Utils.storagePermissions()[0])
                "image" -> requestStoragePermissionLauncherForImage.launch(Utils.storagePermissions()[0])
            }
        }
    }

    private fun requestCameraPermission() {
        if (Utils.shouldShowRequestPermissionRationalForCamera(requireActivity())) {
            MyAlertDialogs.showDialog(requireContext(),
                "Permission Needed",
                "Camera Permission is needed to get Picture from camera",
                "ok", "", object : AlertDialogListener {
                    override fun onNegativeClick() {}
                    override fun onPositiveClick() {
                        requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                })

        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onClick(p0: View?) {
        when(p0?.id){
            R.id.countryFlag -> {
                MyAlertDialogs.showCountryPickerDialog(requireContext(), countryCodeList, object : CountryCodeListener {
                    override fun onCountrySelect(valueModel: CountryCodeModel?) {
                        binding.countryFlag.text = "${valueModel?.flag} ${valueModel?.dialCode}"
                        countryCode = valueModel?.dialCode.toString().replace("+", "")
                    }
                })
            }
            R.id.btnUpdate -> {
                editProfile()
            }
            R.id.btnDelete -> {
                MyAlertDialogs.showDialog(requireContext(),"Alert",
                    "Are you sure you want to delete your account?",
                    "Yes","No",object : AlertDialogListener{
                        override fun onPositiveClick() {
                            // call delete account api
                            userViewModel.deleteUserAccount(sessionManager.getValue(SessionManager.tokenKey),
                                sessionManager.getIntValue(SessionManager.userIdKey).toString())
                        }

                        override fun onNegativeClick() {

                        }
                    })
            }










            R.id.resumeName -> {
                if (Utils.checkStoragePermissions(requireContext())) {
                    selectPDF()
                }else {
                    requestStoragePermission("pdf")
                }
            }


//            R.id.userImg -> {
//
//                MyAlertDialogs.showOptionsPickerDialog(requireContext(),
//                    Constants.imageSelectOptionsList, object : StatusListener{
//                        override fun onStatus(status: Pair<String, String>) {
//                            when(status.first){
//                                Constants.imageSelectOptionsList[0] -> { // Camera
//                                    if (Utils.checkCameraPermissions(requireContext())) {
//                                        openCamera()
//                                    }else {
//                                        requestCameraPermission()
//                                    }
//                                }
//                                Constants.imageSelectOptionsList[1] -> { // gallery
//                                    if (Utils.checkStoragePermissions(requireContext())) {
//                                        selectImage()
//                                    }else {
//                                        requestStoragePermission("image")
//                                    }
//                                }
//                                Constants.imageSelectOptionsList[2] -> { // view Image
////                                    showImageDialog()
//                                    val intent = Intent(requireContext(), FullSizeImage::class.java)
//                                    if (sessionManager.getValue(SessionManager.imageKey) != "") {
//                                        sessionManager.getValue(SessionManager.imageKey).let {
//                                            intent.putExtra("imageUri",
//                                                Uri.parse(it))
//                                        }
//                                    }else{
//                                        intent.putExtra("imageUri", Uri.parse("android.resource://${requireContext().packageName}/${R.drawable.profile}"))
//                                    }
//                                    startActivity(intent)
//                                }
//                            }
//                        }
//                    })
//            }
//            R.id.cameraIconContainer -> {
//
//                MyAlertDialogs.showOptionsPickerDialog(requireContext(),
//                    Constants.imageSelectOptionsList, object : StatusListener{
//                        override fun onStatus(status: Pair<String, String>) {
//                            when(status.first){
//                                Constants.imageSelectOptionsList[0] -> { // Camera
//                                    if (Utils.checkCameraPermissions(requireContext())) {
//                                        openCamera()
//                                    }else {
//                                        requestCameraPermission()
//                                    }
//                                }
//                                Constants.imageSelectOptionsList[1] -> { // gallery
//                                    if (Utils.checkStoragePermissions(requireContext())) {
//                                        selectImage()
//                                    }else {
//                                        requestStoragePermission("image")
//                                    }
//                                }
//                            }
//                        }
//                    })
//            }


            R.id.userImg ->showImageOptions(true)
            R.id.cameraIconContainer -> showImageOptions(true)



            R.id.showPasswordBtn -> {
                val cursorPosition = binding.editCurrentPassword.selectionStart
                if (binding.editCurrentPassword.transformationMethod == PasswordTransformationMethod.getInstance()) {
                    (p0 as ImageView).setImageResource(R.drawable.eye_close)
                    // Show Password
                    binding.editCurrentPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                } else {
                    (p0 as ImageView).setImageResource(R.drawable.eye_open)
                    // Hide Password
                    binding.editCurrentPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                }
                binding.editCurrentPassword.setSelection(cursorPosition)
            }
            R.id.shownewPasswordBtn -> {
                val cursorPosition = binding.editNewPassword.selectionStart
                if (binding.editNewPassword.transformationMethod == PasswordTransformationMethod.getInstance()) {
                    (p0 as ImageView).setImageResource(R.drawable.eye_close)
                    // Show Password
                    binding.editNewPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                } else {
                    (p0 as ImageView).setImageResource(R.drawable.eye_open)
                    // Hide Password
                    binding.editNewPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                }
                binding.editNewPassword.setSelection(cursorPosition)
            }
            R.id.showconfirmPasswordBtn -> {
                val cursorPosition = binding.editConfirmPassword.selectionStart
                if (binding.editConfirmPassword.transformationMethod == PasswordTransformationMethod.getInstance()) {
                    (p0 as ImageView).setImageResource(R.drawable.eye_close)
                    // Show Password
                    binding.editConfirmPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                } else {
                    (p0 as ImageView).setImageResource(R.drawable.eye_open)
                    // Hide Password
                    binding.editConfirmPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                }
                binding.editConfirmPassword.setSelection(cursorPosition)
            }
        }
    }




    private fun showPasswordPrompt() {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            hint = "Enter your password"
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Confirm Password")
            .setView(input)
            .setPositiveButton("Delete") { _, _ ->
                val enteredPassword = input.text.toString()
                if (enteredPassword.isNotEmpty()) {
                    // TODO: verify password via API before deletion
//                    userViewModel.verifyPasswordAndDeleteAccount(
//                        token = sessionManager.getValue(SessionManager.tokenKey),
//                        userId = sessionManager.getIntValue(SessionManager.userIdKey).toString(),
//                        password = enteredPassword
//                    )
                } else {
                    Toast.makeText(requireContext(), "Password cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }



    private fun showImageDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_image)
        dialog.window?.setBackgroundDrawableResource(android.R.color.background_light)

        val enlargedImage: CircleImageView = dialog.findViewById(R.id.enlargedImageView)

        if (sessionManager.getValue(SessionManager.imageKey) != "") {
            sessionManager.getValue(SessionManager.imageKey).let {
                Glide.with(requireContext())
                    .load(it)
                    .placeholder(R.drawable.profile)
                    .into(enlargedImage)
            }
        }else{
            enlargedImage.setImageResource(R.drawable.profile) // Set your image resource here
        }

        dialog.show()
    }

    /**
     * callback function to for country & state listener
     * @param status api status parameter along with type (country or state)
     * */
    override fun onStatus(status: String) {
        when(status){
            "200 country" -> setCountrySpinner()
            "200 state" -> setStatesSpinner()
            "200 city" -> {
                setCitySpinner()
                sessionManager.getValue(SessionManager.cityKey).let { city ->
                    selectedCity = city
                    val selectedCityIndex: Int = Countries.cityList!!.indexOfFirst { it.name.lowercase() == city.lowercase() }
                    if (selectedCityIndex > -1) {
                        selectedCity = Countries.cityList!![selectedCityIndex].name
                        binding.spinnerCity.setSelection(selectedCityIndex)
                    }
                    if (selectedStates == "N/A"){
                        binding.spinnerState.setSelection(0)
                    }
                }
            }
            else -> Toast.makeText(requireContext(), "$status", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStart() {
        super.onStart()
        binding.editCurrentPassword.setText("")
    }

    override fun onLoading(isLoading: Boolean){
//        val loadingDialog = childFragmentManager.findFragmentByTag("LoadingDialog2") as? LoadingDialog
//
//        if (isLoading) {
//            if (loadingDialog == null && !isLoadingDialogShowing) {
//                val newLoadingDialog = LoadingDialog()
//                newLoadingDialog.show(childFragmentManager, "LoadingDialog2")
//                isLoadingDialogShowing = true
//            }
//        } else {
//            if (loadingDialog != null && isLoadingDialogShowing) {
//                loadingDialog.dismiss()
//                isLoadingDialogShowing = false
//            }
//        }

        val loadingDialog = childFragmentManager.findFragmentByTag("LoadingDialog2") as? LoadingDialog

        if (isLoading) {
            if (loadingDialog == null && !isLoadingDialogShowing && isStateSaved) {
                val newLoadingDialog = LoadingDialog()
                newLoadingDialog.show(childFragmentManager, "LoadingDialog2")
                isLoadingDialogShowing = true
            }
        } else {
            if (loadingDialog != null && isLoadingDialogShowing && !isStateSaved) {
                loadingDialog.dismissAllowingStateLoss()
                isLoadingDialogShowing = false
            }
        }
    }
}