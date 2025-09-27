package com.dungeon.util;

import java.util.Locale;

public final class Text {
    private Text(){}
    public static String normalize(String s){
        if (s == null) return "";
        String lower = s.toLowerCase(Locale.ROOT).trim();
        lower = lower.replaceAll("[^a-z0-9 ]", " ");
        lower = lower.replaceAll("\\s+", " ");
        return lower;
    }
}