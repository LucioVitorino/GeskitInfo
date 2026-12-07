
package ao.co.isptec.aplm.geskitinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ao.co.isptec.aplm.geskitinfo.presentation.demo.ComponentsDemoScreen
import ao.co.isptec.aplm.geskitinfo.ui.theme.GesKitInfoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GesKitInfoTheme {
                ComponentsDemoScreen()
            }
        }
    }
}
