package com.kaka3amakbro.noor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLEncoder
import java.net.URL
import kotlin.math.*

private val Forest = Color(0xFF123B35)
private val Mint = Color(0xFFDEF1E9)
private val Gold = Color(0xFFC89B55)
private val Paper = Color(0xFFF7F8F4)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Forest, secondary = Gold, background = Paper, surface = Color.White)) {
                NoorApp()
            }
        }
    }
}

data class Surah(val number: Int, val name: String, val english: String, val verses: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoorApp() {
    var tab by remember { mutableIntStateOf(0) }
    var selectedSurah by remember { mutableStateOf<Surah?>(null) }
    Scaffold(
        containerColor = Paper,
        topBar = { TopAppBar(title = { Column { Text("نــور", fontWeight = FontWeight.Bold, color = Forest); Text("رفيق يومك", fontSize = 12.sp, color = Color.Gray) } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Paper)) },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("الرئيسية", "القرآن", "الأذكار", "الأدوات", "المزيد").forEachIndexed { i, label ->
                    val icons = listOf(Icons.Default.Home, Icons.Default.MenuBook, Icons.Default.Favorite, Icons.Default.Explore, Icons.Default.Settings)
                    NavigationBarItem(selected = tab == i, onClick = { tab = i; selectedSurah = null }, icon = { Icon(icons[i], null) }, label = { Text(label, fontSize = 10.sp) })
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            if (selectedSurah != null) QuranReader(selectedSurah!!, onBack = { selectedSurah = null })
            else when (tab) {
                0 -> HomeScreen(onOpenQuran = { tab = 1 }, onOpenTools = { tab = 3 })
                1 -> QuranScreen(onSelect = { selectedSurah = it })
                2 -> DhikrScreen()
                3 -> ToolsScreen()
                else -> MoreScreen()
            }
        }
    }
}

@Composable
fun HomeScreen(onOpenQuran: () -> Unit, onOpenTools: () -> Unit) {
    var city by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var prayer by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("أدخل المدينة والدولة لعرض مواقيت الصلاة المحلية.") }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Forest), shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp)) {
                    Text("السلام عليك 🌙", color = Color.White.copy(alpha = .8f), fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp)); Text("خطوة هادئة نحو يومٍ أطيب", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(18.dp)); Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onOpenQuran, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Forest)) { Text("افتح القرآن") }
                        OutlinedButton(onClick = onOpenTools, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) { Text("أدواتك") }
                    }
                }
            }
        }
        item { SectionTitle("مواقيت الصلاة", "تُجلب وفق المدينة التي تدخلها")
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(city, { city = it }, Modifier.weight(1f), label = { Text("المدينة") }, singleLine = true)
                        OutlinedTextField(country, { country = it }, Modifier.weight(1f), label = { Text("الدولة") }, singleLine = true)
                    }
                    Button(onClick = { busy = true; message = "جارٍ جلب المواقيت…" }, enabled = !busy && city.isNotBlank() && country.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(if (busy) "جارٍ التحميل" else "اعرض المواقيت") }
                    LaunchedEffect(busy) { if (busy) { val result = fetchPrayerTimes(city, country); prayer = result.first; message = result.second; busy = false } }
                    if (prayer.isEmpty()) Text(message, color = Color.Gray, fontSize = 13.sp)
                    else listOf("Fajr" to "الفجر", "Dhuhr" to "الظهر", "Asr" to "العصر", "Maghrib" to "المغرب", "Isha" to "العشاء").forEach { (key, arabic) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(arabic, color = Forest); Text(prayer[key].orEmpty(), fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
        item { SectionTitle("مساحتك اليومية", "ابدأ بما يناسبك") }
        item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureTile("القرآن الكريم", "تصفح السور والنص", Icons.Default.MenuBook, Modifier.weight(1f), onOpenQuran)
            FeatureTile("القبلة والزكاة", "أدوات عملية", Icons.Default.Explore, Modifier.weight(1f), onOpenTools)
        } }
        item { Text("المواقيت والقرآن تتطلب اتصالاً بالإنترنت. راجع طريقة الحساب والمصادر وفق بلدك ومذهبك.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 4.dp)) }
    }
}

