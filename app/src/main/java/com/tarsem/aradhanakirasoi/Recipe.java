package com.tarsem.aradhanakirasoi;

/** एक रेसिपी */
public final class Recipe {
    public final String id, title, cat, emoji, time, serves, ing, steps;
    public final boolean custom; // true = ऐप से जोड़ी गई

    public Recipe(String id, String title, String cat, String emoji, String time, String serves,
                  String ing, String steps, boolean custom) {
        this.id = id; this.title = title; this.cat = cat; this.emoji = emoji;
        this.time = time; this.serves = serves; this.ing = ing; this.steps = steps; this.custom = custom;
    }
}
