package com.example.taskify.Activity

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.taskify.R
import com.example.taskify.databinding.ActivityCreateBoardBinding
import com.example.taskify.firebase.Firestore
import com.example.taskify.models.Board
import com.example.taskify.utils.CONSTANTS
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import java.io.IOException

class CreateBoardActivity : BaseActivity() {

    private lateinit var binding : ActivityCreateBoardBinding
    private var mSelectedImageFileUri: Uri? = null
    private lateinit var mUserName : String
    private var mBoardImageURL : String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateBoardBinding.inflate(layoutInflater)

        setupActionBar()

        if (intent.hasExtra("name")) {
            mUserName = intent.getStringExtra("name").toString()
        }

        binding.ivBoardImage.setOnClickListener {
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

        // Creating the actual board
        binding.btnCreate.setOnClickListener {
            if (mSelectedImageFileUri != null) {
                uploadBoardImage()
            } else {
                showProgressDialog("Please wait")
                createBoard()
            }
        }

        setContentView(binding.root)
    }

    private fun createBoard() {
        val assignedUserArrayList : ArrayList<String> = ArrayList()
        assignedUserArrayList.add(getCurrentUserId())

        var board = Board(
            binding.etBoardName.text.toString(),
            mBoardImageURL,
            mUserName,
            assignedUserArrayList
        )
        Firestore().createBoard(this, board)
    }

    private fun uploadBoardImage() {
        showProgressDialog("Please wait")

        val sRef : StorageReference = FirebaseStorage.getInstance().reference
            .child("BOARD_IMAGE" + System.currentTimeMillis()
                    + "." + CONSTANTS.getFileExtension(this, mSelectedImageFileUri))

        // Actually putting the image in the storage
        sRef.putFile(mSelectedImageFileUri!!).addOnSuccessListener { taskSnapshot ->
            Log.i("Firebase Board Image URL", taskSnapshot.metadata!!.reference!!.downloadUrl.toString())

            // getting the URL from the storage and setting it as Profile Picture of user
            taskSnapshot.metadata!!.reference!!.downloadUrl.addOnSuccessListener { uri ->
                mBoardImageURL = uri.toString()

                createBoard()
            }
        }.addOnFailureListener { exception ->
            Toast.makeText(this, exception.message, Toast.LENGTH_SHORT).show()
            hideProgressDialog()
        }
    }

    fun boardCreatedSuccessfully() {
        hideProgressDialog()
        setResult(Activity.RESULT_OK)
        finish()
    }

    private fun setupActionBar() {
        setSupportActionBar(binding.toolbarCreateBoardActivity)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_ios_24)
            actionBar.title = resources.getString(R.string.create_board_title)
        }
        binding.toolbarCreateBoardActivity.setNavigationOnClickListener {
            onBackPressed()
        }
    }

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
                val imagePlace = binding.ivBoardImage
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
}