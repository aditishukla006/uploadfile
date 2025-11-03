package com.example.uploadfile


import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.google.firebase.firestore.FirebaseFirestore

class FileAdapter(private val ctx: Context, private val files: List<FileItem>) : RecyclerView.Adapter<FileAdapter.VH>() {
    class VH(inflater: LayoutInflater, parent: ViewGroup) : RecyclerView.ViewHolder(inflater.inflate(R.layout.item_file, parent, false)) {
        val tvFileName: TextView = itemView.findViewById(R.id.tvFileName)
        val tvUploadedBy: TextView = itemView.findViewById(R.id.tvUploadedBy)
        val tvPrivacy: TextView = itemView.findViewById(R.id.tvPrivacy)
        val btnDownload: Button = itemView.findViewById(R.id.btnDownload)
        val btnShare: Button = itemView.findViewById(R.id.btnShare)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val inflater = LayoutInflater.from(parent.context)
        return VH(inflater, parent)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = files[position]
        holder.tvFileName.text = item.fileName
        holder.tvUploadedBy.text = "By: ${item.uploadedPhone}"
        holder.tvPrivacy.text = "Privacy: ${item.privacy}"
        holder.btnDownload.setOnClickListener {
            val i = Intent(Intent.ACTION_VIEW, Uri.parse(item.url))
            ctx.startActivity(i)
        }

        holder.btnShare.setOnClickListener {
            // quick share via phone number - opens dialog to add phone
            val auth = Firebase.auth
            val user = auth.currentUser ?: return@setOnClickListener
            val prompt = android.app.AlertDialog.Builder(ctx)
            val et = android.widget.EditText(ctx)
            et.hint = "Phone to share (include country code)"
            prompt.setTitle("Share File")
            prompt.setView(et)
            prompt.setPositiveButton("Share") { _, _ ->
                val phone = et.text.toString().trim()
                if (phone.isNotEmpty()) {
                    val db = FirebaseFirestore.getInstance()
                    val docRef = db.collection("files").document(item.id)
                    // atomically add to array
                    docRef.update("sharedWith", com.google.firebase.firestore.FieldValue.arrayUnion(phone))
                }
            }
            prompt.setNegativeButton("Cancel", null)
            prompt.show()
        }
    }

    override fun getItemCount(): Int = files.size
}
