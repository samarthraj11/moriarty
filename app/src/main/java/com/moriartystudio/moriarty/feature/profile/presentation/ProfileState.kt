package com.moriartystudio.moriarty.feature.profile.presentation

import com.moriartystudio.moriarty.core.model.PlayerProfile
import com.moriartystudio.moriarty.domain.account.Account

data class ProfileState(
    val profile: PlayerProfile? = null,
    val account: Account? = null,
    val confirmReset: Boolean = false,
    val confirmLogout: Boolean = false,
)
