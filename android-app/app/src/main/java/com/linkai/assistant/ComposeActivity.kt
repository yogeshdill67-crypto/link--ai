package com.linkai.assistant

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.linkai.assistant.api.ApiClient
import com.linkai.assistant.api.EnhanceRequest
import com.linkai.assistant.api.SaveDraftRequest
import com.linkai.assistant.api.Trend
import kotlinx.coroutines.launch

class ComposeActivity : AppCompatActivity() {

    private lateinit var tvTopicRef: TextView
    private lateinit var tvSummaryRef: TextView
    private lateinit var etEnhancedPost: EditText
    private lateinit var btnEnhance: MaterialButton
    private lateinit var btnSaveDraft: MaterialButton
    private lateinit var btnCopy: MaterialButton
    private lateinit var btnPost: MaterialButton
    private lateinit var progressBar: ProgressBar

    private var currentTrend: Trend? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_compose)

        tvTopicRef = findViewById(R.id.tvTopicRef)
        tvSummaryRef = findViewById(R.id.tvSummaryRef)
        etEnhancedPost = findViewById(R.id.etEnhancedPost)
        btnEnhance = findViewById(R.id.btnEnhance)
        btnSaveDraft = findViewById(R.id.btnSaveDraft)
        btnCopy = findViewById(R.id.btnCopy)
        btnPost = findViewById(R.id.btnPost)
        progressBar = findViewById(R.id.progressBar)

        currentTrend = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("EXTRA_TREND", Trend::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("EXTRA_TREND") as? Trend
        }

        currentTrend?.let {
            tvTopicRef.text = it.title
            tvSummaryRef.text = it.summary
        }

        btnEnhance.setOnClickListener {
            enhancePost()
        }

        btnSaveDraft.setOnClickListener {
            saveDraft()
        }

        btnCopy.setOnClickListener {
            val text = etEnhancedPost.text.toString()
            if (text.isNotEmpty()) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("LinkedIn Post", text)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show()
            }
        }

        btnPost.setOnClickListener {
            val intent = Intent(this, PostActivity::class.java)
            startActivity(intent)
        }
    }

    private fun enhancePost() {
        val trend = currentTrend ?: return
        
        progressBar.visibility = View.VISIBLE
        btnEnhance.isEnabled = false

        lifecycleScope.launch {
            try {
                val request = EnhanceRequest(topic = trend.title, rawContent = trend.summary)
                val response = ApiClient.instance.enhancePost(request)
                etEnhancedPost.setText(response.enhancedPost)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ComposeActivity, "Error enhancing post", Toast.LENGTH_SHORT).show()
            } finally {
                progressBar.visibility = View.GONE
                btnEnhance.isEnabled = true
            }
        }
    }

    private fun saveDraft() {
        val trend = currentTrend ?: return
        val text = etEnhancedPost.text.toString()
        
        if (text.isEmpty()) {
            Toast.makeText(this, "Nothing to save!", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnSaveDraft.isEnabled = false

        lifecycleScope.launch {
            try {
                val request = SaveDraftRequest(
                    topic = trend.title,
                    originalSummary = trend.summary,
                    enhancedPost = text
                )
                val response = ApiClient.instance.saveDraft(request)
                Toast.makeText(this@ComposeActivity, "Draft saved!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ComposeActivity, "Error saving draft", Toast.LENGTH_SHORT).show()
            } finally {
                progressBar.visibility = View.GONE
                btnSaveDraft.isEnabled = true
            }
        }
    }
}
