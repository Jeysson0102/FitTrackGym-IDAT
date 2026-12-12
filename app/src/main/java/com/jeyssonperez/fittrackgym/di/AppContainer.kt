package com.jeyssonperez.fittrackgym.di

import android.content.Context
import com.jeyssonperez.fittrackgym.data.firebase.FirebaseAuthDataSource
import com.jeyssonperez.fittrackgym.data.firebase.FirebaseStorageDataSource
import com.jeyssonperez.fittrackgym.data.firebase.FirestoreDataSource
import com.jeyssonperez.fittrackgym.data.local.AppDatabase
import com.jeyssonperez.fittrackgym.data.remote.RetrofitClient
import com.jeyssonperez.fittrackgym.data.repository.AuthRepositoryImpl
import com.jeyssonperez.fittrackgym.data.repository.CatalogoRepositoryImpl
import com.jeyssonperez.fittrackgym.data.repository.ContactoRepositoryImpl
import com.jeyssonperez.fittrackgym.data.repository.EntrenamientoRepositoryImpl
import com.jeyssonperez.fittrackgym.domain.repository.AuthRepository
import com.jeyssonperez.fittrackgym.domain.repository.CatalogoRepository
import com.jeyssonperez.fittrackgym.domain.repository.ContactoRepository
import com.jeyssonperez.fittrackgym.domain.repository.EntrenamientoRepository
import com.jeyssonperez.fittrackgym.sync.NetworkMonitor
import com.jeyssonperez.fittrackgym.sync.SyncScheduler

class AppContainer(context: Context) {

    private val database = AppDatabase.getInstance(context)
    val networkMonitor = NetworkMonitor(context)
    val syncScheduler = SyncScheduler(context)

    private val authDataSource = FirebaseAuthDataSource()
    private val firestoreDataSource = FirestoreDataSource()
    private val storageDataSource = FirebaseStorageDataSource(context)

    val authRepository: AuthRepository = AuthRepositoryImpl(authDataSource)

    val entrenamientoRepository: EntrenamientoRepository = EntrenamientoRepositoryImpl(
        dao = database.entrenamientoDao(),
        firestore = firestoreDataSource,
        storage = storageDataSource,
        networkMonitor = networkMonitor,
        syncScheduler = syncScheduler
    )

    val catalogoRepository: CatalogoRepository = CatalogoRepositoryImpl(
        fitnessApi = RetrofitClient.fitnessApi,
        climaApi = RetrofitClient.climaApi,
        cacheDao = database.ejercicioCacheDao()
    )

    val contactoRepository: ContactoRepository = ContactoRepositoryImpl(firestoreDataSource)
}
