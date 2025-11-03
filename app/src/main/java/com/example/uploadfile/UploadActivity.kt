package com.example.uploadfile
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.*
class UploadActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private val storage = FirebaseStorage.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private lateinit var btnPickFile: Button
    private lateinit var etFileName: EditText
    private lateinit var spinnerPrivacy: Spinner
    private lateinit var etSharePhone: EditText
    private lateinit var btnUpload: Button
    private var pickedUri: Uri? = null
    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            pickedUri = uri
            btnPickFile.text = "File Selected"
        } else {
            Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload)
        auth = FirebaseAuth.getInstance()
        btnPickFile = findViewById(R.id.btnPickFile)
        etFileName = findViewById(R.id.etFileName)
        spinnerPrivacy = findViewById(R.id.spinnerPrivacy)
        etSharePhone = findViewById(R.id.etSharePhone)
        btnUpload = findViewById(R.id.btnUpload)
        spinnerPrivacy.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, listOf("private", "public"))
        btnPickFile.setOnClickListener {
            pickFileLauncher.launch("*/*")
        }
        btnUpload.setOnClickListener {
            val uri = pickedUri
            if (uri == null) {
                Toast.makeText(this, "Pick a file first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val privacy = spinnerPrivacy.selectedItem.toString()
            val fileName = etFileName.text.toString()
                .ifEmpty { "file_" + UUID.randomUUID().toString().substring(0, 8) }
            uploadFile(uri, fileName, privacy)
        }
    }
    private fun uploadFile(uri: Uri, fileName: String, privacy: String) {
        val user = auth.currentUser ?: run {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show()
            return
        }
        val userId = user.uid
        val phone = user.phoneNumber ?: ""

        val ref = storage.reference.child("uploads/${userId}/${System.currentTimeMillis()}_${fileName}")
        val uploadTask = ref.putFile(uri)

        uploadTask.addOnSuccessListener {
            ref.downloadUrl.addOnSuccessListener { downloadUrl ->
                val sharedWithText = etSharePhone.text.toString().trim()
                val sharedWithList = if (sharedWithText.isEmpty()) listOf<String>() else listOf(sharedWithText)

                val docRef = firestore.collection("files").document()
                val item = FileItem(
                    id = docRef.id,
                    fileName = fileName,
                    url = downloadUrl.toString(),
                    uploadedBy = userId,
                    uploadedPhone = phone,
                    privacy = privacy,
                    sharedWith = sharedWithList,
                    timestamp = System.currentTimeMillis()
                )

                docRef.set(item).addOnSuccessListener {
                    Toast.makeText(this, "Uploaded successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                }.addOnFailureListener {
                    Toast.makeText(this, "Failed to save metadata", Toast.LENGTH_SHORT).show()
                }
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Upload failed", Toast.LENGTH_SHORT).show()
        }
    }
}