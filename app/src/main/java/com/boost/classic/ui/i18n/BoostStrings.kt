package com.boost.classic.ui.i18n

object BoostStrings {
    fun appTitle(isTamil: Boolean) = if (isTamil) "பூஸ்ட் (BOOST)" else "BOOST"
    fun subtitle(isTamil: Boolean) = if (isTamil) "90களின் குழந்தைப் பருவ விளையாட்டு" else "Classic 90s Childhood Paper Game"
    fun tagline(isTamil: Boolean) = if (isTamil) "3 ஒரே பெயர் • 1 பூஸ்ட் • வேகமான கை!" else "3 Matching Names • 1 BOOST • Fastest Hand!"

    // Menu
    fun playLocal(isTamil: Boolean) = if (isTamil) "உள்ளூர் ஆட்டம் (ஒரு போன்)" else "Play Local (Pass Phone)"
    fun playOnline(isTamil: Boolean) = if (isTamil) "ஆன்லைன் ஆட்டம் (தனி போன்)" else "Play Online (Multiplayer)"
    fun howToPlay(isTamil: Boolean) = if (isTamil) "விளையாடும் முறை" else "How to Play"
    fun settings(isTamil: Boolean) = if (isTamil) "அமைப்புகள்" else "Settings"
    fun languageToggle(isTamil: Boolean) = if (isTamil) "ENGLISH" else "தமிழ்"

    // Setup
    fun setupTitle(isTamil: Boolean) = if (isTamil) "உள்ளூர் ஆட்ட அமைப்பு" else "Local Game Setup"
    fun playerCount(isTamil: Boolean, count: Int) = if (isTamil) "வீரர்களின் எண்ணிக்கை: $count" else "Number of Players: $count"
    fun playerNamesLabel(isTamil: Boolean) = if (isTamil) "வீரர்களின் பெயர்கள் (வரிக்கு ஒன்று)" else "Player Names (One per line)"
    fun actorNamesLabel(isTamil: Boolean) = if (isTamil) "நடிகர் பெயர்கள் (ஒவ்வொன்றிற்கும் 3 சீட்டுகள்)" else "Actor Names (3 folded cards each)"
    fun startGame(isTamil: Boolean) = if (isTamil) "விளையாட்டைத் தொடங்கு" else "Start Game"
    fun presetTamilActors(isTamil: Boolean) = if (isTamil) "தமிழ் சினிமா கதாநாயகர்கள் (முன்னமைவு)" else "Tamil Superstars Preset"

    // Gameplay
    fun roundLabel(isTamil: Boolean, round: Int) = if (isTamil) "சுற்று $round" else "Round $round"
    fun boostTokenHolder(isTamil: Boolean, name: String) = if (isTamil) "☕ BOOST டோக்கன்: $name" else "☕ BOOST Token Held By: $name"
    fun passPhoneTo(isTamil: Boolean, name: String) = if (isTamil) "மொபைலை $name-யிடம் கொடுக்கவும்" else "Pass the Phone to $name"
    fun privateCardsTitle(isTamil: Boolean, name: String) = if (isTamil) "$name-ன் ரகசிய சீட்டுகள்" else "$name's Secret Folded Cards"
    fun privacyWarning(isTamil: Boolean) = if (isTamil) "உங்கள் சீட்டுகளை ரகசியமாக வைக்கவும். மற்றவர்களுக்குக் காட்ட வேண்டாம்!" else "Keep your cards secret! Do not show other players."
    fun revealHandButton(isTamil: Boolean, name: String) = if (isTamil) "நான் தான் $name – சீட்டுகளைக் காட்டு" else "I am $name – Reveal My Cards"
    fun selectCardToPass(isTamil: Boolean) = if (isTamil) "அடுத்தவருக்கு அனுப்ப ஒரு சீட்டைத் தேர்ந்தெடுக்கவும்" else "Select one card to pass clockwise"
    fun passCardButton(isTamil: Boolean, receiver: String) = if (isTamil) "$receiver-க்கு சீட்டை அனுப்பு" else "Pass Selected Card to $receiver"
    fun boostTokenDescription(isTamil: Boolean) = if (isTamil) "☕ BOOST டோக்கனை வைத்திருப்பவர் அதை அடுத்தவருக்கு அனுப்பலாம் அல்லது மறந்தால் கைவசமே வைத்திருக்கலாம்!" else "The player holding the ☕ BOOST token can choose to pass it to the next player, or keep it in hand (forgotten)!"
    fun round1BoostNotice(isTamil: Boolean) = if (isTamil) "🔒 சுற்று 1-ல் BOOST கூவ முடியாது. BOOST டோக்கன் அடுத்தவருக்குச் சென்ற பிறகே (சுற்று 2) கூவ முடியும்!" else "🔒 BOOST cannot be shouted in Round 1. The BOOST paper must transfer to the next player first!"
    fun iHaveBoost(isTamil: Boolean) = if (isTamil) "💥 BOOST! (மூன்றும் கிடைத்துவிட்டது)" else "💥 SHOUT BOOST! (Match 3)"

