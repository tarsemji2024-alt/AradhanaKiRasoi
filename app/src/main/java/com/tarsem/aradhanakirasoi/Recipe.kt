package com.tarsem.aradhanakirasoi

/** एक रेसिपी */
data class Recipe(
    val id: String,
    val title: String,
    val cat: String,
    val emoji: String,
    val time: String,
    val serves: String,
    val ing: String,
    val steps: String,
    val custom: Boolean
)
