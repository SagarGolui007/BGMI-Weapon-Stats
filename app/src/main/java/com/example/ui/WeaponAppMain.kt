package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CustomLoadout
import com.example.data.Weapon
import com.example.data.WeaponCategory
import com.example.data.WeaponData
import com.example.data.getBestAttachments
import com.example.data.RecommendedCombo
import com.example.data.getDamageStats
import com.example.data.DamageStats
import com.example.data.getHistory
import com.example.data.WeaponHistory
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeaponAppMain(viewModel: WeaponViewModel) {
    var activeTab by remember { mutableStateOf(0) } // 0: Arsenal, 1: Compare, 2: Loadouts, 3: Gameplay, 4: Esports
    val selectedWeapon by viewModel.selectedWeapon.collectAsStateWithLifecycle()
    
    // Manage Safe Area Edge to Edge Layout inside Scaffold
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier.border(1.dp, BorderSlate, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.Menu, contentDescription = "Arsenal") },
                    label = { Text("Arsenal", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepSlateBlack,
                        selectedTextColor = TacticalAmber,
                        indicatorColor = TacticalAmber,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_tab_arsenal")
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.Refresh, contentDescription = "Compare") },
                    label = { Text("Compare", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepSlateBlack,
                        selectedTextColor = TacticalAmber,
                        indicatorColor = TacticalAmber,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_tab_compare")
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Loadouts") },
                    label = { Text("Tactical", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepSlateBlack,
                        selectedTextColor = TacticalAmber,
                        indicatorColor = TacticalAmber,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_tab_loadouts")
                )
                NavigationBarItem(
                    selected = activeTab == 3,
                    onClick = { activeTab = 3 },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Gameplay") },
                    label = { Text("Gameplay", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepSlateBlack,
                        selectedTextColor = TacticalAmber,
                        indicatorColor = TacticalAmber,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_tab_gameplay")
                )
                NavigationBarItem(
                    selected = activeTab == 4,
                    onClick = { activeTab = 4 },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Esports") },
                    label = { Text("Esports", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepSlateBlack,
                        selectedTextColor = TacticalAmber,
                        indicatorColor = TacticalAmber,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_tab_esports")
                )
            }
        },
        containerColor = DeepSlateBlack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DeepSlateBlack, Color(0xFF070B10))
                    )
                )
                .drawBehind {
                    val gridSpacing = 54.dp.toPx()
                    val gridColor = TacticalAmber.copy(alpha = 0.035f)
                    var x = 0f
                    while (x < size.width) {
                        drawLine(
                            color = gridColor,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 1f
                        )
                        x += gridSpacing
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                        y += gridSpacing
                    }
                }
        ) {
            Crossfade(
                targetState = activeTab,
                animationSpec = tween(durationMillis = 250),
                label = "MainTabs"
            ) { tab ->
                when (tab) {
                    0 -> ArsenalScreen(viewModel)
                    1 -> CompareScreen(viewModel)
                    2 -> LoadoutBuilderScreen(viewModel)
                    3 -> GameplayScreen()
                    4 -> EsportsHubScreen(viewModel)
                }
            }

            // Beautiful weapon details sliding up sheet overlay if a weapon is selected in Arsenal
            selectedWeapon?.let { weapon ->
                WeaponDetailOverlay(
                    weapon = weapon,
                    viewModel = viewModel,
                    onDismiss = { viewModel.selectedWeapon.value = null }
                )
            }
        }
    }
}

// =================== TAB 0: ARSENAL SCREEN ===================