private suspend fun fetchPrayerTimes(city: String, country: String): Pair<Map<String, String>, String> = withContext(Dispatchers.IO) {
    try {
        val c = URLEncoder.encode(city, "UTF-8"); val n = URLEncoder.encode(country, "UTF-8")
        val json = JSONObject(URL("https://api.aladhan.com/v1/timingsByCity?city=$c&country=$n&method=3").readText())
        if (json.optInt("code") != 200) return@withContext Pair(emptyMap(), "تعذر جلب المواقيت. تحقق من اسم المدينة والاتصال.")
        val t = json.getJSONObject("data").getJSONObject("timings")
        val keys = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
        Pair(keys.associateWith { t.optString(it) }, "تم تحديث المواقيت من خدمة AlAdhan.")
    } catch (_: Exception) { Pair(emptyMap(), "تعذر الاتصال بخدمة المواقيت؛ حاول لاحقاً.") }
}

@Composable
fun QuranScreen(onSelect: (Surah) -> Unit) {
    var surahs by remember { mutableStateOf<List<Surah>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val outcome = withContext(Dispatchers.IO) {
            try {
                val data = JSONObject(URL("https://api.alquran.cloud/v1/surah").readText()).getJSONArray("data")
                (0 until data.length()).map { i -> val s = data.getJSONObject(i); Surah(s.getInt("number"), s.getString("name"), s.optString("englishName"), s.optInt("numberOfAyahs")) }
            } catch (_: Exception) { emptyList() }
        }
        surahs = outcome; loading = false; if (outcome.isEmpty()) error = "تعذر تحميل قائمة السور. تحقق من اتصال الإنترنت."
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        SectionTitle("القرآن الكريم", "النص العربي من AlQuran Cloud")
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (error.isNotEmpty()) Text(error, color = Color.Gray, modifier = Modifier.padding(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(surahs) { surah -> Card(Modifier.fillMaxWidth().clickable { onSelect(surah) }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) { Text(surah.number.toString(), color = Forest, fontWeight = FontWeight.Bold) }
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) { Text(surah.name, fontSize = 18.sp, color = Forest, fontWeight = FontWeight.SemiBold); Text("${surah.english} · ${surah.verses} آية", fontSize = 12.sp, color = Color.Gray) }
                    Icon(Icons.Default.ChevronRight, null, tint = Gold)
                }
            } }
        }
    }
}

