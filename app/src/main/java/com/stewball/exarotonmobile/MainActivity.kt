package com.stewball.exarotonmobile

import android.content.Context
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : AppCompatActivity() {

    var pollJob: Job? = null
    var apiKey: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        apiKey = BuildConfig.API_KEY
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val button = findViewById<Button>(R.id.button)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        getAPI()

        button.isEnabled = false // disables the button on boot

        button.setOnClickListener {
            when (button.text) {
                "Start" -> {
                    getReq(1, this) { data ->
                        if (data.success) {
                            Toast.makeText(this, "Successfully started server", Toast.LENGTH_SHORT)
                                .show()
                            button.isEnabled = false
                            button.text = "Wait"
                        } else {
                            Toast.makeText(this, "Failed: ${data.error}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                "Stop" -> {
                    getReq(2, this) { data ->
                        if (data.success) {
                            Toast.makeText(this, "Successfully stopped server", Toast.LENGTH_SHORT)
                                .show()
                            button.isEnabled = false
                            button.text = "Wait"
                        } else {
                            Toast.makeText(this, "Failed: ${data.error}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                else -> {
                    Toast.makeText(this, "No action can be done", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun getAPI(){

    }

    override fun onStart() {
        super.onStart()
        pollJob = startPolling(lifecycleScope) {
            load(this)
        }
    }

    override fun onStop() {
        super.onStop()
        pollJob?.cancel()
    }

    fun load(context: Context) {
        val button = findViewById<Button>(R.id.button)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        loadStatus(context) { statusText, actionText, playerList ->
            tvStatus.text = statusText
            button.text = actionText
            button.isEnabled = actionText == "Start" || actionText == "Stop"
            val colorRes = when (statusText) {
                "Online" -> R.color.green
                "Offline" -> R.color.red
                else -> R.color.dark_grey
            }
            tvStatus.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, colorRes)
            )

            displayPlayers(playerList)
        }
    }

    fun startPolling(
        scope: CoroutineScope,
        refresh: suspend () -> Unit
    ): Job {
        return scope.launch {
            while (isActive) {
                refresh()
                delay(10_000L.milliseconds)
            }
        }
    }

    fun loadStatus(context: Context, onResult: (String, String, Array<String>) -> Unit) {
        getReq(0, context) { data ->
            val (status, action) = when (data.data.status) {
                0 -> "Offline" to "Start"
                1 -> "Online" to "Stop"
                2 -> "Starting" to "Wait"
                3 -> "Stopping" to "Wait"
                4 -> "Restarting" to "Wait"
                5 -> "Saving" to "Wait"
                6 -> "Loading" to "Wait"
                7 -> "Crashed" to "Wait"
                8 -> "Pending" to "Wait"
                9 -> "Transferring" to "Wait"
                10 -> "Preparing" to "Wait"
                else -> "Unknown" to "Unknown"
            }
            onResult(status, action, data.data.players.list)
        }
    }

    fun displayPlayers(players: Array<String>) {
        val list: LinearLayout = findViewById(R.id.playerList)
        list.removeAllViews()
        if (players.isNotEmpty()) {
            for (p in players) {
                val tv = TextView(this)
                tv.text = p
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
                list.addView(tv)
            }
        } else {
            val tv = TextView(this)
            tv.text = "No Players Detected"
            list.addView(tv)
        }
    }


    fun getReq(type: Int, context: Context, callback: (Server) -> Unit) {
        val progress = findViewById<ProgressBar>(R.id.progressBar)



        val url = "https://api.exaroton.com/v1/"

        progress.visibility = View.VISIBLE

        val retrofit =
            Retrofit.Builder().baseUrl(url).addConverterFactory(GsonConverterFactory.create())
                .build()

        val retrofitAPI = retrofit.create(RetrofitAPI::class.java)

        val call: Call<Server>? = when (type) {
            0 -> retrofitAPI.getServerData(authHeader = apiKey)
            1 -> retrofitAPI.startServer(authHeader = apiKey)
            2 -> retrofitAPI.stopServer(authHeader = apiKey)
            else -> null
        }

        if (call != null) {
            call.enqueue(object : Callback<Server> {
                override fun onResponse(call: Call<Server>, response: Response<Server>) {
                    if (response.isSuccessful) {
                        val data = response.body() as Server
                        callback(data)
                        progress.visibility = View.INVISIBLE
                    } else {
                        Toast.makeText(context, "Something went wrong, most likely the server ID is invalid", Toast.LENGTH_SHORT)
                            .show()
                        progress.visibility = View.INVISIBLE
                    }
                }

                override fun onFailure(call: Call<Server?>, t: Throwable) {
                    Toast.makeText(
                        context,
                        "Something messed up, let Matt know about this",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.e("Exaroton", t.toString())
                    progress.visibility = View.INVISIBLE
                }
            })
        } else {
            Toast.makeText(
                context,
                "Something went wrong, expected action, got $type",
                Toast.LENGTH_SHORT
            ).show()
            progress.visibility = View.INVISIBLE
        }
    }
}