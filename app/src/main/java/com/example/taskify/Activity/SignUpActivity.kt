package com.example.taskify.Activity

import android.os.Bundle
import android.text.TextUtils
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.taskify.R
import com.example.taskify.databinding.ActivitySignUpBinding
import com.example.taskify.firebase.Firestore
import com.example.taskify.models.User
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.auth.ktx.auth

class SignUpActivity : BaseActivity() {

    private lateinit var binding : ActivitySignUpBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = Firebase.auth
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        setUpActionbar()
        binding.btnSignUp.setOnClickListener {
            registerUser()
        }
    }

    // Setting up the back button action bar on signup page
    private fun setUpActionbar() {
        setSupportActionBar(binding.toolbarSignUpActivity)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.ic_black_color_back_24dp)
        }
        binding.toolbarSignUpActivity.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun registerUser() {
        val name : String = binding.etName.text.toString().trim()
        val email : String = binding.etEmail.text.toString()
        val password : String = binding.etPassword.text.toString()

        if (validateForm(name, email, password)) {
            showProgressDialog("Please Wait")
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->

                    if (task.isSuccessful) {
                        val firebaseUser = auth.currentUser
                        val registeredEmail : String? = firebaseUser?.email!!
                        val user = User(firebaseUser.uid, name, registeredEmail)
                        Firestore().registerUser(this, user)
                    } else {
                        hideProgressDialog()
                        Toast.makeText(baseContext, "Authentication failed.", Toast.LENGTH_SHORT,).show()
                    }
                }
        }
    }

    private fun validateForm(name : String, email : String, password : String) : Boolean {
        return when {
            TextUtils.isEmpty(name) -> {
                showError("Please enter the name")
                false
            }
            TextUtils.isEmpty(email) -> {
                showError("Please enter an email address")
                false
            }
            TextUtils.isEmpty(password) -> {
                showError("Please enter a password")
                false
            }
            else -> {
                true
            }
        }
    }

    fun userRegisteredSuccess() {
        Toast.makeText(this, "You have successfully registered", Toast.LENGTH_SHORT).show()
        hideProgressDialog()
        FirebaseAuth.getInstance().signOut()
        finish()
    }
}