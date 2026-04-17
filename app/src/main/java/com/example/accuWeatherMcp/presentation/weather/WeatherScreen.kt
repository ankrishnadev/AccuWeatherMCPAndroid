package com.example.accuWeatherMcp.presentation.weather

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.accuWeatherMcp.domain.model.*

// ── Glassmorphism Colors ──────────────────────────────────────────
val GlassWhite = Color(0x26FFFFFF)
val GlassBorder = Color(0x33FFFFFF)
val TextPrimary = Color.White
val TextMuted = Color(0xB3FFFFFF)
val SunGold = Color(0xFFFFD54F)
val AquaGlow = Color(0xFF4FC3F7)

@Composable
fun AnimatedBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val orbOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "orb"
    )

    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFF0F172A))) {
        // Floating orb 1
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-50).dp, y = (100 + orbOffset * 100).dp)
                .blur(80.dp)
                .background(AquaGlow.copy(alpha = 0.15f), CircleShape)
        )
        // Floating orb 2
        Box(
            modifier = Modifier
                .size(220.dp)
                .offset(x = 180.dp, y = (200 - orbOffset * 40).dp)
                .blur(70.dp)
                .background(SunGold.copy(alpha = 0.10f), CircleShape)
        )
    }
}

// ── Weather Icon Emoji Map ────────────────────────────────────────
fun weatherEmoji(phrase: String): String = when {
    phrase.contains("sunny", true) || phrase.contains("clear", true) -> "☀️"
    phrase.contains("cloud", true) && phrase.contains("partly", true) -> "⛅"
    phrase.contains("cloud", true) || phrase.contains("overcast", true) -> "☁️"
    phrase.contains("rain", true) || phrase.contains("shower", true) -> "🌧️"
    phrase.contains("thunder", true) || phrase.contains("storm", true) -> "⛈️"
    phrase.contains("snow", true) || phrase.contains("flurr", true) -> "❄️"
    phrase.contains("fog", true) || phrase.contains("mist", true) -> "🌫️"
    phrase.contains("wind", true) -> "💨"
    else -> "🌤️"
}

// ── Condition Background Color ────────────────────────────────────
fun conditionAccent(phrase: String): Color = when {
    phrase.contains("sunny", true) || phrase.contains("clear", true) -> SunGold
    phrase.contains("rain", true) || phrase.contains("shower", true) -> AquaGlow
    phrase.contains("snow", true) -> Color(0xFFE0F7FA)
    phrase.contains("thunder", true) -> Color(0xFFCE93D8)
    else -> Color.White.copy(alpha = 0.6f)
}

// ── Main Screen ───────────────────────────────────────────────────
@Composable
fun WeatherScreen(viewModel: WeatherViewModel, modifier: Modifier) {
    val uiState by viewModel.uiState.collectAsState()
    var cityInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.fetchWeather("London") }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 40.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    top = 20.dp,
                    end = 20.dp,
                    bottom = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // ── Search Bar ────────────────────────────────────
                item {
                    SearchBar(cityInput, onValueChange = { cityInput = it }, onSearch = {
                        if (cityInput.isNotBlank()) viewModel.fetchWeather(cityInput)
                    })
                }

                when {
                    uiState.isLoading -> item { LoadingCard() }
                    uiState.error != null -> item { ErrorCard(uiState.error!!) }
                    else -> {
                        // ── Hero Card ─────────────────────────────
                        item {
                            AnimatedVisibility(
                                visible = uiState.current != null,
                                enter = fadeIn() + slideInVertically()
                            ) {
                                HeroWeatherCard(uiState)
                            }
                        }

                        // ── AQI / UV Strip ────────────────────────
                        uiState.forecast.firstOrNull()?.AirAndPollen?.let { aqi ->
                            item { AirQualityStrip(aqi) }
                        }

                        // ── Section Header ────────────────────────
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(4.dp, 18.dp)
                                        .background(AquaGlow, RoundedCornerShape(2.dp))
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "5-Day Forecast", color = TextPrimary,
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        // ── Forecast Cards ────────────────────────
                        items(uiState.forecast, key = { it.Date }) { day ->
                            ForecastCard(day)
                        }

                        item { Spacer(Modifier.height(8.dp)) }
                    }
                }
            }
        }
    }
}

