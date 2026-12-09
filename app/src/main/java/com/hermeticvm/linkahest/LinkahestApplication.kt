package com.hermeticvm.linkahest

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.hermeticvm.linkahest.data.database.AppDatabase
import com.hermeticvm.linkahest.data.models.Frontend
import com.hermeticvm.linkahest.data.repository.LinkTransformationRepository
import com.hermeticvm.linkahest.data.repository.SettingsRepository
import com.hermeticvm.linkahest.domain.usecases.observeHistoryRetention
import com.hermeticvm.linkahest.domain.transformers.TwitterTransformer
import com.hermeticvm.linkahest.domain.transformers.YouTubeTransformer
import com.hermeticvm.linkahest.domain.transformers.RedditTransformer
import com.hermeticvm.linkahest.domain.transformers.MediumTransformer
import com.hermeticvm.linkahest.domain.transformers.UniversalCleanerTransformer
import com.hermeticvm.linkahest.domain.usecases.TransformLinkUseCase

class LinkahestApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database by lazy { AppDatabase.getDatabase(this) }
    
    val repository by lazy { LinkTransformationRepository(database.linkTransformationDao()) }
    val settingsRepository by lazy { SettingsRepository(this) }
    
    private suspend fun instanceFor(frontend: Frontend): String =
        frontend.effectiveInstance(settingsRepository.userSettings.first())

    val twitterTransformer by lazy { TwitterTransformer { instanceFor(Frontend.TWITTER) } }
    val youtubeTransformer by lazy { YouTubeTransformer { instanceFor(Frontend.YOUTUBE) } }
    val redditTransformer by lazy { RedditTransformer { instanceFor(Frontend.REDDIT) } }
    val mediumTransformer by lazy { MediumTransformer { instanceFor(Frontend.MEDIUM) } }

    val universalCleanerTransformer by lazy { UniversalCleanerTransformer() }
    
    val transformLinkUseCase by lazy { 
        TransformLinkUseCase(
            repository,
            youtubeTransformer,
            twitterTransformer,
            redditTransformer,
            mediumTransformer,
            universalCleanerTransformer
        ) {
            settingsRepository.userSettings.first().historyEnabled
        }
    }

    override fun onCreate() {
        super.onCreate()

        applicationScope.launch {
            observeHistoryRetention(settingsRepository.userSettings) {
                repository.clearAllTransformations()
            }
        }
    }
}
