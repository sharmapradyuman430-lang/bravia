package com.example.braviaremote

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

// ---- EDIT THIS LIST: name, YouTube URL ----
data class Ch(val name: String, val url: String)

fun live(h: String) = "https://www.youtube.com/@$h/live"
fun vids(h: String) = "https://www.youtube.com/@$h/videos"

val CATEGORIES: LinkedHashMap<String, List<Ch>> = linkedMapOf(
    "News" to listOf(
        Ch("Aaj Tak", live("aajtak")), Ch("ABP News", live("ABPNews")),
        Ch("India TV", live("indiatv")), Ch("NDTV India", live("ndtvindia")),
        Ch("Zee News", live("zeenews")), Ch("News18 India", live("News18India")),
        Ch("TV9 Bharatvarsh", live("tv9bharatvarsh")), Ch("Times Now", live("TimesNow")),
        Ch("Republic Bharat", live("RepublicBharatTV")), Ch("CNBC Awaaz", live("CNBCAwaaz")),
        Ch("DD News", live("DDNewsOfficial")), Ch("NDTV 24x7", live("ndtv"))
    ),
    "Entertainment" to listOf(
        Ch("Sony SET", vids("sonyset")), Ch("Sony SAB", vids("sonysab")),
        Ch("Zee TV", vids("zeetv")), Ch("Star Plus", vids("StarPlus")),
        Ch("Colors TV", vids("colorstv")), Ch("&TV", vids("andtvofficial")),
        Ch("T-Series", vids("tseries")), Ch("Zee Music", vids("zeemusiccompany")),
        Ch("Sony Music India", vids("SonyMusicIndiaVEVO")), Ch("Dhh Comedy: TVF", vids("TheViralFever"))
    ),
    "Movies" to listOf(
        Ch("Goldmines", vids("GoldminesTelefilms")), Ch("Shemaroo", vids("Shemaroo")),
        Ch("Zee Cinema", vids("zeecinema")), Ch("Pen Movies", vids("PenMovies")),
        Ch("Tips Official", vids("tipsofficial")), Ch("YRF", vids("yrf"))
    ),
    "Gaming & Creators" to listOf(
        Ch("MrBeast", vids("MrBeast")), Ch("Total Gaming", vids("TotalGaming093")),
        Ch("Techno Gamerz", vids("TechnoGamerzOfficial")), Ch("Mythpat", vids("MythPat")),
        Ch("Gamerfleet", vids("GamerFleet")), Ch("Live Insaan", vids("LiveInsaan")),
        Ch("CarryMinati", vids("CarryMinati")), Ch("Dhruv Rathee", vids("dhruvrathee")),
        Ch("Ashish Chanchlani", vids("ashishchanchlanivines")), Ch("BeerBiceps", vids("BeerBiceps"))
    )
)

// Sony IRCC remote codes
val KEYS = mapOf(
    "UP" to "AAAAAQAAAAEAAAB0Aw==", "DOWN" to "AAAAAQAAAAEAAAB1Aw==",
    "LEFT" to "AAAAAQAAAAEAAAA0Aw==", "RIGHT" to "AAAAAQAAAAEAAAAzAw==",
    "ENTER" to "AAAAAQAAAAEAAABlAw==", "BACK" to "AAAAAgAAAJcAAAAjAw==",
    "HOME" to "AAAAAQAAAAEAAABgAw==", "VOL+" to "AAAAAQAAAAEAAAASAw==",
    "VOL-" to "AAAAAQAAAAEAAAATAw==", "MUTE" to "AAAAAQAAAAEAAAAUAw==",
    "PLAY" to "AAAAAgAAAJcAAAAaAw==", "PAUSE" to "AAAAAgAAAJcAAAAZAw==",
    "POWER" to "AAAAAQAAAAEAAAAVAw=="
)
const val YT_ACTIVITY =
    "com.sony.dtv.com.google.android.youtube.tv.com.google.android.apps.youtube.tv.activity.ShellActivity"

