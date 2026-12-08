package com.coolappstore.everdialer.by.svhp.view.theme

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.ResourceFont
import com.coolappstore.everdialer.by.svhp.R
import java.io.File

object AppFontConstants {
    const val FONT_ID_SYSTEM = "system"
    const val FONT_ID_PLAYWRITE = "playwrite_us_modern"
    const val FONT_ID_COMFORTAA = "comfortaa"
    const val FONT_ID_PATRICK_HAND = "patrick_hand"
    const val FONT_ID_GOCHI_HAND = "gochi_hand"
    const val FONT_ID_ADVENT_PRO = "advent_pro"
    const val FONT_ID_FREDOKA = "fredoka"
    const val FONT_ID_SNIGLET = "sniglet"
    const val FONT_ID_AUDIOWIDE = "audiowide"
    const val FONT_ID_ALDRICH = "aldrich"
    const val FONT_ID_BRUNO_ACE_SC = "bruno_ace_sc"
    const val FONT_ID_TURRET_ROAD = "turret_road"
    const val FONT_ID_NOVA_SQUARE = "nova_square"
    const val FONT_ID_SARPANCH = "sarpanch"
    const val FONT_ID_RIGHTEOUS = "righteous"
    const val FONT_ID_RUSSO_ONE = "russo_one"
    const val FONT_ID_BLACK_OPS_ONE = "black_ops_one"
    const val FONT_ID_SILKSCREEN = "silkscreen"
    const val FONT_ID_DOTGOTHIC16 = "dotgothic16"
    const val FONT_ID_VT323 = "vt323"
    const val FONT_ID_GRENZE_GOTISCH = "grenze_gotisch"
    const val FONT_ID_MEDIEVALSHARP = "medievalsharp"
    const val FONT_ID_PIRATA_ONE = "pirata_one"
    const val FONT_ID_EATER = "eater"

    const val CATEGORY_DEFAULT = "Default"
    const val CATEGORY_CLEAN_ROUNDED = "Clean & Rounded"
    const val CATEGORY_HANDWRITING = "Handwriting & Script"
    const val CATEGORY_TECH_FUTURISTIC = "Tech & Futuristic"
    const val CATEGORY_DISPLAY_BOLD = "Display & Bold"
    const val CATEGORY_PIXEL_RETRO = "Pixel & Retro"
    const val CATEGORY_GOTHIC_DECORATIVE = "Gothic & Decorative"

    val OFL_1_1_LICENSE_TEXT = """
SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007

PREAMBLE
The goals of the Open Font License (OFL) are to stimulate worldwide development of collaborative font projects, to support the font creation efforts of academic and linguistic communities, and to provide a free and open framework in which fonts may be shared and improved in partnership with others.

The OFL allows the licensed fonts to be used, studied, modified and redistributed freely as long as they are not sold by themselves. The fonts, including any derivative works, can be bundled, embedded, redistributed and/or sold with any software provided that any reserved names are not used by derivative works. The fonts and derivatives, however, cannot be released under any other type of license. The requirement for fonts to remain under this license does not apply to any document created using the fonts or their derivatives.

DEFINITIONS
"Font Software" refers to the set of files released by the Copyright Holder(s) under this license and clearly marked as such. This may include source files, build scripts and documentation.

"Reserved Font Name" refers to any names specified as such after the copyright statement(s).

"Original Version" refers to the collection of Font Software components as distributed by the Copyright Holder(s).

"Modified Version" refers to any derivative made by adding to, deleting, or substituting -- in part or in whole -- any of the components of the Original Version, by changing formats or by porting the Font Software to a new environment.

"Author" refers to any designer, engineer, programmer, technical writer or other person who contributed to the Font Software.

PERMISSION & CONDITIONS
Permission is hereby granted, free of charge, to any person obtaining a copy of the Font Software, to use, study, copy, merge, embed, modify, redistribute, and sell modified and unmodified copies of the Font Software, subject to the following conditions:

1) Neither the Font Software nor any of its individual components, in Original or Modified Versions, may be sold by itself.

2) Original or Modified Versions of the Font Software may be bundled, redistributed and/or sold with any software, provided that each copy contains the above copyright notice and this license. These can be included either as stand-alone text files, human-readable headers or in the appropriate machine-readable metadata fields within text or binary files as long as those fields can be easily viewed by the user.

3) No Modified Version of the Font Software may use the Reserved Font Name(s) unless explicit written permission is granted by the corresponding Copyright Holder. This restriction only applies to the primary font name as presented to the users.

4) The name(s) of the Copyright Holder(s) or the Author(s) of the Font Software shall not be used to promote, endorse or advertise any Modified Version, except to acknowledge the contribution(s) of the Copyright Holder(s) and the Author(s) or with their explicit written permission.

5) The Font Software, modified or unmodified, in part or in whole, must be distributed entirely under this license, and must not be distributed under any other license. The requirement for fonts to remain under this license does not apply to any document created using the fonts or their derivatives.

TERMINATION
This license becomes null and void if any of the above conditions are not met.

DISCLAIMER
THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT OF COPYRIGHT, PATENT, TRADEMARK, OR OTHER RIGHT. IN NO EVENT SHALL THE COPYRIGHT HOLDER BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, INCLUDING ANY GENERAL, SPECIAL, INDIRECT, INCIDENTAL, OR CONSEQUENTIAL DAMAGES, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF THE USE OR INABILITY TO USE THE FONT SOFTWARE OR FROM OTHER DEALINGS IN THE FONT SOFTWARE.
""".trimIndent()
}

