package com.guyteichman.mageknightbuddy.data

import com.guyteichman.mageknightbuddy.domain.AgainstTheApocalypseScoringInput
import com.guyteichman.mageknightbuddy.domain.AgainstTheDragonScoringInput
import com.guyteichman.mageknightbuddy.domain.AgainstTheHorsemenScoringInput
import com.guyteichman.mageknightbuddy.domain.ApocalypseIsHereScoringInput
import com.guyteichman.mageknightbuddy.domain.CombatLevel
import com.guyteichman.mageknightbuddy.domain.FirstReconnaissanceScoringInput
import com.guyteichman.mageknightbuddy.domain.ForTheCouncilScoringInput
import com.guyteichman.mageknightbuddy.domain.FracturedLandsScoringInput
import com.guyteichman.mageknightbuddy.domain.HiddenValleyScoringInput
import com.guyteichman.mageknightbuddy.domain.Knight
import com.guyteichman.mageknightbuddy.domain.LifeAndDeathScoringInput
import com.guyteichman.mageknightbuddy.domain.LostRelicScoringInput
import com.guyteichman.mageknightbuddy.domain.RaceLevel
import com.guyteichman.mageknightbuddy.domain.RealmOfTheDeadScoringInput
import com.guyteichman.mageknightbuddy.domain.ReputationTrackSpace
import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.domain.ScoresRoundsFinishedEarly
import com.guyteichman.mageknightbuddy.domain.ScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloBlitzScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloConquestChallengeScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloConquestScoringInput
import com.guyteichman.mageknightbuddy.domain.StandardAchievements
import com.guyteichman.mageknightbuddy.domain.UnitTally
import com.guyteichman.mageknightbuddy.domain.VolkaresQuestScoringInput
import com.guyteichman.mageknightbuddy.domain.VolkaresReturnScoringInput

private fun StandardAchievements.toDto(): StandardAchievementsDto = StandardAchievementsDto(
    spellsInDeck = spellsInDeck,
    advancedActionsInDeck = advancedActionsInDeck,
    units = units.map { UnitTallyDto(level = it.level, healthyCount = it.healthyCount, woundedCount = it.woundedCount) },
    shieldsOnAdventureSites = shieldsOnAdventureSites,
    artifacts = artifacts,
    crystalsInInventory = crystalsInInventory,
    shieldsOnConquerSites = shieldsOnConquerSites,
    woundsInDeck = woundsInDeck,
)

private fun StandardAchievementsDto.toDomain(): StandardAchievements = StandardAchievements(
    spellsInDeck = spellsInDeck,
    advancedActionsInDeck = advancedActionsInDeck,
    units = units.map { UnitTally(level = it.level, healthyCount = it.healthyCount, woundedCount = it.woundedCount) },
    shieldsOnAdventureSites = shieldsOnAdventureSites,
    artifacts = artifacts,
    crystalsInInventory = crystalsInInventory,
    shieldsOnConquerSites = shieldsOnConquerSites,
    woundsInDeck = woundsInDeck,
)

/**
 * Converts any [ScoringInput] variant to its JSON-serializable [ScoringInputDto] mirror, one
 * `when` branch per scenario - see [ScoringInputDto] for why this indirection exists instead of
 * annotating the domain classes directly.
 */
