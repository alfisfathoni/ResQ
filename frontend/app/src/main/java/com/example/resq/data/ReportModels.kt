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
)

/** Dummy feed — replace with API call when backend is ready. */
object DummyReports {
    private val _all = mutableListOf(
        CitizenReport(
            id               = 1,
            authorName       = "GoodGramps",
            authorInitial    = "G",
            authorColor      = 0xFF5C6BC0,
            timeAgo          = "1h ago",
            distanceAway     = "1.3km from you",
            category         = ReportCategory.LAMPU_MATI,
            description      = "Streetlights along the Kebon Jeruk flyover have been out for 3 consecutive days. The area is extremely dark and poses a high risk of traffic accidents or robbery at midnight. Motorists are advised to take the lower route.",
            placeholderGradient = Pair(0xFF1A1A2E, 0xFF16213E),
            upvotes          = 24,
            comments         = 8,
        ),
        CitizenReport(
            id               = 2,
            authorName       = "Jalan Rusak / Lubang",
            authorInitial    = "J",
            authorColor      = 0xFFE53935,
            timeAgo          = "3h ago",
            distanceAway     = "2.1km from you",
            category         = ReportCategory.JALAN_RUSAK,
            description      = "Severe potholes along the Kebon Jeruk flyover have been left unrepaired for days. The area poses a high risk of traffic accidents and vehicle damage, especially at midnight. Motorists are advised to take the lower route, which is in better condition.",
            placeholderGradient = Pair(0xFF2D3436, 0xFF636E72),
            upvotes          = 41,
            comments         = 15,
        ),
        CitizenReport(
            id               = 3,
            authorName       = "SafetyWatch",
            authorInitial    = "S",
            authorColor      = 0xFF26A69A,
            timeAgo          = "5h ago",
            distanceAway     = "0.8km from you",
            category         = ReportCategory.CCTV_RUSAK,
            description      = "CCTV di perempatan Jl. Sudirman–Semanggi sudah tidak berfungsi selama seminggu. Sudah dilaporkan ke Dishub namun belum ada tindak lanjut. Mohon perhatian pihak terkait.",
            placeholderGradient = Pair(0xFF0F3460, 0xFF533483),
            upvotes          = 17,
            comments         = 5,
        ),
        CitizenReport(
            id               = 4,
            authorName       = "WargaPeduli",
            authorInitial    = "W",
            authorColor      = 0xFFFF7043,
            timeAgo          = "8h ago",
            distanceAway     = "3.2km from you",
            category         = ReportCategory.RAWAN_KEJAHATAN,
            description      = "Sudah beberapa kali terjadi aksi begal di area parkiran bawah jembatan layang Kebon Jeruk, terutama antara pukul 22.00–01.00. Harap waspada dan hindari area ini pada malam hari.",
            placeholderGradient = Pair(0xFF4A0000, 0xFF7B0000),
            upvotes          = 63,
            comments         = 22,
        ),
        CitizenReport(
            id               = 5,
            authorName       = "FloodAlert",
            authorInitial    = "F",
            authorColor      = 0xFF0288D1,
            timeAgo          = "12h ago",
            distanceAway     = "1.7km from you",
            category         = ReportCategory.BANJIR,
            description      = "Genangan air setinggi 30–40 cm di Jl. Daan Mogot KM 14 setelah hujan deras kemarin malam. Kendaraan roda dua disarankan mencari jalur alternatif.",
            placeholderGradient = Pair(0xFF006994, 0xFF0288D1),
            upvotes          = 38,
            comments         = 11,
        ),
        CitizenReport(
            id               = 6,
            authorName       = "NightRider",
            authorInitial    = "N",
            authorColor      = 0xFFAB47BC,
            timeAgo          = "1d ago",
            distanceAway     = "4.0km from you",
            category         = ReportCategory.LAMPU_MATI,
            description      = "Lampu jalan di sepanjang Jl. Panjang, Kebon Jeruk (dari McDonald's sampai perempatan Arjuna Selatan) sudah mati semua sejak 2 hari lalu. Sangat berbahaya untuk pengendara malam.",
            placeholderGradient = Pair(0xFF1A1A2E, 0xFF4A4A8A),
            upvotes          = 29,
            comments         = 7,
        ),
    )

    val all: List<CitizenReport> get() = _all.toList()

    fun byCategory(cat: ReportCategory): List<CitizenReport> =
        if (cat == ReportCategory.ALL) all else all.filter { it.category == cat }

    fun addReport(
        category   : ReportCategory,
        description: String,
        authorName : String = "Anda",
    ): CitizenReport {
        val nextId = (_all.maxOfOrNull { it.id } ?: 0) + 1
        val newReport = CitizenReport(
            id                  = nextId,
            authorName          = authorName,
            authorInitial       = authorName.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
            authorColor         = category.color,
            timeAgo             = "Baru saja",
            distanceAway        = "0.1km from you",
            category            = category,
            description         = description,
            placeholderGradient = Pair(0xFF1A1A2E, 0xFF16213E),
            upvotes             = 0,
            comments            = 0,
        )
        _all.add(0, newReport)
        return newReport
    }

    fun toggleUpvote(reportId: Int) {
        val idx = _all.indexOfFirst { it.id == reportId }
        if (idx >= 0) {
            val current = _all[idx]
            val nextUpvoted = !current.isUpvoted
            _all[idx] = current.copy(
                isUpvoted = nextUpvoted,
                upvotes   = if (nextUpvoted) current.upvotes + 1 else (current.upvotes - 1).coerceAtLeast(0),
            )
        }
    }

    fun addComment(reportId: Int, authorName: String, text: String) {
        val idx = _all.indexOfFirst { it.id == reportId }
        if (idx >= 0 && text.isNotBlank()) {
            val current = _all[idx]
            val newComment = ReportComment(authorName = authorName, text = text.trim())
            _all[idx] = current.copy(
                comments    = current.comments + 1,
                commentList = current.commentList + newComment,
            )
        }
    }
}
