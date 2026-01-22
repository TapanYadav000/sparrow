package com.opensociety.sparrow.profilemodels

data class Level(
    val level: Int,
    val currentXP: Int,
    val xpIntoCurrentLevel: Int,
    val xpToNextLevel: Int,
    val xpForNextLevel: Int,
    val totalXPForCurrentLevel: Int
)

