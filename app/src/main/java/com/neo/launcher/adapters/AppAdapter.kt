package com.neo.launcher.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.neo.launcher.R
import com.neo.launcher.models.AppInfo
import com.neo.launcher.utils.IconLoader

class AppAdapter(
    private val iconSizePx: Int,
    private val verticalPadPx: Int,
    private val monochrome: Boolean,
    private val onAppClick: (AppInfo) -> Unit,
    private val onAppLongClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppAdapter.Holder>() {

    private var items: List<AppInfo> = emptyList()

    fun submit(list: List<AppInfo>) {
        items = list
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        view.setPadding(view.paddingLeft, verticalPadPx, view.paddingRight, verticalPadPx)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val app = items[position]
        holder.label.text = app.label
        val lp = holder.icon.layoutParams
        lp.width = iconSizePx
        lp.height = iconSizePx
        holder.icon.layoutParams = lp
        if (monochrome) holder.icon.setColorFilter(IconLoader.monoFilter) else holder.icon.clearColorFilter()
        IconLoader.load(app, iconSizePx, holder.icon)
        holder.itemView.setOnClickListener { onAppClick(app) }
        holder.itemView.setOnLongClickListener {
            onAppLongClick(app)
            true
        }
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.app_icon)
        val label: TextView = view.findViewById(R.id.app_label)
    }
}
