package com.moriartystudio.moriarty.feature.settings.presentation

data class SettingsState(
    val signedIn: Boolean = false,
    val confirmDelete: Boolean = false,
    val busy: Boolean = false,
    val haptics: Boolean = true,
    val showTimer: Boolean = true,
)