@Composable
fun ArsenalScreen(viewModel: WeaponViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCat by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val weaponsList by viewModel.filteredWeapons.collectAsStateWithLifecycle()
    val favorites by viewModel.favoriteWeaponIds.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 10.dp)
                .border(
                    BorderStroke(1.dp, Brush.linearGradient(
                        colors = listOf(TacticalAmber.copy(0.35f), Color.Transparent)
                    )),
                    RoundedCornerShape(12.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(0.45f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "RadarBeacon")
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "PulseAlpha"
                    )
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00E676).copy(alpha = pulseAlpha))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SECURE LINK ESTABLISHED // RECON ON",
                            color = Color(0xFF00E676),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                    
                    Text(
                        text = "V3.5 ENGINE",
                        color = TacticalAmber,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "BGMI WEAPONS",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = TacticalAmber
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Lobby Stats & Tactical Analysis",
                            color = Color.LightGray.copy(0.85f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    val infiniteTransitionNeon = rememberInfiniteTransition(label = "CreatorNeon")
                    val neonGlowRadius by infiniteTransitionNeon.animateFloat(
                        initialValue = 6f,
                        targetValue = 18f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "NeonGlowRadius"
                    )
                    val neonOuterAlpha by infiniteTransitionNeon.animateFloat(
                        initialValue = 0.25f,
                        targetValue = 0.85f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "NeonOuterAlpha"
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TacticalAmber.copy(0.04f))
                            .border(1.dp, TacticalAmber.copy(alpha = neonOuterAlpha), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "CREATOR",
                                color = TacticalAmber.copy(alpha = 0.7f),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                "Sagar Golui",
                                color = Color(0xFFFFF176), // Bright neon golden yellow
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                style = androidx.compose.ui.text.TextStyle(
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        color = TacticalAmber,
                                        offset = androidx.compose.ui.geometry.Offset(0f, 0f),
                                        blurRadius = neonGlowRadius
                                    )
                                )
                            )
                        }
                    }
                }
                
                HorizontalDivider(
                    color = BorderSlate.copy(0.4f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📁 ", fontSize = 11.sp)
                            Text(
                                "25 ARCHIVES INDEXED",
                                color = TextSubdued,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⭐ ", fontSize = 11.sp)
                            Text(
                                "${favorites.size} BOOKMARKED",
                                color = if (favorites.isNotEmpty()) TacticalAmber else TextSubdued,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    
                    Text(
                        text = "SECURE LEVEL // 01",
                        color = Color.Gray,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Search text field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("arsenal_search_bar"),
            placeholder = { Text("Search gun name or ammo (e.g. 7.62mm)", color = Color.Gray, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color.LightGray)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface.copy(0.7f),
                focusedBorderColor = TacticalAmber,
                unfocusedBorderColor = BorderSlate,
                focusedTextColor = WhitePure,
                unfocusedTextColor = WhitePure
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() })
        )

        // Weapon Categories Horizontal Bar
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .testTag("weapon_category_filter_bar"),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
        ) {
            items(WeaponCategory.values()) { category ->
                val isSelected = selectedCat == category
                val emoji = when (category) {
                    WeaponCategory.ALL -> "⚔️"
                    WeaponCategory.AR -> "🔫"
                    WeaponCategory.SNIPER -> "🎯"
                    WeaponCategory.DMR -> "⚡"
                    WeaponCategory.SMG -> "💨"
                    WeaponCategory.SHOTGUN -> "💥"
                    WeaponCategory.LMG -> "🌪️"
                }
                
                val count = if (category == WeaponCategory.ALL) {
                    WeaponData.weapons.size
                } else {
                    WeaponData.weapons.count { it.category == category }
                }
                val countStr = if (count < 10) "0$count" else "$count"

                val infiniteCategoryNeon = rememberInfiniteTransition(label = "CategoryGlow")
                val categoryPulseAlpha by infiniteCategoryNeon.animateFloat(
                    initialValue = 0.5f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1500, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "CategoryPulse"
                )

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) TacticalAmber.copy(0.12f) else DarkSurface.copy(0.70f)
                        )
                        .border(
                            1.dp,
                            if (isSelected) TacticalAmber.copy(alpha = categoryPulseAlpha) else BorderSlate.copy(0.6f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { viewModel.selectedCategory.value = category }
                        .padding(horizontal = 12.dp)
                        .testTag("cat_chip_${category.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Emoji Badge
                        Text(
                            text = emoji,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                        
                        Column(
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = category.displayName.uppercase(),
                                color = if (isSelected) Color.White else TextSubdued,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                            
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .width(18.dp)
                                        .height(2.dp)
                                        .background(TacticalAmber, RoundedCornerShape(1.dp))
                                )
                            }
                        }

                        // Count Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSelected) TacticalAmber else SquadCamo)
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = countStr,
                                color = if (isSelected) DeepSlateBlack else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Main weapons dynamic list representation
        if (weaponsList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Empty",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No weapons found matching \"$searchQuery\"",
                        color = Color.LightGray,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Try filtering by a different caliber or category.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("arsenal_weapons_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(weaponsList, key = { it.id }) { weapon ->
                    val isFav = favorites.contains(weapon.id)
                    WeaponRowItem(
                        weapon = weapon,
                        isFavorite = isFav,
                        onWeaponClick = { viewModel.selectedWeapon.value = weapon },
                        onFavClick = { viewModel.toggleFavorite(weapon.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun WeaponRowItem(
    weapon: Weapon,
    isFavorite: Boolean,
    onWeaponClick: () -> Unit,
    onFavClick: () -> Unit
) {
    val ammoColor = when (weapon.ammoType) {
        "5.56mm" -> Color(0xFF4CAF50)
        "7.62mm" -> Color(0xFFFF5722)
        "9mm" -> Color(0xFF78909C)
        ".300 Magnum" -> Color(0xFFFFEB3B)
        "12 Gauge" -> Color(0xFF009688)
        ".45 ACP" -> Color(0xFF8D6E63)
        "5.7mm" -> Color(0xFFE040FB)
        ".50 BMG" -> Color(0xFFFF1744)
        else -> TacticalAmber
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onWeaponClick)
            .border(
                1.dp,
                if (weapon.isAirdrop) TacticalAmber.copy(0.5f) else BorderSlate.copy(0.7f),
                RoundedCornerShape(12.dp)
            )
            .testTag("weapon_item_${weapon.id}"),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)
        ) {
            // Futuristic color indicator stripe
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(5.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ammoColor,
                                ammoColor.copy(alpha = 0.2f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Weapon short identifier badge
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LightSurface),
                    contentAlignment = Alignment.Center
                ) {
                Text(
                    text = weapon.name.take(3).uppercase(),
                    color = TacticalAmber,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Weapon core info summary
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = weapon.name,
                        fontWeight = FontWeight.Bold,
                        color = WhitePure,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Ammo pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ammoColor.copy(0.12f))
                            .border(1.dp, ammoColor.copy(0.4f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = weapon.ammoType,
                            color = ammoColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }

                    Text(
                        text = weapon.category.displayName,
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                }
            }

            // Stat mini bars (Damage, Recoil representation)
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = "DMG: ${weapon.damage}",
                        color = HighLevelGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(0.12f))
                    ) {
                        val ratio = (weapon.damage.toFloat() / 100f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(ratio)
                                .background(HighLevelGold)
                        )
                    }
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "REC: ${weapon.recoil}",
                        color = Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(0.12f))
                    ) {
                        val ratio = (weapon.recoil.toFloat() / 100f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(ratio)
                                .background(if (weapon.recoil > 50) CombatRed else CombatGreen)
                        )
                    }
                }
            }

            // Bookmark Action
            IconButton(
                onClick = onFavClick,
                modifier = Modifier.testTag("fav_button_${weapon.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) TacticalAmber else Color.Gray
                )
            }
        }
    }
}
}

// =================== TAB 1: COMPARE SCREEN ===================