class MainActivity : AppCompatActivity() {
    private lateinit var ip: EditText
    private lateinit var psk: EditText
    private lateinit var status: TextView
    private lateinit var list: LinearLayout

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val sp = getSharedPreferences("cfg", Context.MODE_PRIVATE)
        val root = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val left = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 24, 24, 24) }
        val right = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(24, 24, 24, 24); gravity = Gravity.CENTER_HORIZONTAL
        }
        root.addView(left, LinearLayout.LayoutParams(0, -1, 1f))
        root.addView(right, LinearLayout.LayoutParams(0, -1, 1f))

        ip = EditText(this).apply { hint = "TV IP (e.g. 192.168.1.20)"; setText(sp.getString("ip", "")) }
        psk = EditText(this).apply { hint = "Pre-Shared Key"; setText(sp.getString("psk", "1234")) }
        status = TextView(this).apply { text = "Ready" }
        val save = Button(this).apply {
            text = "Save"
            setOnClickListener { sp.edit().putString("ip", ip.text.toString().trim()).putString("psk", psk.text.toString().trim()).apply(); toast("Saved") }
        }
        left.addView(ip); left.addView(psk); left.addView(save); left.addView(status)

        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for ((cat, chans) in CATEGORIES) {
            list.addView(TextView(this).apply { text = cat; textSize = 20f; setTextColor(Color.parseColor("#C62828")); setPadding(0, 24, 0, 8) })
            for (c in chans) list.addView(Button(this).apply { text = c.name; setOnClickListener { openChannel(c) } })
        }
        left.addView(ScrollView(this).apply { addView(list) }, LinearLayout.LayoutParams(-1, 0, 1f))

        // Joystick
        fun key(label: String, w: Int = 150) = Button(this).apply {
            text = label; textSize = 16f; setOnClickListener { sendKey(label) }
        }.also { it.layoutParams = LinearLayout.LayoutParams(w, 150) }
        fun row(vararg v: View) = LinearLayout(this).apply { gravity = Gravity.CENTER; v.forEach { addView(it) } }
        fun gap() = View(this).apply { layoutParams = LinearLayout.LayoutParams(150, 150) }
        right.addView(row(key("POWER"), key("HOME"), key("BACK")))
        right.addView(row(gap(), key("UP"), gap()))
        right.addView(row(key("LEFT"), key("ENTER"), key("RIGHT")))
        right.addView(row(gap(), key("DOWN"), gap()))
        right.addView(row(key("VOL-"), key("MUTE"), key("VOL+")))
        right.addView(row(key("PLAY"), key("PAUSE")))
        setContentView(root)
    }

    private fun toast(s: String) = runOnUiThread { Toast.makeText(this, s, Toast.LENGTH_SHORT).show() }
    private fun say(s: String) = runOnUiThread { status.text = s }
    private fun host() = ip.text.toString().trim()
    private fun key() = psk.text.toString().trim()

    private fun post(path: String, body: String, extra: Map<String, String> = emptyMap()): String {
        val c = URL("http://${host()}$path").openConnection() as HttpURLConnection
        c.requestMethod = "POST"; c.connectTimeout = 4000; c.readTimeout = 4000; c.doOutput = true
        c.setRequestProperty("X-Auth-PSK", key())
        extra.forEach { (k, v) -> c.setRequestProperty(k, v) }
        c.outputStream.use { it.write(body.toByteArray()) }
        val code = c.responseCode
        val txt = (if (code < 400) c.inputStream else c.errorStream)?.bufferedReader()?.readText() ?: ""
        return "$code $txt"
    }

    private fun sendKey(name: String) {
        if (host().isEmpty()) { toast("Enter TV IP first"); return }
        val code = KEYS[name] ?: return
        thread {
            try {
                val xml = """<?xml version="1.0"?><s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/" s:encodingStyle="http://schemas.xmlsoap.org/soap/encoding/"><s:Body><u:X_SendIRCC xmlns:u="urn:schemas-sony-com:service:IRCC:1"><IRCCCode>$code</IRCCCode></u:X_SendIRCC></s:Body></s:Envelope>"""
                val r = post("/sony/IRCC", xml, mapOf(
                    "Content-Type" to "text/xml; charset=UTF-8",
                    "SOAPACTION" to "\"urn:schemas-sony-com:service:IRCC:1#X_SendIRCC\""))
                say("$name → ${r.take(3)}")
            } catch (e: Exception) { say("Error: ${e.message}") }
        }
    }

    private fun openChannel(c: Ch) {
        if (host().isEmpty()) { toast("Enter TV IP first"); return }
        say("Opening ${c.name}…")
        thread {
            try {
                val json = """{"method":"setActiveApp","id":601,"params":[{"uri":"$YT_ACTIVITY","data":"${c.url}"}],"version":"1.0"}"""
                val r = post("/sony/appControl", json, mapOf("Content-Type" to "application/json"))
                say("${c.name}: ${r.take(60)}")
            } catch (e: Exception) { say("Error: ${e.message}") }
        }
    }
}
