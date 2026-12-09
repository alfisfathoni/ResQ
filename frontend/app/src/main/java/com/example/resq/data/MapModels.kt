package com.example.resq.data

/**
 * Categories shown as filter chips on the Map screen.
 */
enum class ResponderCategory(
    val label    : String,
    val emoji    : String,
) {
    HOSPITAL  ("Hospital",   "🏥"),
    POLICE    ("Police",     "🚔"),
    AMBULANCE ("Ambulance",  "🚑"),
    FIRE      ("Fireforce",  "🚒"),
    CONTACT   ("Contact",    "📞"),
}

/**
 * A single nearby responder pin shown on the map and in the result list.
 */
data class NearbyResponder(
    val id          : Int,
    val name        : String,
    val address     : String,
    val category    : ResponderCategory,
    val lat         : Double,
    val lng         : Double,
    val distanceKm  : Double,   // straight-line from user
    val etaMinutes  : Int,      // estimated travel time
)
