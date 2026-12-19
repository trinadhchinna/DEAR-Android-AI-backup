
package com.trinadh.dear

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var messageInput: EditText
    private lateinit var chatArea: LinearLayout
    private lateinit var sendButton: Button
    private lateinit var scroll: ScrollView

    private val workerUrl =
        "https://trinadh-ai-brain.valleputrinadh5.workers.dev/chat"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.rgb(15, 18, 32))
        }

        val title = TextView(this).apply {
            text = "DEAR AI ✦"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "Connecting to your AI..."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        chatArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 20, 8, 20)
        }

        scroll = ScrollView(this).apply {
            addView(chatArea)
        }

        messageInput = EditText(this).apply {
            hint = "Talk to Dear..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setSingleLine(false)
        }

        sendButton = Button(this).apply {
            text = "SEND"
            setOnClickListener {
                val message = messageInput.text.toString().trim()
                if (message.isNotEmpty()) {
                    messageInput.text.clear()
                    sendMessage(message)
                }
            }
        }

        root.addView(title)
        root.addView(status)

        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        root.addView(messageInput)
        root.addView(sendButton)

        setContentView(root)

        addChat("Dear: Namaste! I am Dear.")
        addChat("నీకు ఎలా సహాయం చేయాలి?")

        checkConnection()
    }

    private fun addChat(message: String) {
        val text = TextView(this).apply {
            this.text = message
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(12, 12, 12, 12)
        }

        chatArea.addView(text)
        scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    private fun checkConnection() {
        Thread {
            try {
                val connection =
                    URL(workerUrl).openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val response = connection.inputStream.bufferedReader().use {
                    it.readText()
                }

                connection.disconnect()

                val json = JSONObject(response)
                val online = json.optString("status") == "online"

                runOnUiThread {
                    status.text = if (online) {
                        "AI Brain Connected ✓"
                    } else {
                        "AI connection needs checking"
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Connection unavailable"
                }
            }
        }.start()
    }

    private fun sendMessage(message: String) {
        addChat("You: $message")

        sendButton.isEnabled = false
        status.text = "Dear is thinking..."

        Thread {
            var answer = ""

            try {
                val connection =
                    URL(workerUrl).openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 60000
                connection.doOutput = true
                connection.setRequestProperty(
                    "Content-Type", "application/json"
                )

                val request = JSONObject()
                request.put("message", message)

                connection.outputStream.use {
                    it.write(request.toString().toByteArray(Charsets.UTF_8))
                }

                val code = connection.responseCode

                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use {
                    it.readText()
                }

                val json = JSONObject(response)

                answer = if (code in 200..299) {
                    json.optString("reply", "No reply received.")
                } else {
                    json.optString(
                        "error",
                        "Server error: HTTP $code"
                    )
                }

                connection.disconnect()

            } catch (e: Exception) {
                answer = "Connection error: ${e.message}"
            }

            runOnUiThread {
                addChat("Dear: $answer")
                status.text = "Your personal AI assistant"
                sendButton.isEnabled = true
            }
        }.start()
    }
}
