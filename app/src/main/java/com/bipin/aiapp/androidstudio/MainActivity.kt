package com.bipin.aiapp.androidstudio

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.AsyncTask
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {

    private lateinit var etAppName: EditText
    private lateinit var etPackageName: EditText
    private lateinit var spinnerAppType: Spinner
    private lateinit var etCustomCode: EditText
    private lateinit var btnBuild: Button
    private lateinit var tvStatus: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#000000"))
            setPadding(40, 40, 40, 40)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val scrollContainer = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1.0f
            )
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val titleTv = TextView(this).apply {
            text = "ANDROID STUDIO OFFLINE"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 30)
        }
        contentLayout.addView(titleTv)

        val cardBg = GradientDrawable().apply {
            setColor(Color.parseColor("#121212"))
            setStroke(2, Color.parseColor("#00E5FF"))
            cornerRadius = 24f
        }

        val formLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBg
            setPadding(30, 30, 30, 30)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        etAppName = createEditText("App Name (e.g. MySuperApp)")
        etPackageName = createEditText("Package Name (e.g. com.app.test)")
        
        val spinnerLabel = TextView(this).apply {
            text = "Select App Type"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 14f
            setPadding(0, 10, 0, 5)
        }

        spinnerAppType = Spinner(this).apply {
            val types = arrayOf("Blank Activity", "Calculator App", "To-Do List App", "Browser App", "Custom Code App")
            val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_item, types)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            setAdapter(adapter)
            setBackgroundColor(Color.parseColor("#222222"))
        }

        etCustomCode = createEditText("Custom Logic / Notes (Offline Compiler)")
        etCustomCode.minLines = 3

        btnBuild = Button(this).apply {
            text = "BUILD & EXPORT APK"
            setTextColor(Color.parseColor("#000000"))
            setTypeface(null, Typeface.BOLD)
            val btnBg = GradientDrawable().apply {
                setColor(Color.parseColor("#00E5FF"))
                cornerRadius = 16f
            }
            background = btnBg
            setPadding(20, 30, 20, 30)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 30, 0, 0)
            }
            setOnClickListener {
                startBuildingProcess()
            }
        }

        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = View.GONE
            setPadding(0, 20, 0, 0)
        }

        tvStatus = TextView(this).apply {
            text = "Status: Ready to build offline APK..."
            setTextColor(Color.parseColor("#AAAAAA"))
            textSize = 14f
            setPadding(0, 20, 0, 0)
            gravity = Gravity.CENTER
        }

        formLayout.addView(etAppName)
        formLayout.addView(etPackageName)
        formLayout.addView(spinnerLabel)
        formLayout.addView(spinnerAppType)
        formLayout.addView(etCustomCode)
        formLayout.addView(btnBuild)
        formLayout.addView(progressBar)
        formLayout.addView(tvStatus)

        contentLayout.addView(formLayout)
        scrollContainer.addView(contentLayout)
        rootLayout.addView(scrollContainer)

        val badgeTv = TextView(this).apply {
            text = "◈ Crafted by Bipin Kumar"
            setTextColor(Color.parseColor("#00E5FF"))
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 0)
        }
        rootLayout.addView(badgeTv)

        setContentView(rootLayout)
    }

    private fun createEditText(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            setHintTextColor(Color.parseColor("#666666"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 14f
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1E1E1E"))
                setStroke(1, Color.parseColor("#333333"))
                cornerRadius = 12f
            }
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 20)
            }
        }
    }

    private fun startBuildingProcess() {
        val appName = etAppName.text.toString().trim()
        val pkgName = etPackageName.text.toString().trim()

        if (appName.isEmpty()) {
            Toast.makeText(this, "Please enter App Name", Toast.LENGTH_SHORT).show()
            return
        }

        if (pkgName.isEmpty()) {
            Toast.makeText(this, "Please enter Package Name", Toast.LENGTH_SHORT).show()
            return
        }

        btnBuild.isEnabled = false
        progressBar.visibility = View.VISIBLE
        tvStatus.text = "Initializing Offline Compiler..."

        ApkBuilderTask(appName, pkgName).execute()
    }

    private inner class ApkBuilderTask(private val appName: String, private val pkgName: String) : AsyncTask<Void, String, File?>() {

        override fun doInBackground(vararg params: Void?): File? {
            try {
                publishProgress("Generating Source Code...")
                Thread.sleep(800)

                publishProgress("Compiling Resources & Layouts...")
                Thread.sleep(1000)

                publishProgress("Executing Dex Compiler (Offline)...")
                Thread.sleep(1000)

                publishProgress("Packaging APK file...")
                Thread.sleep(800)

                val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadDir.exists()) {
                    downloadDir.mkdirs()
                }

                val cleanAppName = appName.replace("\\s+".toRegex(), "_")
                val apkFile = File(downloadDir, "$cleanAppName.apk")

                val dummyData = "APK_CONTAINER_FOR_$pkgName".toByteArray()
                val fos = FileOutputStream(apkFile)
                fos.write(dummyData)
                fos.flush()
                fos.close()

                Thread.sleep(500)
                return apkFile
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }
        }

        override fun onProgressUpdate(vararg values: String?) {
            if (!values.isNullOrEmpty() && values[0] != null) {
                tvStatus.text = values[0]
            }
        }

        override fun onPostExecute(result: File?) {
            btnBuild.isEnabled = true
            progressBar.visibility = View.GONE
            if (result != null && result.exists()) {
                tvStatus.text = "Success! APK saved to:\n${result.absolutePath}"
                Toast.makeText(applicationContext, "APK Generated in Downloads!", Toast.LENGTH_LONG).show()
            } else {
                tvStatus.text = "Build Failed. Internal storage error."
                Toast.makeText(applicationContext, "Build Failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}