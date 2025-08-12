package com.example.taskify.Activity

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ReportFragment.Companion.reportFragment
import com.example.taskify.R
import com.example.taskify.databinding.DialogProgressBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

open class BaseActivity : AppCompatActivity() {

    // when user clicks back twice, close the app
    private var doubleBackToExitPressedOnce = false

    // Display a progress dialog to user whenever he has to wait
    private var mProgressDialog : AlertDialog?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base)

    }

    fun showProgressDialog(text : String) {
        val progress = DialogProgressBinding.inflate(LayoutInflater.from(this))
        progress.tvProgressText.text = text
        mProgressDialog = AlertDialog.Builder(this).setView(progress.root).setCancelable(false).create()
        mProgressDialog!!.show()
    }

    fun hideProgressDialog() {
        mProgressDialog?.dismiss()
    }

    fun getCurrentUserId() : String {
        return FirebaseAuth.getInstance().currentUser!!.uid
    }

    fun doubleBackToExit() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed()
            return
        }
        this.doubleBackToExitPressedOnce = true
        Toast.makeText(this, "Please click back again to exit", Toast.LENGTH_SHORT).show()

        // If user does not click back again within 1 second, the variable will be set to false again
        Handler().postDelayed({
            doubleBackToExitPressedOnce = false
        },1000)
    }

    fun showError(message : String) {
        val snackBar = Snackbar.make(findViewById(android.R.id.content),
            message, Snackbar.LENGTH_LONG)

        // Set the background color of the snackBar
        val snackBarView = snackBar.view
        snackBarView.setBackgroundColor(ContextCompat.getColor(this, R.color.snackbar_error_color))

        snackBar.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        hideProgressDialog()  // Ensure progress dialog is dismissed
    }
}