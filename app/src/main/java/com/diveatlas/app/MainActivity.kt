package com.diveatlas.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.diveatlas.app.data.Difficulty
import com.diveatlas.app.data.DiveData
import com.diveatlas.app.data.DiveRegion
import com.diveatlas.app.data.DiveSpot
import java.util.Calendar
import kotlin.math.hypot
import kotlin.math.roundToInt

// 아기자기한 아쿠아 팔레트
val OceanBg = Color(0xFFE8F6F9)
val OceanTeal = Color(0xFF0891B2)
val OceanDeep = Color(0xFF0E7490)
val OceanInk = Color(0xFF123344)
val OceanMuted = Color(0xFF5B7A8A)
val Coral = Color(0xFFFF7A59)
val Sand = Color(0xFFFFE3B3)
val LeafGreen = Color(0xFF16A34A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = OceanTeal,
                    onPrimary = Color.White,
                    background = OceanBg,
                    surface = Color.White,
                    onSurface = OceanInk,
                    secondary = Coral
                )
            ) {
                DiveAtlasApp()
            }
        }
    }
}

@Composable
private fun DiveAtlasApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("diveatlas", Context.MODE_PRIVATE) }
    var favoriteIds by remember {
        mutableStateOf(prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet())
    }
    var selectedSpotId by remember { mutableStateOf<String?>(null) }

    fun toggleFavorite(id: String) {
        val next = favoriteIds.toMutableSet()
        if (id in next) next.remove(id) else next.add(id)
        favoriteIds = next
        prefs.edit().putStringSet(KEY_FAVORITES, next).apply()
    }

    val selected = selectedSpotId?.let { DiveData.spot(it) }
    if (selected != null) {
        DetailScreen(
            spot = selected,
            isFavorite = selected.id in favoriteIds,
            onToggleFavorite = { toggleFavorite(selected.id) },
            onBack = { selectedSpotId = null }
        )
    } else {
        HomeScreen(
            favoriteIds = favoriteIds,
            onToggleFavorite = ::toggleFavorite,
            onOpenSpot = { selectedSpotId = it }
        )
    }
}

private const val KEY_FAVORITES = "favorite_spot_ids"

// ------------------------------------------------------------------ Home

@Composable
private fun HomeScreen(
    favoriteIds: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onOpenSpot: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var regionOrdinal by remember { mutableIntStateOf(-1) }
    var favoritesOnly by remember { mutableStateOf(false) }
    val currentMonth = remember { Calendar.getInstance().get(Calendar.MONTH) + 1 }
    val region = DiveRegion.entries.getOrNull(regionOrdinal)

    val filtered = remember(query, regionOrdinal, favoritesOnly, favoriteIds) {
        DiveData.search(query, region, favoritesOnly, favoriteIds)
    }
    val bestNowCount = remember { DiveData.spots.count { it.isBestMonth(currentMonth) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OceanBg)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(OceanDeep, OceanTeal)))
        ) {
            // 장식용 버블
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 28.dp, top = 34.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
            )
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 70.dp, top = 58.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🌊", fontSize = 30.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "다이브 아틀라스",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            "★ ${favoriteIds.size}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Text(
                    "전 세계 스쿠버 다이빙 스팟 가이드",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp
                )
                Surface(shape = RoundedCornerShape(50), color = Sand) {
                    Text(
                        "🗓️ ${currentMonth}월에 가기 좋은 스팟 ${bestNowCount}곳",
                        color = OceanInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(2.dp))

            // Search
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("스팟·나라·해양생물 검색 (예: 만타, 몰디브)", fontSize = 13.sp, color = OceanMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = OceanTeal) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "지우기", tint = OceanMuted)
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = OceanTeal,
                    unfocusedBorderColor = Color(0xFFC7E3EC),
                    focusedTextColor = OceanInk,
                    unfocusedTextColor = OceanInk,
                    cursorColor = OceanTeal
                )
            )

            // Region chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RegionChip("🌍 전체", regionOrdinal == -1) { regionOrdinal = -1 }
                DiveRegion.entries.forEach { r ->
                    RegionChip("${r.emoji} ${r.label}", regionOrdinal == r.ordinal) { regionOrdinal = r.ordinal }
                }
                RegionChip("★ 즐겨찾기", favoritesOnly, coral = true) { favoritesOnly = !favoritesOnly }
            }

            // World map
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🗾 월드 맵", color = OceanInk, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.weight(1f))
                        Text("핀을 누르면 스팟 정보가 열려요", color = OceanMuted, fontSize = 11.sp)
                    }
                    WorldMapCanvas(spots = filtered, onSpotClick = onOpenSpot)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${filtered.size}곳의 스팟",
                    color = OceanInk,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.width(8.dp))
                Text("마음에 드는 곳은 ★로 저장해 보세요", color = OceanMuted, fontSize = 11.sp)
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🫧", fontSize = 36.sp)
                        Text("검색 결과가 없어요", color = OceanInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("다른 키워드나 지역을 선택해 보세요.", color = OceanMuted, fontSize = 12.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { spot ->
                        SpotCard(
                            spot = spot,
                            currentMonth = currentMonth,
                            isFavorite = spot.id in favoriteIds,
                            onClick = { onOpenSpot(spot.id) },
                            onToggleFavorite = { onToggleFavorite(spot.id) }
                        )
                    }
                }
            }
        }

        // 하단 네비게이션 (국산 지도/여행 앱의 홈-즐겨찾기 바 흐름)
        Surface(color = Color.White, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 8.dp)
            ) {
                BottomNavItem(
                    emoji = "🏠",
                    label = "홈",
                    selected = !favoritesOnly,
                    accent = OceanTeal,
                    modifier = Modifier.weight(1f)
                ) { favoritesOnly = false }
                BottomNavItem(
                    emoji = "★",
                    label = "즐겨찾기",
                    selected = favoritesOnly,
                    accent = Coral,
                    modifier = Modifier.weight(1f)
                ) { favoritesOnly = true }
            }
        }
    }
}

