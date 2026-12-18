package com.tarsem.aradhanakirasoi

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

/** किराना / इवेंट / टेंट / नई प्राइस की सूची दिखाने वाला साझा एडाप्टर। */
class RowAdapter(
    private val act: Activity,
    private val data: List<Any>,
    private val binder: (item: Any, views: Views) -> Unit
) : BaseAdapter() {

    class Views(
        val card: View,
        val check: TextView,
        val name: TextView,
        val sub: TextView,
        val edit: TextView
    )

    override fun getCount(): Int = data.size
    override fun getItem(i: Int): Any = data[i]
    override fun getItemId(i: Int): Long = i.toLong()
    override fun getViewTypeCount(): Int = 2
    override fun getItemViewType(i: Int): Int = if (data[i] is String) 0 else 1

    override fun getView(pos: Int, cv: View?, parent: ViewGroup): View {
        val o = data[pos]
        if (o is String) {
            val view = cv ?: LayoutInflater.from(act).inflate(R.layout.item_section, parent, false)
            view.findViewById<TextView>(R.id.section_title).text = o
            return view
        }
        val view: View
        val v: Views
        if (cv == null) {
            view = LayoutInflater.from(act).inflate(R.layout.item_row, parent, false)
            v = Views(
                card = view.findViewById(R.id.row_card),
                check = view.findViewById(R.id.row_check),
                name = view.findViewById(R.id.row_name),
                sub = view.findViewById(R.id.row_sub),
                edit = view.findViewById(R.id.row_edit)
            )
            view.tag = v
        } else {
            view = cv
            v = cv.tag as Views
        }
        binder(o, v)
        return view
    }
}
