package com.buildapptest.bitcoinpulse.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import android.widget.Toast
import com.buildapptest.bitcoinpulse.R
import com.buildapptest.bitcoinpulse.data.Format
import com.buildapptest.bitcoinpulse.data.Snapshot
import java.text.NumberFormat
import java.util.Locale

/** The smallest widget shares the existing worker, cache and per-instance currency storage. */
class MiniWidget : PulseWidget() {
    companion object {
        const val OPEN_WIDGETS = "open-mini-widgets"
        const val WIDGET_ID = "mini-widget-id"
        fun ids(context: Context): IntArray = AppWidgetManager.getInstance(context)
            .getAppWidgetIds(ComponentName(context,MiniWidget::class.java))

        internal fun showingPrice(context: Context,id: Int) = context.getSharedPreferences("widget-options",0).getBoolean("mini-show-price-$id",false)
        internal fun toggle(context: Context,id: Int): Boolean {
            if(id !in WidgetSizing.ids(context) || WidgetSizing.sizes(context,id).none { WidgetSizing.mode(it.width.toInt(),it.height.toInt())==WidgetMode.MINI })return false
            context.getSharedPreferences("widget-options",0).edit().putBoolean("mini-show-price-$id",!showingPrice(context,id)).apply()
            return true
        }
        fun pin(context: Context) {
            val manager=AppWidgetManager.getInstance(context)
            if(manager.isRequestPinAppWidgetSupported && manager.requestPinAppWidget(ComponentName(context,MiniWidget::class.java),null,null)) return
            Toast.makeText(context,"Touch and hold your home screen, choose Widgets, then select Bitcoin Pulse · Mini 1×1.",Toast.LENGTH_LONG).show()
        }

        internal fun price(value: Double?,currency: String): String {
            val symbol=if(currency=="USD")"$" else "€"
            if(value==null) return "$symbol —"
            val compact=value>=1000
            val number=NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits=if(compact)1 else 0 }
            return "$symbol ${number.format(if(compact)value/1000 else value)}${if(compact)"k" else ""}"
        }

        internal fun views(context: Context,id: Int,snapshot: Snapshot,width: Int,height: Int,now: Long,busy: Boolean=false): RemoteViews {
            val views=RemoteViews(context.packageName,R.layout.widget_mini)
            val scale=context.resources.configuration.fontScale.coerceAtLeast(.5f)
            val density=context.resources.displayMetrics.density
            val inset=if(minOf(width,height)<60)4 else 6
            fun fit(text: String,desired: Float) = WidgetText.fit(context,text,desired,width-2*inset)
            val block=WidgetAppearance.number(snapshot.block.value?.height)
            val fee="${WidgetAppearance.fee(snapshot.fees.value?.next)} sat/vB"
            val quote=price(snapshot.quote?.price,snapshot.currency)
            val showingPrice=showingPrice(context,id)
            val primary=if(showingPrice)quote else if(snapshot.block.value==null)block else "#$block"
            val secondary=if(showingPrice)block else quote
            val growth=(minOf(width,height)/80f).coerceIn(1f,1.5f)
            val blockSize=fit(primary,(if(width<76)15f else 17f)*growth)
            val feeSize=fit(fee,(if(width<76)12f else 14f)*growth)
            val priceSize=fit(secondary,12f*growth)
            val labelSize=fit(if(showingPrice)"BTC/${snapshot.currency} · old" else "Block · old",(if(width<76)9f else 10f)*growth)
            val showPrice=width>=96 && height>=96 && height>=2*inset+(labelSize+blockSize+feeSize+priceSize)*scale*1.2f+6
            val showLabel=height>=2*inset+(labelSize+blockSize+feeSize)*scale*1.2f+4
            val sources=listOf(snapshot.fees)+(if(showingPrice)listOf(snapshot.prices)else listOf(snapshot.block))+(if(showPrice)if(showingPrice)listOf(snapshot.block)else listOf(snapshot.prices)else emptyList())
            val old=sources.any { it.value!=null && (it.error!=null || it.isStale(now)) }
            views.setViewPadding(R.id.mini_root,(inset*density).toInt(),(inset*density).toInt(),(inset*density).toInt(),(inset*density).toInt())
            val label=if(showingPrice)"BTC/${snapshot.currency}" else "Block"
            views.setTextViewText(R.id.mini_label,if(old)"$label · old" else label)
            views.setTextViewText(R.id.mini_height,primary)
            views.setTextColor(R.id.mini_height,android.graphics.Color.parseColor(if(showingPrice)"#F7FAFF" else "#43DBF8"))
            views.setTextViewText(R.id.mini_fee,fee)
            views.setTextViewText(R.id.mini_price,secondary)
            views.setTextColor(R.id.mini_price,android.graphics.Color.parseColor(if(showingPrice)"#43DBF8" else "#F7FAFF"))
            for((view,size) in listOf(R.id.mini_label to labelSize,R.id.mini_height to blockSize,R.id.mini_fee to feeSize,R.id.mini_price to priceSize))
                views.setTextViewTextSize(view,TypedValue.COMPLEX_UNIT_SP,size)
            views.setViewVisibility(R.id.mini_price,if(showPrice)View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.mini_label,if(showLabel && old)View.VISIBLE else View.GONE)
            val status=when { busy || snapshot.refreshing->"Refreshing data";old->"Cached or older data";else->"Last updated ${Format.time(sources.minOf { it.fetchedAt })}" }
            views.setContentDescription(R.id.mini_root,"Block $block. Estimated next-block fee: $fee. Bitcoin price ${Format.preciseMoney(snapshot.quote?.price,snapshot.currency)}. $status. Tap to show ${if(showingPrice)"block height" else "BTC price"} first.")
            if(id!=AppWidgetManager.INVALID_APPWIDGET_ID) {
                val toggle=Intent(context,PulseWidget::class.java).setAction(WidgetUpdates.MINI_DISPLAY).setData(Uri.parse("bitcoinpulse://widget/$id/mini-display"))
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
                views.setOnClickPendingIntent(R.id.mini_root,PendingIntent.getBroadcast(context,id,toggle,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            }
            return views
        }
    }
}
