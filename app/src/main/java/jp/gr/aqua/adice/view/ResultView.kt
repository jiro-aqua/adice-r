package jp.gr.aqua.adice.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.SparseIntArray
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.util.set
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import jp.gr.aqua.adice.R
import jp.gr.aqua.adice.databinding.ListRowFooterBinding
import jp.gr.aqua.adice.databinding.ListRowMoreBinding
import jp.gr.aqua.adice.databinding.ListRowNoneBinding
import jp.gr.aqua.adice.databinding.ListRowNoresultBinding
import jp.gr.aqua.adice.databinding.ListRowWordBinding
import jp.gr.aqua.adice.model.ResultModel
import java.util.*


class ResultView : RecyclerView {

    interface ResultClickListener {
        fun onResultClicked(view: View, position: Int)
        fun onResultLongClicked(view: View, position: Int): Boolean
    }

    private fun init(@Suppress("UNUSED_PARAMETER") context: Context) {
        isFocusable = true
        isFocusableInTouchMode = true
        setBackgroundColor(Color.WHITE)
    }

    constructor(context: Context) : super(context) {
        init(context)
    }

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle) {
        init(context)
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        init(context)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: MotionEvent): Boolean {
        requestFocus()
        return super.onTouchEvent(ev)
    }

    class ResultHolder(val binding: ViewBinding) : RecyclerView.ViewHolder(binding.root)

    class ResultAdapter(private val objects: ArrayList<ResultModel>, private val listener: ResultClickListener) : RecyclerView.Adapter<ResultHolder>() {
        companion object {
            private val LayoutResource = SparseIntArray()

            init {
                LayoutResource[ResultModel.Mode.WORD.mode] = R.layout.list_row_word
                LayoutResource[ResultModel.Mode.NONE.mode] = R.layout.list_row_none
                LayoutResource[ResultModel.Mode.NORESULT.mode] = R.layout.list_row_noresult
                LayoutResource[ResultModel.Mode.MORE.mode] = R.layout.list_row_more
                LayoutResource[ResultModel.Mode.FOOTER.mode] = R.layout.list_row_footer
            }

            private fun TextView.setItem(str: CharSequence?, tf: Typeface?, size: Int) {
                if (str.isNullOrEmpty()) {
                    visibility = View.GONE
                } else {
                    visibility = View.VISIBLE
                    text = str
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, size.toFloat())
                    typeface = tf
                }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultHolder {
            val inflater = LayoutInflater.from(parent.context)
            val binding = when (viewType) {
                ResultModel.Mode.WORD.mode -> ListRowWordBinding.inflate(inflater, parent, false)
                ResultModel.Mode.NONE.mode -> ListRowNoneBinding.inflate(inflater, parent, false)
                ResultModel.Mode.NORESULT.mode -> ListRowNoresultBinding.inflate(inflater, parent, false)
                ResultModel.Mode.MORE.mode -> ListRowMoreBinding.inflate(inflater, parent, false)
                ResultModel.Mode.FOOTER.mode -> ListRowFooterBinding.inflate(inflater, parent, false)
                else -> ListRowNoneBinding.inflate(inflater, parent, false)
            }
            return ResultHolder(binding)
        }

        override fun onBindViewHolder(holder: ResultHolder, position: Int) {
            val result = objects[position]
            val binding = holder.binding

            when (binding) {
                is ListRowWordBinding -> {
                    binding.ListIndex.setItem(result.index, result.indexFont, result.indexSize)
                    binding.ListPhone.setItem(result.phone, result.phoneFont, result.phoneSize)
                    binding.ListTrans.setItem(result.trans, result.transFont, result.transSize)
                    binding.ListSample.setItem(result.sample, result.sampleFont, result.sampleSize)
                    binding.rootLayout.setOnClickListener { v -> listener.onResultClicked(v, position) }
                    binding.rootLayout.setOnLongClickListener { v -> listener.onResultLongClicked(v, position) }
                }
                is ListRowMoreBinding -> {
                    binding.rootLayout.setOnClickListener { v -> listener.onResultClicked(v, position) }
                }
                is ListRowFooterBinding -> {
                    binding.ListIndex.setItem(result.index, result.indexFont, result.indexSize)
                }
                is ListRowNoneBinding -> {
                    binding.ListIndex.setItem(result.index, result.indexFont, result.indexSize)
                }
                is ListRowNoresultBinding -> {
                    // 固定テキストなので何もしない
                }
            }
        }

        override fun getItemCount(): Int = objects.size
        override fun getItemViewType(position: Int): Int = objects[position].mode.mode
    }
}
