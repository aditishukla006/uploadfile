package com.example.uploadfile

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase

class FileListActivity : AppCompatActivity() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = Firebase.auth

    private lateinit var rvFiles: RecyclerView
    private lateinit var btnGoUpload: Button

    private val filesList = mutableListOf<FileItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_file_list)

        rvFiles = findViewById(R.id.rvFiles)
        btnGoUpload = findViewById(R.id.btnGoUpload)

        rvFiles.layoutManager = LinearLayoutManager(this)
        rvFiles.adapter = FileAdapter(this, filesList)

        btnGoUpload.setOnClickListener {
            startActivity(Intent(this, UploadActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadFiles()
    }

    private fun loadFiles() {
        val user = auth.currentUser
        if (user == null) {
            // ifff not logged in user
            return
        }
        val userPhone = user.phoneNumber ?: ""
        val userId = user.uid

        firestore.collection("files")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                filesList.clear()
                for (doc in snapshot.documents) {
                    val f = doc.toObject(FileItem::class.java)
                    if (f != null) {
                        val allowed = (f.privacy == "public") || (f.uploadedBy == userId) || (f.sharedWith.contains(userPhone))
                        if (allowed) filesList.add(f)
                    }
                }
                rvFiles.adapter = FileAdapter(this, filesList)
            }
            .addOnFailureListener { it.printStackTrace() }
    }
}
