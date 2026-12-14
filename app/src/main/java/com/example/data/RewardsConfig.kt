package com.example.data

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

data class OfferConfig(
    val id: String,
    val title: String,
    val subtitle: String,
    val points: Int,
    val buttonText: String,
    val style: String,
    val badge: String,
    val url: String,
    val description: String
)

data class TaskConfig(
    val id: String,
    val title: String,
    val appName: String,
    val points: Int,
    val iconLabel: String,
    val iconBgHex: String,
    val category: String,
    val url: String,
    val description: String
)

data class RedeemOptionConfig(
    val id: String,
    val title: String,
    val valueLabel: String,
    val pointsCost: Int,
    val brandKey: String,
    val badge: String
)

data class SocialLinkConfig(
    val id: String,
    val name: String,
    val handle: String,
    val url: String,
    val colorHex: String
)

data class RewardsConfig(
    val referralBonusPoints: Int = 100,
    val offers: List<OfferConfig> = emptyList(),
    val specialTasks: List<TaskConfig> = emptyList(),
    val extraTasks: List<TaskConfig> = emptyList(),
    val redeemOptions: List<RedeemOptionConfig> = emptyList(),
    val socialLinks: List<SocialLinkConfig> = emptyList()
) {
    val allTasks: List<TaskConfig>
        get() = specialTasks + extraTasks
}

object RewardsConfigLoader {
    private const val CONFIG_ASSET_NAME = "rewards_config.json"
    private const val TAG = "RewardsConfigLoader"

    fun load(context: Context): RewardsConfig {
        return try {
            val rawJson = context.assets.open(CONFIG_ASSET_NAME).bufferedReader().use { it.readText() }
            val root = JSONObject(rawJson)

            val referralBonus = root.optInt("referralBonusPoints", 100)
            val offers = parseOffers(root.optJSONArray("offers"))
            val specialTasks = parseTasks(root.optJSONArray("specialTasks"))
            val extraTasks = parseTasks(root.optJSONArray("extraTasks"))
            val redeemOptions = parseRedeemOptions(root.optJSONArray("redeemOptions"))
            val socialLinks = parseSocialLinks(root.optJSONArray("socialLinks"))

            RewardsConfig(
                referralBonusPoints = referralBonus,
                offers = offers,
                specialTasks = specialTasks,
                extraTasks = extraTasks,
                redeemOptions = redeemOptions,
                socialLinks = socialLinks
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load $CONFIG_ASSET_NAME", e)
            RewardsConfig()
        }
    }

    private fun parseOffers(array: JSONArray?): List<OfferConfig> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    OfferConfig(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        subtitle = obj.optString("subtitle", "Guaranteed"),
                        points = obj.optInt("points", 0),
                        buttonText = obj.optString("buttonText", "Claim"),
                        style = obj.optString("style", "blue_purple"),
                        badge = obj.optString("badge", ""),
                        url = obj.optString("url", "https://play.google.com/store/apps"),
                        description = obj.optString("description", "")
                    )
                )
            }
        }
    }

    private fun parseTasks(array: JSONArray?): List<TaskConfig> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    TaskConfig(
                        id = obj.optString("id"),
                        title = obj.optString("title", "Download this app"),
                        appName = obj.optString("appName", "Partner App"),
                        points = obj.optInt("points", 0),
                        iconLabel = obj.optString("iconLabel", "APP"),
                        iconBgHex = obj.optString("iconBgHex", "#5F259F"),
                        category = obj.optString("category", "Featured"),
                        url = obj.optString("url", "https://play.google.com/store/apps"),
                        description = obj.optString("description", "")
                    )
                )
            }
        }
    }

    private fun parseRedeemOptions(array: JSONArray?): List<RedeemOptionConfig> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    RedeemOptionConfig(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        valueLabel = obj.optString("valueLabel"),
                        pointsCost = obj.optInt("pointsCost", 500),
                        brandKey = obj.optString("brandKey", "gift"),
                        badge = obj.optString("badge", "")
                    )
                )
            }
        }
    }

    private fun parseSocialLinks(array: JSONArray?): List<SocialLinkConfig> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                add(
                    SocialLinkConfig(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        handle = obj.optString("handle"),
                        url = obj.optString("url"),
                        colorHex = obj.optString("colorHex", "#4F46E5")
                    )
                )
            }
        }
    }
}