    // Boost & Stacking
    fun boostDeclaredTitle(isTamil: Boolean) = if (isTamil) "🎉 BOOST அறிவிக்கப்பட்டது!" else "🎉 BOOST DECLARED!"
    fun winnerCollected(isTamil: Boolean, winner: String, actor: String) = if (isTamil) "$winner மூன்று $actor சீட்டுகளையும் சேர்த்துவிட்டார்!" else "$winner collected all three $actor cards!"
    fun stackHandsInstructions(isTamil: Boolean) = if (isTamil) "வெற்றியாளருக்குப் பிறகு உங்கள் கையை அடுக்கவும்!" else "Quickly stack your hand over the pile!"
    fun stackHandButton(isTamil: Boolean) = if (isTamil) "✋ கையை வை (STACK HAND)" else "✋ STACK HAND NOW"
    fun handStackedOrderTitle(isTamil: Boolean) = if (isTamil) "கை அடுக்கு வரிசை" else "Hand Stack Order"
    fun showFinalResults(isTamil: Boolean) = if (isTamil) "இறுதி முடிவுகளைக் காட்டு" else "Show Final Results"

    // Results & Scoreboard
    fun matchCountLabel(isTamil: Boolean, count: Int) = if (isTamil) "மொத்த ஆட்டங்கள்: $count" else "Match Count: $count Matches"
    fun matchProgress(isTamil: Boolean, cur: Int, total: Int) = if (isTamil) "ஆட்டம் $cur / $total" else "Match $cur of $total"
    fun scoreboardTitle(isTamil: Boolean) = if (isTamil) "📊 தொடர் ஸ்கோர்போர்டு (மதிப்பெண் பட்டியல்)" else "📊 Tournament Scoreboard"
    fun tournamentChampion(isTamil: Boolean) = if (isTamil) "👑 தொடர் சாம்பியன் (TOURNAMENT CHAMPION)" else "👑 TOURNAMENT CHAMPION"
    fun nextMatchButton(isTamil: Boolean, cur: Int, total: Int) = if (isTamil) "அடுத்த ஆட்டம் ($cur / $total) ➔" else "Start Match $cur of $total ➔"
    fun finalRankingsTitle(isTamil: Boolean) = if (isTamil) "🏆 ஆட்ட முடிவுகள்" else "🏆 Match Results"
    fun firstPlace(isTamil: Boolean) = if (isTamil) "முதல் இடம் (வெற்றியாளர்)" else "1st Place (Winner)"
    fun playAgain(isTamil: Boolean) = if (isTamil) "மீண்டும் விளையாடு" else "Play Again"
    fun returnHome(isTamil: Boolean) = if (isTamil) "முதன்மைப் பக்கம்" else "Return to Main Menu"

    // Rules
    fun rulesIntro(isTamil: Boolean) = if (isTamil)
        "BOOST என்பது 90 மற்றும் 2000களில் தமிழகத்தில் பிரபலமான பாரம்பரிய உள்ளரங்க விளையாட்டு."
    else
        "BOOST is a traditional indoor card/paper game immensely popular among Tamil children during the 90s & 2000s."
    fun rulesList(isTamil: Boolean) = if (isTamil) listOf(
        "ஒவ்வொரு நடிகருக்கும் சரியாக 3 மடித்த சீட்டுகள் உருவாக்கப்படுகின்றன.",
        "3 முதல் 10 வீரர்கள் விளையாடலாம். ஒவ்வொருவருக்கும் 3 ரகசிய சீட்டுகள் வழங்கப்படுகின்றன.",
        "சுற்று 1-ல் BOOST காபி கப் டோக்கன் (☕) முதல் வீரரிடம் இருக்கும். இது சாதாரண சீட்டு அல்ல.",
        "ஒவ்வொரு வீரரும் ஒரு சீட்டைத் தேர்ந்தெடுத்து கடிகார திசையில் அடுத்தவருக்கு அனுப்ப வேண்டும்.",
        "ஒருவருக்கு ஒரே நடிகரின் 3 சீட்டுகள் சேர்ந்தவுடன், அவர் உடனே 'BOOST' என்று கூவி தன் கையை நடுவில் வைக்க வேண்டும்.",
        "மற்ற வீரர்கள் வரிசையாக தங்கள் கைகளை ஒன்றன் மேல் ஒன்றாக அடுக்க வேண்டும். கையை வைக்கும் வேகமே தரவரிசையைத் தீர்மானிக்கும்!",
        "மதிப்பெண் முறை (Scoring): N வீரர்கள் விளையாடினால் அதிகபட்சம் N × 100 புள்ளிகள்! BOOST கூவியவர் = N × 100 (எ.கா. 4 வீரர்களுக்கு 400, 5 வீரர்களுக்கு 500). 2வது கை = (N-1) × 100 (300/400). 3வது கை = (N-2) × 100. மேலே கடைசியாக கையை வைப்பவருக்கு = 100 புள்ளிகள்."
    ) else listOf(
        "Every chosen actor has exactly 3 identical folded paper cards.",
        "3 to 10 players receive exactly 3 secret cards each.",
        "The special BOOST coffee cup token (☕) begins with Player 1 and rotates clockwise each round.",
        "Cards are passed sequentially clockwise from one player to the next.",
        "The moment a player holds 3 matching actor cards, they shout BOOST and place their hand down!",
        "All other players immediately race to stack their hands on top to decide 2nd, 3rd, and subsequent ranks.",
        "Scoring System: For N players, top score is N × 100 pts! BOOST shouter = N × 100 (e.g. 400 for 4 players, 500 for 5 players). 2nd hand = (N-1) × 100 (300/400). 3rd hand = (N-2) × 100. The player who stacks last on top gets 100 pts."
    )
}
