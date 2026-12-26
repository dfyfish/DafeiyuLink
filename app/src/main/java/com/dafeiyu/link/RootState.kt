package com.dafeiyu.link

import android.content.Context

object RootState {
    private const val PREF = "dafeiyu"
    private const val KEY = "rooted"

    fun isRooted(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getBoolean(KEY, false)

    fun setRooted(ctx: Context, v: Boolean) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putBoolean(KEY, v).apply()
    }
}
