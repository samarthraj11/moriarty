package com.moriartystudio.moriarty.feature.settings.presentation

import androidx.lifecycle.ViewModel
import com.moriartystudio.moriarty.data.account.AccountStore
import com.moriartystudio.moriarty.data.sync.CloudSave
import kotlin.coroutines.cancellation.CancellationException
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class SettingsViewModel(private val accounts: AccountStore, private val cloud: CloudSave) : ViewModel(), OrbitContainerHost<SettingsState, SettingsState, SettingsSideEffect> {
    override val container = orbitContainer<SettingsState, SettingsSideEffect>(SettingsState(signedIn = accounts.current() != null))
    fun sound(value: Boolean) = intent { reduce { state.copy(soundEnabled = value) } }
    fun haptics(value: Boolean) = intent { reduce { state.copy(hapticsEnabled = value) } }
    fun timer(value: Boolean) = intent { reduce { state.copy(timerVisible = value) } }
    fun motion(value: Boolean) = intent { reduce { state.copy(reduceMotion = value) } }
    fun largerText(value: Boolean) = intent { reduce { state.copy(largerText = value) } }
    fun contrast(value: Boolean) = intent { reduce { state.copy(highContrast = value) } }
    fun descriptions(value: Boolean) = intent { reduce { state.copy(audioDescriptions = value) } }
    fun colourClues(value: Boolean) = intent { reduce { state.copy(colourIndependent = value) } }
    fun confirmHint(value: Boolean) = intent { reduce { state.copy(confirmHint = value) } }
    fun back() = intent { postSideEffect(SettingsSideEffect.GoBack) }
    fun refresh() = intent { reduce { state.copy(signedIn = accounts.current() != null) } }
    fun signOut() = intent {
        cloud.signOut()
        postSideEffect(SettingsSideEffect.SignOut)
    }

    fun askDelete() = intent { reduce { state.copy(confirmDelete = true) } }
    fun dismissDelete() = intent { reduce { state.copy(confirmDelete = false) } }
    fun deleteAccount() = intent {
        reduce { state.copy(confirmDelete = false, busy = true) }
        try {
            cloud.deleteAccount()
            postSideEffect(SettingsSideEffect.SignOut)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reduce { state.copy(busy = false) }
            postSideEffect(SettingsSideEffect.DeleteFailed)
        }
    }
}