@Composable
fun CompareScreen(viewModel: WeaponViewModel) {
    val compareA by viewModel.compareWeaponA.collectAsStateWithLifecycle()
    val compareB by viewModel.compareWeaponB.collectAsStateWithLifecycle()
    
    var selectingForSide by remember { mutableStateOf<String?>(null) } // "A" or "B" or null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "WEAPON COMPARISON",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace
            ),
            color = TacticalAmber,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Selectors Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Weapon A Selector Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .border(
                        2.dp,
                        if (compareA != null) TacticalAmber else BorderSlate,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { selectingForSide = "A" }
                    .padding(16.dp)
                    .testTag("compare_select_a"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Select Weapon A",
                        tint = if (compareA != null) TacticalAmber else Color.Gray,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = compareA?.name ?: "Select Weapon A",
                        fontWeight = FontWeight.Bold,
                        color = if (compareA != null) WhitePure else Color.LightGray,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (compareA != null) {
                        Text(
                            text = compareA!!.category.displayName,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Weapon B Selector Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface)
                    .border(
                        2.dp,
                        if (compareB != null) HighLevelGold else BorderSlate,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { selectingForSide = "B" }
                    .padding(16.dp)
                    .testTag("compare_select_b"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Select Weapon B",
                        tint = if (compareB != null) HighLevelGold else Color.Gray,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = compareB?.name ?: "Select Weapon B",
                        fontWeight = FontWeight.Bold,
                        color = if (compareB != null) WhitePure else Color.LightGray,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (compareB != null) {
                        Text(
                            text = compareB!!.category.displayName,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Stats Comparison Panel
        if (compareA == null || compareB == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurface.copy(0.4f))
                    .border(1.dp, BorderSlate, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Comparison", tint = Color.Gray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Dual Comparative Roster",
                        fontWeight = FontWeight.Bold,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select two weapons in the triggers above to map and compare live stats side-by-side.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("comparison_details_content"),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    ComparisonHeader(compareA!!, compareB!!)
                }

                item {
                    CompareBarRow(
                        title = "Base Bullet Damage",
                        valA = compareA!!.damage.toDouble(),
                        valB = compareB!!.damage.toDouble(),
                        maxVal = 120.0,
                        unit = " HP",
                        nameA = compareA!!.name,
                        nameB = compareB!!.name
                    )
                }

                item {
                    CompareBarRow(
                        title = "Burst Damage Per Second (DPS)",
                        valA = compareA!!.dps.toDouble(),
                        valB = compareB!!.dps.toDouble(),
                        maxVal = 700.0,
                        unit = " DPS",
                        nameA = compareA!!.name,
                        nameB = compareB!!.name
                    )
                }

                item {
                    CompareBarRow(
                        title = "Weapon Effective Range",
                        valA = compareA!!.range.toDouble(),
                        valB = compareB!!.range.toDouble(),
                        maxVal = 100.0,
                        unit = "/100",
                        nameA = compareA!!.name,
                        nameB = compareB!!.name
                    )
                }

                item {
                    CompareBarRow(
                        title = "Bullet Travel Speed (Velocity)",
                        valA = compareA!!.bulletSpeed.toDouble(),
                        valB = compareB!!.bulletSpeed.toDouble(),
                        maxVal = 1000.0,
                        unit = " m/s",
                        nameA = compareA!!.name,
                        nameB = compareB!!.name
                    )
                }

                item {
                    CompareBarRow(
                        title = "Cycle Shooting Interval (Delay)",
                        valA = compareA!!.fireRate,
                        valB = compareB!!.fireRate,
                        maxVal = 2.0,
                        unit = "s",
                        nameA = compareA!!.name,
                        nameB = compareB!!.name,
                        isLowerBetter = true
                    )
                }

                item {
                    CompareBarRow(
                        title = "Vertical Recoil Kick",
                        valA = compareA!!.recoil.toDouble(),
                        valB = compareB!!.recoil.toDouble(),
                        maxVal = 100.0,
                        unit = "/100",
                        nameA = compareA!!.name,
                        nameB = compareB!!.name,
                        isLowerBetter = true
                    )
                }

                item {
                    CompareBarRow(
                        title = "Extended Mag Capacity",
                        valA = compareA!!.extendedCapacity.toDouble(),
                        valB = compareB!!.extendedCapacity.toDouble(),
                        maxVal = 150.0,
                        unit = " rds",
                        nameA = compareA!!.name,
                        nameB = compareB!!.name
                    )
                }
                
                item {
                    AttachmentSlotComparisonCard(compareA!!, compareB!!)
                }
            }
        }
    }

    // Weapon picker dialog overlay
    selectingForSide?.let { side ->
        WeaponPickerDialog(
            title = "Assign Weapon to Side $side",
            onDismiss = { selectingForSide = null },
            onWeaponSelected = { weapon ->
                if (side == "A") viewModel.compareWeaponA.value = weapon
                else viewModel.compareWeaponB.value = weapon
                selectingForSide = null
            }
        )
    }
}

@Composable
fun ComparisonHeader(weaponA: Weapon, weaponB: Weapon) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                "MATCH MATCHUP",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TacticalAmber,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(weaponA.name, fontWeight = FontWeight.Bold, color = TacticalAmber, fontSize = 20.sp)
                    Text(weaponA.ammoType, color = Color.LightGray, fontSize = 12.sp)
                }
                Text("VS", fontWeight = FontWeight.Black, color = Color.Gray, fontSize = 16.sp, fontFamily = FontFamily.Monospace)
                Column(horizontalAlignment = Alignment.End) {
                    Text(weaponB.name, fontWeight = FontWeight.Bold, color = HighLevelGold, fontSize = 20.sp)
                    Text(weaponB.ammoType, color = Color.LightGray, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun CompareBarRow(
    title: String,
    valA: Double,
    valB: Double,
    maxVal: Double,
    unit: String,
    nameA: String,
    nameB: String,
    isLowerBetter: Boolean = false
) {
    val isWinA = if (isLowerBetter) valA < valB else valA > valB
    val isWinB = if (isLowerBetter) valB < valA else valB > valA
    val isTie = valA == valB

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(DarkSurface)
            .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(text = title.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.Gray, fontFamily = FontFamily.Monospace)
        Spacer(modifier = Modifier.height(8.dp))

        // Weapon A Stats Visualizer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$nameA  ",
                color = Color.LightGray,
                fontSize = 11.sp,
                modifier = Modifier.width(60.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(LightSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth((valA / maxVal).coerceIn(0.01, 1.0).toFloat())
                        .background(
                            if (isTie) TacticalAmber.copy(0.7f)
                            else if (isWinA) CombatGreen else CombatRed.copy(0.6f)
                        )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "${"%.3g".format(valA)}$unit",
                color = if (isWinA) CombatGreen else Color.LightGray,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.width(65.dp),
                textAlign = TextAlign.End
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Weapon B Stats Visualizer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$nameB  ",
                color = Color.LightGray,
                fontSize = 11.sp,
                modifier = Modifier.width(60.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(LightSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth((valB / maxVal).coerceIn(0.01, 1.0).toFloat())
                        .background(
                            if (isTie) HighLevelGold.copy(0.7f)
                            else if (isWinB) CombatGreen else CombatRed.copy(0.6f)
                        )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "${"%.3g".format(valB)}$unit",
                color = if (isWinB) CombatGreen else Color.LightGray,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.width(65.dp),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
fun AttachmentSlotComparisonCard(weaponA: Weapon, weaponB: Weapon) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderSlate, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                "ATTACHMENTS COMPATIBILITY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TacticalAmber,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val slots = listOf("Muzzle", "Foregrip", "Magazine", "Stock", "Scope")
            slots.forEach { slot ->
                val hasA = when(slot) {
                    "Muzzle" -> weaponA.muzzles.isNotEmpty()
                    "Foregrip" -> weaponA.foregrips.isNotEmpty()
                    "Magazine" -> weaponA.magazines.isNotEmpty()
                    "Stock" -> weaponA.stocks.isNotEmpty()
                    else -> weaponA.scopes.isNotEmpty()
                }
                val hasB = when(slot) {
                    "Muzzle" -> weaponB.muzzles.isNotEmpty()
                    "Foregrip" -> weaponB.foregrips.isNotEmpty()
                    "Magazine" -> weaponB.magazines.isNotEmpty()
                    "Stock" -> weaponB.stocks.isNotEmpty()
                    else -> weaponB.scopes.isNotEmpty()
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (hasA) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = slot,
                        tint = if (hasA) CombatGreen else CombatRed,
                        modifier = Modifier.size(16.dp)
                    )
                    
                    Text(slot, fontWeight = FontWeight.Bold, color = Color.LightGray, fontSize = 12.sp)

                    Icon(
                        imageVector = if (hasB) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = slot,
                        tint = if (hasB) CombatGreen else CombatRed,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// =================== TAB 2: TACTICAL LOADOUT BUILDER SCREEN ===================

@Composable
fun LoadoutBuilderScreen(viewModel: WeaponViewModel) {
    val primary by viewModel.loadoutPrimary.collectAsStateWithLifecycle()
    val secondary by viewModel.loadoutSecondary.collectAsStateWithLifecycle()
    val note by viewModel.loadoutNote.collectAsStateWithLifecycle()
    val listSaved by viewModel.savedLoadouts.collectAsStateWithLifecycle()
    val isEvaluating by viewModel.isEvaluatingLoadout.collectAsStateWithLifecycle()
    val evalResponse by viewModel.loadoutEvaluation.collectAsStateWithLifecycle()

    var activeDialogSide by remember { mutableStateOf<String?>(null) } // "P" (Primary) or "S" (Secondary)
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveNameInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "TACTICAL LOADOUT BUILDER",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace
            ),
            color = TacticalAmber,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Combine weapons, save setups locally and ask Gemini AI for team optimization tips.",
            color = Color.LightGray,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("loadouts_builder_content"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Weapon Selection Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Primary loadout slot
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderSlate, RoundedCornerShape(12.dp))
                            .clickable { activeDialogSide = "P" }
                            .testTag("loadout_primary_slot"),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("PRIMARY", fontSize = 10.sp, color = TacticalAmber, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.height(8.dp))
                            Icon(Icons.Default.Build, contentDescription = "Primary weapon", tint = Color.LightGray, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                primary?.name ?: "Tap to Equip",
                                fontWeight = FontWeight.Bold,
                                color = if (primary != null) WhitePure else Color.Gray,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Secondary loadout slot
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderSlate, RoundedCornerShape(12.dp))
                            .clickable { activeDialogSide = "S" }
                            .testTag("loadout_secondary_slot"),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("SECONDARY", fontSize = 10.sp, color = HighLevelGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.height(8.dp))
                            Icon(Icons.Default.Build, contentDescription = "Secondary weapon", tint = Color.LightGray, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                secondary?.name ?: "Tap to Equip",
                                fontWeight = FontWeight.Bold,
                                color = if (secondary != null) WhitePure else Color.Gray,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Tactical Note Input
            item {
                OutlinedTextField(
                    value = note,
                    onValueChange = { viewModel.loadoutNote.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("loadout_note_input"),
                    label = { Text("Operational Combat Note") },
                    placeholder = { Text("E.g: Aggressive Erangel squad rushes, or slow dynamic Miramar rotations", color = Color.Gray, fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface.copy(0.5f),
                        focusedBorderColor = TacticalAmber,
                        unfocusedBorderColor = BorderSlate,
                        focusedTextColor = WhitePure,
                        unfocusedTextColor = WhitePure
                    ),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
            }

            // Command Box with actions "Evaluate with AI" & "Save Setup"
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.evaluateCurrentBuilderLoadout() },
                        enabled = primary != null && secondary != null && !isEvaluating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TacticalAmber,
                            disabledContainerColor = Color.DarkGray
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("btn_loadout_evaluate"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isEvaluating) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = DeepSlateBlack)
                        } else {
                            Icon(Icons.Default.Star, contentDescription = "AI")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("EVALUATE WITH AI", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DeepSlateBlack)
                        }
                    }

                    Button(
                        onClick = { showSaveDialog = true },
                        enabled = primary != null && secondary != null,
                        colors = ButtonDefaults.buttonColors(containerColor = SquadCamo, disabledContainerColor = Color.DarkGray),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_loadout_save"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Save")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SAVE LOADOUT", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = WhitePure)
                    }
                }
            }

            // AI Tactical output panel if evaluated
            evalResponse?.let { report ->
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, TacticalAmber.copy(0.4f), RoundedCornerShape(8.dp))
                            .testTag("ai_loadout_result_card"),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(0.85f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "Gemini", tint = TacticalAmber, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "GEMINI TAC-ANALYSIS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TacticalAmber,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = report,
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Saved rosters list header
            item {
                HorizontalDivider(color = BorderSlate, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    "SAVED WEAPON ROSTERS",
                    fontWeight = FontWeight.Black,
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            if (listSaved.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No saved loadout rosters yet.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            } else {
                items(listSaved) { squadRoster ->
                    val weaponAPreset = WeaponData.weapons.find { it.id == squadRoster.primaryWeaponId }
                    val weaponBPreset = WeaponData.weapons.find { it.id == squadRoster.secondaryWeaponId }
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
                            .testTag("saved_loadout_card_${squadRoster.id}"),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    squadRoster.name.uppercase(),
                                    fontWeight = FontWeight.Black,
                                    color = TacticalAmber,
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "${weaponAPreset?.name ?: "Unknown"}  +  ${weaponBPreset?.name ?: "Unknown"}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                if (squadRoster.tacticalNote.isNotEmpty()) {
                                    Text(
                                        "Note: ${squadRoster.tacticalNote}",
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Load Action
                                Button(
                                    onClick = {
                                        viewModel.loadoutPrimary.value = weaponAPreset
                                        viewModel.loadoutSecondary.value = weaponBPreset
                                        viewModel.loadoutNote.value = squadRoster.tacticalNote
                                        viewModel.loadoutEvaluation.value = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BorderSlate),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text("Equip", fontSize = 11.sp, color = WhitePure)
                                }
                                
                                // Delete Action
                                IconButton(
                                    onClick = { viewModel.deleteLoadout(squadRoster.id) },
                                    modifier = Modifier.testTag("delete_loadout_${squadRoster.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Loadout", tint = CombatRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Selector Dialog
    activeDialogSide?.let { side ->
        WeaponPickerDialog(
            title = if (side == "P") "Equip Primary Weapon" else "Equip Secondary Weapon",
            onDismiss = { activeDialogSide = null },
            onWeaponSelected = { selected ->
                if (side == "P") viewModel.loadoutPrimary.value = selected
                else viewModel.loadoutSecondary.value = selected
                activeDialogSide = null
            }
        )
    }

    // Save Setup Name Prompt Dialog
    if (showSaveDialog) {
        Dialog(onDismissRequest = { showSaveDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "SAVE OPERATIONAL ROSTER",
                        fontWeight = FontWeight.Black,
                        color = TacticalAmber,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = saveNameInput,
                        onValueChange = { saveNameInput = it },
                        placeholder = { Text("E.g., Close-Range Rush, Erangel Hold") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = WhitePure,
                            unfocusedTextColor = WhitePure,
                            focusedBorderColor = TacticalAmber,
                            unfocusedBorderColor = BorderSlate
                        ),
                        singleLine = true,
                        modifier = Modifier.testTag("save_loadout_name_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showSaveDialog = false }) {
                            Text("CANCEL", color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = {
                                if (saveNameInput.isNotEmpty()) {
                                    viewModel.saveCustomLoadout(saveNameInput)
                                    saveNameInput = ""
                                    showSaveDialog = false
                                }
                            },
                            enabled = saveNameInput.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber, disabledContainerColor = Color.DarkGray)
                        ) {
                            Text("SAVE", color = DeepSlateBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// =================== DIALOG: WEAPON PICKER DIALOG ===================

@Composable
fun WeaponPickerDialog(
    title: String,
    onDismiss: () -> Unit,
    onWeaponSelected: (Weapon) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderSlate),
            colors = CardDefaults.cardColors(containerColor = DeepSlateBlack)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title.uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = TacticalAmber,
                        fontFamily = FontFamily.Monospace
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("dialog_weapon_list")
                ) {
                    items(WeaponData.weapons) { weapon ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkSurface)
                                .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
                                .clickable { onWeaponSelected(weapon) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    weapon.name,
                                    fontWeight = FontWeight.Bold,
                                    color = WhitePure,
                                    fontSize = 15.sp
                                )
                                Text(
                                    weapon.category.displayName,
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(LightSurface)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    weapon.ammoType,
                                    color = TacticalAmber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =================== OVERLAY DETAIL PANE ===================

@Composable
fun WeaponDetailOverlay(
    weapon: Weapon,
    viewModel: WeaponViewModel,
    onDismiss: () -> Unit
) {
    var detailTabState by remember { mutableStateOf(0) } // 0: Base Stats, 1: Mod Slots, 2: AI Advisor
    val adviceStates by viewModel.tacticalAdviceMap.collectAsStateWithLifecycle()

    // Slide up bottom sheet effect modeled with full custom popup back drop card
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(0.7f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .clickable(enabled = false, onClick = {}) // inhibit click bubbling
                .testTag("weapon_detail_sheet_overlay"),
            colors = CardDefaults.cardColors(containerColor = DeepSlateBlack),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Drag handle element
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.DarkGray)
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 14.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Detail Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                weapon.name,
                                fontWeight = FontWeight.Black,
                                color = TacticalAmber,
                                fontSize = 24.sp
                            )
                            if (weapon.isAirdrop) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFD32F2F))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("AIRDROP", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = weapon.category.displayName,
                            color = Color.LightGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("detail_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                // Short Weapon Description text
                Text(
                    text = weapon.description,
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                // Sub tabs: Stats vs Mod Slots vs AI Advice vs History
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurface)
                ) {
                    val detailTabsLabels = listOf("STATS", "MODS", "AI ADVICE", "HISTORY")
                    detailTabsLabels.forEachIndexed { idx, label ->
                        val active = detailTabState == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) TacticalAmber else Color.Transparent)
                                .clickable {
                                    detailTabState = idx
                                    if (idx == 2) {
                                        viewModel.fetchAdviceForWeapon(weapon)
                                    }
                                }
                                .padding(vertical = 10.dp)
                                .testTag("detail_subtab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                color = if (active) DeepSlateBlack else Color.LightGray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Detail tabs content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (detailTabState) {
                        0 -> DetailBaseStatsTab(weapon)
                        1 -> DetailAttachmentsTab(weapon)
                        2 -> DetailAIAdvisorTab(weapon, adviceStates[weapon.id])
                        3 -> DetailHistoryTab(weapon)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailBaseStatsTab(weapon: Weapon) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            StatBarItem("Bullet Damage", weapon.damage.toDouble(), 120.0, " HP")
        }
        item {
            StatBarItem("Cyclic Firing Velocity (DPS)", weapon.dps.toDouble(), 700.0, " DPS")
        }
        item {
            StatBarItem("Effective Range", weapon.range.toDouble(), 100.0, "/100")
        }
        item {
            StatBarItem("Vertical/Horizontal Recoil", weapon.recoil.toDouble(), 100.0, "/100", isLowerBetter = true)
        }
        item {
            StatBarItem("Bullet Muzzle Speed", weapon.bulletSpeed.toDouble(), 1000.0, " m/s")
        }
        item {
            StatBarItem("Extended Magazine Capacity", weapon.extendedCapacity.toDouble(), 150.0, " rounds")
        }

        // Section: Head and Body Ballistics Damage Statistics
        item {
            FuturisticDamageStatsCard(weapon)
        }
        
        // Pros / Cons lists
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Pros column
                Column(modifier = Modifier.weight(1f)) {
                    Text("PROS", color = CombatGreen, fontWeight = FontWeight.Black, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(6.dp))
                    weapon.pros.forEach { pro ->
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(Icons.Default.Check, contentDescription = "Pro", tint = CombatGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(pro, color = Color.LightGray, fontSize = 11.sp)
                        }
                    }
                }

                // Cons column
                Column(modifier = Modifier.weight(1f)) {
                    Text("CONS", color = CombatRed, fontWeight = FontWeight.Black, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(6.dp))
                    weapon.cons.forEach { con ->
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Con", tint = CombatRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(con, color = Color.LightGray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FuturisticDamageStatsCard(weapon: Weapon) {
    val stats = weapon.getDamageStats()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(1.dp, Color(0xFFD0BCFF).copy(0.4f), RoundedCornerShape(12.dp))
            .testTag("futuristic_damage_stats_card"),
        colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Futuristic Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(TacticalAmber)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TACTICAL DAMAGE SIMULATOR",
                        color = TacticalAmber,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Text(
                    text = "SYS_LIVE_VER_1.43",
                    color = TacticalAmber.copy(0.6f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp
                )
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            // Section 1: HEAD DAMAGE HUD
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💀 HEAD DAMAGE HUD", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .background(TacticalAmber.copy(0.12f))
                            .border(1.dp, TacticalAmber.copy(0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("MULTIPLIER: x${stats.headshotMultiplier}", color = TacticalAmber, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DamageLevelItem(levelLabel = "LVL 0", subLabel = "RAW", dmg = stats.headLvl0, isHead = true, modifier = Modifier.weight(1f))
                    DamageLevelItem(levelLabel = "LVL 1", subLabel = "COMM", dmg = stats.headLvl1, isHead = true, modifier = Modifier.weight(1f))
                    DamageLevelItem(levelLabel = "LVL 2", subLabel = "MIL", dmg = stats.headLvl2, isHead = true, modifier = Modifier.weight(1f))
                    DamageLevelItem(levelLabel = "LVL 3", subLabel = "SPEC", dmg = stats.headLvl3, isHead = true, modifier = Modifier.weight(1f))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Thin cybernetic dashed divider line or continuous high tech line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFF49454F).copy(alpha = 0.5f))
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Section 2: BODY/VEST DAMAGE HUD
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🛡️ BODY VEST DAMAGE HUD", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .background(TacticalAmber.copy(0.12f))
                            .border(1.dp, TacticalAmber.copy(0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("MULTIPLIER: x1.00", color = TacticalAmber, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DamageLevelItem(levelLabel = "LVL 0", subLabel = "RAW", dmg = stats.bodyLvl0, isHead = false, modifier = Modifier.weight(1f))
                    DamageLevelItem(levelLabel = "LVL 1", subLabel = "POLICE", dmg = stats.bodyLvl1, isHead = false, modifier = Modifier.weight(1f))
                    DamageLevelItem(levelLabel = "LVL 2", subLabel = "MIL", dmg = stats.bodyLvl2, isHead = false, modifier = Modifier.weight(1f))
                    DamageLevelItem(levelLabel = "LVL 3", subLabel = "SPEC", dmg = stats.bodyLvl3, isHead = false, modifier = Modifier.weight(1f))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // CRITICAL HUD STATUS REPORT (DYNAMIC SUMMARY)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(SquadCamo.copy(0.2f))
                    .border(1.dp, SquadCamo.copy(0.4f), RoundedCornerShape(6.dp))
                    .padding(8.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF43A047))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BALLISTIC IMPACT REPORT",
                            color = HighLevelGold,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    val headOneShot = stats.headLvl3 >= 100
                    val bodyShotsToKillLvl2 = kotlin.math.ceil(100.0 / stats.bodyLvl2.toDouble()).toInt()
                    val headShotsToKillLvl2 = kotlin.math.ceil(100.0 / stats.headLvl2.toDouble()).toInt()

                    val reportMessage = if (weapon.category == WeaponCategory.SNIPER) {
                        if (headOneShot) {
                            "⚡ LETHAL SIGNATURE: One-shot headshot capacity even against Level 3 military helmets! Extremely destructive high-altitude target executioner."
                        } else {
                            "⚡ HEAVY DAMAGE: One-shot headshot up to Level 2 tactical helmet. Level 3 military military helmet requires ${kotlin.math.ceil(100.0 / stats.headLvl3.toDouble()).toInt()} hits."
                        }
                    } else {
                        "⚡ COMBAT EFFECTIVENESS: Requires $headShotsToKillLvl2 direct headshots or $bodyShotsToKillLvl2 body shots to eliminate a full-health opponent wearing standard Level 2 military armor."
                    }
                    
                    Text(
                        text = reportMessage,
                        color = WhitePure.copy(0.9f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DamageLevelItem(
    levelLabel: String,
    subLabel: String,
    dmg: Int,
    isHead: Boolean,
    modifier: Modifier = Modifier
) {
    val progressColor = if (isHead) Color(0xFFE53935) else Color(0xFF0288D1)
    val bkColor = if (isHead) Color(0xFFE53935).copy(0.08f) else Color(0xFF0288D1).copy(0.08f)
    val borderColor = if (isHead) Color(0xFFE53935).copy(0.25f) else Color(0xFF0288D1).copy(0.25f)

    // Calculate dynamic shots to kill
    val shotsToKill = if (dmg > 0) kotlin.math.ceil(100.0 / dmg.toDouble()).toInt() else 99
    
    Card(
        modifier = modifier
            .border(1.dp, borderColor, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = levelLabel,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = subLabel,
                color = TextSubdued,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            
            // Damage Box with status colored background
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(bkColor)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$dmg HP",
                    color = progressColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // Shots indicator
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .background(LightSurface)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$shotsToKill SHOT${if (shotsToKill > 1) "S" else ""}",
                    color = Color.LightGray,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun StatBarItem(
    label: String,
    value: Double,
    maxVal: Double,
    unitName: String,
    isLowerBetter: Boolean = false
) {
    val fillPercent = (value / maxVal).coerceIn(0.01, 1.0).toFloat()
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(
                "${value.toInt()}$unitName",
                color = if (isLowerBetter) HighLevelGold else TacticalAmber,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(LightSurface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fillPercent)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(TacticalAmber, HighLevelGold)
                        )
                    )
            )
        }
    }
}

@Composable
fun DetailAttachmentsTab(weapon: Weapon) {
    val recommended = weapon.getBestAttachments()

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Best recommended loadout combo
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("best_attachments_section"),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, BorderSlate),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Best Setup",
                                tint = TacticalAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "PRO RECOMMENDATION",
                                color = TacticalAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                        }
                        
                        // Badge indicating visual status
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SquadCamo)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "META COMBO",
                                color = HighLevelGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = recommended.setupName,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = recommended.reason,
                        color = TextSubdued,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Solid dark divider line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BorderSlate.copy(alpha = 0.5f))
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // List of recommended attachments
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        recommended.attachments.forEach { (slot, choice) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = slot.uppercase() + ":",
                                    color = TacticalAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.width(90.dp).padding(top = 1.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = choice,
                                    color = WhitePure,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section header for standard compatibility list
        item {
            Text(
                text = "COMPATIBLE SLOTS",
                color = WhitePure,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
            )
        }

        val groups = listOf(
            Triple("MUZZLES", weapon.muzzles, Icons.Default.Build),
            Triple("FOREGRIPS", weapon.foregrips, Icons.Default.Star),
            Triple("MAGAZINES", weapon.magazines, Icons.Default.List),
            Triple("STOCKS", weapon.stocks, Icons.Default.Home),
            Triple("SCOPES", weapon.scopes, Icons.Default.Search)
        )

        items(groups) { (title, list, icon) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = title, tint = TacticalAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            title,
                            color = TacticalAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (list.isEmpty()) {
                        Text("No compatible slots available for this weapon.", color = Color.Gray, fontSize = 11.sp)
                    } else {
                        // Chips list of compatible models
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            list.forEach { attachment ->
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(LightSurface)
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(attachment, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Minimal FlowRow implementation for attachments as standard FlowRow is part of experimental layout features
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = horizontalArrangement
        ) {
            // Simply use wrap-like Row configuration or simple LazyRow to wrap
            // Let's lay them horizontally scoped
            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = horizontalArrangement
                ) {
                    androidx.compose.foundation.layout.FlowRow(
                        maxItemsInEachRow = 3,
                        horizontalArrangement = horizontalArrangement,
                        verticalArrangement = Arrangement.Center
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun DetailAIAdvisorTab(weapon: Weapon, state: AdviceState?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_advisor_tab_content")
    ) {
        when (state) {
            is AdviceState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = TacticalAmber)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Decoding optimal pro gameplay tactics...", color = Color.LightGray, fontSize = 13.sp)
                    }
                }
            }
            is AdviceState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("ai_advisor_success_text")
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(0.7f)),
                            border = BorderStroke(1.dp, TacticalAmber.copy(0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Info, contentDescription = "Active Advice", tint = TacticalAmber, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "COACH RECOMMENDATION REPORT",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = TacticalAmber,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = state.text,
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
            is AdviceState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = CombatRed, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Analysis Interrupted", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(state.message, color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Ready for live analysis.", color = Color.Gray)
                }
            }
        }
    }
}

// =================== TAB 4: HISTORY SCREEN ===================

@Composable
fun DetailHistoryTab(weapon: Weapon) {
    val history = weapon.getHistory()
    
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Holographic Info HUD Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TacticalAmber.copy(0.35f), RoundedCornerShape(12.dp))
                    .testTag("weapon_history_info_card"),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Futuristic Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(TacticalAmber)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "REAL-WORLD IDENTIFICATION PROTOCOL",
                                color = TacticalAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                        }
                        // Badge indicating visual status
                        Text(
                            "STATUS: ARCHIVED",
                            color = Color(0xFFFFD54F),
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Grid of key historical specifications
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HistoryBadgeItem(label = "ORIGIN COUNTRY", value = history.originCountry, iconString = "🌐", modifier = Modifier.weight(1f))
                            HistoryBadgeItem(label = "YEAR INVENTED", value = history.yearDesigned, iconString = "📅", modifier = Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HistoryBadgeItem(label = "CHIEF DESIGNER", value = history.designer, iconString = "✏️", modifier = Modifier.weight(1f))
                            HistoryBadgeItem(label = "MANUFACTURER", value = history.manufacturer, iconString = "🏭", modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Expanded Narrative Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSlate, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "OPERATIONAL & SERVICE HISTORY",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Vertical decorative lineage band on left
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(120.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(TacticalAmber, Color.Transparent)
                                    )
                                )
                        )
                        
                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = history.briefHistory,
                            color = Color.LightGray,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Blueprint technical fact panel
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(TacticalAmber.copy(0.06f))
                    .border(1.dp, TacticalAmber.copy(0.2f), RoundedCornerShape(8.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = "🛠️",
                        fontSize = 20.sp,
                        modifier = Modifier.padding(end = 12.dp, top = 2.dp)
                    )
                    Column {
                        Text(
                            text = "TACTICAL CHASSIS METRIC / ARTIFACT_DATA",
                            color = Color(0xFFFFD54F),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = history.blueprintFact,
                            color = Color.White.copy(0.9f),
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HistoryBadgeItem(
    label: String,
    value: String,
    iconString: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1C1E22))
            .border(1.dp, BorderSlate.copy(0.5f), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(iconString, fontSize = 12.sp)
                Text(
                    text = label,
                    color = TacticalAmber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =================== TAB 4: PLAYZONE, SURVIVAL & GAMEPLAY HUB ===================

data class PlayzonePhase(
    val phaseNumber: Int,
    val waitTime: String,
    val shrinkTime: String,
    val dps: Double,
    val severity: String,
    val tip: String
)

data class SurvivalMetric(
    val title: String,
    val costTime: String,
    val effect: String,
    val category: String // "KINETICS", "MEDS", "BOOSTS"
)

data class FunFact(
    val iconEmoji: String,
    val title: String,
    val detail: String
)

@Composable
fun GameplayScreen() {
    var subTabState by remember { mutableStateOf(0) } // 0: Playzones, 1: Survival, 2: Fun Facts

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Futuristic Title Header
        Text(
            text = "TACTICAL GAMEPLAY SPECS",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace
            ),
            color = TacticalAmber,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Comprehensive archives on Erangel zone cycles, healing durations, revive telemetry, and Easter eggs.",
            color = Color.LightGray,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Sub tabs of Gameplay Hub
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(DarkSurface)
        ) {
            val tabs = listOf("PLAYZONES", "SURVIVAL", "FUN FACTS")
            tabs.forEachIndexed { idx, label ->
                val active = subTabState == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) TacticalAmber else Color.Transparent)
                        .clickable { subTabState = idx }
                        .padding(vertical = 10.dp)
                        .testTag("gameplay_subtab_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (active) DeepSlateBlack else Color.LightGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Display current selected sub tab
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (subTabState) {
                0 -> PlayzoneCyclesTab()
                1 -> SurvivalSpecsTab()
                2 -> FunFactsTab()
            }
        }
    }
}

@Composable
fun PlayzoneCyclesTab() {
    val playzonePhases = listOf(
        PlayzonePhase(1, "5m 00s", "4m 00s", 0.6, "LOW", "Bandages or Boosters are more than sufficient to fully out-heal zone damage."),
        PlayzonePhase(2, "3m 20s", "2m 20s", 1.2, "LOW", "Easily controllable with Painkillers or Energy Drinks while rotating."),
        PlayzonePhase(3, "2m 30s", "1m 30s", 2.4, "MODERATE", "Heal with First Aid Kits before moving. Boosters will keep you stable."),
        PlayzonePhase(4, "2m 00s", "1m 00s", 4.8, "MODERATE", "Critical: Recall Towers close permanently at the end of this phase! Keep First Aid Kits ready."),
        PlayzonePhase(5, "1m 30s", "0m 40s", 7.0, "SEVERE", "Damage begins to melt rapidly. Moving on vehicles is highly recommended to traverse playzones safely."),
        PlayzonePhase(6, "1m 00s", "0m 30s", 11.0, "SEVERE", "First Aid Kit animation takes 6s, healing up to 75%. You must apply immediately upon stopping."),
        PlayzonePhase(7, "0m 45s", "0m 30s", 14.0, "FATAL", "Exceedingly dangerous; three ticks will negate standard bandages. Use Medkit for a 100% instant recover."),
        PlayzonePhase(8, "0m 30s", "0m 30s", 22.0, "FATAL", "Virtually instantaneous death. Zero mistake tolerance outside the safe zone boundary. Pre-heal inside bounds first.")
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Summary warning card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TacticalAmber.copy(0.35f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⚠️", fontSize = 24.sp, modifier = Modifier.padding(end = 12.dp))
                    Column {
                        Text(
                            "TERMINAL BLUE ZONE SYSTEM TELEMETRY",
                            color = TacticalAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Blue zone shrinks sequentially and inflicts escalating Damage Per Second (DPS). Keep track of phase limits to avoid critical squad wipes.",
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        items(playzonePhases) { phase ->
            val severityColor = when (phase.severity) {
                "LOW" -> Color(0xFF4CAF50)
                "MODERATE" -> Color(0xFFFFEB3B)
                "SEVERE" -> Color(0xFFFF9800)
                "FATAL" -> Color(0xFFFF1744)
                else -> Color.Gray
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSlate, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Header row: Phase & Severity
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(severityColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "PHASE ${phase.phaseNumber}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(severityColor.copy(0.12f))
                                .border(1.dp, severityColor.copy(0.4f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "DPS: ${phase.dps} HP/s (${phase.severity})",
                                color = severityColor,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Timer specs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("WAIT TIME", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            Text(phase.waitTime, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("SHRINK TIME", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            Text(phase.shrinkTime, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("TOTAL CYCLE", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            // Parse cycle total text
                            val total = when (phase.phaseNumber) {
                                1 -> "9m 00s"
                                2 -> "5m 40s"
                                3 -> "4m 00s"
                                4 -> "3m 00s"
                                5 -> "2m 10s"
                                6 -> "1m 30s"
                                7 -> "1m 15s"
                                8 -> "1m 00s"
                                else -> "N/A"
                            }
                            Text(total, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tactical phase advice tip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1B1D22))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text("🛡️", fontSize = 12.sp, modifier = Modifier.padding(end = 6.dp))
                            Text(
                                text = phase.tip,
                                color = Color.LightGray,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SurvivalSpecsTab() {
    val survivalMetrics = listOf(
        SurvivalMetric("Teammate Revive Duration", "10.0s", "Revives a knocked teammate. Requires physical contact; both players are stationary.", "KINETICS"),
        SurvivalMetric("Self-Revive Kit Activation", "10.0s", "Self-revive when knocked if Emergency Self-assembly kit is present in tactical inventory.", "KINETICS"),
        SurvivalMetric("Recall Tower Integration", "6.0s", "Activates transmission recall. Dead allies respawn from the next flight roster.", "KINETICS"),
        
        SurvivalMetric("Medical Syringe (Medkit)", "8.0s", "Instantly restores 100% of maximum health points. Use for severe phase survival.", "MEDS"),
        SurvivalMetric("First Aid Dressing Kit", "6.0s", "Quickly recovers health points up to a maximum bounds threshold of 75%.", "MEDS"),
        SurvivalMetric("Field Bandages", "4.0s", "Consumes sequentially to heal 10% health up to 75% max. Slower, but agile.", "MEDS"),
        
        SurvivalMetric("Adrenaline Injector Syringe", "6.0s", "Fully fills 100% of active boost meter, providing +6.2% running velocity and health regen.", "BOOSTS"),
        SurvivalMetric("Therapeutic Painkiller", "6.0s", "Fills 60% boost meter, assisting in steady healing and sprint velocity multipliers.", "BOOSTS"),
        SurvivalMetric("Tactical Energy Drink", "4.0s", "Fast consume: increases boost meter by 40%. Extremely popular during combat runs.", "BOOSTS")
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Group 1: Kinetics (Revive & Recalls)
        item {
            SurvivalMetricGroupHeader(title = "RESPONSIVENESS, REVIVES & RECALLS", badgeString = "⚡")
        }
        items(survivalMetrics.filter { it.category == "KINETICS" }) { metric ->
            SurvivalMetricRowCard(metric, TacticalAmber)
        }

        // Group 2: Meds
        item {
            SurvivalMetricGroupHeader(title = "SURGICAL & INDISPENSABLE HEALING MEDICINE", badgeString = "❤️")
        }
        items(survivalMetrics.filter { it.category == "MEDS" }) { metric ->
            SurvivalMetricRowCard(metric, Color(0xFF4CAF50))
        }

        // Group 3: Boosts
        item {
            SurvivalMetricGroupHeader(title = "ENERGETICS, BOOSTS & VELOCITY INJECTORS", badgeString = "🧪")
        }
        items(survivalMetrics.filter { it.category == "BOOSTS" }) { metric ->
            SurvivalMetricRowCard(metric, Color(0xFFE040FB))
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SurvivalMetricGroupHeader(title: String, badgeString: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(TacticalAmber.copy(0.12f))
                .padding(6.dp)
        ) {
            Text(badgeString, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            color = TacticalAmber,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun SurvivalMetricRowCard(metric: SurvivalMetric, accentColor: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderSlate, RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = metric.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = metric.effect,
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(0.08f))
                    .border(1.dp, accentColor.copy(0.35f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = metric.costTime,
                    color = accentColor,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun FunFactsTab() {
    val facts = listOf(
        FunFact(
            "🍳", 
            "The Legendary Bulletproof Cast Iron Pan", 
            "The primary weapon-shield of Erangel. Worn on your lower hip or wielded actively in hand, the Pan represents a 100% impenetrable barrier block. It successfully ricochets any incoming caliber—including heavy AWM bullet types—with exactly 0 physical damage transmission."
        ),
        FunFact(
            "🔥", 
            "Tactical Jerrycan Incendiary Traps", 
            "Spilling gasoline from an ordinary jerrycan inside choke points (staircase doors/landings) and shooting it creates a volatile inferno zone. Campers inside are cooked with heavy damage ticks, acting as an exceptional defensive flush."
        ),
        FunFact(
            "🤿", 
            "Sub-aquatic Ballistic Decelerators", 
            "Submerging yourself deeper than 1.0 meter beneath water shields you fully against normal gun fire spray. Game ballistic drag mechanics completely slow down incoming ammunition. Watch your lung oxygen capacity meter closely, however!"
        ),
        FunFact(
            "🚁", 
            "Aerial Rotation Motor Glider Fleet", 
            "Motor Gliders grant dynamic air squad rotations over large maps. Cruising altitude protects you against average sprayers, but they digest heavy gas reservoirs and are completely vocal, notifying enemy sniper squads of your position."
        ),
        FunFact(
            "🪖", 
            "The One-Shot Level 3 Helmet Breaker", 
            "Standard high-tier helmets (Level 3 military spec) survive regular sniper shots. However, a single high-velocity bullet from the .300 Magnum AWM represents the only standard firearm capable of executing 105 headshot damage—achieving an instant knockdown."
        )
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TacticalAmber.copy(0.3f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💡", fontSize = 24.sp, modifier = Modifier.padding(end = 12.dp))
                    Column {
                        Text(
                            "EASTER EGGS, SECRETS & LOOSE TRIVIA",
                            color = TacticalAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Discover hidden battlefield physics and operational interactions that elite conquerors exploit to win active engagements.",
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        items(facts) { fact ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSlate, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = fact.iconEmoji,
                        fontSize = 24.sp,
                        modifier = Modifier.padding(end = 12.dp, top = 2.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fact.title,
                            color = TacticalAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = fact.detail,
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// =================== TAB 4: ESPORTS HUB SCREEN ===================

@Composable
fun EsportsHubScreen(viewModel: WeaponViewModel) {
    val feedState by viewModel.esportsFeedState.collectAsStateWithLifecycle()
    var selectedEsportsSubTab by remember { mutableStateOf(0) } // 0: Tournaments, 1: Pro Players, 2: Intel

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Esports Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 12.dp)
                .border(
                    BorderStroke(1.dp, Brush.linearGradient(
                        colors = listOf(TacticalAmber.copy(0.35f), Color.Transparent)
                    )),
                    RoundedCornerShape(12.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(0.45f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00E676))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE WIRE INDEXED // SATELLITE UP",
                            color = Color(0xFF00E676),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(TacticalAmber.copy(0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "HUB V1.1",
                            color = TacticalAmber,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "BGMI ESPORTS HUB",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = TacticalAmber
                        )
                        Text(
                            text = "Tournament Standings & Pro Player Telemetry",
                            color = Color.LightGray.copy(0.85f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Refresh Button with Glow/Icon
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TacticalAmber)
                            .clickable { viewModel.loadEsportsFeed() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("btn_refresh_esports_hub"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("🔄", fontSize = 11.sp)
                            Text(
                                "SYNC AI",
                                color = DeepSlateBlack,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Sub Tab Selectors
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                "🏆 TOURNAMENTS" to 0,
                "⭐ PRO ROSTERS" to 1,
                "📊 METRICS" to 2
            )

            tabs.forEach { (label, index) ->
                val isSelected = selectedEsportsSubTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) TacticalAmber.copy(0.12f) else DarkSurface.copy(0.6f)
                        )
                        .border(
                            1.dp,
                            if (isSelected) TacticalAmber else BorderSlate.copy(0.4f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedEsportsSubTab = index }
                        .testTag("esports_sub_tab_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else Color.Gray,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Content Area depending on state
        when (val state = feedState) {
            is EsportsFeedState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = TacticalAmber,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "// COMMUNICATING WITH BGMI SATELLITE FEED...",
                            color = TacticalAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Consulting web data matrix",
                            color = Color.Gray,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            is EsportsFeedState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CombatRed.copy(0.5f), RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🚨", fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "COMMS LINK DISRUPTED",
                                color = CombatRed,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.message,
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.loadEsportsFeed() },
                                colors = ButtonDefaults.buttonColors(containerColor = TacticalAmber),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "RETRY CONNECTION",
                                    color = DeepSlateBlack,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
            is EsportsFeedState.Success -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (selectedEsportsSubTab) {
                        0 -> EsportsCardList(text = state.tournaments, titleEmoji = "🏆")
                        1 -> EsportsCardList(text = state.players, titleEmoji = "⭐")
                        2 -> EsportsIntelView(text = state.verdict)
                    }
                }
            }
        }
    }
}

@Composable
fun EsportsCardList(text: String, titleEmoji: String) {
    val items = text.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        items(items) { itemText ->
            val lines = itemText.split("\n")
            val titleLine = lines.firstOrNull() ?: ""
            val detailLines = lines.drop(1)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSlate.copy(0.5f), RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(0.8f)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(titleEmoji, fontSize = 16.sp)
                        Text(
                            text = titleLine.replace("•", "").trim(),
                            color = TacticalAmber,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                    }

                    if (detailLines.isNotEmpty()) {
                        HorizontalDivider(
                            color = BorderSlate.copy(0.3f),
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )

                        detailLines.forEach { line ->
                            val isStandingsLine = line.trim().run {
                                startsWith("1st") || startsWith("2nd") || startsWith("3rd") || startsWith("4th") || startsWith("5th")
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = if (isStandingsLine) "⚡ " else "• ",
                                    color = if (isStandingsLine) HighLevelGold else Color.Gray,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                                Text(
                                    text = line.trim().removePrefix("•").trim(),
                                    color = if (isStandingsLine) Color.White else Color.LightGray,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isStandingsLine) FontWeight.Bold else FontWeight.Normal,
                                    fontFamily = if (isStandingsLine || line.contains("KD Ratio") || line.contains("Team:")) FontFamily.Monospace else FontFamily.Default
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EsportsIntelView(text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TacticalAmber.copy(0.25f), RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(0.4f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("📊", fontSize = 18.sp)
                Text(
                    text = "ANALYST VERDICT FEED",
                    color = TacticalAmber,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }

            HorizontalDivider(
                color = BorderSlate.copy(0.4f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    val entries = text.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                    
                    entries.forEach { entry ->
                        val isHeader = entry.endsWith(":")
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            if (!isHeader) {
                                Text("▪ ", color = TacticalAmber, fontSize = 12.sp, modifier = Modifier.padding(end = 6.dp))
                            }
                            Text(
                                text = entry.removePrefix("•").trim(),
                                color = if (isHeader) TacticalAmber else Color.LightGray,
                                fontSize = if (isHeader) 12.sp else 11.5.sp,
                                fontWeight = if (isHeader) FontWeight.Black else FontWeight.Normal,
                                fontFamily = if (isHeader) FontFamily.Monospace else FontFamily.Default,
                                modifier = Modifier.padding(bottom = if (isHeader) 4.dp else 0.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


