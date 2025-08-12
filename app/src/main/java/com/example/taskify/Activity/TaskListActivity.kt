package com.example.taskify.Activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taskify.R
import com.example.taskify.adapters.TaskListItemsAdapter
import com.example.taskify.databinding.ActivityMyProfileBinding
import com.example.taskify.databinding.ActivityTaskListBinding
import com.example.taskify.firebase.Firestore
import com.example.taskify.models.Board
import com.example.taskify.models.Card
import com.example.taskify.models.Task
import com.example.taskify.models.User
import com.example.taskify.utils.CONSTANTS
import java.lang.reflect.Array

class TaskListActivity : BaseActivity() {

    private lateinit var binding : ActivityTaskListBinding
    private lateinit var mBoardDetails : Board
    private lateinit var mBoardDocumentId : String
    private lateinit var mAssignedMembersDetailList : ArrayList<User>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskListBinding.inflate(layoutInflater)

        if (intent.hasExtra(CONSTANTS.DOCUMENT_ID)) {
            mBoardDocumentId = intent.getStringExtra(CONSTANTS.DOCUMENT_ID).toString()
        }

        showProgressDialog("Please wait....")
        Firestore().getBoardDetails(this, mBoardDocumentId)

        setContentView(binding.root)
    }

    // If user goes to members activity or opens a particular card, either way we will refresh the TaskListAcitivty
    // and load the latest state of boards from the firebase
    override fun onActivityResult(requestCode: Int , resultCode: Int , data: Intent?) {
        super.onActivityResult(requestCode , resultCode , data)

        if (resultCode == Activity.RESULT_OK && requestCode == MEMBERS_REQUEST_CODE || requestCode == CARD_DETAIL_REQUEST_CODE) {
            showProgressDialog("Please wait....")
            Firestore().getBoardDetails(this, mBoardDocumentId)
        }
    }

    fun cardDetails(taskListPosition : Int, cardPosition : Int) {
        val intent = Intent(this, CardDetailsActivity::class.java)
        intent.putExtra(CONSTANTS.BOARD_DETAIL, mBoardDetails)
        intent.putExtra(CONSTANTS.TASK_LIST_ITEM_POSITION, taskListPosition)
        intent.putExtra(CONSTANTS.CARD_LIST_ITEM_POSITION, cardPosition)
        intent.putExtra(CONSTANTS.BOARD_MEMBERS_LIST, mAssignedMembersDetailList)
        startActivityForResult(intent, CARD_DETAIL_REQUEST_CODE)
    }

    fun boardDetails(board : Board) {
        mBoardDetails = board
        hideProgressDialog()
        setupActionBar()

        val addTaskList = Task("Add List")
        board.taskList.add(addTaskList)

        binding.rvTaskList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvTaskList.setHasFixedSize(true)
        val adapter = TaskListItemsAdapter(this, board.taskList)
        binding.rvTaskList.adapter = adapter

        showProgressDialog("Please wait...")
        Firestore().getAssignedMembersListDetails(this, mBoardDetails.assignedTo)
    }

    private fun setupActionBar() {
        setSupportActionBar(binding.toolbarTaskListActivity)
        val actionBar = supportActionBar
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_ios_24)
            actionBar.title = mBoardDetails.name
        }
        binding.toolbarTaskListActivity.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    // When user scrolls to the end of recycler view, he will see the add list button
    // When he clicks the add list button, the button will disappear and the edit text will appear
    // After
    fun createTaskList(taskListName : String) {
        val task = Task(taskListName, Firestore().getUserId())
        mBoardDetails.taskList.add(0, task)

        // Removing the "Add list" task from the list before saving it to firestore
        mBoardDetails.taskList.removeAt(mBoardDetails.taskList.size - 1)

        // Storing the updated task list in the firestore
        showProgressDialog("Please wait...")
        Firestore().addUpdateTaskList(this, mBoardDetails)
    }

    // This will be called when the user edits an existing TaskList
    fun updateTaskList(position : Int, listName : String, model : Task) {
        val task = Task(listName, model.createdBy)

        mBoardDetails.taskList[position] = task
        mBoardDetails.taskList.removeAt(mBoardDetails.taskList.size - 1)

        showProgressDialog("Please wait...")
        Firestore().addUpdateTaskList(this, mBoardDetails)
    }

    // Adding the menu to the toolbar
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_members, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_members -> {
                val intent = Intent(this, MembersActivity::class.java)
                intent.putExtra(CONSTANTS.BOARD_DETAIL, mBoardDetails)
                startActivityForResult(intent, MEMBERS_REQUEST_CODE)
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    fun addUpdateTaskListSuccess() {
        hideProgressDialog()
        // Showing another dialog for better use experience and well since we are doing 2 separate processes
        showProgressDialog("Please wait....")
        Firestore().getBoardDetails(this, mBoardDetails.documentId)
    }

    fun deleteTaskList(position: Int) {
        mBoardDetails.taskList.removeAt(position)
        mBoardDetails.taskList.removeAt(mBoardDetails.taskList.size - 1)

        showProgressDialog("Please wait...")
        Firestore().addUpdateTaskList(this, mBoardDetails)
    }

    fun addCardToTaskList(position : Int, cardName : String) {
        mBoardDetails.taskList.removeAt(mBoardDetails.taskList.size - 1)
        val cardAssignedUsersList : ArrayList<String> = ArrayList()
        cardAssignedUsersList.add(Firestore().getUserId())

        // Add the card to card list of the task at the given position
        val card = Card(cardName, Firestore().getUserId(), cardAssignedUsersList)
        val cardsList = mBoardDetails.taskList[position].cards
        cardsList.add(card)
        // Update the old task with new task at the given position which contains the latest card list
        val task = Task(mBoardDetails.taskList[position].title, mBoardDetails.taskList[position].createdBy, cardsList)
        mBoardDetails.taskList[position] = task

        showProgressDialog("Please wait...")
        Firestore().addUpdateTaskList(this, mBoardDetails)
    }

    fun boardMembersDetailsList(list : ArrayList<User>) {
        mAssignedMembersDetailList = list

        hideProgressDialog()
    }

    companion object {
        const val MEMBERS_REQUEST_CODE : Int = 13
        const val CARD_DETAIL_REQUEST_CODE : Int = 14
    }
}