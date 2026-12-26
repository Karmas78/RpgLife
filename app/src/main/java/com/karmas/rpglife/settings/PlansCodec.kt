package com.karmas.rpglife.settings

import org.json.JSONArray
import org.json.JSONObject

object PlansCodec {
    fun encode(plans: List<IfThenPlan>): String {
        val array = JSONArray()
        for (plan in plans) {
            array.put(
                JSONObject().apply {
                    put("id", plan.id)
                    put("activityId", plan.activityId)
                    put("activityName", plan.activityName)
                    put("cue", plan.cue)
                    put("startHour", plan.startHour)
                    put("endHour", plan.endHour)
                    put("minutes", plan.minutes)
                }
            )
        }
        return array.toString()
    }

    fun decode(raw: String?): List<IfThenPlan> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val activityId = obj.optString("activityId")
                if (activityId.isBlank()) return@mapNotNull null
                IfThenPlan(
                    id = obj.optString("id", activityId),
                    activityId = activityId,
                    activityName = obj.optString("activityName", activityId),
                    cue = obj.optString("cue", "Cuando tenga un momento"),
                    startHour = obj.optInt("startHour", 18).coerceIn(0, 23),
                    endHour = obj.optInt("endHour", 22).coerceIn(0, 23),
                    minutes = obj.optInt("minutes", 10).coerceAtLeast(1)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
