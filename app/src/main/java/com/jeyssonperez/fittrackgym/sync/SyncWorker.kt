package com.jeyssonperez.fittrackgym.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jeyssonperez.fittrackgym.FitTrackApp

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? FitTrackApp ?: return Result.failure()
        val user = app.container.authRepository.getUsuarioActual() ?: return Result.success()

        val result = app.container.entrenamientoRepository.sincronizarConNube(user.uid)
        return if (result.isSuccess) Result.success() else Result.retry()
    }
}
