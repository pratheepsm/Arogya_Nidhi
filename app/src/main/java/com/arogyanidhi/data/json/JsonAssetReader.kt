package com.arogyanidhi.data.json

import android.content.Context
import com.google.gson.Gson
import java.lang.reflect.Type

class JsonAssetReader(
    private val context: Context,
    private val gson: Gson = Gson()
) {
    fun <T> readAsset(fileName: String, type: Type): T {
        val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
        return gson.fromJson(json, type)
    }
}