@Composable
private fun BottomNavItem(emoji: String, label: String, selected: Boolean, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(emoji, fontSize = 19.sp, color = if (selected) accent else OceanMuted)
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (selected) accent else OceanMuted
        )
    }
}

@Composable
private fun RegionChip(label: String, selected: Boolean, coral: Boolean = false, onClick: () -> Unit) {
    val accent = if (coral) Coral else OceanTeal
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accent else Color.White,
        border = BorderStroke(1.5.dp, if (selected) accent else Color(0xFFC7E3EC)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            label,
            color = if (selected) Color.White else OceanInk,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun SpotCard(
    spot: DiveSpot,
    currentMonth: Int,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.radialGradient(listOf(Color(0xFFBDEFFA), Color(0xFF7ED6E8)))),
                contentAlignment = Alignment.Center
            ) {
                Text(spot.emoji, fontSize = 32.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(spot.nameKo, color = OceanInk, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(6.dp))
                    Text(spot.nameEn, color = OceanMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    "${spot.country} · ${spot.region.label} · ★ ${"%.1f".format(spot.rating)} · 수온 ${spot.waterTempMin}~${spot.waterTempMax}°C",
                    color = OceanMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    spot.description,
                    color = OceanInk.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (spot.isBestMonth(currentMonth)) {
                        MiniBadge("🌴 지금 가기 좋아요", LeafGreen, Color.White)
                    } else if (spot.isAvoidMonth(currentMonth)) {
                        MiniBadge("⚠️ 지금 비수기", Color(0xFFFFE0D6), Color(0xFF9A3B26))
                    }
                    MiniBadge("성수기 ${spot.bestMonths.joinToString("·")}월", Color(0xFFE0F4F9), OceanDeep)
                    MiniBadge(spot.difficulty.label, Color(0xFFFFF3D6), Color(0xFF8A6D1F))
                    MiniBadge(spot.marineLife.firstOrNull() ?: "", Color.White, OceanTeal)
                }
            }
            Text(
                if (isFavorite) "★" else "☆",
                color = if (isFavorite) Color(0xFFF59E0B) else OceanMuted,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onToggleFavorite)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun MiniBadge(text: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Text(
            text,
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

// ------------------------------------------------------------------ World map

private val regionColors: Map<DiveRegion, Color> = mapOf(
    DiveRegion.ASIA to OceanTeal,
    DiveRegion.OCEANIA to Color(0xFF8B5CF6),
    DiveRegion.EUROPE to Color(0xFFF59E0B),
    DiveRegion.AFRICA to Color(0xFFEA580C),
    DiveRegion.AMERICAS to Color(0xFFEC4899)
)

/** 육지 모양을 단순화한 타원 뭉치 (cx, cy, w, h — 캔버스 비율 기준). */
private val continentOvals = listOf(
    floatArrayOf(0.17f, 0.30f, 0.24f, 0.26f), floatArrayOf(0.10f, 0.18f, 0.12f, 0.12f),
    floatArrayOf(0.31f, 0.64f, 0.13f, 0.30f), floatArrayOf(0.27f, 0.52f, 0.09f, 0.12f),
    floatArrayOf(0.505f, 0.22f, 0.13f, 0.15f), floatArrayOf(0.53f, 0.13f, 0.08f, 0.08f),
    floatArrayOf(0.535f, 0.47f, 0.16f, 0.30f), floatArrayOf(0.56f, 0.62f, 0.10f, 0.16f),
    floatArrayOf(0.68f, 0.28f, 0.28f, 0.24f), floatArrayOf(0.73f, 0.42f, 0.14f, 0.14f),
    floatArrayOf(0.63f, 0.16f, 0.16f, 0.10f), floatArrayOf(0.80f, 0.55f, 0.10f, 0.10f),
    floatArrayOf(0.835f, 0.74f, 0.16f, 0.13f)
)

@Composable
private fun WorldMapCanvas(spots: List<DiveSpot>, onSpotClick: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2.05f)
            .clip(RoundedCornerShape(18.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(spots) {
                    detectTapGestures { offset ->
                        val threshold = 34.dp.toPx()
                        val nearest = spots.minByOrNull { spot ->
                            val cx = ((spot.lng + 180.0) / 360.0 * size.width).toFloat()
                            val cy = ((90.0 - spot.lat) / 180.0 * size.height).toFloat()
                            hypot((offset.x - cx).toDouble(), (offset.y - cy).toDouble())
                        }
                        if (nearest != null) {
                            val cx = ((nearest.lng + 180.0) / 360.0 * size.width).toFloat()
                            val cy = ((90.0 - nearest.lat) / 180.0 * size.height).toFloat()
                            if (hypot((offset.x - cx).toDouble(), (offset.y - cy).toDouble()) < threshold) {
                                onSpotClick(nearest.id)
                            }
                        }
                    }
                }
        ) {
            drawRect(brush = Brush.verticalGradient(listOf(Color(0xFF8FE3F2), Color(0xFF2AA5C4))), size = size)
            continentOvals.forEach { o ->
                drawOval(
                    color = Sand.copy(alpha = 0.95f),
                    topLeft = Offset((o[0] - o[2] / 2f) * size.width, (o[1] - o[3] / 2f) * size.height),
                    size = Size(o[2] * size.width, o[3] * size.height)
                )
            }
            spots.forEach { spot ->
                val cx = ((spot.lng + 180.0) / 360.0 * size.width).toFloat()
                val cy = ((90.0 - spot.lat) / 180.0 * size.height).toFloat()
                val r = 7.dp.toPx()
                drawCircle(color = Color.White, radius = r + 2.5.dp.toPx(), center = Offset(cx, cy))
                drawCircle(color = regionColors[spot.region] ?: OceanTeal, radius = r, center = Offset(cx, cy))
                drawCircle(color = Color.White, radius = 2.2.dp.toPx(), center = Offset(cx, cy))
            }
        }
    }
}

// ------------------------------------------------------------------ Detail

@Composable
private fun DetailScreen(
    spot: DiveSpot,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val currentMonth = remember { Calendar.getInstance().get(Calendar.MONTH) + 1 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OceanBg)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(OceanTeal, OceanDeep)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.clickable(onClick = onBack)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "뒤로",
                            tint = Color.White,
                            modifier = Modifier.padding(9.dp).size(20.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.clickable(onClick = onToggleFavorite)
                    ) {
                        Text(
                            if (isFavorite) "★" else "☆",
                            color = if (isFavorite) Sand else Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(spot.emoji, fontSize = 50.sp)
                }
                Text(spot.nameKo, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                Text(spot.nameEn, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    MiniBadge("📍 ${spot.country}", Sand, OceanInk)
                    MiniBadge("${spot.region.emoji} ${spot.region.label}", Color.White.copy(alpha = 0.25f), Color.White)
                    MiniBadge("★ ${"%.1f".format(spot.rating)}", Color.White.copy(alpha = 0.25f), Color.White)
                }
                if (spot.isBestMonth(currentMonth)) {
                    Surface(shape = RoundedCornerShape(50), color = LeafGreen) {
                        Text(
                            "🌴 지금(${currentMonth}월)은 이 스팟의 성수기예요!",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                } else if (spot.isAvoidMonth(currentMonth)) {
                    Surface(shape = RoundedCornerShape(50), color = Coral) {
                        Text(
                            "⚠️ 지금(${currentMonth}월)은 비수기예요. 일정을 조정해 보세요.",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DetailCard(title = "🧭 스팟 소개") {
                Text(spot.description, color = OceanInk.copy(alpha = 0.85f), fontSize = 14.sp, lineHeight = 21.sp)
            }

            DetailCard(title = "✨ 이런 경험을 할 수 있어요") {
                spot.highlights.forEach { h ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("•", color = OceanTeal, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(8.dp))
                        Text(h, color = OceanInk.copy(alpha = 0.88f), fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }

            DetailCard(title = "🐠 만날 수 있는 해양생물") {
                spot.marineLife.chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { life ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFE0F4F9),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    life,
                                    color = OceanDeep,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Season calendar
            DetailCard(title = "🗓️ 시즌 캘린더 — 성수기와 비수기") {
                Row {
                    Text("🌴 성수기: ", color = LeafGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(spot.peakNote, color = OceanInk.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 19.sp)
                }
                Row {
                    Text("🍂 비수기: ", color = Coral, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(spot.offSeasonNote, color = OceanInk.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 19.sp)
                }
                (1..12).chunked(6).forEach { months ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        months.forEach { month ->
                            val isBest = spot.isBestMonth(month)
                            val isAvoid = spot.isAvoidMonth(month)
                            val bg = when {
                                isBest -> OceanTeal
                                isAvoid -> Color(0xFFFFE0D6)
                                else -> Color(0xFFF1F7FA)
                            }
                            val fg = if (isBest) Color.White else OceanInk
                            val subFg = if (isBest) Color.White.copy(alpha = 0.8f) else OceanMuted
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${month}월", color = fg, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("${spot.tempForMonth(month)}°", color = subFg, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    LegendDot(OceanTeal, "성수기")
                    LegendDot(Color(0xFFF1F7FA), "평수기")
                    LegendDot(Color(0xFFFFE0D6), "비수기")
                    Spacer(Modifier.weight(1f))
                    Text("숫자는 예상 수온(°C)", color = OceanMuted, fontSize = 10.sp)
                }
                Text(
                    "월별 예상 시야: 성수기 약 ${spot.visibilityForMonth(spot.bestMonths.firstOrNull() ?: currentMonth)}m · 비수기 약 ${spot.visibilityMin}m",
                    color = OceanMuted,
                    fontSize = 11.sp
                )
            }

            DetailCard(title = "🤿 다이빙 정보") {
                val infos = listOf(
                    "수온" to "${spot.waterTempMin}~${spot.waterTempMax}°C",
                    "시야" to "${spot.visibilityMin}~${spot.visibilityMax}m",
                    "최대 수심" to "약 ${spot.depthMax}m",
                    "난이도" to spot.difficulty.label,
                    "진입 방식" to spot.entryType,
                    "예상 비용" to "${"$"}".repeat(spot.priceLevel) + " 수준"
                )
                infos.chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { (label, value) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF1F7FA))
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(label, color = OceanMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(value, color = OceanInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            DetailCard(title = "🎫 자격과 준비물") {
                Text(spot.certNote, color = OceanInk.copy(alpha = 0.88f), fontSize = 13.sp, lineHeight = 19.sp)
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6E0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("💡 현지 팁 & 주의사항", color = OceanInk, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text(spot.tip, color = OceanInk.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 19.sp)
                }
            }

            Text(
                "수온·시야·시즌 정보는 일반적인 계절 가이드입니다. 실제 컨디션은 현지 다이빙 샵 브리핑으로 최종 확인하세요. 🫧",
                color = OceanMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun DetailCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = OceanInk, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            content()
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(label, color = OceanMuted, fontSize = 11.sp)
    }
}
