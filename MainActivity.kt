package com.ista.cleanphone
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.work.*
import java.util.UUID
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private lateinit var tvResult: TextView
    private var requestId: UUID? = null
    private val constraints = Constraints.Builder()
        .setRequiresCharging(true)
        .setRequiresBatteryNotLow(true)
        .build()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        tvResult = findViewById(R.id.tvResult)
        val btnClean = findViewById<Button>(R.id.btnClean)
        val btnCancel = findViewById<Button>(R.id.btnCancel)
        val wm = WorkManager.getInstance(this)
        btnClean.setOnClickListener {
            val request = OneTimeWorkRequestBuilder<CleanCacheWorker>()
                .setInputData(workDataOf("folder" to "images"))
                .setConstraints(constraints)
                .setInitialDelay(5, TimeUnit.SECONDS)
                .build()
            requestId = request.id
            wm.enqueue(request)
            wm.getWorkInfoByIdLiveData(request.id).observe(this) { info ->
                if (info?.state == WorkInfo.State.SUCCEEDED) {
                    val n = info.outputData.getInt("deleted", 0)
                    tvResult.text = "Dernier nettoyage : $n fichiers supprimés"
                }
            }
        }
        btnCancel.setOnClickListener {
            requestId?.let { wm.cancelWorkById(it) }
        }
        val weekly = PeriodicWorkRequestBuilder<CleanCacheWorker>(7, TimeUnit.DAYS)
            .setInputData(workDataOf("folder" to "images"))
            .setConstraints(constraints)
            .build()
        wm.enqueueUniquePeriodicWork(
            "weekly_clean", ExistingPeriodicWorkPolicy.KEEP, weekly
        )
    }
    override fun onResume() {
        super.onResume()
        val last = getSharedPreferences("cleanphone", MODE_PRIVATE)
            .getString("last_result", null)
        tvResult.text = "Dernier nettoyage : ${last ?: "aucun"}"
    }
}