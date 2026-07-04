package app.cat.listen.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cat.listen.data.preferences.PlaybackSettingsRepository
import app.cat.listen.data.remote.BilibiliCookieStore
import app.cat.listen.data.remote.RetrofitBilibiliRemoteDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val cookieInput: String = "",
    val statusText: String = "未检查登录态",
    val isChecking: Boolean = false,
    val backgroundPlaybackEnabled: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val cookieStore: BilibiliCookieStore,
    private val playbackSettingsRepository: PlaybackSettingsRepository,
    private val remoteDataSource: RetrofitBilibiliRemoteDataSource
) : ViewModel() {
    private val mutableState = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(cookieInput = cookieStore.getCookie())
        }
        viewModelScope.launch {
            playbackSettingsRepository.backgroundPlaybackEnabled.collect { enabled ->
                mutableState.value = mutableState.value.copy(backgroundPlaybackEnabled = enabled)
            }
        }
    }

    fun onCookieChanged(cookie: String) {
        mutableState.value = mutableState.value.copy(cookieInput = cookie)
    }

    fun saveCookie() {
        viewModelScope.launch {
            cookieStore.saveCookie(mutableState.value.cookieInput)
            mutableState.value = mutableState.value.copy(statusText = "Cookie 已保存，可检查登录态")
        }
    }

    fun checkLogin() {
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(isChecking = true, statusText = "正在检查登录态")
            runCatching {
                cookieStore.saveCookie(mutableState.value.cookieInput)
                remoteDataSource.getNav()
            }.onSuccess { nav ->
                mutableState.value = mutableState.value.copy(
                    isChecking = false,
                    statusText = if (nav.isLogin) {
                        "已登录：${nav.uname ?: nav.mid ?: "Bilibili 用户"}"
                    } else {
                        "Cookie 无效或未登录"
                    }
                )
            }.onFailure { throwable ->
                mutableState.value = mutableState.value.copy(
                    isChecking = false,
                    statusText = throwable.message ?: "登录态检查失败"
                )
            }
        }
    }

    fun setBackgroundPlaybackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            playbackSettingsRepository.setBackgroundPlaybackEnabled(enabled)
        }
    }
}
