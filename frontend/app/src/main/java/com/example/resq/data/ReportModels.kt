package com.example.resq.data

/** Categories for citizen hazard reports — matches the filter chips in design. */
enum class ReportCategory(val label: String, val color: Long) {
    ALL             ("All Reports",       0xFFF03738),
    LAMPU_MATI      ("Lampu Mati",        0xFFFF6D00),
    CCTV_RUSAK      ("CCTV Rusak",        0xFF1E88E5),
    RAWAN_KEJAHATAN ("Rawan Kejahatan",   0xFF8D6E63),
    JALAN_RUSAK     ("Jalan Rusak",       0xFFE53935),
    BANJIR          ("Banjir",            0xFF0288D1),
    SAMPAH          ("Sampah",            0xFF66BB6A),
    GENANGAN_AIR    ("Genangan Air",      0xFF26C6DA),
}

/** A single comment on a citizen hazard report. */
data class ReportComment(
    val authorName: String,
    val text      : String,
    val timeAgo   : String = "Baru saja",
    val backendId : String? = null,
)

/** A single citizen hazard report shown in the feed. */
data class CitizenReport(
    val id          : Int,
    val authorName  : String,
    val authorInitial: String,       // first letter for avatar
    val authorColor : Long,          // avatar bg colour
    val timeAgo     : String,        // e.g. "1h ago"
    val distanceAway: String,        // e.g. "1.3km from you"
    val category    : ReportCategory,
    val description : String,
    val imageRes    : Int? = null,   // null = use gradient placeholder
    val placeholderGradient: Pair<Long, Long>? = null,
    val upvotes     : Int = 0,
    val isUpvoted   : Boolean = false,
    val comments    : Int = 0,
    val commentList : List<ReportComment> = emptyList(),
    val backendId   : String? = null,
    val imageUrl    : String? = null,
)

object ReportCategoryMapper {
    fun fromBackendCategory(raw: String): ReportCategory = when (raw.uppercase()) {
        "STREETLIGHT_OUT" -> ReportCategory.LAMPU_MATI
        "CCTV_BROKEN"     -> ReportCategory.CCTV_RUSAK
        "CRIME",
        "HARASSMENT",
        "SUSPICIOUS"      -> ReportCategory.RAWAN_KEJAHATAN
        "PUBLIC_FACILITY",
        "ACCIDENT"        -> ReportCategory.JALAN_RUSAK
        "DISASTER"        -> ReportCategory.BANJIR
        else              -> ReportCategory.LAMPU_MATI
    }

    fun toBackendCategory(cat: ReportCategory): String = when (cat) {
        ReportCategory.LAMPU_MATI      -> "STREETLIGHT_OUT"
        ReportCategory.CCTV_RUSAK      -> "CCTV_BROKEN"
        ReportCategory.RAWAN_KEJAHATAN -> "CRIME"
        ReportCategory.JALAN_RUSAK     -> "PUBLIC_FACILITY"
        ReportCategory.BANJIR,
        ReportCategory.GENANGAN_AIR    -> "DISASTER"
        ReportCategory.SAMPAH          -> "OTHER"
        ReportCategory.ALL             -> "OTHER"
    }
}