val PlaywriteUsModernFontFamily = FontFamily(
    Font(R.font.playwrite_us_modern_thin, FontWeight.Thin),
    Font(R.font.playwrite_us_modern_extralight, FontWeight.ExtraLight),
    Font(R.font.playwrite_us_modern_light, FontWeight.Light),
    Font(R.font.playwrite_us_modern_regular, FontWeight.Normal),
    Font(R.font.playwrite_us_modern_regular, FontWeight.Medium),
    Font(R.font.playwrite_us_modern_regular, FontWeight.SemiBold),
    Font(R.font.playwrite_us_modern_regular, FontWeight.Bold)
)

val ComfortaaFontFamily = FontFamily(
    Font(R.font.comfortaa_light, FontWeight.Light),
    Font(R.font.comfortaa_regular, FontWeight.Normal),
    Font(R.font.comfortaa_medium, FontWeight.Medium),
    Font(R.font.comfortaa_semibold, FontWeight.SemiBold),
    Font(R.font.comfortaa_bold, FontWeight.Bold)
)

val PatrickHandFontFamily = FontFamily(
    Font(R.font.patrick_hand_regular, FontWeight.Normal)
)

val GochiHandFontFamily = FontFamily(
    Font(R.font.gochi_hand_regular, FontWeight.Normal)
)

val AdventProFontFamily = FontFamily(
    Font(R.font.advent_pro_thin, FontWeight.Thin),
    Font(R.font.advent_pro_extralight, FontWeight.ExtraLight),
    Font(R.font.advent_pro_light, FontWeight.Light),
    Font(R.font.advent_pro_regular, FontWeight.Normal),
    Font(R.font.advent_pro_medium, FontWeight.Medium),
    Font(R.font.advent_pro_semibold, FontWeight.SemiBold),
    Font(R.font.advent_pro_bold, FontWeight.Bold),
    Font(R.font.advent_pro_extrabold, FontWeight.ExtraBold),
    Font(R.font.advent_pro_black, FontWeight.Black)
)

val FredokaFontFamily = FontFamily(
    Font(R.font.fredoka_light, FontWeight.Light),
    Font(R.font.fredoka_regular, FontWeight.Normal),
    Font(R.font.fredoka_medium, FontWeight.Medium),
    Font(R.font.fredoka_semibold, FontWeight.SemiBold),
    Font(R.font.fredoka_bold, FontWeight.Bold)
)

val SnigletFontFamily = FontFamily(
    Font(R.font.sniglet_regular, FontWeight.Normal),
    Font(R.font.sniglet_extrabold, FontWeight.ExtraBold)
)

val AudiowideFontFamily = FontFamily(
    Font(R.font.audiowide_regular, FontWeight.Normal)
)

val AldrichFontFamily = FontFamily(
    Font(R.font.aldrich_regular, FontWeight.Normal)
)

val BrunoAceScFontFamily = FontFamily(
    Font(R.font.bruno_ace_sc_regular, FontWeight.Normal)
)

val TurretRoadFontFamily = FontFamily(
    Font(R.font.turret_road_extralight, FontWeight.ExtraLight),
    Font(R.font.turret_road_light, FontWeight.Light),
    Font(R.font.turret_road_regular, FontWeight.Normal),
    Font(R.font.turret_road_medium, FontWeight.Medium),
    Font(R.font.turret_road_bold, FontWeight.Bold),
    Font(R.font.turret_road_extrabold, FontWeight.ExtraBold)
)

