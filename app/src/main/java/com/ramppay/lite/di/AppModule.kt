package com.ramppay.lite.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.ramppay.lite.BuildConfig
import com.ramppay.lite.data.local.AppDatabase
import com.ramppay.lite.data.local.AuthLocalDataSource
import com.ramppay.lite.data.remote.FlaskRemoteDataSource
import com.ramppay.lite.data.remote.api.RampApiService
import com.ramppay.lite.data.remote.network.AuthInterceptor
import com.ramppay.lite.data.repo.AuthRepositoryImpl
import com.ramppay.lite.data.repo.BudgetRepositoryImpl
import com.ramppay.lite.data.sync.SyncScheduler
import com.ramppay.lite.domain.repository.AuthRepository
import com.ramppay.lite.domain.repository.BudgetRepository
import com.ramppay.lite.domain.usecase.ComputeBudgetStatusUseCase
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: AppDatabase = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        "ramp_pay_lite.db"
    ).fallbackToDestructiveMigration().build()

    private val authLocalDataSource = AuthLocalDataSource(appContext)
    private val gson = Gson()
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(authLocalDataSource))
        .build()
    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
    private val apiService = retrofit.create(RampApiService::class.java)
    private val remoteDataSource = FlaskRemoteDataSource(apiService, gson)
    private val computeBudgetStatusUseCase = ComputeBudgetStatusUseCase()
    val syncScheduler = SyncScheduler(appContext)

    val authRepository: AuthRepository = AuthRepositoryImpl(authLocalDataSource)
    val budgetRepository: BudgetRepository = BudgetRepositoryImpl(
        db = database,
        computeBudgetStatus = computeBudgetStatusUseCase,
        remoteDataSource = remoteDataSource
    )
}
