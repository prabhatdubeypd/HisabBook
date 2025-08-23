package com.guruyuknow.hisabbook

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import java.io.File

class EditProfileActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnCamera: ImageView
    private lateinit var txtAddPhoto: TextView
    private lateinit var btnProceedCard: TextView

    private lateinit var layoutName: LinearLayout
    private lateinit var layoutBusinessName: LinearLayout
    private lateinit var layoutBusinessAddress: LinearLayout
    private lateinit var layoutBusinessCategory: LinearLayout
    private lateinit var layoutBusinessType: LinearLayout
    private lateinit var layoutGstin: LinearLayout
    private lateinit var layoutBankAccount: LinearLayout
    private lateinit var layoutStaffDetails: LinearLayout

    private var photoUri: Uri? = null

    // Activity result launcher for camera
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Handle camera result
            showToast("Photo captured successfully")
            // You can update the profile image here
        }
    }

    // Activity result launcher for gallery
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                // Handle gallery result
                showToast("Photo selected from gallery")
                // You can update the profile image here
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btn_back)
        btnCamera = findViewById(R.id.btn_camera)
        txtAddPhoto = findViewById(R.id.txt_add_photo)
        btnProceedCard = findViewById(R.id.btn_proceed_card)

        layoutName = findViewById(R.id.layout_name)
        layoutBusinessName = findViewById(R.id.layout_business_name)
        layoutBusinessAddress = findViewById(R.id.layout_business_address)
        layoutBusinessCategory = findViewById(R.id.layout_business_category)
        layoutBusinessType = findViewById(R.id.layout_business_type)
        layoutGstin = findViewById(R.id.layout_gstin)
        layoutBankAccount = findViewById(R.id.layout_bank_account)
        layoutStaffDetails = findViewById(R.id.layout_staff_details)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            onBackPressed()
        }

        btnCamera.setOnClickListener {
            showImagePickerOptions()
        }

        txtAddPhoto.setOnClickListener {
            showImagePickerOptions()
        }

        btnProceedCard.setOnClickListener {
            showToast("Proceeding to Business Card creation")
            // Navigate to business card creation
        }

        layoutName.setOnClickListener {
            showToast("Opening Name edit dialog")
            // Open name edit dialog or activity
        }

        layoutBusinessName.setOnClickListener {
            showToast("Opening Business Name edit")
            // Navigate to business name edit
        }

        layoutBusinessAddress.setOnClickListener {
            showToast("Opening Business Address edit")
            // Navigate to business address edit
        }

        layoutBusinessCategory.setOnClickListener {
            showToast("Opening Business Category selection")
            // Navigate to business category selection
        }

        layoutBusinessType.setOnClickListener {
            showToast("Opening Business Type selection")
            // Navigate to business type selection
        }

        layoutGstin.setOnClickListener {
            showToast("Opening GSTIN edit")
            // Navigate to GSTIN edit
        }

        layoutBankAccount.setOnClickListener {
            showToast("Opening Bank Account edit")
            // Navigate to bank account edit
        }

        layoutStaffDetails.setOnClickListener {
            showToast("Opening Staff Details")
            // Navigate to staff details
        }
    }

    private fun showImagePickerOptions() {
        val options = arrayOf("Take Photo", "Choose from Gallery")

        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Select Profile Photo")
        builder.setItems(options) { dialog, which ->
            when (which) {
                0 -> openCamera()
                1 -> openGallery()
            }
            dialog.dismiss()
        }
        builder.show()
    }

    private fun openCamera() {
        try {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

            // Create a file to store the image
            val photoFile = File(getExternalFilesDir(null), "profile_photo.jpg")
            photoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.provider",
                photoFile
            )

            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            cameraLauncher.launch(intent)
        } catch (e: Exception) {
            showToast("Camera not available")
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        galleryLauncher.launch(intent)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}