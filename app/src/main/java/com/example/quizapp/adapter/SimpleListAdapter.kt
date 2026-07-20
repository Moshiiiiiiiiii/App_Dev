package com.example.quizapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.quizapp.databinding.ItemSimpleRowBinding

data class SimpleRow(
    val title: String,
    val subtitle: String,
    val tag: Any? = null
)

class SimpleListAdapter(
    private var items: List<SimpleRow>,
    private val onClick: ((SimpleRow) -> Unit)? = null
) : RecyclerView.Adapter<SimpleListAdapter.RowViewHolder>() {

    class RowViewHolder(val binding: ItemSimpleRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder {
        val binding = ItemSimpleRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RowViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RowViewHolder, position: Int) {
        val item = items[position]
        holder.binding.textTitle.text = item.title
        holder.binding.textSubtitle.text = item.subtitle
        holder.binding.root.setOnClickListener { onClick?.invoke(item) }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<SimpleRow>) {
        items = newItems
        notifyDataSetChanged()
    }
}
