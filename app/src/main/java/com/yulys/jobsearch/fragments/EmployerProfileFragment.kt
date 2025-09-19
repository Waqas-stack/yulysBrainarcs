package com.yulys.jobsearch.fragments

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.yulys.jobsearch.BuildConfig
import com.yulys.jobsearch.R
import com.yulys.jobsearch.activities.FullSizeImage
import com.yulys.jobsearch.activities.LoginOption
import com.yulys.jobsearch.databinding.FragmentEmployerProfileBinding
import com.yulys.jobsearch.databinding.FragmentProfileBinding
import com.yulys.jobsearch.dialogs.MyAlertDialogs
import com.yulys.jobsearch.importantFunctions.EditProfileClass
import com.yulys.jobsearch.importantFunctions.LoadingDialog
import com.yulys.jobsearch.interfaces.AlertDialogListener
import com.yulys.jobsearch.interfaces.CountryCodeListener
import com.yulys.jobsearch.interfaces.StatusListener
import com.yulys.jobsearch.model.CountryCodeModel
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.utils.Constants
import com.yulys.jobsearch.utils.SessionManager
import com.yulys.jobsearch.utils.Utils
import com.yulys.jobsearch.viewModels.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.regex.Pattern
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
    private val userViewModel: UserViewModel by viewModels()
    @Inject
    lateinit var sessionManager: SessionManager
    @Inject
    lateinit var loadingDialog: LoadingDialog
    private var myImagePath: String = ""
    private var cameraImageUri: Uri? = null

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
//        fun newInstance(param1: String, param2: String) =
//            EmployerProfileFragment().apply {
//                arguments = Bundle().apply {
//                    putString(ARG_PARAM1, param1)
//                    putString(ARG_PARAM2, param2)
//                }
//            }

        fun newInstance(param1: String, param2: String): EmployerProfileFragment {
            return EmployerProfileFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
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

//    private val requestStoragePermissionLauncherForImage =
//        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
//            if (isGranted) {
//                selectImage()
//            } else {
//                Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
//            }
//        }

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
        initUserViewModel()
        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        removeUserModelListeners()
    }

    /**
     * function to initialize items
     * */
    private fun init() {
        binding.toolbar.backBtn.setImageResource(R.drawable.yulys_icon)
        binding.toolbar.title.text = resources.getString(R.string.profile)

        binding.editEmail.setText(sessionManager.getValue(SessionManager.emailKey))
        binding.editFirstName.setText(sessionManager.getValue(SessionManager.firstNameKey))
        binding.editLastName.setText(sessionManager.getValue(SessionManager.lastNameKey))
        if (sessionManager.getValue(SessionManager.imageKey) != ""){
            sessionManager.getValue(SessionManager.imageKey).let{
                Glide.with(requireContext())
                    .load(it)
                    .placeholder(R.drawable.profile)
                    .into(binding.userImg)
            }
        }

        if (sessionManager.getBooleanValue(SessionManager.isSocialKey)){
            binding.passwordLay.visibility = View.GONE
//            binding.btnUpdate.visibility = View.GONE

            //Show Email not editable when social login
            binding.emailTitle.text = "Email"
            binding.editEmail.isFocusable = false
            binding.editEmail.isFocusableInTouchMode = false
            binding.editEmail.setTypeface(null, Typeface.BOLD)
            binding.editEmail.setBackgroundResource(android.R.color.transparent)
        }

    }

    /**
     * function to set on Click Listeners
     * */
    private fun setOnClick(){
        binding.btnUpdate.setOnClickListener(this)
        binding.btnDelete.setOnClickListener(this)
        binding.userImg.setOnClickListener(this)
        binding.cameraIconContainer.setOnClickListener(this)
        binding.showPasswordBtn.setOnClickListener(this)
        binding.shownewPasswordBtn.setOnClickListener(this)
        binding.showconfirmPasswordBtn.setOnClickListener(this)
    }




    // ✅ NEW: Unified function for image options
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
                    Constants.imageSelectOptionsList[1] -> { // Gallery → ✅ now using Photo Picker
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



    private fun editProfile(){
        if (binding.editEmail.text.isEmpty()){
            binding.editEmail.error = "Please enter email"
            binding.editEmail.requestFocus()
            return
        }
//        if (binding.editCurrentPassword.text.isEmpty()){
//            binding.editCurrentPassword.error = "Please enter password"
//            binding.editCurrentPassword.requestFocus()
//            return
//        }
        var nPass: RequestBody = "".toRequestBody("text/plain".toMediaTypeOrNull())
        var conPass: RequestBody = "".toRequestBody("text/plain".toMediaTypeOrNull())
        if (!sessionManager.getBooleanValue(SessionManager.isSocialKey)) { // if not social login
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
        val cPass: RequestBody = binding.editCurrentPassword.text.toString().toRequestBody("text/plain".toMediaTypeOrNull())

//        var imagePart: MultipartBody.Part? = null
//        if (myImagePath != "") {
//            val imageRequestBody = File(myImagePath).asRequestBody("image/*".toMediaTypeOrNull())
//            imagePart = MultipartBody.Part.createFormData("user[file]", File(myImagePath).name, imageRequestBody)
//        }


        var imagePart: MultipartBody.Part? = null
        if (!myImagePath.isNullOrEmpty()) {
            val file = File(myImagePath)
            if (file.exists() && file.length() > 0) {  // ✅ ensure file is valid
                val imageRequestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
                imagePart = MultipartBody.Part.createFormData("user[file]", file.name, imageRequestBody)
            } else {
                Log.e("EditProfile", "Invalid image file: $myImagePath")
            }
        }



        EditProfileClass(sessionManager.getValue(SessionManager.tokenKey),
            sessionManager.getIntValue(SessionManager.userIdKey).toString(),
            email = email, current_password = cPass, password = nPass,
            first_name = firstName, last_name = lastName,
            password_confirmation = conPass, isUserProfile = false , file_url = imagePart,
            myStatusListener = object : EditProfileClass.EditProfileListener {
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
            if (isLoading) {
                loadingDialog.show(childFragmentManager, "LoadingDialogChat")
            } else {
                if (loadingDialog.isAdded) {
                    loadingDialog.dismiss()
                }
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

//    private fun selectImage() {
//        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
//        intent.type = "image/*"
//        imageLauncher.launch(intent)
//    }



    private fun selectImage() {
        val intent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            // ✅ Android 13+ → Use modern Photo Picker
            Intent(MediaStore.ACTION_PICK_IMAGES)
        } else {
            // ✅ Fallback for older Android → still uses ACTION_PICK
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

//    private fun requestStoragePermission() {
//        if (Utils.shouldShowRequestPermissionRational(requireActivity())) {
//            MyAlertDialogs.showDialog(requireContext(),
//                "Permission Needed",
//                "Storage Permission is needed to get pdf document from your phone",
//                "ok", "", object : AlertDialogListener {
//                    override fun onNegativeClick() {}
//                    override fun onPositiveClick() {
//                        requestStoragePermissionLauncherForImage.launch(Utils.storagePermissions()[0])
//                    }
//                })
//
//        } else {
//            requestStoragePermissionLauncherForImage.launch(Utils.storagePermissions()[0])
//        }
//    }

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


            R.id.userImg -> showImageOptions(true)        // Camera + Gallery + View
            R.id.cameraIconContainer -> showImageOptions(false)

//            R.id.userImg -> {
//                MyAlertDialogs.showOptionsPickerDialog(requireContext(),
//                    Constants.imageSelectOptionsList, object : StatusListener {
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
//                                        requestStoragePermission()
//                                    }
//                                }
//                                Constants.imageSelectOptionsList[2] -> { // view Image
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
//                MyAlertDialogs.showOptionsPickerDialog(requireContext(),
//                    Constants.imageSelectOptionsList, object : StatusListener {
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
//                                        requestStoragePermission()
//                                    }
//                                }
//                            }
//                        }
//                    })
//            }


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




}