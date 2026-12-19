package com.guyteichman.mageknightbuddy.ui.help

import com.guyteichman.mageknightbuddy.domain.Knight
import com.guyteichman.mageknightbuddy.domain.Scenario

/**
 * The [FieldHelp] key of [knight]'s own version of the standard entry [key] in Solo Conquest
 * Challenge, e.g. "Goldyx's challenge: Greatest Knowledge" (issue #426).
 */
internal fun knightChallengeHelpKey(knight: Knight, key: String): String =
    "${knight.displayName}'s challenge: $key"

/**
 * Swaps each standard help key in [keys] for [knight]'s own entry when [scenario] is Solo Conquest
 * Challenge and [fieldHelp] has one, so the "?" dialog states that Knight's overridden value, and
 * any win condition checked against that page's input (AD rulebook p.42), instead of the standard
 * one. Every other key, Knight, and scenario is unchanged.
 */
internal fun resolveHelpKeys(
    keys: List<String>,
    scenario: Scenario,
    knight: Knight,
    fieldHelp: Map<String, FieldHelp>,
): List<String> =
    if (scenario != Scenario.SoloConquestChallenge) {
        keys
    } else {
        // takeIf keeps the Knight key only if field_help.json has it; otherwise `?:` falls back
        // to the standard key. The JSON is the one list of which fields a Knight overrides.
        keys.map { key -> knightChallengeHelpKey(knight, key).takeIf { it in fieldHelp } ?: key }
    }