// ── Search Bar ────────────────────────────────────────────────────
@Composable
fun SearchBar(value: String, onValueChange: (String) -> Unit, onSearch: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(GlassWhite)
            .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
            .padding(start = 16.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Search, contentDescription = null,
            tint = TextMuted, modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = TextStyle(color = TextPrimary, fontSize = 15.sp),
            decorationBox = { inner ->
                if (value.isEmpty()) Text("Search city...", color = TextMuted, fontSize = 15.sp)
                inner()
            }
        )
        if (value.isNotBlank()) {
            IconButton(
                onClick = onSearch, modifier = Modifier
                    .size(36.dp)
                    .background(AquaGlow.copy(alpha = 0.25f), CircleShape)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Search",
                    tint = AquaGlow, modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ── Hero Card ─────────────────────────────────────────────────────
@Composable
fun HeroWeatherCard(uiState: WeatherUiState) {
    val current = uiState.current ?: return
    val accent = conditionAccent(current.WeatherText)
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.85f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color.White.copy(0.14f), Color.White.copy(0.06f)),
                    start = Offset(0f, 0f), end = Offset(1000f, 1000f)
                )
            )
            .border(1.dp, GlassBorder, RoundedCornerShape(32.dp))
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = (-40).dp)
                .blur(60.dp)
                .background(accent.copy(alpha = 0.25f), CircleShape)
        )

        Column(modifier = Modifier.padding(28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn, contentDescription = null,
                    tint = AquaGlow, modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "${uiState.cityName}, ${uiState.country}",
                    color = TextPrimary, fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp, letterSpacing = 0.3.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${current.Temperature.Metric.Value.toInt()}°",
                        fontSize = 88.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        lineHeight = 88.sp
                    )
                    Text(
                        current.WeatherText,
                        color = TextMuted, fontSize = 16.sp,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    weatherEmoji(current.WeatherText),
                    fontSize = 72.sp,
                    modifier = Modifier.graphicsLayer(scaleX = pulse, scaleY = pulse)
                )
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = GlassBorder)
            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                current.RelativeHumidity?.let {
                    StatPill(icon = "💧", label = "Humidity", value = "$it%")
                }
                current.Wind?.let {
                    StatPill(icon = "💨", label = "Wind", value = "${it.Speed.Metric.Value} km/h")
                }
                uiState.forecast.firstOrNull()?.Day?.PrecipitationProbability?.let {
                    StatPill(icon = "☂️", label = "Rain", value = "$it%")
                }
            }
        }
    }
}

// ── Forecast Card ─────────────────────────────────────────────────
@Composable
fun ForecastCard(day: WeatherDay) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(GlassWhite)
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                formatDayName(day.Date),
                color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp
            )
            Text(
                day.Day.IconPhrase,
                color = TextMuted, fontSize = 13.sp
            )
        }

        Text(
            weatherEmoji(day.Day.IconPhrase),
            fontSize = 24.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${day.Temperature.Maximum.Value.toInt()}°",
                color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp
            )
            Text(
                "${day.Temperature.Minimum.Value.toInt()}°",
                color = TextMuted, fontSize = 14.sp
            )
        }
    }
}

@Composable
fun StatPill(icon: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Color.White.copy(0.12f), CircleShape)
                .border(1.dp, GlassBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 20.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(value, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(label, color = TextMuted, fontSize = 11.sp)
    }
}

@Composable
fun AirQualityStrip(items: List<AirAndPollen>) {
    val relevant = items.filter { it.Name in listOf("AirQuality", "UVIndex", "Grass", "Mold") }
    if (relevant.isEmpty()) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GlassWhite)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        relevant.forEach { item ->
            val emoji = when (item.Category.lowercase()) {
                "good", "low" -> "🟢"
                "moderate", "medium" -> "🟡"
                "high", "unhealthy" -> "🔴"
                else -> "⚪"
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emoji, fontSize = 16.sp)
                Text(
                    item.Name.replace("Index", ""),
                    color = TextMuted, fontSize = 11.sp
                )
                Text(
                    item.Value.toString(),
                    color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun LoadingCard() {
    Box(Modifier
        .fillMaxWidth()
        .height(200.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = AquaGlow)
    }
}

@Composable
fun ErrorCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(
                0.2f
            )
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(0.3f))
    ) {
        Text(
            message, color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(24.dp), fontSize = 14.sp
        )
    }
}

fun formatDayName(dateStr: String): String {
    return try {
        val date = java.time.LocalDate.parse(dateStr.take(10))
        if (date == java.time.LocalDate.now()) "Today"
        else date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
    } catch (e: Exception) {
        dateStr.take(3)
    }
}
