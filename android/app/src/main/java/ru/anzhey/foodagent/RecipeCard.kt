package ru.anzhey.foodagent

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

fun createRecipeCard(parent: ViewGroup, chat: Chat): View {
    val inflater = LayoutInflater.from(parent.context)
    val card = inflater.inflate(R.layout.recipe, parent, false)
    val recipe = chat.recipe
    card.findViewById<TextView>(R.id.name).text = recipe.getString("name")
    card.findViewById<TextView>(R.id.description).text = recipe.getString("description")
    card.findViewById<TextView>(R.id.info).text = recipe.getString("info")
    if (recipe.has("photo")) {
        val photo = card.findViewById<ImageView>(R.id.photo)
        val bitmap = parent.context.assets.open(recipe.getString("photo")).use {
            BitmapFactory.decodeStream(it)
        }
        photo.setImageBitmap(bitmap)
        if (bitmap.height > bitmap.width) {
            photo.layoutParams.height = (270 * photo.resources.displayMetrics.density).toInt()
        }
        photo.clipToOutline = true
        photo.contentDescription = recipe.getString("name")
        photo.visibility = View.VISIBLE
    }
    val ingredients = card.findViewById<LinearLayout>(R.id.ingredients)
    val items = recipe.getJSONArray("ingredients")
    for (i in 0 until items.length()) {
        val pair = items.getJSONArray(i)
        val row = inflater.inflate(R.layout.ingredient, ingredients, false)
        row.findViewById<TextView>(R.id.item).text = pair.getString(0)
        row.findViewById<TextView>(R.id.amount).text = pair.getString(1)
        ingredients.addView(row)
    }
    val steps = card.findViewById<TextView>(R.id.steps)
    val instructions = recipe.getJSONArray("steps")
    steps.text = (0 until instructions.length()).joinToString("\n\n") {
        "${it + 1}.  ${instructions.getString(it)}"
    }
    val toggle = card.findViewById<TextView>(R.id.toggle)
    fun update() {
        steps.visibility = if (chat.expanded) View.VISIBLE else View.GONE
        toggle.text = if (chat.expanded) "Скрыть приготовление" else "Показать приготовление"
        val arrow = if (chat.expanded) R.drawable.up else R.drawable.down
        toggle.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, arrow, 0)
    }
    update()
    toggle.setOnClickListener {
        chat.expanded = !chat.expanded
        update()
    }
    return card
}
