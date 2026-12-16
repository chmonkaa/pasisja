package ru.moeraspisanie.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Lesson(val name: String, val start: String, val end: String, val room: String = "")

object ScheduleStore {
    val days = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница")
    private const val PREFS = "schedule_store"
    private const val KEY = "lessons_json"

    fun load(context: Context): Map<Int, List<Lesson>> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "{}") ?: "{}"
        val root = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
        return (0..4).associateWith { day ->
            val arr = root.optJSONArray(day.toString()) ?: JSONArray()
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                Lesson(o.optString("name"), o.optString("start", "08:30"), o.optString("end", "09:15"), o.optString("room"))
            }
        }
    }

    fun save(context: Context, data: Map<Int, List<Lesson>>) {
        val root = JSONObject()
        data.forEach { (day, lessons) ->
            val arr = JSONArray()
            lessons.forEach { l -> arr.put(JSONObject().put("name", l.name).put("start", l.start).put("end", l.end).put("room", l.room)) }
            root.put(day.toString(), arr)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, root.toString()).apply()
        context.sendBroadcast(android.content.Intent("ru.moeraspisanie.app.UPDATE_WIDGET").setPackage(context.packageName))
    }
}
