package com.ista.cleanphone

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
class CleanCacheWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val folder = inputData.getString("folder") ?: return Result.failure()
        val count = (10..50).random()
        try {
            repeat(count) { Thread.sleep(100) }
        } catch (e: InterruptedException) {
            return Result.failure()
        }
        val message = "$count fichiers supprimés"
        Log.d("CleanCacheWorker", "[$folder] $message")
        applicationContext
             .getSharedPreferences("cleanphone", Context.MODE_PRIVATE)
             .edit()
             .putString("last_result", message)
             .apply()
        return Result.success(workDataOf("deleted" to count))
    }
}