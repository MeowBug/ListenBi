package app.cat.listen.ui.settings

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.preferences.AppThemeMode
import app.cat.listen.data.preferences.FavoriteFilterPreferencesRepository
import app.cat.listen.data.preferences.PlaybackSettingsDefaults
import app.cat.listen.data.preferences.PlaybackSettingsRepository
import app.cat.listen.data.preferences.ThemePreferencesRepository
import app.cat.listen.data.remote.BilibiliLoginRequiredException
import app.cat.listen.data.remote.BilibiliQrLoginRepository
import app.cat.listen.data.remote.QrLoginPollStatus
import app.cat.listen.data.remote.RetrofitBilibiliRemoteDataSource
import app.cat.listen.data.repository.FavoritesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isLoggedIn: Boolean = false,
    val userName: String = "未登录",
    val userFaceUrl: String = "",
    val loginStatusText: String = "未登录",
    val isQrDialogVisible: Boolean = false,
    val qrBitmap: Bitmap? = null,
    val qrCodeKey: String? = null,
    val qrStatusText: String = "",
    val isGeneratingQr: Boolean = false,
    val isPollingQr: Boolean = false,
    val qrSavedMessage: String? = null,
    val favoriteFilterEnabled: Boolean = false,
    val selectedFavoriteCollectionIds: Set<String> = emptySet(),
    val filterCollections: List<FavoriteCollection> = emptyList(),
    val isFavoriteFilterDialogVisible: Boolean = false,
    val isLoadingFilterCollections: Boolean = false,
    val filterErrorMessage: String? = null,
    val backgroundPlaybackEnabled: Boolean = PlaybackSettingsDefaults.BACKGROUND_PLAYBACK_ENABLED,
    val themeMode: AppThemeMode = AppThemeMode.DEFAULT,
    val isThemeDialogVisible: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val playbackSettingsRepository: PlaybackSettingsRepository,
    private val remoteDataSource: RetrofitBilibiliRemoteDataSource,
    private val qrLoginRepository: BilibiliQrLoginRepository,
    private val qrCodeImageStore: QrCodeImageStore,
    private val favoriteFilterPreferencesRepository: FavoriteFilterPreferencesRepository,
    private val favoritesRepository: FavoritesRepository,
    private val themePreferencesRepository: ThemePreferencesRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = mutableState.asStateFlow()

    private var pollJob: Job? = null

    init {
        refreshProfile()
        viewModelScope.launch {
            playbackSettingsRepository.backgroundPlaybackEnabled.collect { enabled ->
                mutableState.value = mutableState.value.copy(backgroundPlaybackEnabled = enabled)
            }
        }
        viewModelScope.launch {
            themePreferencesRepository.themeMode.collect { themeMode ->
                mutableState.value = mutableState.value.copy(themeMode = themeMode)
            }
        }
        viewModelScope.launch {
            favoriteFilterPreferencesRepository.favoriteFilterEnabled.collect { enabled ->
                mutableState.value = mutableState.value.copy(favoriteFilterEnabled = enabled)
                if (enabled && mutableState.value.isLoggedIn) {
                    loadFilterCollections()
                }
            }
        }
        viewModelScope.launch {
            favoriteFilterPreferencesRepository.selectedFavoriteCollectionIds.collect { ids ->
                mutableState.value = mutableState.value.copy(selectedFavoriteCollectionIds = ids)
            }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            runCatching {
                remoteDataSource.getNav()
            }.onSuccess { nav ->
                val loggedIn = nav.isLogin && nav.mid != null
                mutableState.value = mutableState.value.copy(
                    isLoggedIn = loggedIn,
                    userName = if (loggedIn) nav.uname ?: "Bilibili 用户" else "未登录",
                    userFaceUrl = if (loggedIn) nav.face.orEmpty() else "",
                    loginStatusText = if (loggedIn) "已登录" else "未登录"
                )
                if (loggedIn && mutableState.value.favoriteFilterEnabled) {
                    loadFilterCollections()
                }
            }.onFailure {
                mutableState.value = mutableState.value.copy(
                    isLoggedIn = false,
                    userName = "未登录",
                    userFaceUrl = "",
                    loginStatusText = "未登录"
                )
            }
        }
    }

    fun startQrLogin() {
        viewModelScope.launch {
            pollJob?.cancel()
            mutableState.value = mutableState.value.copy(
                isGeneratingQr = true,
                qrSavedMessage = null,
                qrStatusText = "正在生成二维码",
                isQrDialogVisible = true
            )
            runCatching {
                qrLoginRepository.generateQrCode()
            }.onSuccess { session ->
                val bitmap = qrCodeImageStore.createQrBitmap(session.url)
                mutableState.value = mutableState.value.copy(
                    isGeneratingQr = false,
                    qrBitmap = bitmap,
                    qrCodeKey = session.qrcodeKey,
                    qrStatusText = "等待扫码",
                    isPollingQr = true
                )
                startPolling(session.qrcodeKey)
            }.onFailure { throwable ->
                mutableState.value = mutableState.value.copy(
                    isGeneratingQr = false,
                    isPollingQr = false,
                    qrStatusText = throwable.message ?: "二维码生成失败"
                )
            }
        }
    }

    fun closeQrDialog() {
        pollJob?.cancel()
        pollJob = null
        mutableState.value = mutableState.value.copy(
            isQrDialogVisible = false,
            isPollingQr = false,
            qrSavedMessage = null
        )
    }

    fun saveQrCodeImage() {
        val bitmap = mutableState.value.qrBitmap ?: return
        viewModelScope.launch {
            val saved = qrCodeImageStore.saveToPictures(bitmap)
            mutableState.value = mutableState.value.copy(
                qrSavedMessage = if (saved) {
                    "二维码已保存到相册"
                } else {
                    "二维码保存失败"
                }
            )
        }
    }

    fun setFavoriteFilterEnabled(enabled: Boolean) {
        viewModelScope.launch {
            favoriteFilterPreferencesRepository.setFavoriteFilterEnabled(enabled)
            if (enabled && mutableState.value.isLoggedIn) {
                loadFilterCollections()
            } else {
                mutableState.value = mutableState.value.copy(isFavoriteFilterDialogVisible = false)
            }
        }
    }

    fun openFavoriteFilterDialog() {
        if (!mutableState.value.favoriteFilterEnabled || !mutableState.value.isLoggedIn) {
            return
        }
        mutableState.value = mutableState.value.copy(isFavoriteFilterDialogVisible = true)
        loadFilterCollections()
    }

    fun closeFavoriteFilterDialog() {
        mutableState.value = mutableState.value.copy(isFavoriteFilterDialogVisible = false)
    }

    fun toggleFavoriteCollection(collectionId: String) {
        viewModelScope.launch {
            val current = favoriteFilterPreferencesRepository.selectedFavoriteCollectionIds.first()
            val next = if (collectionId in current) {
                current - collectionId
            } else {
                current + collectionId
            }
            favoriteFilterPreferencesRepository.setSelectedFavoriteCollectionIds(next)
        }
    }

    fun setBackgroundPlaybackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            playbackSettingsRepository.setBackgroundPlaybackEnabled(enabled)
        }
    }

    fun openThemeDialog() {
        mutableState.value = mutableState.value.copy(isThemeDialogVisible = true)
    }

    fun closeThemeDialog() {
        mutableState.value = mutableState.value.copy(isThemeDialogVisible = false)
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            themePreferencesRepository.setThemeMode(mode)
            mutableState.value = mutableState.value.copy(isThemeDialogVisible = false)
        }
    }

    fun loadFilterCollections() {
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(
                isLoadingFilterCollections = true,
                filterErrorMessage = null
            )
            runCatching {
                favoritesRepository.getFavoriteCollections()
            }.onSuccess { collections ->
                mutableState.value = mutableState.value.copy(
                    filterCollections = collections,
                    isLoadingFilterCollections = false
                )
            }.onFailure { throwable ->
                mutableState.value = mutableState.value.copy(
                    isLoadingFilterCollections = false,
                    filterErrorMessage = if (throwable is BilibiliLoginRequiredException) {
                        "登录后可选择收藏夹"
                    } else {
                        throwable.message ?: "收藏夹读取失败"
                    }
                )
            }
        }
    }

    private fun startPolling(qrcodeKey: String) {
        pollJob = viewModelScope.launch {
            while (true) {
                delay(2_000L)
                runCatching {
                    qrLoginRepository.poll(qrcodeKey)
                }.onSuccess { result ->
                    when (result.status) {
                        QrLoginPollStatus.NotScanned -> {
                            mutableState.value = mutableState.value.copy(qrStatusText = "等待扫码")
                        }
                        QrLoginPollStatus.ScannedNotConfirmed -> {
                            mutableState.value = mutableState.value.copy(qrStatusText = "已扫码，等待确认")
                        }
                        QrLoginPollStatus.Expired -> {
                            mutableState.value = mutableState.value.copy(
                                qrStatusText = "二维码已过期，请重新生成",
                                isPollingQr = false
                            )
                            break
                        }
                        QrLoginPollStatus.Success -> {
                            mutableState.value = mutableState.value.copy(
                                qrStatusText = "登录成功",
                                isPollingQr = false
                            )
                            refreshProfile()
                            break
                        }
                        QrLoginPollStatus.Failed -> {
                            mutableState.value = mutableState.value.copy(
                                qrStatusText = result.message,
                                isPollingQr = false
                            )
                            break
                        }
                    }
                }.onFailure { throwable ->
                    mutableState.value = mutableState.value.copy(
                        qrStatusText = throwable.message ?: "登录状态获取失败",
                        isPollingQr = false
                    )
                    break
                }
            }
        }
    }

    override fun onCleared() {
        pollJob?.cancel()
        super.onCleared()
    }
}
