package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class WeaponCategory(val displayName: String) {
    ALL("All"),
    AR("Assault Rifle"),
    SNIPER("Sniper Rifle"),
    DMR("DMR"),
    SMG("SMG"),
    SHOTGUN("Shotgun"),
    LMG("LMG")
}

data class Weapon(
    val id: String,
    val name: String,
    val category: WeaponCategory,
    val ammoType: String,
    val damage: Int,
    val fireRate: Double, // Delay between shots in seconds
    val range: Int,       // 0 - 100
    val recoil: Int,      // 0 - 100 (high is hard to control)
    val bulletSpeed: Int, // m/s
    val baseCapacity: Int,
    val extendedCapacity: Int,
    val muzzles: List<String>,
    val foregrips: List<String>,
    val magazines: List<String>,
    val stocks: List<String>,
    val scopes: List<String>,
    val isAirdrop: Boolean,
    val description: String,
    val pros: List<String>,
    val cons: List<String>
) {
    // Calculates Damage Per Second (DPS) based on fire rate
    val dps: Int
        get() = if (fireRate > 0) (damage / fireRate).toInt() else 0
}

data class RecommendedCombo(
    val setupName: String,
    val attachments: Map<String, String>,
    val reason: String
)

data class DamageStats(
    val headshotMultiplier: Double,
    val bodyMultiplier: Double,
    val headLvl0: Int,
    val headLvl1: Int,
    val headLvl2: Int,
    val headLvl3: Int,
    val bodyLvl0: Int,
    val bodyLvl1: Int,
    val bodyLvl2: Int,
    val bodyLvl3: Int
)

fun Weapon.getDamageStats(): DamageStats {
    val headMultiplier = when (category) {
        WeaponCategory.SNIPER -> 2.5
        WeaponCategory.DMR -> 2.35
        WeaponCategory.AR -> 2.3
        WeaponCategory.SMG -> 1.8
        WeaponCategory.SHOTGUN -> 1.5
        WeaponCategory.LMG -> 2.3
        else -> 2.0
    }
    
    val baseHead = damage.toDouble() * headMultiplier
    val baseBody = damage.toDouble() // 1.0 multiplier

    return DamageStats(
        headshotMultiplier = headMultiplier,
        bodyMultiplier = 1.0,
        headLvl0 = baseHead.toInt(),
        headLvl1 = (baseHead * 0.70).toInt(),
        headLvl2 = (baseHead * 0.60).toInt(),
        headLvl3 = (baseHead * 0.45).toInt(),
        bodyLvl0 = baseBody.toInt(),
        bodyLvl1 = (baseBody * 0.70).toInt(),
        bodyLvl2 = (baseBody * 0.60).toInt(),
        bodyLvl3 = (baseBody * 0.45).toInt()
    )
}

