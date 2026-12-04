package ru.anzhey.foodagent

import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowInsets
import android.view.inputmethod.InputMethodManager
import android.widget.*
import android.window.OnBackInvokedDispatcher

class MainActivity : Activity() {
    private val chats by lazy { loadChats(assets) }
    private val adapter by lazy { HistoryAdapter(chats) }
    private val current get() = chats[adapter.selected]
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var history: ListView
    private lateinit var scroll: ScrollView
    private lateinit var messages: LinearLayout
    private lateinit var input: EditText
    private lateinit var send: ImageButton
    private lateinit var navigation: ImageButton
    private var inHistory = false
    private var openedFromHistory = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            findViewById<View>(R.id.root).setOnApplyWindowInsetsListener { view, insets ->
                val edges = insets.getInsets(WindowInsets.Type.systemBars() or
                    WindowInsets.Type.displayCutout() or WindowInsets.Type.ime())
                view.setPadding(edges.left, edges.top, edges.right, edges.bottom)
                insets
            }
        }
        history = findViewById(R.id.history)
        scroll = findViewById(R.id.scroll)
        messages = findViewById(R.id.messages)
        input = findViewById(R.id.draft)
        send = findViewById(R.id.send)
        navigation = findViewById(R.id.navigation)
        history.adapter = adapter
        history.setOnItemClickListener { _, _, index, _ ->
            adapter.selected = index
            openedFromHistory = true
            showHistory(false)
            input.setText(current.draft)
            input.setSelection(input.length())
            displayChat()
        }
        navigation.setOnClickListener { showHistory(!inHistory) }
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                current.draft = s.toString()
                updateSendButton()
            }
        })
        send.setOnClickListener { sendMessage() }
        updateSendButton()
        displayChat()
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) { navigateBack() }
        }
    }

    private fun updateSendButton() {
        send.isEnabled = input.text.isNotBlank()
        send.setBackgroundResource(if (send.isEnabled) R.drawable.enabled else R.drawable.disabled)
    }

    @Deprecated("Для Android до версии 13")
    override fun onBackPressed() = navigateBack()

    private fun navigateBack() {
        when {
            inHistory -> showHistory(false)
            openedFromHistory -> showHistory(true)
            else -> finish()
        }
    }

    private fun showHistory(show: Boolean) {
        inHistory = show
        if (show) {
            openedFromHistory = false
            getSystemService(InputMethodManager::class.java)
                .hideSoftInputFromWindow(input.windowToken, 0)
            input.clearFocus()
            adapter.notifyDataSetChanged()
        }
        history.visibility = if (show) View.VISIBLE else View.GONE
        scroll.visibility = if (show) View.GONE else View.VISIBLE
        findViewById<View>(R.id.composer).visibility = scroll.visibility
        val title = findViewById<TextView>(R.id.title)
        title.text = if (show) "История чатов" else "FoodAgent"
        title.setCompoundDrawablesRelativeWithIntrinsicBounds(if (show) 0 else R.drawable.chef, 0, 0, 0)
        navigation.setImageResource(if (show) R.drawable.back else R.drawable.menu)
        navigation.contentDescription = if (show) "Назад" else "История чатов"
    }

    private fun addMessage(message: Message): TextView {
        val layout = if (message.user) R.layout.user_message else R.layout.agent_message
        val row = layoutInflater.inflate(layout, messages, false) as TextView
        row.text = message.text
        messages.addView(row)
        if (message.hasRecipe) messages.addView(createRecipeCard(messages, current))
        return row
    }

    private fun addIndicator() {
        addMessage(Message("FoodAgent печатает…", false)).setTextColor(Color.DKGRAY)
    }

    private fun displayChat() {
        messages.removeAllViews()
        current.messages.forEach { addMessage(it) }
        if (current.pending != null) addIndicator()
        scroll.post {
            if (current.messages.size > 3) scroll.fullScroll(View.FOCUS_DOWN)
            else scroll.scrollTo(0, 0)
        }
    }

    private fun sendMessage() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) return
        val chat = current
        chat.pending?.let {
            handler.removeCallbacks(it)
            messages.removeViewAt(messages.childCount - 1)
        }
        val message = Message(text, true)
        chat.append(message)
        addMessage(message)
        input.text.clear()
        addIndicator()
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
        val reply = Runnable {
            val answer = if (text.contains("врем", true) || text.contains("минут", true))
                chat.recipe.getString("info") else chat.tip
            chat.pending = null
            val response = Message(answer, false)
            chat.append(response)
            if (chat === current) {
                messages.removeViewAt(messages.childCount - 1)
                addMessage(response)
                scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
            }
            adapter.notifyDataSetChanged()
        }
        chat.pending = reply
        handler.postDelayed(reply, 1800)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
