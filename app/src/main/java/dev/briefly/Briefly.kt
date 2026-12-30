package dev.briefly

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.work.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.components.SingletonComponent
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object Dependencies {
    @Provides @Singleton
    fun articles(app: Application): Articles =
        Room.databaseBuilder(app, NewsDb::class.java, "news").build().articles()

    @Provides @Singleton
    fun api(): Wire = Retrofit.Builder().baseUrl(BuildConfig.WIRE_URL)
        .addConverterFactory(GsonConverterFactory.create()).build().create(Wire::class.java)
}

@HiltAndroidApp
class Briefly : Application() {
    @Inject lateinit var repository: Repository

    override fun onCreate() {
        super.onCreate()
        val network = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val manager = WorkManager.getInstance(this)
        manager.enqueueUniqueWork("catch-up", ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<SyncWorker>().setConstraints(network).build())
        manager.enqueueUniquePeriodicWork("headlines", ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setInitialDelay(15, TimeUnit.MINUTES).setConstraints(network).build())
    }
}

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        (applicationContext as Briefly).repository.download(false)
        Result.success()
    } catch (e: IOException) {
        Result.retry()
    }
}