val NovaSquareFontFamily = FontFamily(
    Font(R.font.nova_square_regular, FontWeight.Normal)
)

val SarpanchFontFamily = FontFamily(
    Font(R.font.sarpanch_regular, FontWeight.Normal),
    Font(R.font.sarpanch_medium, FontWeight.Medium),
    Font(R.font.sarpanch_semibold, FontWeight.SemiBold),
    Font(R.font.sarpanch_bold, FontWeight.Bold),
    Font(R.font.sarpanch_extrabold, FontWeight.ExtraBold),
    Font(R.font.sarpanch_black, FontWeight.Black)
)

val RighteousFontFamily = FontFamily(
    Font(R.font.righteous_regular, FontWeight.Normal)
)

val RussoOneFontFamily = FontFamily(
    Font(R.font.russo_one_regular, FontWeight.Normal)
)

val BlackOpsOneFontFamily = FontFamily(
    Font(R.font.black_ops_one_regular, FontWeight.Normal)
)

val SilkscreenFontFamily = FontFamily(
    Font(R.font.silkscreen_regular, FontWeight.Normal),
    Font(R.font.silkscreen_bold, FontWeight.Bold)
)

val DotGothic16FontFamily = FontFamily(
    Font(R.font.dotgothic16_regular, FontWeight.Normal)
)

val Vt323FontFamily = FontFamily(
    Font(R.font.vt323_regular, FontWeight.Normal)
)

val GrenzeGotischFontFamily = FontFamily(
    Font(R.font.grenze_gotisch_thin, FontWeight.Thin),
    Font(R.font.grenze_gotisch_extralight, FontWeight.ExtraLight),
    Font(R.font.grenze_gotisch_light, FontWeight.Light),
    Font(R.font.grenze_gotisch_regular, FontWeight.Normal),
    Font(R.font.grenze_gotisch_medium, FontWeight.Medium),
    Font(R.font.grenze_gotisch_semibold, FontWeight.SemiBold),
    Font(R.font.grenze_gotisch_bold, FontWeight.Bold),
    Font(R.font.grenze_gotisch_extrabold, FontWeight.ExtraBold),
    Font(R.font.grenze_gotisch_black, FontWeight.Black)
)

val MedievalSharpFontFamily = FontFamily(
    Font(R.font.medievalsharp_regular, FontWeight.Normal)
)

val PirataOneFontFamily = FontFamily(
    Font(R.font.pirata_one_regular, FontWeight.Normal)
)

val EaterFontFamily = FontFamily(
    Font(R.font.eater_regular, FontWeight.Normal)
)

data class AppFontItem(
    val id: String,
    val name: String,
    val category: String,
    val styleTag: String,
    val designer: String,
    val about: String,
    val upstreamUrl: String,
    val copyrightNotice: String,
    val licenseName: String,
    val licenseText: String,
    val fontFamily: FontFamily
)

