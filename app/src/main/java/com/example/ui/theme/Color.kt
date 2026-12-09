package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// User Coolors Palette: Champagne Mist (#EEE0CB), Khaki Beige (#BAA898), Grey Olive (#848586), Dusty Rose (#C2847A)
val ChampagneMist = Color(0xFFEEE0CB)    // Signature warm champagne surface & light highlights
val KhakiBeige = Color(0xFFBAA898)       // Warm khaki beige for borders & refined accents
val GreyOlive = Color(0xFF848586)        // Neutral grey olive for subtle icons & slate structure
val DustyRose = Color(0xFFC2847A)        // Primary dusty rose accent for CTAs & active states

val DustyRoseDeep = Color(0xFF9E5D53)    // Deepened dusty rose for high-contrast text links on light surfaces
val GreyOliveDark = Color(0xFF5D5E60)    // Rich slate gradient top derived from #848586
val GreyOliveDeep = Color(0xFF393A3B)    // Deep slate gradient bottom derived from #848586

val CreamCanvas = Color(0xFFFAF6EF)      // Airy champagne-tinted ivory canvas for crisp legibility
val AlabasterCard = Color(0xFFFFFFFF)    // Pure white elevated cards
val SandSurface = ChampagneMist          // #EEE0CB Champagne Mist for chips, tiles & secondary surfaces
val SandSoft = Color(0xFFF6EFE3)         // Soft champagne tint
val TaupeBorder = KhakiBeige             // #BAA898 Khaki Beige borders

val EspressoBrownStart = GreyOliveDark   // Harmonious grey-olive dark card gradient start
val EspressoBrownEnd = GreyOliveDeep     // Harmonious grey-olive dark card gradient end
val CaramelGold = DustyRose              // #C2847A Dusty Rose primary accent
val CaramelGoldDeep = DustyRoseDeep      // Deepened dusty rose for accessible light-bg text
val LatteWarm = ChampagneMist            // #EEE0CB Champagne Mist accent text on dark slate cards

val CharcoalEspresso = Color(0xFF1E1D1C) // Crisp obsidian ink for primary text (~15:1 contrast)
val CharcoalDeep = GreyOliveDeep
val CharcoalSurface = GreyOliveDark
val TaupeAccent = DustyRoseDeep
val MutedTaupe = Color(0xFF4D4E50)       // Deepened Grey Olive for crystal-clear secondary text
val SoftAsh = GreyOlive                  // #848586 Grey Olive for inactive icons & placeholders

val AmberRating = Color(0xFFC9823B)
val SageSynced = Color(0xFF3D6F52)
val TerracottaError = Color(0xFFB6453C)

// Semantic aliases kept across existing screens
val EspressoDeep = CreamCanvas
val EspressoDark = AlabasterCard
val EspressoSurface = SandSurface
val MochaGlass = SandSoft
val GlassBorder = TaupeBorder
val CremaGold = DustyRoseDeep
val CaramelGlow = GreyOliveDark
val OatCream = CharcoalEspresso
val WarmFoam = CharcoalEspresso
val MutedLatte = MutedTaupe
val DimRoast = SoftAsh
