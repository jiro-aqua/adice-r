package jp.gr.aqua.adice

import android.app.SearchManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.findNavController
import androidx.navigation.ui.setupActionBarWithNavController
import jp.gr.aqua.adice.model.ContextModel
import kotlinx.coroutines.InternalCoroutinesApi
import java.net.URLDecoder

@InternalCoroutinesApi
class MainActivity : AppCompatActivity() {

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ContextModel.initialize(this)
        setContentView(R.layout.activity_main)

        setupEdgeToEdge()

        val navController = findNavController(R.id.nav_host_fragment)
        setupActionBarWithNavController(navController)

        if ( savedInstanceState == null ) {
            val text = getWordFromIntent(intent)
            val args = Bundle().apply { putString("text", text) }
            navController.navigate(R.id.adiceFragment, args)
        }
    }

    override fun onSupportNavigateUp() = findNavController(R.id.nav_host_fragment).navigateUp()

    private fun setupEdgeToEdge() {
        val statusBarSpacer = findViewById<View>(R.id.statusBarSpacer)
        val navigationBarSpacer = findViewById<View>(R.id.navigationBarSpacer)

        val actionBarHeight = run {
            val typedArray = theme.obtainStyledAttributes(intArrayOf(android.R.attr.actionBarSize))
            val height = typedArray.getDimensionPixelSize(0, 0)
            typedArray.recycle()
            height
        }

        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { _, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())

            statusBarSpacer.layoutParams.height = insets.top + actionBarHeight
            statusBarSpacer.requestLayout()

            navigationBarSpacer.layoutParams.height = insets.bottom
            navigationBarSpacer.requestLayout()

            windowInsets
        }
    }

    private fun getWordFromIntent(intent : Intent?) : String
    {
        // intentからのデータ取得
        intent?.let{
            // intentからのデータ取得
            when( intent.action ){
                Intent.ACTION_SEND->intent.extras?.getString(Intent.EXTRA_TEXT)
                Intent.ACTION_SEARCH->intent.extras?.getString(SearchManager.QUERY)
                "org.chromium.arc.intent.action.VIEW",
                Intent.ACTION_VIEW->URLDecoder.decode(intent.data.toString().substring(6),"utf-8")
                else->null
            }?.let{
                val pos = it.indexOf("\n")
                return if (pos > 0) {
                    it.substring(0, pos)
                }else{
                    it
                }
            }
        }
        return ""
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val newKeyEvent =
            if (event != null && event.keyCode == KeyEvent.KEYCODE_ESCAPE) {
                KeyEvent(event.action, KeyEvent.KEYCODE_BACK)
            } else {
                event
            }
        return super.dispatchKeyEvent(newKeyEvent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val text = getWordFromIntent(intent)
        val args = Bundle().apply { putString("text", text) }
        Log.d("====","onNewIntent $args")
        val navController = findNavController(R.id.nav_host_fragment)
        navController.navigate(R.id.adiceFragment, args)
    }
}
