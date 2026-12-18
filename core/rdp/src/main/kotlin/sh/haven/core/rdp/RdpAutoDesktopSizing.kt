package sh.haven.core.rdp

/**
 * Patched: sizing helpers for the "match this device" RDP desktop mode.
 *
 * Windows accepts desktop scale factors in 100..500 percent and the
 * DisplayControl monitor layout requires an even width in 200..8192. Android
 * densities map to those percentages; the device's physical pixel size is what
 * a Windows App-style "match this device" session requests.
 */
object RdpAutoDesktopSizing {
    /** Windows scale-factor steps (percent) understood by the RDP server. */
    val SCALE_FACTORS: IntArray = intArrayOf(100, 125, 150, 175, 200, 225, 250, 300, 350, 400, 450, 500)

    const val MIN_DIMENSION = 200
    const val MAX_DIMENSION = 8192

    /** Nearest Windows scale factor for an Android density (dpi). */
    fun scalePercentForDensity(densityDpi: Int): Int {
        if (densityDpi <= 0) return 100
        val raw = densityDpi * 100.0 / 160.0
        return SCALE_FACTORS.minByOrNull { kotlin.math.abs(it - raw) } ?: 100
    }

    /** Clamp a raw screen/viewport pixel size to a legal RDP desktop size. */
    fun normalizeSize(widthPx: Int, heightPx: Int): Pair<Int, Int> {
        val w = (widthPx.coerceIn(MIN_DIMENSION, MAX_DIMENSION) / 2) * 2
        val h = heightPx.coerceIn(MIN_DIMENSION, MAX_DIMENSION)
        return w.coerceAtLeast(MIN_DIMENSION) to h
    }
}
