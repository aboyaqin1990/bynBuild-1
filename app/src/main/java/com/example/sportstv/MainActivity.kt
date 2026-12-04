package com.example.sportstv

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {
    // Open-source index of publicly published sports streams (iptv-org)
    private val defaultPlaylist = "https://iptv-org.github.io/iptv/categories/sports.m3u"
    // Red Bull TV official public stream, used as fallback
    private val fallback = listOf(
        Channel("Red Bull TV", "https://rbmn-live.akamaized.net/hls/live/590964/BoRB-AT/master.m3u8")
    )
    private var all = listOf<Channel>()
    private val shown = mutableListOf<Channel>()
    private lateinit var adapter: Adapter
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        progress = findViewById(R.id.progress)
        adapter = Adapter()
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(this@MainActivity); adapter = this@MainActivity.adapter
        }
        findViewById<EditText>(R.id.search).addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = filter(s?.toString().orEmpty())
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        findViewById<Button>(R.id.changeBtn).setOnClickListener { askPlaylist() }
        load()
    }

    private fun prefs() = getSharedPreferences("p", MODE_PRIVATE)

    private fun load() {
        progress.visibility = View.VISIBLE
        val url = prefs().getString("url", defaultPlaylist)!!
        Thread {
            val list = try {
                val c = URL(url).openConnection() as HttpURLConnection
                c.connectTimeout = 15000; c.readTimeout = 15000
                M3uParser.parse(c.inputStream.bufferedReader().readText())
            } catch (e: Exception) { emptyList() }
            runOnUiThread {
                progress.visibility = View.GONE
                if (list.isEmpty()) Toast.makeText(this, R.string.load_failed, Toast.LENGTH_LONG).show()
                all = list.ifEmpty { fallback }
                filter(findViewById<EditText>(R.id.search).text.toString())
            }
        }.start()
    }

    private fun filter(q: String) {
        shown.clear()
        shown.addAll(all.filter { it.name.contains(q, ignoreCase = true) })
        adapter.notifyDataSetChanged()
    }

    private fun askPlaylist() {
        val input = EditText(this).apply { hint = getString(R.string.playlist_url); setText(prefs().getString("url", defaultPlaylist)) }
        AlertDialog.Builder(this).setTitle(R.string.change_playlist).setView(input)
            .setPositiveButton(R.string.save) { _, _ -> prefs().edit().putString("url", input.text.toString().trim()).apply(); load() }
            .setNeutralButton(R.string.reset) { _, _ -> prefs().edit().remove("url").apply(); load() }
            .show()
    }

    inner class Adapter : RecyclerView.Adapter<Adapter.VH>() {
        inner class VH(val tv: TextView) : RecyclerView.ViewHolder(tv)
        override fun onCreateViewHolder(p: ViewGroup, t: Int) = VH(
            LayoutInflater.from(p.context).inflate(android.R.layout.simple_list_item_1, p, false) as TextView)
        override fun getItemCount() = shown.size
        override fun onBindViewHolder(h: VH, i: Int) {
            val ch = shown[i]; h.tv.text = ch.name
            h.itemView.setOnClickListener {
                startActivity(Intent(this@MainActivity, PlayerActivity::class.java)
                    .putExtra("name", ch.name).putExtra("url", ch.url))
            }
        }
    }
}