fun ScoringInput.toDto(): ScoringInputDto = when (this) {
    is SoloConquestScoringInput -> ScoringInputDto.SoloConquest(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        citiesConquered = citiesConquered,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        questPoints = questPoints,
        unusedFactionTokens = unusedFactionTokens,
    )
    is SoloBlitzScoringInput -> ScoringInputDto.SoloBlitz(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        citiesConquered = citiesConquered,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        questPoints = questPoints,
        unusedFactionTokens = unusedFactionTokens,
    )
    is FirstReconnaissanceScoringInput -> ScoringInputDto.FirstReconnaissance(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        cityRevealed = cityRevealed,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ForTheCouncilScoringInput -> ScoringInputDto.ForTheCouncil(
        questPoints = questPoints,
        reputationTrackSpaceName = reputationTrackSpace.name,
    )
    is HiddenValleyScoringInput -> ScoringInputDto.HiddenValley(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        highPriestessDefeated = highPriestessDefeated,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is RealmOfTheDeadScoringInput -> ScoringInputDto.RealmOfTheDead(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        graveyardsSealed = graveyardsSealed,
        necromancerDefeated = necromancerDefeated,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is AgainstTheDragonScoringInput -> ScoringInputDto.AgainstTheDragon(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        headsDefeated = headsDefeated,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is AgainstTheHorsemenScoringInput -> ScoringInputDto.AgainstTheHorsemen(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        horsemenDefeated = horsemenDefeated,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ApocalypseIsHereScoringInput -> ScoringInputDto.ApocalypseIsHere(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        horsemenDefeated = horsemenDefeated,
        headsDefeated = headsDefeated,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is FracturedLandsScoringInput -> ScoringInputDto.FracturedLands(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        questPoints = questPoints,
        unusedFactionTokens = unusedFactionTokens,
    )
    is LifeAndDeathScoringInput -> ScoringInputDto.LifeAndDeath(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        tezlaSpiritDefeated = tezlaSpiritDefeated,
        darkTezlaDefeated = darkTezlaDefeated,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is LostRelicScoringInput -> ScoringInputDto.LostRelic(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        relicPiecesFound = relicPiecesFound,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is AgainstTheApocalypseScoringInput -> ScoringInputDto.AgainstTheApocalypse(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        destroyedSiteTokens = destroyedSiteTokens,
        zigguratFloorsConquered = zigguratFloorsConquered,
        pyramidFloorsConquered = pyramidFloorsConquered,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is SoloConquestChallengeScoringInput -> ScoringInputDto.SoloConquestChallenge(
        knightName = knight.name,
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        citiesConquered = citiesConquered,
        roundsFinishedEarly = roundsFinishedEarly,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        questPoints = questPoints,
        woundCardsOnUnits = woundCardsOnUnits,
        distinctCrystalColorsInInventory = distinctCrystalColorsInInventory,
        puppetMasterHighestFameValue = puppetMasterHighestFameValue,
        puppetMasterDistinctFameValues = puppetMasterDistinctFameValues,
        allBasicActionsInDeck = allBasicActionsInDeck,
        distinctAdvancedActionColorsInDeck = distinctAdvancedActionColorsInDeck,
        finalSpaceMoveCostAtNight = finalSpaceMoveCostAtNight,
        unusedFactionTokens = unusedFactionTokens,
    )
    is VolkaresQuestScoringInput -> ScoringInputDto.VolkaresQuest(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        citiesConquered = citiesConquered,
        combatLevelName = combatLevel.name,
        raceLevelName = raceLevel.name,
        volkareDefeated = volkareDefeated,
        cardsRemainingInVolkaresDeck = cardsRemainingInVolkaresDeck,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is VolkaresReturnScoringInput -> ScoringInputDto.VolkaresReturn(
        fame = fame,
        standardAchievements = standardAchievements.toDto(),
        cityConquered = cityConquered,
        volkareDefeated = volkareDefeated,
        combatLevelName = combatLevel.name,
        raceLevelName = raceLevel.name,
        cardsRemainingInVolkareDeck = cardsRemainingInVolkareDeck,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
}

/**
 * A stored "Rounds finished early" count, forced into [scenario]'s legal range (issue #393).
 * v1.0.0 asked for it in an unbounded number box, so an old session or backup can hold a count the
 * scenario's Round limit can't produce - which the domain `*ScoringInput` now rejects. Clamping
 * here keeps every such record loading instead of crashing. Only the re-derived breakdown changes:
 * the session's total was saved in its own column when it was recorded.
 */
private fun Int.clampedTo(scenario: ScoresRoundsFinishedEarly): Int =
    // coerceIn returns the value unchanged if it's inside the range, else the nearest end of it.
    coerceIn(scenario.roundsFinishedEarlyRange)

/** Converts any [ScoringInputDto] variant back to its domain [ScoringInput]; the inverse of [ScoringInput.toDto]. */
fun ScoringInputDto.toDomain(): ScoringInput = when (this) {
    is ScoringInputDto.SoloConquest -> SoloConquestScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        citiesConquered = citiesConquered,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.SoloConquest),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        questPoints = questPoints,
        unusedFactionTokens = unusedFactionTokens,
    )
    is ScoringInputDto.SoloBlitz -> SoloBlitzScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        citiesConquered = citiesConquered,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.SoloBlitz),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        questPoints = questPoints,
        unusedFactionTokens = unusedFactionTokens,
    )
    is ScoringInputDto.FirstReconnaissance -> FirstReconnaissanceScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        cityRevealed = cityRevealed,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.FirstReconnaissance),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.ForTheCouncil -> ForTheCouncilScoringInput(
        questPoints = questPoints,
        reputationTrackSpace = ReputationTrackSpace.valueOf(reputationTrackSpaceName),
    )
    is ScoringInputDto.HiddenValley -> HiddenValleyScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        highPriestessDefeated = highPriestessDefeated,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.HiddenValley),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.RealmOfTheDead -> RealmOfTheDeadScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        graveyardsSealed = graveyardsSealed,
        necromancerDefeated = necromancerDefeated,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.RealmOfTheDead),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.AgainstTheDragon -> AgainstTheDragonScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        headsDefeated = headsDefeated,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.AgainstTheDragon),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.AgainstTheHorsemen -> AgainstTheHorsemenScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        horsemenDefeated = horsemenDefeated,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.AgainstTheHorsemen),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.ApocalypseIsHere -> ApocalypseIsHereScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        horsemenDefeated = horsemenDefeated,
        headsDefeated = headsDefeated,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.ApocalypseIsHere),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.FracturedLands -> FracturedLandsScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        questPoints = questPoints,
        unusedFactionTokens = unusedFactionTokens,
    )
    is ScoringInputDto.LifeAndDeath -> LifeAndDeathScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        tezlaSpiritDefeated = tezlaSpiritDefeated,
        darkTezlaDefeated = darkTezlaDefeated,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.LifeAndDeath),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.LostRelic -> LostRelicScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        relicPiecesFound = relicPiecesFound,
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.AgainstTheApocalypse -> AgainstTheApocalypseScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        destroyedSiteTokens = destroyedSiteTokens,
        zigguratFloorsConquered = zigguratFloorsConquered,
        pyramidFloorsConquered = pyramidFloorsConquered,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.AgainstTheApocalypse),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.SoloConquestChallenge -> SoloConquestChallengeScoringInput(
        knight = Knight.valueOf(knightName),
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        citiesConquered = citiesConquered,
        roundsFinishedEarly = roundsFinishedEarly.clampedTo(Scenario.SoloConquestChallenge),
        cardsRemainingInDummyDeck = cardsRemainingInDummyDeck,
        endOfRoundAnnounced = endOfRoundAnnounced,
        questPoints = questPoints,
        woundCardsOnUnits = woundCardsOnUnits,
        distinctCrystalColorsInInventory = distinctCrystalColorsInInventory,
        puppetMasterHighestFameValue = puppetMasterHighestFameValue,
        puppetMasterDistinctFameValues = puppetMasterDistinctFameValues,
        allBasicActionsInDeck = allBasicActionsInDeck,
        distinctAdvancedActionColorsInDeck = distinctAdvancedActionColorsInDeck,
        finalSpaceMoveCostAtNight = finalSpaceMoveCostAtNight,
        unusedFactionTokens = unusedFactionTokens,
    )
    is ScoringInputDto.VolkaresQuest -> VolkaresQuestScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        citiesConquered = citiesConquered,
        combatLevel = CombatLevel.valueOf(combatLevelName),
        raceLevel = RaceLevel.valueOf(raceLevelName),
        volkareDefeated = volkareDefeated,
        cardsRemainingInVolkaresDeck = cardsRemainingInVolkaresDeck,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
    is ScoringInputDto.VolkaresReturn -> VolkaresReturnScoringInput(
        fame = fame,
        standardAchievements = standardAchievements.toDomain(),
        cityConquered = cityConquered,
        volkareDefeated = volkareDefeated,
        combatLevel = CombatLevel.valueOf(combatLevelName),
        raceLevel = RaceLevel.valueOf(raceLevelName),
        cardsRemainingInVolkareDeck = cardsRemainingInVolkareDeck,
        unusedFactionTokens = unusedFactionTokens,
        questPoints = questPoints,
    )
}
