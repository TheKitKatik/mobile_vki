package vki.mobile

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ColorAdapter(private val colorList: List<Pair<String, Int>>) :
    RecyclerView.Adapter<ColorAdapter.ColorViewHolder>() {

    class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val colorSwatch: View = itemView.findViewById(R.id.colorSwatch)
        val tvColorName: TextView = itemView.findViewById(R.id.tvColorName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_color, parent, false)
        return ColorViewHolder(view)
    }

    override fun onBindViewHolder(holder: ColorViewHolder, position: Int) {
        val (name, colorInt) = colorList[position]
        holder.colorSwatch.setBackgroundColor(colorInt)
        holder.tvColorName.text = name
    }

    override fun getItemCount() = colorList.size
}