fun Weapon.getBestAttachments(): RecommendedCombo {
    return when (id) {
        "m416" -> RecommendedCombo(
            setupName = "Zero Recoil Laser Spray",
            attachments = mapOf(
                "Muzzle" to "Compensator (Reduces vertical & horizontal recoil)",
                "Foregrip" to "Half Grip (Best for recoil recovery) or Vertical Grip",
                "Magazine" to "Extended Quickdraw Mag (40 rounds + faster reload)",
                "Stock" to "Tactical Stock (Crucial to stabilize horizontal drift)",
                "Scope" to "Red Dot or 6x Scope (Adjusted down to 3x)"
            ),
            reason = "The M416 operates as an absolute laser beam when equipped with a Compensator, Half Grip, and Tactical Stock. This is the top meta competitive layout."
        )
        "akm" -> RecommendedCombo(
            setupName = "High Impact Close Quarter Melter",
            attachments = mapOf(
                "Muzzle" to "Compensator (Highly needed to control heavy vertical kick) or Suppressor",
                "Magazine" to "Extended Quickdraw Mag (Crucial reload boost + 40 rounds)",
                "Scope" to "Red Dot Sight (Cleanest FOV for tracking close targets)"
            ),
            reason = "Since the AKM lacks support for a foregrip or stock, a Compensator is highly recommended to suppress its massive vertical bounce during sustained hip fire."
        )
        "beryl_m762" -> RecommendedCombo(
            setupName = "Aggressive Close-Range Shredder",
            attachments = mapOf(
                "Muzzle" to "Compensator (Essential to handle its rapid vertical climb)",
                "Foregrip" to "Vertical Foregrip (Best style to manage massive vertical kick)",
                "Magazine" to "Extended Quickdraw Mag (40-round capacity boost)",
                "Scope" to "Red Dot Sight (Perfect for clean visual tracking)"
            ),
            reason = "The Beryl boasts outstanding DPS, but its recoil is extremely violent. Combining a Compensator with a Vertical Foregrip provides the best stabilization."
        )
        "groza" -> RecommendedCombo(
            setupName = "Stealth Combat Dominator",
            attachments = mapOf(
                "Muzzle" to "Suppressor Only (Only available muzzle slot)",
                "Magazine" to "Extended Quickdraw Mag (Fast reload matching high rate of fire)",
                "Scope" to "Red Dot Sight"
            ),
            reason = "The Groza doesn't support grips or stocks, but its base stability is already fantastic. A suppressor hides flash and sound while keeping its lethal DPS quiet."
        )
        "aug" -> RecommendedCombo(
            setupName = "Ultimate Mid-Range Spray",
            attachments = mapOf(
                "Muzzle" to "Compensator (Reduces bullet spread significantly)",
                "Foregrip" to "Half Grip (Increases recovery rate) or Vertical Foregrip",
                "Magazine" to "Extended Quickdraw Mag",
                "Scope" to "3x Scope or 6x Scope (Zoomed down to 3x)"
            ),
            reason = "With its high base muzzle velocity, pairing the AUG with a Compensator and Half Grip makes mid-to-long range sprays remarkably flat and consistent."
        )
        "scarl" -> RecommendedCombo(
            setupName = "Steady Starter Spray Build",
            attachments = mapOf(
                "Muzzle" to "Compensator (Compensates horizontal side-to-side sway)",
                "Foregrip" to "Vertical Foregrip (Smooths vertical climb)",
                "Magazine" to "Extended Quickdraw Mag",
                "Scope" to "Red Dot Sight"
            ),
            reason = "The SCAR-L tracks targets reliably due to its slow, steady rate of fire. A Compensator integrated with a Vertical Grip completes its ease-of-use."
        )
        "awm" -> RecommendedCombo(
            setupName = "One-Shot Silent Executioner",
            attachments = mapOf(
                "Muzzle" to "Suppressor (Completely silences and hides position)",
                "Magazine" to "Extended Quickdraw Mag (Increases capacity to 7 rounds)",
                "Stock" to "Cheek Pad (Crucial for reducing reticle sway)",
                "Scope" to "8x Scope (Essential for distant headshots)"
            ),
            reason = "As a bolt-action rifle, AWM does not benefit from compensators. A Suppressor is a game-changer as targets won't locate the highly lethal .300 sniper shot."
        )
        "kar98k" -> RecommendedCombo(
            setupName = "Classic Long-Range Hunter",
            attachments = mapOf(
                "Muzzle" to "Suppressor (Allows stealth snipes)",
                "Stock" to "Bullet Loops (Significantly boosts individual reload speed)",
                "Scope" to "6x or 8x Scope"
            ),
            reason = "Bullet Loops is highly recommended over a Cheek Pad to dramatically cut down individual bullet chamber loading times."
        )
        "m24" -> RecommendedCombo(
            setupName = "Modern Silent Assassin",
            attachments = mapOf(
                "Muzzle" to "Suppressor (Extremely quiet muzzle report)",
                "Magazine" to "Extended Quickdraw Mag (7-round speed reloading)",
                "Stock" to "Cheek Pad (Stabilizes target tracking between chambering)",
                "Scope" to "8x Scope"
            ),
            reason = "The M24 reloads instantly with an Extended Quickdraw Mag. A Suppressor masks its distinct sound, converting it into an invisible threat."
        )
        "amr" -> RecommendedCombo(
            setupName = "Anti-Material Armor Buster",
            attachments = mapOf(
                "Scope" to "8x Scope (For hitting targets at maximum rendering distances)"
            ),
            reason = "The Lynx AMR does not support muzzle, grip, or magazine modifications. Utilize the 8x scope to accurately target distant driver compartments and level 3 armor."
        )
        "mk14" -> RecommendedCombo(
            setupName = "Full-Auto Beast / Devastating DMR",
            attachments = mapOf(
                "Muzzle" to "Compensator (Absorbs massive vertical kick)",
                "Magazine" to "Extended Quickdraw Mag (Saves lives by boosting capacity from 10 to 20 rounds)",
                "Stock" to "Cheek Pad (Assists aim-down-sights recovery)",
                "Scope" to "Red Dot (For close quarters auto) or 6x/8x Scope (For DMR tapping)"
            ),
            reason = "The Mk14 has an insane full-auto mode that outputs unmatched DPS. To control the massive recoil, an Extended Mag and Compensator are absolutely mandatory."
        )
        "slr" -> RecommendedCombo(
            setupName = "Heavy Double-Tap DMR",
            attachments = mapOf(
                "Muzzle" to "Compensator (Controls heavy camera bounce)",
                "Magazine" to "Extended Quickdraw Mag (Extends capacity to 20 rounds)",
                "Stock" to "Cheek Pad (Speeds up crosshair centering)",
                "Scope" to "4x Scope or 6x Scope"
            ),
            reason = "The SLR lacks grip support. Equipping a Compensator and Cheek Pad is vital to return the crosshair back to center quickly after each tap."
        )
        "sks" -> RecommendedCombo(
            setupName = "Fully Decked Tactical DMR",
            attachments = mapOf(
                "Muzzle" to "Compensator (Reduces single-shot recovery times)",
                "Foregrip" to "Lightweight Grip (Greatly enhances tap recovery speed)",
                "Magazine" to "Extended Quickdraw Mag",
                "Stock" to "Cheek Pad (Impedes scope sway and idle movement)",
                "Scope" to "6x Scope"
            ),
            reason = "The SKS is highly dependent on additions. Equipped with a Lightweight Grip, Compensator, and Cheek Pad, its tap-precision is unmatched."
        )
        "mini14" -> RecommendedCombo(
            setupName = "Invisible Rapid-Tap Harrasser",
            attachments = mapOf(
                "Muzzle" to "Suppressor (Completely silent; low base recoil means Compensator isn't required)",
                "Magazine" to "Extended Quickdraw Mag (Boosts ammunition to an amazing 30 rounds)",
                "Scope" to "6x or 8x Scope"
            ),
            reason = "Because the Mini 14 has extremely low base recoil and flat bullet speed, a Suppressor is the absolute best pick to snap shots invisibly."
        )
        "ump45" -> RecommendedCombo(
            setupName = "Laser-Beam Close Quarter King",
            attachments = mapOf(
                "Muzzle" to "Suppressor (Quietly shreds targets) or SMG Compensator",
                "Foregrip" to "Laser Sight (Greatly tightens run-and-gun hipfire spread)",
                "Magazine" to "SMG Extended Quickdraw (35-round rapid reload)",
                "Scope" to "Red Dot Sight"
            ),
            reason = "The UMP45 is famous for its zero-recoil hipfire. Attaching a Laser Sight makes hip-firing insanely tight, allowing you to easily outplay opponents."
        )
        "vector" -> RecommendedCombo(
            setupName = "CQC Fast-Fire Melter",
            attachments = mapOf(
                "Muzzle" to "SMG Compensator (Stabilizes high-frequency climb)",
                "Foregrip" to "Vertical Foregrip (Handles steady up-down control)",
                "Magazine" to "SMG Extended Quickdraw (Crucial reload boost; expands 19 to 33 rounds)",
                "Stock" to "Tactical Stock (Significantly reduces bullet spread)",
                "Scope" to "Red Dot Sight"
            ),
            reason = "The Vector drains its smaller base magazine in under a second. An Extended Mag is absolutely mandatory, and the Tactical Stock adds supreme stability."
        )
        "uzi" -> RecommendedCombo(
            setupName = "Micro Shredding Machine",
            attachments = mapOf(
                "Muzzle" to "SMG Compensator (Consolidates bullet stream)",
                "Magazine" to "SMG Extended Quickdraw (Extends to 35-round size)",
                "Stock" to "UZI Stock (Stabilizes aiming and reduces gun drift)",
                "Scope" to "Red Dot Sight"
            ),
            reason = "In close range (under 5m), the Micro UZI is extremely dominant. The specialized UZI stock is required to keep its bullet stream highly centered."
        )
        "dbs" -> RecommendedCombo(
            setupName = "Room-Clearing Breaker",
            attachments = mapOf(
                "Scope" to "Holographic or Red Dot (Perfect for centering pellet delivery)"
            ),
            reason = "The DBS needs no muzzles, mags, or stocks. Just add a Holographic Sight to help center its devastating double-shells onto targets."
        )
        "s12k" -> RecommendedCombo(
            setupName = "Semiautomatic Horizontal Spreader",
            attachments = mapOf(
                "Muzzle" to "Duckbill (Spreads shotgun pellets horizontally, perfect for hit-rates inside rooms)",
                "Magazine" to "AR Extended Quickdraw Mag (Expands to 8 rapid shell fires)",
                "Scope" to "Red Dot Sight"
            ),
            reason = "The S12K can use AR attachments! An AR Extended Quickdraw Mag expands shell size to 8, and a Duckbill spreads pellets horizontally for room clearing."
        )
        "dp28" -> RecommendedCombo(
            setupName = "Supressive Prone Holdout",
            attachments = mapOf(
                "Scope" to "3x Scope or 4x Scope (Provides excellent tracking visibility)"
            ),
            reason = "The DP-28 cannot accept muzzle, grip, or stock additions. Take advantage of its built-in bipod: fire while prone to erase all vertical recoil."
        )
        "mg3" -> RecommendedCombo(
            setupName = "990 RPM Supressive Storm",
            attachments = mapOf(
                "Scope" to "Red Dot Sight (CQC tracking) or 3x/4x Scope (Mid-range prone suppression)"
            ),
            reason = "The MG3 takes no modifications except scopes. Toggle to 990 RPM for instant melt potential at close-quarters, or prone down to use its built-in bipod stabilizer."
        )
        "ace32" -> RecommendedCombo(
            setupName = "Precision Stability Setup",
            attachments = mapOf(
                "Muzzle" to "Compensator (Reduces vertical climb)",
                "Foregrip" to "Vertical Grip or Half Grip (Best overall stabilization)",
                "Magazine" to "Extended Quickdraw Mag (Fast speed reloading)",
                "Stock" to "Tactical Stock (Important for steadying horizontal drift)",
                "Scope" to "Red Dot or 3x Scope (Ideal for target spray tracking)"
            ),
            reason = "The ACE32 shines with full modular support. Equipping the Compensator, Vertical Grip, and Tactical Stock makes its 7.62mm recoil remarkably smooth."
        )
        "honeybadger" -> RecommendedCombo(
            setupName = "Agile Run & Gun Stealth",
            attachments = mapOf(
                "Muzzle" to "Suppressor (Maintains quiet operations) or Compensator",
                "Magazine" to "Extended Quickdraw Mag (40 rounds + quick reloads)",
                "Scope" to "Red Dot Sight (Best 1x target acquisition)"
            ),
            reason = "Since Honey Badger cannot equip foregrips or stocks, a Suppressor is excellent to flank enemies quietly, or a Compensator to assist in close-range hip sprays."
        )
        "dragunov" -> RecommendedCombo(
            setupName = "Headshot Hunter DMR",
            attachments = mapOf(
                "Muzzle" to "Compensator (Crucial to center reticle quickly)",
                "Magazine" to "Extended Quickdraw Mag (Increases capacity to 20 rounds)",
                "Stock" to "Cheek Pad (Stabilizes reticle recovery and reduces idle drift)",
                "Scope" to "6x Scope or 8x Scope (Perfect for popping distant helmets)"
            ),
            reason = "The Dragunov's key strength is its lethal headshot damage. Pairing a Compensator with a Cheek Pad ensures you can follow up missed headshots rapidly."
        )
        "p90" -> RecommendedCombo(
            setupName = "Fully Integrated Meta Shredder",
            attachments = mapOf(
                "Scope" to "Integrated 2x Thermal Scope (Toggle for night/smoke tracking)",
                "Laser" to "Built-in Laser Sight (Ensures pristine run-and-spray)",
                "Muzzle" to "Built-in Suppressor (Silences airdrop position)"
            ),
            reason = "The P90 comes pre-equipped with every possible meta attachment. It is an extraordinary ready-to-use laser that decimates squads in an instant."
        )
        else -> RecommendedCombo(
            setupName = "Balanced Performance Loadout",
            attachments = mapOf(
                "Muzzle" to "Compensator",
                "Magazine" to "Extended Quickdraw Mag",
                "Scope" to "Red Dot Sight"
            ),
            reason = "Standard recommended setup for general-purpose handling, recoil control, and bullet capacity."
        )
    }
}

