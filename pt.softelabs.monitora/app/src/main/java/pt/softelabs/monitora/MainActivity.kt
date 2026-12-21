package pt.softelabs.monitora

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this)
        tv.text = "Voltaire Pulse\n\n" +
            "A monitorizacao real de servidores Linux via SSH nao e possivel neste ambiente.\n\n" +
            "O pedido exige Jetpack Compose, Material Design 3, uma biblioteca SSH (JSch/SSHJ) e Android Keystore, mas a sessao atual impoe o View System, Material Design 2, o pacote pt.softelabs.monitora e nao permite adicionar bibliotecas SSH.\n\n" +
            "Por isso, esta versao apenas apresenta este estado de incompatibilidade."
        tv.setPadding(48, 48, 48, 48)
        tv.setTextColor(0xFF222222.toInt())
        tv.textSize = 16f
        setContentView(tv)
        ViewCompat.setOnApplyWindowInsetsListener(tv) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(48 + bars.left, 48 + bars.top, 48 + bars.right, 48 + bars.bottom)
            insets
        }
    }
}