package com.habitsketch.data

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromListInt(value: List<Int>): String = gson.toJson(value)

    @TypeConverter
    fun toListInt(value: String): List<Int> =
        gson.fromJson(value, object : TypeToken<List<Int>>() {}.type)

    @TypeConverter
    fun fromListString(value: List<String>): String = gson.toJson(value)

    @TypeConverter
    fun toListString(value: String): List<String> =
        gson.fromJson(value, object : TypeToken<List<String>>() {}.type)
}