
package com.trinadh.dear

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var messageInput: EditText
    private lateinit var chatArea: LinearLayout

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
            text = "Your personal AI assistant"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        chatArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 20, 8, 20)
        }

        val scroll = ScrollView(this).apply {
            addView(chatArea)
        }

        messageInput = EditText(this).apply {
            hint = "Talk to Dear..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setSingleLine(false)
        }

        val sendButton = Button(this).apply {
            text = "Send"
            setOnClickListener {
                val message = messageInput.text.toString().trim()
                if (message.isNotEmpty()) {
                    addChat("You: $message")
                    addChat("Dear: AI connection will be added next.")
                    messageInput.text.clear()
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

        addChat("Namaste! I am Dear.")
        addChat("నీకు ఎలా సహాయం చేయాలి?")
    }

    private fun addChat(message: String) {
        val text = TextView(this).apply {
            this.text = message
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(12, 12, 12, 12)
        }
        chatArea.addView(text)
    }
}
