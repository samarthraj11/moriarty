package com.moriartystudio.moriarty.feature.profile.presentation

import androidx.lifecycle.ViewModel
import com.moriartystudio.moriarty.data.account.AccountStore
import com.moriartystudio.moriarty.data.sync.CloudSave
import com.moriartystudio.moriarty.domain.repository.GameRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class ProfileViewModel(private val repository: GameRepository, private val accounts: AccountStore, private val cloud: CloudSave) : ViewModel(), OrbitContainerHost<ProfileState, ProfileState, ProfileSideEffect> {
    override val container = orbitContainer<ProfileState, ProfileSideEffect>(ProfileState(profile = repository.profile(), account = accounts.current()))

    fun refresh() = intent { reduce { state.copy(profile = repository.profile(), account = accounts.current()) } }
    fun settings() = intent { postSideEffect(ProfileSideEffect.OpenSettings) }

    fun askReset() = intent { reduce { state.copy(confirmReset = true) } }
    fun dismissReset() = intent { reduce { state.copy(confirmReset = false) } }
    fun reset() = intent {
        cloud.reset()
        reduce { state.copy(profile = repository.profile(), confirmReset = false) }
        postSideEffect(ProfileSideEffect.ProgressReset)
    }

    // Signing out only forgets the account on this phone; solves and points stay.
    fun askLogout() = intent { reduce { state.copy(confirmLogout = true) } }
    fun dismissLogout() = intent { reduce { state.copy(confirmLogout = false) } }
    fun logout() = intent {
        cloud.signOut()
        reduce { state.copy(confirmLogout = false, account = null) }
        postSideEffect(ProfileSideEffect.LoggedOut)
    }
}
