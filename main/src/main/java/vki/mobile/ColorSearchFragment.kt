package vki.mobile

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ColorSearchFragment : Fragment() {

    companion object {
        private const val TAG = "ColorSearch"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_color_search, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etColorName = view.findViewById<EditText>(R.id.etColorName)
        val btnSearch   = view.findViewById<Button>(R.id.btnSearch)
        val rvPalette   = view.findViewById<RecyclerView>(R.id.rvColorPalette)

        // Настраиваем список палитры
        rvPalette.layoutManager = LinearLayoutManager(requireContext())
        rvPalette.adapter = ColorAdapter(ColorData.colors.toList())

        // Обработка нажатия кнопки
        btnSearch.setOnClickListener {
            val input = etColorName.text.toString().trim().lowercase()
            val colorInt = ColorData.colors[input]

            if (colorInt != null) {
                btnSearch.setBackgroundColor(colorInt)
                Log.d(TAG, "Цвет \"$input\" найден: #${Integer.toHexString(colorInt)}")
            } else {
                Log.w(TAG, "Пользовательский цвет \"$input\" не найден")
            }
        }
    }
}