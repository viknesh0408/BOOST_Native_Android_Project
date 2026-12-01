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
        "1. சீட்டுகள் & வீரர்கள்: 3 முதல் 10 வீரர்கள் விளையாடலாம். ஒவ்வொரு நடிகருக்கும் 3 ஒரே மாதிரியான மடித்த சீட்டுகள் இருக்கும். ஒவ்வொரு வீரருக்கும் 3 ரகசிய சீட்டுகள் வழங்கப்படும்.",
        "2. ஒரு சுற்றுக்கு 1 சீட்டு மட்டுமே: உங்கள் முறை வரும்போது, கையில் 4 சீட்டுகள் இருக்கும். அதில் ஏதேனும் 1 சீட்டை (ஒரு நடிகர் சீட்டு அல்லது திறக்கப்பட்ட ☕ BOOST டோக்கன்) தேர்வு செய்து கடிகார திசையில் அடுத்தவருக்கு அனுப்ப வேண்டும். காத்திருக்கும்போது எப்போதும் 3 சீட்டுகள் மட்டுமே கையில் இருக்கும்.",
        "3. ☕ BOOST டோக்கன் பூட்டு விதி: BOOST டோக்கனைப் பெறும் ஒவ்வொரு வீரருக்கும், அவர்களின் முதல் முழுச் சுற்றில் அது பூட்டப்பட்டிருக்கும் (🔒 LOCKED). ஆட்டம் அனைவரையும் சுற்றி மீண்டும் அவர்களிடம் வந்த பிறகே அது திறக்கப்படும் (🔓 UNLOCKED).",
        "4. டோக்கனை அனுப்புவது அல்லது வைத்திருப்பது: டோக்கன் திறக்கப்பட்ட பிறகு, அதை வைத்திருப்பவர் அடுத்தவருக்கு அனுப்பலாம் அல்லது தன் கையிலேயே (மறந்ததாக) வைத்துக்கொண்டு சாதாரண சீட்டை அனுப்பலாம்.",
        "5. எப்போது BOOST கூவலாம்?: ☕ BOOST டோக்கன் திறக்கப்பட்ட (🔓 UNLOCKED) நிலையில் மட்டுமே, ஒரே நடிகரின் 3 சீட்டுகளைச் சேர்த்தவர் '💥 SHOUT BOOST!' அழுத்தி கையை வைக்க முடியும். டோக்கன் பூட்டப்பட்டிருக்கும்போது யாரும் BOOST கூவ முடியாது.",
        "6. கை அடுக்குதல் & மதிப்பெண் (Scoring): N வீரர்கள் விளையாடினால் அதிகபட்சம் N × 100 புள்ளிகள்! BOOST கூவியவருக்கு = N × 100 (எ.கா. 4 வீரர்களுக்கு 400, 5 வீரர்களுக்கு 500). அடுத்து கை வைப்பவருக்கு (N-1) × 100 (300/400), கடைசியாக மேலே கை வைப்பவருக்கு = 100 புள்ளிகள்."
    ) else listOf(
        "1. Players & Folded Slips: Play with 3 to 10 players. Each actor has 3 identical folded slips, and every player is dealt 3 secret cards.",
        "2. Pass 1 Paper Per Turn: On your turn, you hold 4 papers and must pass exactly 1 paper clockwise (either 1 actor card OR the ☕ BOOST token if unlocked), returning to 3 papers in hand.",
        "3. ☕ BOOST Token Lock Rule: Whenever any player receives the ☕ BOOST token, it is 🔒 LOCKED for their 1st full circle. Play must go all the way around and return to that holder before the token 🔓 UNLOCKS.",
        "4. Pass or Keep Token: Once unlocked, the token holder can either select the ☕ BOOST token to pass it clockwise, or keep it in hand (forgotten) and pass an actor card instead.",
        "5. Shouting 'BOOST!': You can tap 💥 SHOUT BOOST! with 3 matching actor cards ONLY when the ☕ BOOST token is 🔓 UNLOCKED. No one can shout BOOST while the token is locked.",
        "6. Hand Stacking & N × 100 Scoring: Everyone races to stack hands on top of the shouter! For N players, the shouter scores N × 100 pts (400 for 4 players, 500 for 5 players), 2nd gets (N-1) × 100, and the last hand on top scores 100 pts."
    )
}
