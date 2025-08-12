package com.example.taskify.Activity

import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.collection.objectListOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.taskify.R
import com.example.taskify.databinding.ActivityCardDetailsBinding
import com.example.taskify.dialogs.LabelColorListDialog
import com.example.taskify.firebase.Firestore
import com.example.taskify.models.Board
import com.example.taskify.models.Card
import com.example.taskify.models.Task
import com.example.taskify.models.User
import com.example.taskify.utils.CONSTANTS
import java.lang.reflect.Array

class CardDetailsActivity : BaseActivity() {

    private lateinit var binding : ActivityCardDetailsBinding
    private lateinit var mBoardDetails : Board
    private var mTaskListPosition : Int = -1
    private var mCardPosition : Int = -1
    private var mSelectedColor : String = ""
    private lateinit var mMembersDetailsList : ArrayList<User>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCardDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        getIntentData()
        setupActionBar()

        binding.etNameCardDetails.setText(mBoardDetails.taskList[mTaskListPosition].cards[mCardPosition].name)

        // Set the focus to the ending of the text in the EditText
        binding.etNameCardDetails.setSelection(binding.etNameCardDetails.text.toString().length)

        binding.btnUpdateCardDetails.setOnClickListener {
            if (binding.etNameCardDetails.text.toString().isNotEmpty()) {
                updateCardDetails()
            } else {
                Toast.makeText(this, "Please enter a card name", Toast.LENGTH_SHORT).show()
            }
        }

        mSelectedColor = mBoardDetails.taskList[mTaskListPosition].cards[mCardPosition].labelColor
        if (mSelectedColor.isNotEmpty()) {
            setColor()
        }

        binding.tvSelectLabelColor.setOnClickListener {
            labelColorsListDialog()
        }
    }

    private fun getIntentData() {
        if (intent.hasExtra(CONSTANTS.BOARD_DETAIL)) {
            mBoardDetails = intent.getParcelableExtra<Board>(CONSTANTS.BOARD_DETAIL)!!
        }
        if (intent.hasExtra(CONSTANTS.TASK_LIST_ITEM_POSITION)) {
            mTaskListPosition = intent.getIntExtra(CONSTANTS.TASK_LIST_ITEM_POSITION, -1)
        }
        if (intent.hasExtra(CONSTANTS.CARD_LIST_ITEM_POSITION)) {
            mCardPosition = intent.getIntExtra(CONSTANTS.CARD_LIST_ITEM_POSITION, -1)
        }
        if (intent.hasExtra(CONSTANTS.BOARD_MEMBERS_LIST)) {
            mMembersDetailsList = intent.getParcelableArrayListExtra<User>(CONSTANTS.BOARD_MEMBERS_LIST)!!
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_delete_card, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_delete_card) {
            alertDialogForDeleteCard(mBoardDetails.taskList[mTaskListPosition].cards[mCardPosition].name)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    fun addUpdateTaskListSuccess() {
        hideProgressDialog()
        // The card name is updated successfully
        setResult(RESULT_OK)
        finish()
    }

    private fun updateCardDetails() {
        val card = Card(
            binding.etNameCardDetails.text.toString(),
            mBoardDetails.taskList[mTaskListPosition].cards[mCardPosition].createdBy,
            mBoardDetails.taskList[mTaskListPosition].cards[mCardPosition].assignedTo,
            mSelectedColor
        )

        // Updating the mBoardDetails with the new card
        mBoardDetails.taskList[mTaskListPosition].cards[mCardPosition] = card

        showProgressDialog("Please wait...")
        Firestore().addUpdateTaskList(this, mBoardDetails)
    }

    private fun colorsList() : ArrayList<String> {
        val colorsList : ArrayList<String> = ArrayList()
        colorsList.add("#43C86F")
        colorsList.add("#0C90F1")
        colorsList.add("#F72400")
        colorsList.add("#7A8089")
        colorsList.add("#D57C1D")
        colorsList.add("#770000")
        colorsList.add("#0022F8")
        return colorsList
    }

    private fun setColor() {
        binding.tvSelectLabelColor.text = ""
        binding.tvSelectLabelColor.setBackgroundColor(Color.parseColor(mSelectedColor))
    }

    private fun labelColorsListDialog() {
        val colorList : ArrayList<String> = colorsList()

        val listDialog = object : LabelColorListDialog(this, colorList, "Select Label Color", mSelectedColor) {
            override fun onItemSelected(position: Int , color: String) {
                mSelectedColor = color
                setColor()
            }
        }
        listDialog.show()
    }

    private fun deleteCard() {
        val cardList : ArrayList<Card> = mBoardDetails.taskList[mTaskListPosition].cards

        cardList.removeAt(mCardPosition)
        val taskList : ArrayList<Task> = mBoardDetails.taskList
        // Deleting the last "Add task" item from the taskList
        taskList.removeAt(taskList.size - 1)

        taskList[mTaskListPosition].cards = cardList
        showProgressDialog("Please wait...")
        Firestore().addUpdateTaskList(this, mBoardDetails)
    }

    private fun alertDialogForDeleteCard(cardName : String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Alert")
        builder.setMessage("Are you sure you want to delete $cardName ?")

        builder.setIcon(R.drawable.ic_dialog_alert)

        builder.setPositiveButton("Yes") { dialog, _ ->
            dialog.dismiss()
            deleteCard()
        }

        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }
        val alertDialog : AlertDialog = builder.create()
        alertDialog.setCancelable(false)
        alertDialog.setCanceledOnTouchOutside(false)
        alertDialog.show()
    }

    private fun setupActionBar() {
        setSupportActionBar(binding.toolbarCardDetailsActivity)
        val actionBar = supportActionBar
        if (actionBar != null) {
            // Enables the back button
            actionBar.setDisplayHomeAsUpEnabled(true)
            // Sets the back button drawable
            actionBar.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_ios_24)
            // Sets the title of the action bar
            actionBar.title = mBoardDetails.taskList[mTaskListPosition].cards[mCardPosition].name
        }
        binding.toolbarCardDetailsActivity.setNavigationOnClickListener {
            onBackPressed()
        }
    }
}