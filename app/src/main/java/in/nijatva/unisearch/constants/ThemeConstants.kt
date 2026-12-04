package `in`.nijatva.unisearch.constants

/**
 * The palette, as integers.
 *
 * Colours live here rather than in colors.xml because the screens build their views in code
 * and need the value, not a resource id.
 */
object ThemeConstants {

    const val SURFACE = 0xFF000000.toInt()          // pure AMOLED black
    const val CONTAINER = 0xFF12131D.toInt()        // card
    const val CONTAINER_HIGH = 0xFF161829.toInt()   // bottom sheet
    const val DIVIDER = 0xFF1E2030.toInt()
    const val ON_SURFACE = 0xFFF2F2F7.toInt()
    const val ON_SURFACE_VARIANT = 0xFF8E90A6.toInt()
    const val HEADER = 0xFFC4C6D8.toInt()
    const val ACCENT = 0xFFC8D6FF.toInt()
    const val ACCENT_DEEP = 0xFF1D3A70.toInt()
    const val TRACK_OFF = 0xFF2A2C3C.toInt()
    const val TRACK_OUTLINE = 0xFF5C5F77.toInt()
    const val SEARCH_BAR = 0xFF1D2230.toInt()

    const val THEME_SYSTEM = 0
    const val THEME_LIGHT = 1
    const val THEME_DARK = 2
    const val THEME_AMOLED = 3

    const val SEASONAL_AUTO = 0
    const val SEASONAL_NONE = 1
    const val SEASONAL_CHRISTMAS = 2
    const val SEASONAL_NEW_YEAR = 3
}