val BuiltInAppFonts: List<AppFontItem> = listOf(
    // ── Default ────────────────────────────────────────────────────────────────
    AppFontItem(
        id = AppFontConstants.FONT_ID_SYSTEM,
        name = "System (Default)",
        category = AppFontConstants.CATEGORY_DEFAULT,
        styleTag = "Default Android Typeface",
        designer = "Google / Device Manufacturer",
        about = "The default typography provided by the Android OS (such as Roboto or Google Sans, matching your system settings and device theme).",
        upstreamUrl = "https://source.android.com",
        copyrightNotice = "Android Open Source Project / Device System",
        licenseName = "Apache License 2.0 / System Default",
        licenseText = "Standard Android open source system typeface provided by your operating system.",
        fontFamily = FontFamily.Default
    ),

    // ── Clean & Rounded ────────────────────────────────────────────────────────
    AppFontItem(
        id = AppFontConstants.FONT_ID_COMFORTAA,
        name = "Comfortaa",
        category = AppFontConstants.CATEGORY_CLEAN_ROUNDED,
        styleTag = "Rounded Geometric Sans",
        designer = "Johan Aakerlund",
        about = """
Comfortaa is a rounded geometric sans-serif type design intended for large sizes. It is absolutely free, both for personal and commercial use.

If you like it please visit my DeviantArt page and fav it (but obviously only if you like it.) You are also more than welcome to comment about anything you want (I'm open to critique). I obviously would love to see how my font is being used, so feel free to comment with a link to your work, or send me a message.

I hope you will enjoy using my font!
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Comfortaa",
        copyrightNotice = "Copyright 2011 The Comfortaa Project Authors (https://github.com/alexeiva/comfortaa), with Reserved Font Name \"Comfortaa\".",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = ComfortaaFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_FREDOKA,
        name = "Fredoka",
        category = AppFontConstants.CATEGORY_CLEAN_ROUNDED,
        styleTag = "Bold Rounded Display",
        designer = "Milena Brandão, Hafontia",
        about = """
Fredoka is a big, round, bold font that is perfect for adding a little fun to any headline or large text.

The initial Latin component was designed by Milena Brandão. The later Hebrew component was designed by Ben Nathan.

The Fredoka project is led by Ben Nathan, a type design foundry based in Israel. To contribute, see github.com/hafontia/Fredoka-One.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Fredoka",
        copyrightNotice = "Copyright 2016 The Fredoka Project Authors (https://github.com/hafontia/Fredoka-One)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = FredokaFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_SNIGLET,
        name = "Sniglet",
        category = AppFontConstants.CATEGORY_CLEAN_ROUNDED,
        styleTag = "Soft Rounded Display",
        designer = "Haley Fiege",
        about = "A rounded display face that's great for headlines.",
        upstreamUrl = "https://fonts.google.com/specimen/Sniglet",
        copyrightNotice = "Copyright (c) 2008, Haley Fiege (haley@kingdomofawesome.com), Copyright (c) 2012, Brenda Gallo (gbrenda1987@gmail.com), Copyright (c) 2013, Pablo Impallari (www.impallari.com|impallari@gmail.com)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = SnigletFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_ADVENT_PRO,
        name = "Advent Pro",
        category = AppFontConstants.CATEGORY_CLEAN_ROUNDED,
        styleTag = "Modern Sans-Serif Variable",
        designer = "VivaRado",
        about = """
Advent Pro is a modern font designed for web and print. Advent Pro utilizes some of the universal characteristics of the sans-serif genre with modern characteristics to give an edge to your typography.

The family was upgraded to a variable font with additional Italic styles in December 2022. The spacing and kerning was improved, which could lead to a slightly different text line length than the previous version.

To contribute, see github.com/googlefonts/Advent.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Advent+Pro",
        copyrightNotice = "Copyright 2018 The Advent Pro Project Authors (https://github.com/googlefonts/Advent)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = AdventProFontFamily
    ),

    // ── Handwriting & Script ───────────────────────────────────────────────────
    AppFontItem(
        id = AppFontConstants.FONT_ID_PLAYWRITE,
        name = "Playwrite USA Modern",
        category = AppFontConstants.CATEGORY_HANDWRITING,
        styleTag = "Elegant Cursive Script",
        designer = "TypeTogether, Veronika Burian, José Scaglione",
        about = """
In the absence of a unified national approach, elementary education in the United States is supported by several private companies that espouse different approaches to teaching handwriting. According to American handwriting expert Kate Gladstone, it is difficult to confidently determine which handwriting models are most commonly taught in the country, but among the most widespread are Zaner-Bloser and D'Nealian, both following a traditional style, and Handwriting Without Tears. Two other programs featuring modern cursive models — Getty-Dubay and Barchowsky Fluent Hand — are rapidly gaining interest as writing models not only for children but also for adults seeking to improve their handwriting.

Playwrite USA Modern is a variable font with a weight range from Thin (100) to Regular (400), and supports over 150 Latin-based languages. It has a single-weight sibling with Guides, Playwrite US Modern Guides, designed to harmonize seamlessly with this main font while providing a visual aid for primary school children.

To contribute, see github.com/TypeTogether/Playwrite.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Playwrite+US+Modern",
        copyrightNotice = "Copyright 2023 The Playwrite Project Authors (https://github.com/TypeTogether/Playwrite)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = PlaywriteUsModernFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_PATRICK_HAND,
        name = "Patrick Hand",
        category = AppFontConstants.CATEGORY_HANDWRITING,
        styleTag = "Warm Handwriting Script",
        designer = "Patrick Wagesreiter",
        about = """
Patrick Hand is a font based on the designer's own handwriting. It is developed to bring an impressive and useful handwriting effect to your texts.

It has all the basic latin characters as well as most of the latin extended ones. It also includes some fancy glyphs like heavy quotation marks and the floral heart! Ligatures, small caps and old style numbers are available as OpenType features in the downloaded version of this font.
Updated with support for more European languages and Vietnamese, and a Small Caps sister family.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Patrick+Hand",
        copyrightNotice = "Copyright (c) 2010-2012 Patrick Wagesreiter (mail@patrickwagesreiter.at)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = PatrickHandFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_GOCHI_HAND,
        name = "Gochi Hand",
        category = AppFontConstants.CATEGORY_HANDWRITING,
        styleTag = "Spontaneous Casual Script",
        designer = "HT Fonts, Juan Pablo del Peral",
        about = """
Gochi Hand is a typographic interpretation of the handwriting of a teenager. The style is fresh, not like the letters made by a calligrapher, but those of an ordinary person. The text line is spontaneous but solid and consistent, expressive and works well on screen, even in small sizes. The glyphs were carefully designed with a good curve quality that makes it able to look good when printed too.

Designed by Juan Pablo del Peral for HT Fonts. To contribute, see github.com/huertatipografica/gochi-hand.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Gochi+Hand",
        copyrightNotice = "Copyright (c) 2011, Juan Pablo del Peral (juandelperal@htfonts.com), with Reserved Font Names \"Gochi\" and \"Gochi Hand\"",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = GochiHandFontFamily
    ),

    // ── Tech & Futuristic ──────────────────────────────────────────────────────
    AppFontItem(
        id = AppFontConstants.FONT_ID_AUDIOWIDE,
        name = "Audiowide",
        category = AppFontConstants.CATEGORY_TECH_FUTURISTIC,
        styleTag = "Techno Tubular Sans",
        designer = "Astigmatic",
        about = """
Audiowide is a sans serif, technology styled, typeface composed of soft corner tubular forms. With vague nods to letter styles like that of Handel Gothic and the Converse logo, Audiowide veers off in a direction of its own for a slightly more techno-futuristic and yet cleanly readable typestyle.

Designed by Brian J. Bonislawsky for Astigmatic (AOETI). Audiowide is a Unicode typeface family that supports languages that use the Latin script and its variants, and could be expanded to support other scripts.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Audiowide",
        copyrightNotice = "Copyright (c) 2012, Brian J. Bonislawsky DBA Astigmatic (AOETI) (astigma@astigmatic.com), with Reserved Font Names \"Audiowide\"",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = AudiowideFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_ALDRICH,
        name = "Aldrich",
        category = AppFontConstants.CATEGORY_TECH_FUTURISTIC,
        styleTag = "Square Techno Gothic",
        designer = "MADType",
        about = """
Aldrich is a rounded yet squarely proportioned font that is reminiscent of early 20th Century gothic styles. With a solid stance and confident mono-weight strokes, Aldrich is a hardworking family with roots in Midwestern ethics.

Documentation can be found at www.madtype.com and to contribute to the project contact Matthew Desmond at mattdesmond@gmail.com.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Aldrich",
        copyrightNotice = "Copyright (c) 2011, Matthew Desmond (http://www.madtype.com | mattdesmond@gmail.com), with Reserved Font Name Aldrich.",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = AldrichFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_BRUNO_ACE_SC,
        name = "Bruno Ace SC",
        category = AppFontConstants.CATEGORY_TECH_FUTURISTIC,
        styleTag = "Wide Techno Small-Caps",
        designer = "Astigmatic",
        about = """
Bruno Ace draws inspiration from modern automotive logos. This techno geometric sans has a wide stance with a tall x-height for a strong look and appeal. Both a normal case and small caps font exists.

To contribute, see github.com/googlefonts/Bruno-ace.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Bruno+Ace+SC",
        copyrightNotice = "Copyright 2023 The Bruno Ace Project Authors (https://github.com/googlefonts/Bruno-ace)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = BrunoAceScFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_TURRET_ROAD,
        name = "Turret Road",
        category = AppFontConstants.CATEGORY_TECH_FUTURISTIC,
        styleTag = "Sci-Fi Geometric Sans",
        designer = "Dale Sattler",
        about = """
Turret Road is a geometric sans serif typeface, with very low contrast, high x-height, high glyph height, and playful diacritics.

Turret Road delves into solar evolution, science fiction and homeward conversations. To contribute, see github.com/noponies/Turret-Road.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Turret+Road",
        copyrightNotice = "Copyright 2018 The Turret Road Project Authors (https://github.com/noponies/turret-road)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = TurretRoadFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_NOVA_SQUARE,
        name = "Nova Square",
        category = AppFontConstants.CATEGORY_TECH_FUTURISTIC,
        styleTag = "Squared Geometric Sans",
        designer = "Wojciech Kalinowski",
        about = """
Created originally from stone inscriptions (NovaCut) and converted into a computer typeface family in 2010, the Nova family spans six shape variants (NovaCut, NovaFlat, NovaOval, NovaRound, NovaSlim, NovaSquare) plus NovaMono. Nova Square features distinctive squared outer corners.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Nova+Square",
        copyrightNotice = "Copyright (c) 2011, wmk69 (wmk69@o2.pl), with Reserved Font Name NovaSquare.",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = NovaSquareFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_SARPANCH,
        name = "Sarpanch",
        category = AppFontConstants.CATEGORY_TECH_FUTURISTIC,
        styleTag = "Wide Squared Display",
        designer = "Indian Type Foundry",
        about = """
Sarpanch is an Open Source typeface supporting the Devanagari and Latin scripts, designed for use in large point and pixel sizes. Its letterforms are made up of high-contrast strokes with wide proportions based on a squared construction principle.

The Medium–Black weights were designed by Manushi Parikh at ITF in 2014, and Jyotish Sonowal designed the Regular weight. In Hindi, Sarpanch means 'the head of a village'.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Sarpanch",
        copyrightNotice = "Copyright (c) 2014, Indian Type Foundry (info@indiantypefoundry.com).",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = SarpanchFontFamily
    ),

    // ── Display & Bold ─────────────────────────────────────────────────────────
    AppFontItem(
        id = AppFontConstants.FONT_ID_RIGHTEOUS,
        name = "Righteous",
        category = AppFontConstants.CATEGORY_DISPLAY_BOLD,
        styleTag = "Geometric Deco Display",
        designer = "Astigmatic",
        about = """
Righteous was initially inspired by the all capitals letterforms from the deco posters of Hungarian artist Robert Berény for Modiano. Grid based and geometric in execution, the letterforms are highly readable at a range of point sizes. Unlike that of the inspiration source, Righteous has a full lowercase to increase flexibility of use.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Righteous",
        copyrightNotice = "Copyright (c) 2011 by Brian J. Bonislawsky DBA Astigmatic (AOETI) (astigma@astigmatic.com), with Reserved Font Names \"Righteous\"",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = RighteousFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_RUSSO_ONE,
        name = "Russo One",
        category = AppFontConstants.CATEGORY_DISPLAY_BOLD,
        styleTag = "Bold Headline Sans",
        designer = "Jovanny Lemonad",
        about = """
Russo One is designed for headlines and logotypes. It is simple and original, stylish and casual, showing a modern and varied aesthetic.

Russo One is a Unicode typeface family supporting Cyrillic, Baltic, Turkish, Central Europe, and Latin scripts.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Russo+One",
        copyrightNotice = "Copyright (c) 2011-2012, Jovanny Lemonad (jovanny.ru), with Reserved Font Name \"Russo\"",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = RussoOneFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_BLACK_OPS_ONE,
        name = "Black Ops One",
        category = AppFontConstants.CATEGORY_DISPLAY_BOLD,
        styleTag = "Heavy Military Stencil",
        designer = "James Grieshaber, Eben Sorkin",
        about = """
Black Ops One is a low contrast, semi-geometric typeface inspired by military stencil lettering. It is heavy, sturdy, punchy, and looks best when used at medium to large sizes because of the small cuts found in stencils.

To contribute, see github.com/SorkinType/Black-Ops.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Black+Ops+One",
        copyrightNotice = "Copyright 2022 The Black-Ops Project Authors (https://github.com/googlefonts/googlefonts-project-template)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = BlackOpsOneFontFamily
    ),

    // ── Pixel & Retro ──────────────────────────────────────────────────────────
    AppFontItem(
        id = AppFontConstants.FONT_ID_SILKSCREEN,
        name = "Silkscreen",
        category = AppFontConstants.CATEGORY_PIXEL_RETRO,
        styleTag = "Retro Pixel Typeface",
        designer = "Jason Kottke",
        about = """
Silkscreen is a pixel typeface designed for rendering type at small sizes for web graphics. It has a chunky, retro-computing look that also works well when used big, including regular and bold weights.

Since its release in 1999, it has been used across web, mobile devices, and print. Learn more at www.kottke.org or github.com/googlefonts/silkscreen.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Silkscreen",
        copyrightNotice = "Copyright 2001 The Silkscreen Project Authors (https://github.com/googlefonts/silkscreen)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = SilkscreenFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_DOTGOTHIC16,
        name = "DotGothic16",
        category = AppFontConstants.CATEGORY_PIXEL_RETRO,
        styleTag = "16×16 Bitmap Gothic",
        designer = "Fontworks Inc.",
        about = """
DotGothic16 is based on the old 16x16 Gothic bitmap font that recreates the feel of pixel fonts from old video games, cell phones, and computer screens.

To contribute to the project, visit github.com/fontworks-fonts/DotGothic16.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/DotGothic16",
        copyrightNotice = "Copyright 2020 The DotGothic16 Project Authors (https://github.com/fontworks-fonts/DotGothic16)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = DotGothic16FontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_VT323,
        name = "VT323",
        category = AppFontConstants.CATEGORY_PIXEL_RETRO,
        styleTag = "CRT Terminal Monospace",
        designer = "Peter Hull",
        about = """
VT323 was created from the glyphs of the DEC VT320 text terminal, emulating the way the electron beam illuminated the phosphor and smeared pixels horizontally on a CRT terminal screen.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/VT323",
        copyrightNotice = "Copyright 2011, The VT323 Project Authors (peter.hull@oikoi.com)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = Vt323FontFamily
    ),

    // ── Gothic & Decorative ────────────────────────────────────────────────────
    AppFontItem(
        id = AppFontConstants.FONT_ID_GRENZE_GOTISCH,
        name = "Grenze Gotisch",
        category = AppFontConstants.CATEGORY_GOTHIC_DECORATIVE,
        styleTag = "Modern Blackletter",
        designer = "Omnibus-Type",
        about = """
Grenze Gotisch is a Blackletter version of Grenze with dramatic details across 9 weights from Thin to Black.

To contribute, see github.com/Omnibus-Type/Grenze-Gotisch.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Grenze+Gotisch",
        copyrightNotice = "Copyright 2020 The Grenze Gotisch Project Authors (https://github.com/Omnibus-Type/Grenze-Gotisch)",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = GrenzeGotischFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_MEDIEVALSHARP,
        name = "MedievalSharp",
        category = AppFontConstants.CATEGORY_GOTHIC_DECORATIVE,
        styleTag = "Stone-Cut Gothic",
        designer = "Wojciech Kalinowski",
        about = """
Created around 1995 for stone inscriptions and digitized in 2010, MedievalSharp is based on Gothic letterforms with sharp chiselled strokes.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/MedievalSharp",
        copyrightNotice = "Copyright (c) 2011, wmk69 (wmk69@o2.pl), with Reserved Font Name MedievalSharp.",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = MedievalSharpFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_PIRATA_ONE,
        name = "Pirata One",
        category = AppFontConstants.CATEGORY_GOTHIC_DECORATIVE,
        styleTag = "Condensed Blackletter Textura",
        designer = "Rodrigo Fuenzalida, Nicolas Massi",
        about = """
Pirata One is a gothic textura font, simplified and optimized to work well on screen and pixel displays. Its condensed structure and spacing give it strong rhythm for headers and short paragraphs.
        """.trimIndent(),
        upstreamUrl = "https://fonts.google.com/specimen/Pirata+One",
        copyrightNotice = "Copyright (c) 2012, Rodrigo Fuenzalida, Nicolas Massi (www.taip.com.ar / abc.taip.com.ar), with Reserved Font Name 'Pirata'",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = PirataOneFontFamily
    ),
    AppFontItem(
        id = AppFontConstants.FONT_ID_EATER,
        name = "Eater",
        category = AppFontConstants.CATEGORY_GOTHIC_DECORATIVE,
        styleTag = "Distressed Horror Display",
        designer = "Typomondo",
        about = "Eater is a display font with an eerie, distressed character design suited for expressive titles and thematic styling.",
        upstreamUrl = "https://fonts.google.com/specimen/Eater",
        copyrightNotice = "Copyright (c) 2011, Typomondo, with Reserved Font Name \"Eater\".",
        licenseName = "SIL Open Font License, Version 1.1",
        licenseText = AppFontConstants.OFL_1_1_LICENSE_TEXT,
        fontFamily = EaterFontFamily
    )
)

