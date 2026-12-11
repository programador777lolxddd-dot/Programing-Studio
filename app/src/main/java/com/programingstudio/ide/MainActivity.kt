package com.programingstudio.ide

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val url = request?.url?.toString() ?: return false
                    return url.startsWith("file:///android_asset/")
                }
            }
            addJavascriptInterface(AndroidBridge(this@MainActivity), "AndroidBridge")
        }

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    override fun onDestroy() {
        webView.removeJavascriptInterface("AndroidBridge")
        webView.destroy()
        super.onDestroy()
    }

    inner class AndroidBridge(private val context: Context) {
        private fun getSafeFile(filename: String): File? {
            val cleaned = filename.replace(Regex("[^a-zA-Z0-9._-]"), "_").trim('_')
            if (cleaned.isEmpty() || cleaned == "." || cleaned == "..") return null
            val dir = File(context.filesDir, "projects")
            if (!dir.exists() && !dir.mkdirs()) return null
            val target = File(dir, cleaned).canonicalFile
            val canonicalDir = dir.canonicalFile
            if (!target.path.startsWith(canonicalDir.path + File.separator)) return null
            return target
        }

        @JavascriptInterface
        fun saveProject(filename: String, content: String): Boolean {
            return try {
                val file = getSafeFile(filename) ?: return false
                file.writeText(content, Charsets.UTF_8)
                true
            } catch (_: Exception) {
                false
            }
        }

        @JavascriptInterface
        fun loadProject(filename: String): String {
            return try {
                val file = getSafeFile(filename) ?: return ""
                if (file.exists() && file.isFile) file.readText(Charsets.UTF_8) else ""
            } catch (_: Exception) {
                ""
            }
        }

        @JavascriptInterface
        fun loadAllProjectsJson(): String {
            return try {
                val dir = File(context.filesDir, "projects")
                if (!dir.exists() || !dir.isDirectory) return "{}"
                val result = JSONObject()
                dir.listFiles()?.filter { it.isFile }?.forEach { file ->
                    result.put(file.name, file.readText(Charsets.UTF_8))
                }
                result.toString()
            } catch (_: Exception) {
                "{}"
            }
        }

        @JavascriptInterface
        fun listProjects(): String {
            return try {
                val dir = File(context.filesDir, "projects")
                if (!dir.exists() || !dir.isDirectory) return "[]"
                val arr = JSONArray()
                dir.listFiles()?.filter { it.isFile }?.forEach { arr.put(it.name) }
                arr.toString()
            } catch (_: Exception) {
                "[]"
            }
        }

        @JavascriptInterface
        fun copyToClipboard(text: String) {
            try {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("ProgramingStudio", text))
                runOnUiThread {
                    Toast.makeText(context, "Código copiado al portapapeles", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                runOnUiThread {
                    Toast.makeText(context, "No se pudo copiar el código", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
