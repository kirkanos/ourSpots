package com.kirkanos.ourspots.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Deckungsgleich mit SPOT_TYPES in packages/shared/src/enums.ts. */
@Serializable
enum class SpotType(val label: String) {
    @SerialName("stellplatz") STELLPLATZ("Stellplatz"),
    @SerialName("campingplatz") CAMPINGPLATZ("Campingplatz"),
    @SerialName("wildcamping") WILDCAMPING("Freistehen"),
    @SerialName("parkplatz") PARKPLATZ("Parkplatz"),
    @SerialName("sonstiges") SONSTIGES("Sonstiges"),
}

/** Deckungsgleich mit AMENITIES in packages/shared/src/enums.ts. */
@Serializable
enum class Amenity(val label: String) {
    @SerialName("strom") STROM("Strom"),
    @SerialName("frischwasser") FRISCHWASSER("Frischwasser"),
    @SerialName("entsorgung_grauwasser") ENTSORGUNG_GRAUWASSER("Grauwasser-Entsorgung"),
    @SerialName("entsorgung_chemie") ENTSORGUNG_CHEMIE("Chemie-WC-Entsorgung"),
    @SerialName("wc") WC("WC"),
    @SerialName("dusche") DUSCHE("Dusche"),
    @SerialName("wlan") WLAN("WLAN"),
    @SerialName("muell") MUELL("Müllentsorgung"),
    @SerialName("hund_erlaubt") HUND_ERLAUBT("Hunde erlaubt"),
    @SerialName("ruhig") RUHIG("Ruhig"),
    @SerialName("schranke") SCHRANKE("Schranke"),
    @SerialName("wintertauglich") WINTERTAUGLICH("Wintertauglich"),
    @SerialName("restaurant") RESTAURANT("Restaurant"),
    @SerialName("einkauf_nah") EINKAUF_NAH("Einkauf in der Nähe"),
    @SerialName("oepnv_nah") OEPNV_NAH("ÖPNV in der Nähe"),
    @SerialName("badestelle") BADESTELLE("Badestelle"),
    @SerialName("spielplatz") SPIELPLATZ("Spielplatz"),
    @SerialName("bezahlung_karte") BEZAHLUNG_KARTE("Kartenzahlung"),
}

@Serializable
enum class SpotSource {
    @SerialName("gps") GPS,
    @SerialName("manual") MANUAL,
    @SerialName("import") IMPORT,
}

@Serializable
enum class SpotSort {
    @SerialName("visitedAt") VISITED_AT,
    @SerialName("rating") RATING,
    @SerialName("name") NAME,
    @SerialName("createdAt") CREATED_AT,
}

/** Deckungsgleich mit TRIP_STATUSES in packages/shared/src/enums.ts. */
@Serializable
enum class TripStatus(val label: String) {
    @SerialName("planned") PLANNED("Geplant"),
    @SerialName("active") ACTIVE("Unterwegs"),
    @SerialName("done") DONE("Abgeschlossen"),
}

/** Deckungsgleich mit TRIP_ROLES in packages/shared/src/enums.ts. */
@Serializable
enum class TripRole {
    @SerialName("owner") OWNER,
    @SerialName("editor") EDITOR,
    @SerialName("viewer") VIEWER,
}

/** Deckungsgleich mit WAYPOINT_KINDS in packages/shared/src/enums.ts. */
@Serializable
enum class WaypointKind {
    @SerialName("start") START,
    @SerialName("via") VIA,
    @SerialName("end") END,
}

/** Deckungsgleich mit EXPENSE_CATEGORIES in packages/shared/src/enums.ts. */
/** Beschriftungen wie CATEGORY_LABELS in TripJournal.tsx (dort lokal definiert, nicht in enums.ts). */
@Serializable
enum class ExpenseCategory(val label: String) {
    @SerialName("sprit") SPRIT("Sprit"),
    @SerialName("stellplatz") STELLPLATZ("Stellplatz"),
    @SerialName("maut") MAUT("Maut und Fähren"),
    @SerialName("essen") ESSEN("Essen und Einkauf"),
    @SerialName("freizeit") FREIZEIT("Freizeit"),
    @SerialName("sonstiges") SONSTIGES("Sonstiges"),
}

/** Deckungsgleich mit ROUTE_PREFERENCES in packages/shared/src/enums.ts. */
@Serializable
enum class RoutePreference(val label: String) {
    @SerialName("recommended") RECOMMENDED("Empfohlen"),
    @SerialName("fastest") FASTEST("Schnellste"),
    @SerialName("shortest") SHORTEST("Kürzeste"),
}

/** Deckungsgleich mit dem Status-Feld in VideoJobDto (packages/shared/src/types.ts). */
@Serializable
enum class VideoJobStatus(val label: String) {
    @SerialName("wartend") WARTEND("Wartet"),
    @SerialName("laeuft") LAEUFT("Läuft"),
    @SerialName("fertig") FERTIG("Fertig"),
    @SerialName("fehler") FEHLER("Fehler"),
}

/** Deckungsgleich mit VIDEO_STILE in packages/shared/src/schemas.ts. */
@Serializable
enum class VideoStil(val label: String) {
    @SerialName("liberty") LIBERTY("Liberty"),
    @SerialName("bright") BRIGHT("Hell"),
    @SerialName("positron") POSITRON("Positron"),
    @SerialName("satellit") SATELLIT("Satellit"),
    @SerialName("raster") RASTER("Raster"),
}

/** Deckungsgleich mit VIDEO_MARKER in packages/shared/src/schemas.ts. */
@Serializable
enum class VideoMarker(val label: String) {
    @SerialName("wohnmobil") WOHNMOBIL("Wohnmobil"),
    @SerialName("auto") AUTO("Auto"),
    @SerialName("punkt") PUNKT("Punkt"),
}

/** Deckungsgleich mit den Schluesseln von VIDEO_GROESSEN in packages/shared/src/schemas.ts. */
@Serializable
enum class VideoGroesse(val label: String) {
    @SerialName("720p") HD("720p"),
    @SerialName("1080p") FULL_HD("1080p"),
    @SerialName("4k") UHD("4K"),
    @SerialName("hochformat") HOCHFORMAT("Hochformat (Handy)"),
}