@Composable
fun QuranReader(surah: Surah, onBack: () -> Unit) {
    var verses by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(surah.number) {
        verses = withContext(Dispatchers.IO) {
            try {
                val a = JSONObject(URL("https://api.alquran.cloud/v1/surah/${surah.number}").readText()).getJSONObject("data").getJSONArray("ayahs")
                (0 until a.length()).map { i -> a.getJSONObject(i).getString("text") }
            } catch (_: Exception) { emptyList() }
        }; loading = false
    }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Text("عودة للسور") }
        Text(surah.name, fontSize = 24.sp, color = Forest, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (!loading && verses.isEmpty()) Text("تعذر جلب النص. تحقق من الاتصال.", color = Color.Gray)
        LazyColumn(contentPadding = PaddingValues(vertical = 16.dp)) { items(verses) { verse -> Text(verse, Modifier.fillMaxWidth().padding(vertical = 8.dp), fontSize = 23.sp, lineHeight = 42.sp, color = Forest, textAlign = TextAlign.Center) } }
        Text("النص يُحمّل من AlQuran Cloud؛ تحقّق من مصدر المصحف المعتمد لديك.", color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
fun DhikrScreen() {
    var phrase by remember { mutableStateOf("سبحان الله") }
    var count by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        SectionTitle("الأذكار والتسبيح", "عداد بسيط يمكنك تخصيص عبارته")
        OutlinedTextField(phrase, { phrase = it }, Modifier.fillMaxWidth(), label = { Text("عبارة التسبيح") }, singleLine = true)
        Spacer(Modifier.height(28.dp)); Text(count.toString(), fontSize = 64.sp, color = Forest, fontWeight = FontWeight.Bold)
        Text(phrase, fontSize = 23.sp, color = Forest)
        Spacer(Modifier.height(22.dp))
        Button(onClick = { count++ }, modifier = Modifier.size(150.dp), shape = CircleShape) { Text("سبّح", fontSize = 22.sp) }
        TextButton(onClick = { count = 0 }) { Text("إعادة العداد") }
        Spacer(Modifier.height(20.dp)); Text("محتوى الأذكار الموثّق ومراجع كل ذكر يحتاج إلى مراجعة تحريرية قبل إضافته.", color = Color.Gray, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun ToolsScreen() {
    var lat by remember { mutableStateOf("") }; var lon by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    val bearing = remember(lat, lon) { runCatching { qiblaBearing(lat.toDouble(), lon.toDouble()).format(1) }.getOrNull() }
    val zakat = remember(amount) { runCatching { (amount.toDouble() * 0.025).format(2) }.getOrNull() }
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(bottom = 25.dp)) {
        item { SectionTitle("الأدوات", "حسابات عملية مع توضيح الافتراضات") }
        item { Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("اتجاه القبلة", color = Forest, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("أدخل إحداثيات موقعك بالدرجات؛ لا نطلب موقعك تلقائياً.", color = Color.Gray, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { NumberField(lat, { lat = it }, "خط العرض", Modifier.weight(1f)); NumberField(lon, { lon = it }, "خط الطول", Modifier.weight(1f)) }
            Text(bearing?.let { "اتجاه القبلة التقريبي: $it° من الشمال" } ?: "أدخل إحداثيات صحيحة لعرض الاتجاه.", color = Forest)
        } } }
        item { Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(22.dp)) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("حاسبة زكاة مبسطة", color = Forest, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("حساب توضيحي بنسبة 2.5% على مبلغ تدخله؛ لا يحسم النصاب أو الحول أو تفاصيل الأصول.", color = Color.Gray, fontSize = 12.sp)
            NumberField(amount, { amount = it }, "المبلغ (بالعملة التي تختارها)", Modifier.fillMaxWidth())
            Text(zakat?.let { "الناتج الحسابي التوضيحي: $it" } ?: "أدخل مبلغاً رقمياً.", color = Forest)
        } } }
        item { FeatureTile("التقويم الهجري", "يعرض لاحقاً بعد اعتماد طريقة التقويم", Icons.Default.DateRange, Modifier.fillMaxWidth()) {} }
        item { FeatureTile("المكتبة الحديثية", "تحتاج قاعدة بيانات موثقة ومراجعة للمراجع", Icons.Default.LibraryBooks, Modifier.fillMaxWidth()) {} }
    }
}

internal fun qiblaBearing(lat: Double, lon: Double): Double {
    require(lat in -90.0..90.0 && lon in -180.0..180.0)
    val kaabaLat = Math.toRadians(21.4225); val kaabaLon = Math.toRadians(39.8262)
    val phi = Math.toRadians(lat); val delta = kaabaLon - Math.toRadians(lon)
    return (Math.toDegrees(atan2(sin(delta), cos(phi) * tan(kaabaLat) - sin(phi) * cos(delta)) + 2 * Math.PI) % 360)
}

@Composable
fun MoreScreen() {
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("المزيد", "إعدادات وشفافية") }
        item { InfoCard("اللغة", "واجهة عربية حالياً؛ إعداد اللغات الإضافية ضمن خطة التطوير.") }
        item { InfoCard("المصادر", "مواقيت الصلاة: AlAdhan API. القرآن: AlQuran Cloud API. لا نعرض أحاديث أو فتاوى غير موثقة.") }
        item { InfoCard("الخصوصية", "لا تُرسل إحداثيات القبلة تلقائياً. المدينة تُستخدم لطلب المواقيت فقط عند ضغطك على الزر.") }
        item { InfoCard("تنبيه", "التطبيق أداة مساعدة وليس بديلاً عن أهل العلم أو الجهات الرسمية لمواقيت الصلاة والفتوى.") }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String) { Column(Modifier.padding(top = 10.dp, bottom = 8.dp)) { Text(title, fontSize = 22.sp, color = Forest, fontWeight = FontWeight.Bold); Text(subtitle, fontSize = 13.sp, color = Color.Gray) } }

@Composable
fun FeatureTile(title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(15.dp)) { Icon(icon, null, tint = Forest); Spacer(Modifier.height(9.dp)); Text(title, color = Forest, fontWeight = FontWeight.Bold); Text(desc, color = Color.DarkGray, fontSize = 11.sp, lineHeight = 16.sp) }
    }
}

@Composable
fun InfoCard(title: String, body: String) { Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) { Column(Modifier.padding(16.dp)) { Text(title, color = Forest, fontWeight = FontWeight.Bold, fontSize = 17.sp); Spacer(Modifier.height(4.dp)); Text(body, color = Color.DarkGray, fontSize = 13.sp, lineHeight = 20.sp) } } }

@Composable
fun NumberField(value: String, onValue: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(value, onValue, modifier, label = { Text(label) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
}

private fun Double.format(digits: Int) = "% .${digits}f".format(this).trim()
