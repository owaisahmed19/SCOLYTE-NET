package com.example.barkbattle.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.barkbattle.R
import com.example.barkbattle.databinding.ItemLanguageBinding
import com.example.barkbattle.dataclass.LanguageDataClass
import com.example.barkbattle.utils.extensions.setVisibilityInVisible
import com.example.barkbattle.utils.objfuns.ObjFun.language


class LanguageAdapter(private val context: Context, val callback: (String, Int) -> Unit) :
    RecyclerView.Adapter<LanguageAdapter.ViewHolder>() {

    private var items: List<LanguageDataClass> = emptyList()

    init {
        items = language
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLanguageBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding, callback)
    }

    fun setLanguageSelection(code: String) {
        items.forEach {
            it.languageSelected = (it.languageCode == code)
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position, items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(val view: ItemLanguageBinding, val callback: (String, Int) -> Unit) :
        RecyclerView.ViewHolder(view.root) {
        fun bind(position: Int, item: LanguageDataClass) {
            view.apply {

                if (position == 14) {
                    viewLanguage.setVisibilityInVisible()
                }

                tvLanguageName.text = item.languageName
                iconLanguageSelection.setImageResource(if (item.languageSelected) R.drawable.icon_language_selected else R.drawable.icon_language_unselected)

                root.setOnClickListener {
                    callback.invoke(item.languageCode, position)
                }
            }
        }
    }
}