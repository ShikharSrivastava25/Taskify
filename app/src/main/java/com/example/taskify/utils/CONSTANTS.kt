package com.example.taskify.utils

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.webkit.MimeTypeMap

object CONSTANTS {

    const val READ_STORAGE_PERMISSION_CODE = 1
    const val PICK_IMAGE_REQUEST_CODE = 2
    const val MANAGE_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE = 3
    const val DOCUMENT_ID : String = "documentId"

    const val BOARDS : String = "boards"
    const val assignedTo : String = "assignedTo"
    const val TASK_LIST : String = "taskList"
    const val BOARD_DETAIL : String = "board_detail"
    const val ID : String = "id"
    const val EMAIL : String = "email"

    const val TASK_LIST_ITEM_POSITION : String = "task_list_item_position"
    const val CARD_LIST_ITEM_POSITION : String = "card_list_item_position"

    const val BOARD_MEMBERS_LIST : String = "board_members_list"


    fun showImageChooser(activity : Activity) {
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        activity.startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST_CODE)
    }

    fun getFileExtension(activity : Activity, uri : Uri?) : String? {
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(activity.contentResolver.getType(uri!!))
    }
}