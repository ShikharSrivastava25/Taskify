package com.example.taskify.Activity

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.taskify.R
import com.example.taskify.databinding.ActivityMyProfileBinding
import com.example.taskify.firebase.Firestore
import com.example.taskify.models.User
import com.example.taskify.utils.CONSTANTS
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import java.io.IOException

class MyProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityMyProfileBinding
    private var mProfileImageURL : String = ""
    private lateinit var mUserDetails : User

//    companion object {
//        private const val READ_STORAGE_PERMISSION_CODE = 1
//        const val PICK_IMAGE_REQUEST_CODE = 2
//        private const val MANAGE_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE = 3
//    }

    private var mSelectedImageFileUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyProfileBinding.inflate(layoutInflater)

        setupActionBar()
        Firestore().loadUserData(this)


        // Launch the popup for permission access to media files
        binding.ivUserImage.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (Environment.isExternalStorageManager()) {
                    CONSTANTS.showImageChooser(this)
                } else {
                    try {
                        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                            data = Uri.fromParts("package", packageName, null)
                            startActivityForResult(this, CONSTANTS.MANAGE_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE)
                        }
                    } catch (e: Exception) {
                        Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION).apply {
                            startActivityForResult(this, CONSTANTS.MANAGE_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE)
                        }
                    }
                }
            } else {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                    CONSTANTS.showImageChooser(this)
                } else {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), CONSTANTS.READ_STORAGE_PERMISSION_CODE)
                }
            }
        }

        binding.btnUpdate.setOnClickListener {
            if (mSelectedImageFileUri != null) {
                uploadUserImage()
            } else {
                showProgressDialog("Please wait...")
                updateUserProfileData()
            }
        }

        setContentView(binding.root)
    }


    // This function runs automatically after the user has agree/deny permission to access media files
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CONSTANTS.READ_STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                CONSTANTS.showImageChooser(this)
            } else {
                Toast.makeText(this, "Oops! You denied the permission for storage. Please make changes in the settings of the app", Toast.LENGTH_LONG).show()
            }
        }
    }

    

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == CONSTANTS.PICK_IMAGE_REQUEST_CODE && data?.data != null) {
            mSelectedImageFileUri = data.data

            try {
                val imagePlace = binding.ivUserImage
                Glide.with(this).load(mSelectedImageFileUri).centerCrop().placeholder(R.drawable.ic_user_place_holder).into(imagePlace)
            } catch (e: IOException) {
                e.printStackTrace()
                Toast.makeText(this, "Image selection failed", Toast.LENGTH_SHORT).show()
            }
        } else if (requestCode == CONSTANTS.MANAGE_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
                CONSTANTS.showImageChooser(this)
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupActionBar() {
        setSupportActionBar(binding.toolbarMyProfileActivity)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_ios_24)
            actionBar.title = "My Profile"
        }
        binding.toolbarMyProfileActivity.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    fun setUserDataInUI(user: User) {
        mUserDetails = user

        val imagePlace = binding.ivUserImage
        Glide.with(this).load(user.image).centerCrop().placeholder(R.drawable.ic_user_place_holder).into(imagePlace)
        binding.etName.setText(user.name)
        binding.etEmail.setText(user.email)
        if (user.mobile != 0L) {
            binding.etMobile.setText(user.mobile.toString())
        }
    }

    private fun uploadUserImage() {
        showProgressDialog("Please wait...")

        if (mSelectedImageFileUri != null) {
            // Storing the URI with a unique identity in the storage
            val sRef : StorageReference = FirebaseStorage.getInstance().reference
                .child("USER_IMAGE" + System.currentTimeMillis()
                        + "." + CONSTANTS.getFileExtension(this, mSelectedImageFileUri))

            // Actually putting the image in the storage
            sRef.putFile(mSelectedImageFileUri!!).addOnSuccessListener { taskSnapshot ->
                Log.i("Firebase Image URL", taskSnapshot.metadata!!.reference!!.downloadUrl.toString())

                // getting the URL from the storage and setting it as Profile Picture of user
                taskSnapshot.metadata!!.reference!!.downloadUrl.addOnSuccessListener { uri ->
                    mProfileImageURL = uri.toString()

                    updateUserProfileData()
                }
            }.addOnFailureListener { exception ->
                Toast.makeText(this, exception.message, Toast.LENGTH_SHORT).show()
                hideProgressDialog()
            }
        }
    }

    private fun updateUserProfileData() {
        val userHashMap = HashMap<String, Any>()
        var anyChangesMade = false

        if (mProfileImageURL.isNotEmpty() && mProfileImageURL != mUserDetails.image) {
            userHashMap["image"] = mProfileImageURL
            anyChangesMade = true
        }

        if (binding.etName.text.toString() != mUserDetails.name) {
            userHashMap["name"] = binding.etName.text.toString()
            anyChangesMade = true
        }

        if (binding.etMobile.text.toString() != mUserDetails.mobile.toString()) {
            userHashMap["mobile"] = binding.etMobile.text.toString().toLong()
            anyChangesMade = true
        }

        if (anyChangesMade) {
            Firestore().updateUserProfileData(this, userHashMap)
        }
    }

    fun profileUpdateSuccess() {
        hideProgressDialog()
        setResult(Activity.RESULT_OK)
        finish()
    }
}