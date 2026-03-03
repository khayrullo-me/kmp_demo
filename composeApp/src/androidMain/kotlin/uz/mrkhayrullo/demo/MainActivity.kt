package uz.mrkhayrullo.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.fragment.app.FragmentActivity
import uz.mrkhayrullo.demo.navigation.AppNavigation
import java.lang.ref.WeakReference

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        ActivityProvider.set(this)                  // ✅ this = FragmentActivity, cast shart emas

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            AppNavigation()

        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}

// ActivityProvider.kt
object ActivityProvider {
    private var activityRef: WeakReference<FragmentActivity>? = null

    val currentActivity: FragmentActivity?
        get() = activityRef?.get()

    fun set(activity: FragmentActivity) {   // ✅ cast yo'q, to'g'ridan FragmentActivity
        activityRef = WeakReference(activity)
    }

    fun clear() {
        activityRef = null
    }
}