package com.moriartystudio.moriarty.domain.account

/**
 * The signed-in player. Only what Google shares for display, plus [userId], the id of this player's
 * row on our backend. No tokens are kept on the device.
 */
data class Account(val name: String, val email: String, val photoUrl: String? = null, val userId: String? = null)
