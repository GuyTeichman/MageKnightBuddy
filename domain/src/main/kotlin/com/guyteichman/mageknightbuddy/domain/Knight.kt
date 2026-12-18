package com.guyteichman.mageknightbuddy.domain

/**
 * The playable Mage Knight characters. Each entry carries a [displayName] so the
 * UI can show the properly capitalized name (e.g. "Wolfhawk") instead of the
 * all-caps enum constant (`WOLFHAWK`).
 */
enum class Knight(val displayName: String) {
    TOVAK("Tovak"),
    GOLDYX("Goldyx"),
    NOROWAS("Norowas"),
    WOLFHAWK("Wolfhawk"),
    ARYTHEA("Arythea"),
    KRANG("Krang"),
    BRAEVALAR("Braevalar"),
    CORAL("Coral"),
    ;

    // A `companion object` holds members that belong to the enum type itself rather than to one
    // entry, so callers write `Knight.pickerOrder` / `Knight.default` (like a static in Java).
    companion object {
        /**
         * Every Knight sorted alphabetically by [displayName] - the order every Knight picker in the
         * UI shows. [entries] itself stays in rulebook/release order; only pickers use this one.
         */
        val pickerOrder: List<Knight> = entries.sortedBy { it.displayName }

        /**
         * The Knight a fresh setup/scoring form pre-selects: the top row of [pickerOrder], so the
         * default sits where the eye lands first in the alphabetical list (issue #122). Changing
         * this only affects *new* forms - saved sessions and drafts store the Knight by name.
         */
        val default: Knight = pickerOrder.first()
    }
}
