package ru.anzhey.foodagent

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class HistoryAdapter(private val chats: List<Chat>) : BaseAdapter() {
    var selected = 0
    override fun getCount() = chats.size
    override fun getItem(position: Int) = chats[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val row = convertView ?: LayoutInflater.from(parent.context)
            .inflate(R.layout.history_row, parent, false)
        val chat = getItem(position)
        val active = position == selected
        row.setBackgroundResource(if (active) R.drawable.selected else 0)
        val topic = row.findViewById<TextView>(R.id.topic)
        topic.text = chat.title
        topic.setTextColor(Color.parseColor(if (active) "#496736" else "#252820"))
        row.findViewById<TextView>(R.id.time).text = chat.time
        row.findViewById<TextView>(R.id.preview).text = chat.messages.last().text
        return row
    }
}