object WeaponData {
    val weapons = listOf(
        // --- Assault Rifles ---
        Weapon(
            id = "m416",
            name = "M416",
            category = WeaponCategory.AR,
            ammoType = "5.56mm",
            damage = 41,
            fireRate = 0.086,
            range = 60,
            recoil = 35,
            bulletSpeed = 880,
            baseCapacity = 30,
            extendedCapacity = 40,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = listOf("Angled Foregrip", "Vertical Foregrip", "Half Grip", "Thumb Grip", "Light Grip"),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = listOf("Tactical Stock"),
            scopes = listOf("Iron Sight", "Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "The most reliable and popular assault rifle in BGMI. Exceptionally versatile with low horizontal and vertical recoil when fully decked with attachments.",
            pros = listOf("Extremely low recoil", "Fast reload time", "Highly customizable with up to 5 attachment slots"),
            cons = listOf("Relatively low base damage compared to 7.62mm rifles", "Requires many attachments to unlock full potential")
        ),
        Weapon(
            id = "akm",
            name = "AKM",
            category = WeaponCategory.AR,
            ammoType = "7.62mm",
            damage = 47,
            fireRate = 0.100,
            range = 65,
            recoil = 65,
            bulletSpeed = 715,
            baseCapacity = 30,
            extendedCapacity = 40,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = emptyList(),
            scopes = listOf("Iron Sight", "Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "A powerful assault rifle that deals massive raw damage per shot. Ideal for close-quarters command. Hard to master due to its strong vertical recoil.",
            pros = listOf("Massive base damage", "Excellent in close quarters", "Doesn't need foregrips to operate optimally"),
            cons = listOf("Heavy vertical recoil", "Slow rate of fire", "Difficult to use at medium to long ranges")
        ),
        Weapon(
            id = "beryl_m762",
            name = "Beryl M762",
            category = WeaponCategory.AR,
            ammoType = "7.62mm",
            damage = 44,
            fireRate = 0.086,
            range = 58,
            recoil = 75,
            bulletSpeed = 715,
            baseCapacity = 30,
            extendedCapacity = 40,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = listOf("Vertical Foregrip", "Angled Foregrip", "Half Grip", "Thumb Grip", "Light Grip"),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = emptyList(),
            scopes = listOf("Iron Sight", "Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "A modern Polish-designed rifle offering fire rate matching M416 with heavy damage close to AKM. Recoil is exceptionally violent without a vertical grip.",
            pros = listOf("Extremely high DPS", "Faster fire rate than AKM", "Laser-like accuracy in trained close-range sprays"),
            cons = listOf("Severe vertical and horizontal recoil", "Hard to spray beyond 50m")
        ),
        Weapon(
            id = "groza",
            name = "Groza",
            category = WeaponCategory.AR,
            ammoType = "7.62mm",
            damage = 47,
            fireRate = 0.080,
            range = 60,
            recoil = 48,
            bulletSpeed = 715,
            baseCapacity = 30,
            extendedCapacity = 40,
            muzzles = listOf("Suppressor Only"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = emptyList(),
            scopes = listOf("Iron Sight", "Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = true,
            description = "A rare bullpup system airdrop assault rifle. Merges incredible 7.62mm power with a blazing fast rate of fire. Absolutely decimates face-offs.",
            pros = listOf("Highest DPS among all standard assault rifles", "Very controllable recoil for a 7.62mm rifle", "Comes pre-optimized"),
            cons = listOf("Exclusive to Airdrops", "Muzzle only allows Suppressor attachment")
        ),
        Weapon(
            id = "aug",
            name = "AUG A3",
            category = WeaponCategory.AR,
            ammoType = "5.56mm",
            damage = 41,
            fireRate = 0.086,
            range = 63,
            recoil = 30,
            bulletSpeed = 940,
            baseCapacity = 30,
            extendedCapacity = 40,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = listOf("Angled Foregrip", "Vertical Foregrip", "Half Grip", "Thumb Grip", "Light Grip"),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = emptyList(),
            scopes = listOf("Iron Sight", "Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "A highly reliable 5.56mm carbine. It offers superior muzzle velocity and slightly tighter horizontal recoil compared to the M416.",
            pros = listOf("Incredibly high bullet speed", "Terrific stability for mid-range sprays", "Clean handling pattern"),
            cons = listOf("Slightly slower reload time", "Doesn't support stocks")
        ),
        Weapon(
            id = "scarl",
            name = "SCAR-L",
            category = WeaponCategory.AR,
            ammoType = "5.56mm",
            damage = 41,
            fireRate = 0.096,
            range = 55,
            recoil = 38,
            bulletSpeed = 870,
            baseCapacity = 30,
            extendedCapacity = 40,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = listOf("Vertical Foregrip", "Angled Foregrip", "Half Grip", "Thumb Grip", "Light Grip"),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = emptyList(),
            scopes = listOf("Iron Sight", "Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "A stable 5.56mm platform. Frequently compared directly to the M416, though it trades a fraction of firing speed for slightly easier recoil controls.",
            pros = listOf("Very clean recoil pattern", "Wide spawning on Erangel & Miramar", "Great starter rifle"),
            cons = listOf("Lower rate of fire than M416 and AUG", "Lacks stock slot")
        ),

        // --- Sniper Rifles (Bolt Action) ---
        Weapon(
            id = "awm",
            name = "AWM",
            category = WeaponCategory.SNIPER,
            ammoType = ".300 Magnum",
            damage = 105,
            fireRate = 1.85,
            range = 100,
            recoil = 85,
            bulletSpeed = 945,
            baseCapacity = 5,
            extendedCapacity = 7,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = listOf("Cheek Pad"),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x", "8x"),
            isAirdrop = true,
            description = "The ultimate bolt-action sniper rifle. Inflicts devastating structural damage. Guaranteed to instant-knock an opponent wearing a Level 3 Helmet.",
            pros = listOf("Single shot knock against Level 3 Helmets", "Superb bullet speed and flat trajectory", "Maximum range representation"),
            cons = listOf("Very limited and special .300 Magnum ammunition", "Exclusive to airdrops", "Exceedingly slow fire rate")
        ),
        Weapon(
            id = "kar98k",
            name = "Kar98K",
            category = WeaponCategory.SNIPER,
            ammoType = "7.62mm",
            damage = 79,
            fireRate = 1.90,
            range = 80,
            recoil = 70,
            bulletSpeed = 760,
            baseCapacity = 5,
            extendedCapacity = 5,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = emptyList(),
            magazines = emptyList(),
            stocks = listOf("Bullet Loops", "Cheek Pad"),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x", "8x"),
            isAirdrop = false,
            description = "The classic Vintage German bolt action sniper. Widely spawned and adored, it instantly knocks out Level 2 Helmet wearers with a precise headshot.",
            pros = listOf("One-shots Level 2 Helmets", "Extremely common in Miramar and Erangel", "Iconic fire sound"),
            cons = listOf("Slow reload time (unless loaded with Bullet Loops)", "Substantial bullet drop compared to M24 and AWM")
        ),
        Weapon(
            id = "m24",
            name = "M24",
            category = WeaponCategory.SNIPER,
            ammoType = "7.62mm",
            damage = 75,
            fireRate = 1.80,
            range = 85,
            recoil = 75,
            bulletSpeed = 790,
            baseCapacity = 5,
            extendedCapacity = 7,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = listOf("Cheek Pad"),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x", "8x"),
            isAirdrop = false,
            description = "An upgrade to the Kar98k in modern performance, offering detachable magazines and slightly higher muzzle velocity, resulting in less bullet drop.",
            pros = listOf("Excellent muzzle velocity", "Supports extended magazines (up to 7 rounds)", "Piercing high pitch reload sound"),
            cons = listOf("Inflicts slightly less body damage than Kar98K", "Slightly harder to control camera recoil between chamberings")
        ),
        Weapon(
            id = "amr",
            name = "Lynx AMR",
            category = WeaponCategory.SNIPER,
            ammoType = ".50 BMG",
            damage = 118,
            fireRate = 1.20,
            range = 100,
            recoil = 90,
            bulletSpeed = 850,
            baseCapacity = 5,
            extendedCapacity = 5,
            muzzles = emptyList(),
            foregrips = emptyList(),
            magazines = emptyList(),
            stocks = emptyList(),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x", "8x"),
            isAirdrop = true,
            description = "An anti-materiel sniper rifle that can deal serious damage to vehicles and penetrate armor. Extremely powerful semi-automatic behavior.",
            pros = listOf("Incredible base damage (highest)", "Destroys vehicles instantly", "Semi-auto chambering allows rapid second shot"),
            cons = listOf("Strict 5 bullet limit. Cannot reload", "Comes with exactly 5 bullets max", "Slightly heavier recoil animation", "Cannot accept attachments")
        ),

        // --- DMRs (Designated Marksman Rifles) ---
        Weapon(
            id = "mk14",
            name = "Mk14 EBR",
            category = WeaponCategory.DMR,
            ammoType = "7.62mm",
            damage = 61,
            fireRate = 0.090,
            range = 80,
            recoil = 85,
            bulletSpeed = 853,
            baseCapacity = 10,
            extendedCapacity = 20,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = listOf("Cheek Pad"),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x", "8x"),
            isAirdrop = true,
            description = "The absolute beast of DMRs. Features unique Full Auto mode, turning it into a devastating close-range melter, but possesses highly violent recoil.",
            pros = listOf("Full-auto capability", "Extremely high damage per bullet", "Includes integrated bipod for flat prone shooting"),
            cons = listOf("Devastating and uncontrollable full-auto recoil without prone position", "Small base magazine (10 bullets)")
        ),
        Weapon(
            id = "slr",
            name = "SLR",
            category = WeaponCategory.DMR,
            ammoType = "7.62mm",
            damage = 58,
            fireRate = 0.100,
            range = 75,
            recoil = 70,
            bulletSpeed = 840,
            baseCapacity = 10,
            extendedCapacity = 20,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = listOf("Cheek Pad"),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x", "8x"),
            isAirdrop = false,
            description = "The Self-Loading Rifle is a high-damage tactical DMR. High recoil bounce but is highly lethal when double-tapping fleeing opponents.",
            pros = listOf("Massive flat double-tap damage", "Higher projectile speed than SKS", "Great long range utility"),
            cons = listOf("Strong camera bucking recoil", "No foregrip attachment slot")
        ),
        Weapon(
            id = "sks",
            name = "SKS",
            category = WeaponCategory.DMR,
            ammoType = "7.62mm",
            damage = 53,
            fireRate = 0.090,
            range = 70,
            recoil = 55,
            bulletSpeed = 800,
            baseCapacity = 10,
            extendedCapacity = 20,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = listOf("Vertical Foregrip", "Angled Foregrip", "Half Grip", "Light Grip"),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = listOf("Cheek Pad"),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x", "8x"),
            isAirdrop = false,
            description = "A versatile DMR supporting robust and extensive attachments. Slower recovery speed but stabilizes wonderfully with standard grip and cheek pad.",
            pros = listOf("Highly customizable with 5 attachment slots", "Fast fire rate response", "More forgiving recoil control than SLR"),
            cons = listOf("Requires many modifiers to handle ideally", "Completely reliant on full attachments", "Moderate bullet drop")
        ),
        Weapon(
            id = "mini14",
            name = "Mini 14",
            category = WeaponCategory.DMR,
            ammoType = "5.56mm",
            damage = 46,
            fireRate = 0.100,
            range = 72,
            recoil = 28,
            bulletSpeed = 990,
            baseCapacity = 20,
            extendedCapacity = 30,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = emptyList(),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x", "8x"),
            isAirdrop = false,
            description = "A lightweight semi-auto rifle with massive firing stability, low recoil, and the fastest bullet velocity of all world-spawn non-airdrop weapons.",
            pros = listOf("Virtually zero bullet drop at typical fight distance", "Large base magazine size (20 rounds)", "Exceptionally easy to tap rapidly"),
            cons = listOf("Low individual bullet damage", "No grip slots available")
        ),

        // --- SMGs ---
        Weapon(
            id = "ump45",
            name = "UMP45",
            category = WeaponCategory.SMG,
            ammoType = ".45 ACP",
            damage = 41,
            fireRate = 0.092,
            range = 35,
            recoil = 18,
            bulletSpeed = 400,
            baseCapacity = 30,
            extendedCapacity = 35,
            muzzles = listOf("SMG Compensator", "SMG Flash Hider", "SMG Suppressor"),
            foregrips = listOf("Vertical Foregrip", "Angled Foregrip", "Half Grip", "Thumb Grip", "Laser Sight"),
            magazines = listOf("SMG Quickdraw", "SMG Extended", "SMG Extended Quickdraw"),
            stocks = emptyList(),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "An absolute close-range powerhouse in BGMI, highly revered for outstanding limb damage modifier and practically unnoticeable hip fire recoil.",
            pros = listOf("Superior limb damage calculation multipliers", "Amazing stability while running/strafing", "Easiest weapon spray in-game"),
            cons = listOf("Plummets heavily beyond 50m", "Low bullet travel speed")
        ),
        Weapon(
            id = "vector",
            name = "Vector",
            category = WeaponCategory.SMG,
            ammoType = "9mm",
            damage = 31,
            fireRate = 0.055,
            range = 30,
            recoil = 12,
            bulletSpeed = 350,
            baseCapacity = 19,
            extendedCapacity = 33,
            muzzles = listOf("SMG Compensator", "SMG Flash Hider", "SMG Suppressor"),
            foregrips = listOf("Vertical Foregrip", "Angled Foregrip", "Half Grip", "Thumb Grip", "Laser Sight"),
            magazines = listOf("SMG Quickdraw", "SMG Extended", "SMG Extended Quickdraw"),
            stocks = listOf("Tactical Stock"),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "Boasts an astonishingly fast cyclic rate of fire. Melts enemies instantly in close range but completely requires an Extended Magazine to be safe.",
            pros = listOf("Absolutely shreds health within 10m", "Trivial recoil", "Fast reloading action"),
            cons = listOf("Small magazine capacity without an extended mag (19 bullets)", "Useless past medium-close combat")
        ),
        Weapon(
            id = "uzi",
            name = "Micro UZI",
            category = WeaponCategory.SMG,
            ammoType = "9mm",
            damage = 26,
            fireRate = 0.048,
            range = 25,
            recoil = 15,
            bulletSpeed = 350,
            baseCapacity = 25,
            extendedCapacity = 35,
            muzzles = listOf("SMG Compensator", "SMG Flash Hider", "SMG Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("SMG Quickdraw", "SMG Extended", "SMG Extended Quickdraw"),
            stocks = listOf("Micro UZI Stock"),
            scopes = listOf("Red Dot", "Holographic"),
            isAirdrop = false,
            description = "A rapid-firing machine pistol loved by aggressive rushers. Excellent for hip-fire clearing inside rooms. Cannot attach high magnification scopes.",
            pros = listOf("Insanely high fire speed rate", "Unrivaled hipfire accuracy", "Excellent mobility statistics"),
            cons = listOf("No scope support higher than Red Dot", "Bullets exhaust almost instantly")
        ),

        // --- Shotguns ---
        Weapon(
            id = "dbs",
            name = "DBS",
            category = WeaponCategory.SHOTGUN,
            ammoType = "12 Gauge",
            damage = 26, // Per Pellet (9 pellets total)
            fireRate = 0.50,
            range = 20,
            recoil = 80,
            bulletSpeed = 360,
            baseCapacity = 14,
            extendedCapacity = 14,
            muzzles = emptyList(),
            foregrips = emptyList(),
            magazines = emptyList(),
            stocks = emptyList(),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x"),
            isAirdrop = false,
            description = "A dual-tube pump shotgun that fires twice before pumping reload. Dominates building clears and close quarters like no other weapon.",
            pros = listOf("Two rapid bursts allow instant downs", "Huge 14-shell holding capacity", "Decent close range spread pattern"),
            cons = listOf("Severe damage dropoff beyond 15m", "Long full empty reloading reload")
        ),
        Weapon(
            id = "s12k",
            name = "S12K",
            category = WeaponCategory.SHOTGUN,
            ammoType = "12 Gauge",
            damage = 24, // Per pellet (9 pellets)
            fireRate = 0.25,
            range = 15,
            recoil = 85,
            bulletSpeed = 350,
            baseCapacity = 5,
            extendedCapacity = 8,
            muzzles = listOf("Duckbill Shotgun", "Shotgun Choke", "AR Compensator", "AR Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = emptyList(),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "A semi-automatic shotgun utilizing assault rifle attachment slots. Fires rapidly but possesses extremely aggressive vertical recoil kick.",
            pros = listOf("Rapid semi-auto firing rate", "Supports AR extended magazines and scopes", "Great for squads clearance"),
            cons = listOf("Very erratic kick", "Wide shell spread compared to S686")
        ),

        // --- LMGs ---
        Weapon(
            id = "dp28",
            name = "DP-28",
            category = WeaponCategory.LMG,
            ammoType = "7.62mm",
            damage = 51,
            fireRate = 0.109,
            range = 65,
            recoil = 32,
            bulletSpeed = 715,
            baseCapacity = 47,
            extendedCapacity = 47,
            muzzles = emptyList(),
            foregrips = emptyList(),
            magazines = emptyList(),
            stocks = emptyList(),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "An iconic light machine gun with a circular top pan magazine. Unlocks incredible recoil stability when firing from a prone position via its bipod.",
            pros = listOf("High bullet impact damage", "Zero recoil when prone with bipod", "Large circular shell capacity of 47"),
            cons = listOf("Incredibly slow reload time (approx. 5.5s)", "Low fire rate limits close quarters performance")
        ),
        Weapon(
            id = "mg3",
            name = "MG3",
            category = WeaponCategory.LMG,
            ammoType = "7.62mm",
            damage = 40,
            fireRate = 0.060, // At 990 rpm
            range = 70,
            recoil = 40,
            bulletSpeed = 820,
            baseCapacity = 75,
            extendedCapacity = 75,
            muzzles = emptyList(),
            foregrips = emptyList(),
            magazines = emptyList(),
            stocks = emptyList(),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = true,
            description = "The ultimate suppressive fire machine gun. Allows users to manually toggle between 660 RPM (highly controllable) and a blazing 990 RPM firing speeds.",
            pros = listOf("Switchable firing rate profiles (660/990 RPM)", "Huge 75 ammo capacity belt", "Incredible prone firing control"),
            cons = listOf("Exclusive to airdrops", "Extremely long reloading animation")
        ),
        Weapon(
            id = "ace32",
            name = "ACE32",
            category = WeaponCategory.AR,
            ammoType = "7.62mm",
            damage = 44,
            fireRate = 0.083,
            range = 61,
            recoil = 52,
            bulletSpeed = 720,
            baseCapacity = 30,
            extendedCapacity = 40,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = listOf("Vertical Foregrip", "Angled Foregrip", "Half Grip", "Thumb Grip", "Light Grip"),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = listOf("Tactical Stock"),
            scopes = listOf("Iron Sight", "Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "A versatile 7.62mm assault rifle with modular attachment support. Easier to control than Beryl M762, serving as a highly effective mid-range alternative.",
            pros = listOf("Full customization options (all slots)", "Easier vertical climb than standard 7.62mm rifles", "Good bullet travel velocity"),
            cons = listOf("Slightly lower single-shot damage than AKM", "Noticeable horizontal sway during long sprays")
        ),
        Weapon(
            id = "honeybadger",
            name = "Honey Badger",
            category = WeaponCategory.AR,
            ammoType = "7.62mm",
            damage = 43,
            fireRate = 0.090,
            range = 56,
            recoil = 48,
            bulletSpeed = 700,
            baseCapacity = 30,
            extendedCapacity = 40,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = emptyList(),
            scopes = listOf("Iron Sight", "Red Dot", "Holographic", "2x", "3x", "4x", "6x"),
            isAirdrop = false,
            description = "A compact 7.62mm rifle with a fast fire rate designed for close-combat. It handles like an SMG but maintains the punch of assault rifle ammunition.",
            pros = listOf("Excellent close-quarters agility and DPS", "Short length reduces weapon collision around corners", "Lighter idle sway than other ARs"),
            cons = listOf("Cannot equip foregrips or stocks", "Decreased effectiveness at longer distances due to bullet drop")
        ),
        Weapon(
            id = "dragunov",
            name = "Dragunov",
            category = WeaponCategory.DMR,
            ammoType = "7.62mm",
            damage = 60,
            fireRate = 0.150,
            range = 82,
            recoil = 74,
            bulletSpeed = 830,
            baseCapacity = 10,
            extendedCapacity = 20,
            muzzles = listOf("Compensator", "Flash Hider", "Suppressor"),
            foregrips = emptyList(),
            magazines = listOf("Quickdraw Mag", "Extended Mag", "Extended Quickdraw Mag"),
            stocks = listOf("Cheek Pad"),
            scopes = listOf("Red Dot", "Holographic", "2x", "3x", "4x", "6x", "8x"),
            isAirdrop = false,
            description = "The premier modern DMR in BGMI utilizing 7.62mm ammunition. Features a unique high headshot multiplier that grants the power to single-shot knock level 2 helmet targets within short to medium bounds.",
            pros = listOf("Extremely high headshot damage", "Can one-shot level 2 helmet targets", "Excellent base horizontal recoil stability"),
            cons = listOf("Very low fire-rate cap", "Erratic visual viewkick after every bullet fired")
        ),
        Weapon(
            id = "p90",
            name = "P90",
            category = WeaponCategory.SMG,
            ammoType = "5.7mm",
            damage = 35,
            fireRate = 0.060,
            range = 45,
            recoil = 14,
            bulletSpeed = 400,
            baseCapacity = 250,
            extendedCapacity = 250,
            muzzles = emptyList(),
            foregrips = emptyList(),
            magazines = emptyList(),
            stocks = emptyList(),
            scopes = listOf("Holographic / Integrated Optics"),
            isAirdrop = true,
            description = "A rare bullpup SMG configuration exclusive to Airdrops. Comes fully pre-decked with a suppressor, laser sight, tactical stock, and an integrated high-tech scope with a unique thermal toggle option.",
            pros = listOf("Massive 250-bullet continuous magazine", "Includes dual-optics and laser sight pre-equipped", "Virtually zero horizontal and vertical recoil"),
            cons = listOf("Utilizes exclusive 5.7mm airdrop ammunition", "Cannot customize attachments further")
        )
    )
}

@Entity(tableName = "favorites")
data class FavoriteWeapon(
    @PrimaryKey val weaponId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_loadouts")
data class CustomLoadout(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val primaryWeaponId: String,
    val secondaryWeaponId: String,
    val tacticalNote: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class WeaponHistory(
    val originCountry: String,
    val designer: String,
    val manufacturer: String,
    val yearDesigned: String,
    val briefHistory: String,
    val blueprintFact: String
)

fun Weapon.getHistory(): WeaponHistory {
    return when (id) {
        "m416" -> WeaponHistory(
            originCountry = "Germany",
            designer = "Heckler & Koch",
            manufacturer = "Heckler & Koch",
            yearDesigned = "2004",
            briefHistory = "The Heckler & Koch HK416 (represented as M416 in-game) was developed as an improved modernization of the classic AR-15 / M4 platform. By integrating a proprietary short-stroke gas piston system derived from the G36, HK substantially eliminated the fouling and reliability problems that plagued standard direct-impingement systems under harsh combat situations.",
            blueprintFact = "Famously selected as the primary operator weapon by elite naval special warfare defense forces (DEVGRU) during historical high-profile operations in the 21st century."
        )
        "akm" -> WeaponHistory(
            originCountry = "Soviet Union",
            designer = "Mikhail Kalashnikov",
            manufacturer = "Izhmash (Kalashnikov Concern)",
            yearDesigned = "1959",
            briefHistory = "The Avtomat Kalashnikova Modernizirovannyy (AKM) is a stamped-receiver modernization of the legendary AK-47. Mikhail Kalashnikov redesigned the receiver using sheet metal stamping instead of milled steel to drastically reduce manufacturing weights, streamline mass production, and lower manufacturing costs while maintaining its signature operational reliability.",
            blueprintFact = "Introduced a specialized muzzle wave-compensator designed specifically to direct gaseous combustion upwards, combating the weapon's prominent pull climb."
        )
        "beryl_m762" -> WeaponHistory(
            originCountry = "Poland",
            designer = "Fabryka Broni Radom",
            manufacturer = "Fabryka Broni Łucznik",
            yearDesigned = "1996",
            briefHistory = "Based on the Polish Kbk wz. 1996 Beryl, the offensive M762 adaptation brings standard 7.62x39mm stopping power to a modern tactical frame. Originally designed to transition Polish Armed Forces into compatible NATO gear while preserving AK mechanical reliability, it is highly modular, featuring customizable quad rail fore-ends and scopes.",
            blueprintFact = "The platform successfully combines the legendary long-stroke piston configuration of Kalashnikov designs with modern optical rails and tactical grip selectors."
        )
        "groza" -> WeaponHistory(
            originCountry = "Russia",
            designer = "Valery Telesh & Yuri Lebedev",
            manufacturer = "Tula Arms Plant",
            yearDesigned = "1992",
            briefHistory = "The OTs-14 Groza ('Thunderstorm') is an innovative integrated bullpup assault rifle developed in the early 1990s at the Central Design Bureau of Sporting and Hunting Arms. It was conceived specifically for urban combat operations, integrating an AKS-74U receiver with a bullpup action and an optional modular under-barrel launcher.",
            blueprintFact = "Co-shares over 75% of its internal mechanical parts with the AKS-74U, permitting quick field repairs using common battlefield salvage."
        )
        "aug" -> WeaponHistory(
            originCountry = "Austria",
            designer = "Steyr-Daimler-Puch (now Steyr Arms)",
            manufacturer = "Steyr Arms",
            yearDesigned = "1977",
            briefHistory = "The Steyr AUG (Armee-Universal-Gewehr) was adopted by the Austrian military as the StG 77. This revolutionary bullpup is globally recognized as one of the most commercially successful bullpup service rifles ever conceived. Its pioneering design features a lightweight polymer chassis, dual-integrated combat optics, and instantly swappable barrel packages.",
            blueprintFact = "Features a progressive action trigger mechanism: pulling the trigger halfway discharges a semi-automatic shot, whereas a full pull triggers natural fully automatic fire."
        )
        "scarl" -> WeaponHistory(
            originCountry = "Belgium / United States",
            designer = "FN Herstal",
            manufacturer = "FN America",
            yearDesigned = "2004",
            briefHistory = "The FN SCAR (Special Operations Forces Combat Assault Rifle) Light variant was developed by legendary Belgian manufacturer FN Herstal to fulfill the rigorous demands of the US Special Operations Command (SOCOM). Engineered to act as an adaptable, multi-caliber command weapon, the SCAR-L excels in modular ergonomics, reliability, and cold-weather operation.",
            blueprintFact = "Configured with a monolithic, continuous free-floating top rail receiver designed to handle advanced night-vision arrays and rangefinder systems without physical deflection."
        )
        "awm" -> WeaponHistory(
            originCountry = "United Kingdom",
            designer = "Accuracy International",
            manufacturer = "Accuracy International",
            yearDesigned = "1996",
            briefHistory = "The Accuracy International Arctic Warfare Magnum (AWM) is a legendary bolt-action sniper rifle engineered specifically to fire high-power magnum cartridges like the .338 Lapua. It gained a fearsome reputation for setting extreme long-distance sniper records, yielding devastating, high-accuracy stopping power at target ranges exceeding 1.5 kilometers.",
            blueprintFact = "Equipped with a highly specialized arctic system package, featuring synthetic polymers and frame de-icing channels that prevent freezing in sub-zero polar storms."
        )
        "kar98k" -> WeaponHistory(
            originCountry = "Germany",
            designer = "Mauser",
            manufacturer = "Mauser and various contractors",
            yearDesigned = "1935",
            briefHistory = "The Karabiner 98 Kurz was the standard-issue bolt-action infantry rifle of the German Wehrmacht throughout World War II. Building upon the legendary Mauser 1898 bolt-action design, its legendary five-round internal clip and controlled-round claw feed made it one of the absolute finest combat bolt-action rifles of the early 20th century.",
            blueprintFact = "The legendary dual-lug Mauser action design is revered by modern armorers as the absolute mechanical foundation for virtually all modern precision hunting rifles."
        )
        "m24" -> WeaponHistory(
            originCountry = "United States",
            designer = "Remington Arms Company",
            manufacturer = "Remington Arms",
            yearDesigned = "1988",
            briefHistory = "The M24 Sniper Weapon System (SWS) represents the military and police combat adaptation of the historic Remington Model 700 action. Formally adopted by the United States Army in 1988, the M24 SWS features customized match-grade heavy barrels, integrated dual bedding blocks, and lightweight composite stocks constructed with Kevlar and carbon fibers.",
            blueprintFact = "Engineered with a modular 'long action' receiver, allowing armorers to quickly chamber heavier calibers like .300 Winchester Magnum for long-range engagements."
        )
        "amr" -> WeaponHistory(
            originCountry = "United Kingdom",
            designer = "Accuracy International",
            manufacturer = "Accuracy International",
            yearDesigned = "2007",
            briefHistory = "The Accuracy International AS50 (represented as Lynx AMR) is an extreme anti-materiel semi-automatic rifle chambered in the devastating .50 BMG cartridge. Developed specifically for British Armed Forces and Navy SEALs, the AMR is designed to take out high-value equipment, armored personnel carriers, radar nodes, and hard-target fortifications.",
            blueprintFact = "Incorporates a highly sophisticated gas-operated semi-automatic block that safely directs the jaw-dropping muzzle energy of the .50 caliber bullet into smooth linear cycling."
        )
        "mk14" -> WeaponHistory(
            originCountry = "United States",
            designer = "Naval Surface Warfare Center Crane Division",
            manufacturer = "Smith & Wesson (Chassis by Sage International)",
            yearDesigned = "2004",
            briefHistory = "The Mk 14 Enhanced Battle Rifle (EBR) is a modernized military adaptation of the iconic M14 battle rifle. Developed for US Navy SEALs, the EBR replaces traditional wood and composite rifle stocks with a modular aluminum chassis, telescoping stock pads, and full length accessory rail options.",
            blueprintFact = "The EBR was created to fill the critical tactical distance gap between close-quarters carbines and dedicated long-range sniper platforms."
        )
        "slr" -> WeaponHistory(
            originCountry = "United Kingdom / Belgium",
            designer = "Dieudonné Saive & Ernest Vervier",
            manufacturer = "Royal Small Arms Factory (FN Herstal)",
            yearDesigned = "1954",
            briefHistory = "The L1A1 Self-Loading Rifle (SLR) is the British Commonwealth variant of the legendary Belgian FN FAL battle rifle. Chambered in the powerful 7.62x51mm NATO cartridge, this hard-hitting semi-automatic DMR platform has participated in dozens of historical conflicts throughout the late 20th century.",
            blueprintFact = "Engineered with a tilting breach block gas piston action, renown for punching through dense cover with unmatched ballistic authority."
        )
        "sks" -> WeaponHistory(
            originCountry = "Soviet Union",
            designer = "Sergei Gavrilovich Simonov",
            manufacturer = "Tula Arsenal",
            yearDesigned = "1945",
            briefHistory = "The Samozaryadny Karabin sistemy Simonova (SKS) was designed by prominent weapons authority Sergei Simonov. Chambered in the 7.62x39mm intermediate cartridge, this rugged semi-automatic carbine served briefly as the premier front-line Soviet infantry arm before being quickly superseded by the more versatile AK-47.",
            blueprintFact = "Extremely rugged, featuring a chrome-lined barrel bore and a wood stock design that can survive decades of storage/neglect."
        )
        "mini14" -> WeaponHistory(
            originCountry = "United States",
            designer = "L. James Sullivan & William B. Ruger",
            manufacturer = "Sturm, Ruger & Co.",
            yearDesigned = "1973",
            briefHistory = "The Ruger Mini-14 is a highly reliable semi-automatic rifle designed as a scaled-down carbine taking cues from the historic US military M14 rifle. Chambered in 5.56x45mm NATO, its beautiful, classic Garand-style rotating bolt and self-cleaning gas piston system earned it widespread usage among law enforcement agencies and civilian security groups.",
            blueprintFact = "Originally developed by scaling down the large M14 action, resolving complex heat-retention engineering to allow consistent accuracy from a slim, lightweight frame."
        )
        "ump45" -> WeaponHistory(
            originCountry = "Germany",
            designer = "Heckler & Koch",
            manufacturer = "Heckler & Koch",
            yearDesigned = "1998",
            briefHistory = "The Heckler & Koch UMP (Universale Maschinenpistole) was designed as a lighter, lower-cost, and harder-hitting modern successor to the legendary MP5. Constructed largely of high-strength advanced polymers to resist corrosion and field damage, the UMP chambers the large, slow-moving .45 ACP round to deliver massive stopping punch up close.",
            blueprintFact = "Constructed with an integrated recoil reducer hook inside the bolt assembly, keeping automatic rate-of-fire controllable despite the heavy caliber projectile."
        )
        "vector" -> WeaponHistory(
            originCountry = "United States",
            designer = "Kriss USA",
            manufacturer = "Kriss USA & Sphinx Systems",
            yearDesigned = "2006",
            briefHistory = "The KRISS Vector is an avant-garde submachine gun designed to revolutionize muzzle-climb mechanics. It operates on the proprietary Kriss Super V System, which redirects the gas blowback energy downwards behind the magwell rather than straight back into the operator's shoulder, greatly mitigating vertical barrel climb.",
            blueprintFact = "The Super V System's unique down-force pendulum reduces standard kinetic muzzle rise by up to 60%, allowing precise automatic fire even at over 1,100 RPM."
        )
        "uzi" -> WeaponHistory(
            originCountry = "Israel",
            designer = "Uziel Gal",
            manufacturer = "Israel Military Industries (now IWI)",
            yearDesigned = "1950",
            briefHistory = "The Uzi submachine gun was developed by Major Uziel Gal in the young State of Israel. Originally created for paratroopers, armor crews, and tactical military personnel, its blowback telescoping bolt design wraps around the breech, resulting in an exceptionally compact weapon frame with superb balance.",
            blueprintFact = "One of the first weapons to place the magazine well directly inside the pistol grip, shifting center of gravity into the user's hand for fast target tracking."
        )
        "dbs" -> WeaponHistory(
            originCountry = "United States",
            designer = "Standard Manufacturing",
            manufacturer = "Standard Manufacturing",
            yearDesigned = "2015",
            briefHistory = "The Standard Manufacturing DP-12 (represented as DBS in-game) is a high-capacity, dual-barrel pump shotgun of bullpup configuration. By mounting twin magazine tubes beneath dual barrels, the operator can cycle and chamber two shells simultaneously. He can then execute two separate, instantaneous shots in rapid sequence before needing to cycle the manual slide pump again.",
            blueprintFact = "The bullpup form allows standard long-barrel velocities while keeping the physical weapon incredibly short, making it highly effective inside confined structures."
        )
        "s12k" -> WeaponHistory(
            originCountry = "Russia",
            designer = "Kalashnikov Concern",
            manufacturer = "Izhmash (Kalashnikov Concern)",
            yearDesigned = "1997",
            briefHistory = "The Saiga-12 is a 12-gauge combat shotgun build entirely upon the mechanical mechanics of the legendary Kalashnikov series. Chambering huge shotgun cartridges, it operates via the reliable Kalashnikov long-stroke gas piston system and feeds from standard detachable box magazines, offering faster reload times than traditional tubular shotguns.",
            blueprintFact = "Allows professional tactical operators to attach standard assault rifle muzzles, compensators, and magnification optics directly onto a shotgun receiver."
        )
        "dp28" -> WeaponHistory(
            originCountry = "Soviet Union",
            designer = "Vasily Degtyaryov",
            manufacturer = "V. A. Degtyarev Plant",
            yearDesigned = "1927",
            briefHistory = "The Degtyaryov infantry machine gun (DP-27 / DP-28) was the standard-issue squad light machine gun of the Soviet Red Army. Instantly recognizable by its unique top Pan mechanical feed platter, nicknamed the 'record player' (proigryvatel) by Soviet operators, its famous gas piston bolt cycle survived mud and freezing temperatures effortlessly.",
            blueprintFact = "Features a specialized integrated bipod on the barrel snout that absorbs virtually 100% of physical vertical vibration when firing from a prone stance."
        )
        "mg3" -> WeaponHistory(
            originCountry = "Germany",
            designer = "Rheinmetall",
            manufacturer = "Rheinmetall",
            yearDesigned = "1959",
            briefHistory = "The Rheinmetall MG3 general-purpose machine gun is the modern direct descendant of the legendary WWII German MG42. Re-chambered for standard 7.62x51mm NATO ammunition, it operates with a recoil booster block and roller-locked short recoil action that yields an ungodly cyclic rate, firing up to 1,200 rounds per minute.",
            blueprintFact = "Widely nicknamed the 'linoleum cutter' and the 'buzzsaw' by military operators due to the terrifying shredding sound profile of its automated fire cycle."
        )
        "ace32" -> WeaponHistory(
            originCountry = "Israel",
            designer = "Israel Weapon Industries (IWI)",
            manufacturer = "Israel Weapon Industries (IWI)",
            yearDesigned = "2008",
            briefHistory = "The IWI Galil ACE is a highly modernized, state-of-the-art iteration of the classic Galil assault rifle. Drawing heavily upon AK reliability and Finnish Valmet engineering, the ACE incorporates lightweight carbon-reinforced polymers, full-length Picatinny accessory rails, and modern customizable ambidextrous ergonomics to combat hostile global environments.",
            blueprintFact = "Engineered with a sliding dust cover that automatically slides shut behind the reciprocating charging handle to seal out desert storm sand, dirt, and mud."
        )
        "honeybadger" -> WeaponHistory(
            originCountry = "United States",
            designer = "Advanced Armament Corporation (AAC)",
            manufacturer = "Q LLC / AAC",
            yearDesigned = "2011",
            briefHistory = "The Advanced Armament Corporation Honey Badger is a specialized tactical carbine engineered at the request of US Special Operations teams. Its goal was to create a quiet personal defense weapon to replace standard submachine guns, launching heavy .300 Blackout subsonic projectiles to suppress noise signature while packing massive kinetic energy.",
            blueprintFact = "The development of the Honey Badger went hand-in-hand with standardizing the .300 Blackout cartridge, bringing heavy armor-piercing damage to close-quarters combat."
        )
        "dragunov" -> WeaponHistory(
            originCountry = "Soviet Union",
            designer = "Yevgeny Dragunov",
            manufacturer = "Izhmash (Kalashnikov Concern)",
            yearDesigned = "1963",
            briefHistory = "The Snayperskaya Vintovka Dragunova (SVD) is a semi-automatic squad-support designated marksman rifle developed by legendary engineer Yevgeny Dragunov. Revered for its extreme mechanical simplicity and robust battlefield reliability, the SVD was built around a unique short-stroke gas piston, and is the world's first purpose-built military sniper rifle.",
            blueprintFact = "Designed with a skeletonized wooden thumbhole stock and a lightweight receiver, helping sniper teams traverse immense distances on foot during arctic patrols."
        )
        "p90" -> WeaponHistory(
            originCountry = "Belgium",
            designer = "Stephane Ferrard & FN Herstal",
            manufacturer = "FN Herstal",
            yearDesigned = "1990",
            briefHistory = "The FN P90 is an iconic Personal Defense Weapon (PDW) designed for vehicle operators, military rear crews, and special counter-terror squads. It features an avant-garde bullpup design constructed entirely with modern lightweight polymers, and fires a proprietary armor-piercing 5.7x28mm cartridge designed to defeat body armor plates easily.",
            blueprintFact = "Its revolutionary horizontal translucent top feeding magazine rotates each chambered cartridge a full 90 degrees as it slides down into the breach cycle."
        )
        else -> WeaponHistory(
            originCountry = "Unknown",
            designer = "Unknown",
            manufacturer = "Unknown",
            yearDesigned = "N/A",
            briefHistory = "Detailed tactical archives are currently classified. This firearm represents a standard defensive combat asset deployed in local zones.",
            blueprintFact = "Maintains optimal firing efficiency across standard defense standards and field training protocols."
        )
    }
}