object AppFontHelper {
    private val fontsById: Map<String, AppFontItem> = BuiltInAppFonts.associateBy { it.id }

    fun resolveFontFamily(fontKeyOrPath: String?): FontFamily {
        if (fontKeyOrPath.isNullOrEmpty() || fontKeyOrPath == AppFontConstants.FONT_ID_SYSTEM) {
            return FontFamily.Default
        }
        fontsById[fontKeyOrPath]?.let { return it.fontFamily }
        val file = File(fontKeyOrPath)
        if (file.exists()) {
            return try {
                FontFamily(Typeface.createFromFile(file))
            } catch (_: Exception) {
                FontFamily.Default
            }
        }
        return FontFamily.Default
    }

    fun resolveFontFamilyWithEmojiFallback(
        context: Context,
        fontKeyOrPath: String?,
        emojiFontFile: File?
    ): FontFamily {
        val base = resolveFontFamily(fontKeyOrPath)
        if (emojiFontFile == null || !emojiFontFile.exists() || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return base
        }
        return try {
            val emojiFont = android.graphics.fonts.Font.Builder(emojiFontFile).build()
            val emojiFamily = android.graphics.fonts.FontFamily.Builder(emojiFont).build()

            val primaryBuilder: android.graphics.fonts.FontFamily.Builder? = when {
                fontKeyOrPath.isNullOrEmpty() || fontKeyOrPath == AppFontConstants.FONT_ID_SYSTEM -> {
                    val sysFonts = android.graphics.fonts.SystemFonts.getAvailableFonts()
                        .filter { font ->
                            val name = font.file?.nameWithoutExtension ?: ""
                            name.startsWith("Roboto") &&
                                !name.contains("Condensed", ignoreCase = true) &&
                                !name.contains("Mono", ignoreCase = true) &&
                                !name.contains("Serif", ignoreCase = true) &&
                                font.style.slant == android.graphics.fonts.FontStyle.FONT_SLANT_UPRIGHT
                        }
                        .distinctBy { it.style.weight }
                    if (sysFonts.isNotEmpty()) {
                        var b: android.graphics.fonts.FontFamily.Builder? = null
                        for (sf in sysFonts) {
                            val file = sf.file ?: continue
                            val built = android.graphics.fonts.Font.Builder(file)
                                .setWeight(sf.style.weight)
                                .setSlant(sf.style.slant)
                                .build()
                            b = if (b == null) android.graphics.fonts.FontFamily.Builder(built) else b.addFont(built)
                        }
                        b
                    } else {
                        val fallbackRoboto = File("/system/fonts/Roboto-Regular.ttf")
                        if (fallbackRoboto.exists()) {
                            android.graphics.fonts.FontFamily.Builder(
                                android.graphics.fonts.Font.Builder(fallbackRoboto).build()
                            )
                        } else null
                    }
                }
                fontsById[fontKeyOrPath] != null -> {
                    val itemFamily = fontsById[fontKeyOrPath]?.fontFamily
                    val resFonts = (itemFamily as? FontListFontFamily)?.fonts?.filterIsInstance<ResourceFont>().orEmpty()
                    var b: android.graphics.fonts.FontFamily.Builder? = null
                    for (rf in resFonts) {
                        val slant = if (rf.style == FontStyle.Italic) {
                            android.graphics.fonts.FontStyle.FONT_SLANT_ITALIC
                        } else {
                            android.graphics.fonts.FontStyle.FONT_SLANT_UPRIGHT
                        }
                        val built = android.graphics.fonts.Font.Builder(context.resources, rf.resId)
                            .setWeight(rf.weight.weight)
                            .setSlant(slant)
                            .build()
                        b = if (b == null) android.graphics.fonts.FontFamily.Builder(built) else b.addFont(built)
                    }
                    b
                }
                else -> {
                    val customFile = File(fontKeyOrPath)
                    if (customFile.exists()) {
                        android.graphics.fonts.FontFamily.Builder(
                            android.graphics.fonts.Font.Builder(customFile).build()
                        )
                    } else null
                }
            }

            if (primaryBuilder != null) {
                val combinedTypeface = Typeface.CustomFallbackBuilder(primaryBuilder.build())
                    .addCustomFallback(emojiFamily)
                    .setSystemFallback("sans-serif")
                    .build()
                FontFamily(combinedTypeface)
            } else {
                base
            }
        } catch (_: Throwable) {
            base
        }
    }

    fun getFontDisplayName(fontKeyOrPath: String?): String {
        if (fontKeyOrPath.isNullOrEmpty() || fontKeyOrPath == AppFontConstants.FONT_ID_SYSTEM) {
            return "System (Default)"
        }
        fontsById[fontKeyOrPath]?.let { return it.name }
        val file = File(fontKeyOrPath)
        return if (file.exists()) {
            "Custom (${file.name})"
        } else {
            "System (Default)"
        }
    }
}
