package com.example.memoryflipcardgame
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.view.View
class MainActivity : AppCompatActivity() {
    private lateinit var winText: TextView
    private lateinit var gridLayout: GridLayout
    private lateinit var statusText: TextView
    private lateinit var resetBtn: Button

    private val handler = Handler(Looper.getMainLooper())

    private var firstCard: Button? = null
    private var secondCard: Button? = null

    private var isBusy = false
    private var matchesFound = 0

    private val icons = mutableListOf(
        "A","A","B","B","C","C","D","D",
        "E","E","F","F","G","G","H","H"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gridLayout = findViewById(R.id.gridLayout)
        statusText = findViewById(R.id.statusText)
        resetBtn = findViewById(R.id.resetBtn)
        winText = findViewById(R.id.winText)



        setupGame()

        resetBtn.setOnClickListener {
            setupGame()
        }
    }

    private fun setupGame() {
        gridLayout.removeAllViews()
        icons.shuffle()

        firstCard = null
        secondCard = null
        isBusy = false
        matchesFound = 0

        statusText.text = "Find all pairs!"

        for (i in 0 until 16) {
            val btn = Button(this)
            btn.text = ""
            btn.textSize = 24f
            btn.setBackgroundResource(R.drawable.card_back)

            val params = GridLayout.LayoutParams()
            val displayMetrics = resources.displayMetrics
            val screenWidth = displayMetrics.widthPixels

            val cardSize = screenWidth / 4 - 32  // 4 columns + margin adjustment

            params.width = cardSize
            params.height = cardSize
            params.setMargins(8,8,8,8)
            btn.layoutParams = params

            btn.setOnClickListener {
                onCardClicked(btn, icons[i])
            }

            gridLayout.addView(btn)
        }
    }

    private fun onCardClicked(button: Button, value: String) {
        if (isBusy || button == firstCard || button.text.isNotEmpty()) return

        button.text = value
        button.setBackgroundResource(R.drawable.card_front)

        if (firstCard == null) {
            firstCard = button
        } else {
            secondCard = button
            isBusy = true

            handler.postDelayed({
                checkMatch()
            }, 800)
        }
    }

    private fun checkMatch() {
        if (firstCard?.text == secondCard?.text) {
            matchesFound++

            firstCard?.isEnabled = false
            secondCard?.isEnabled = false

            if (matchesFound == 8) {
                showWinAndRestart()
            }

        } else {
            firstCard?.text = ""
            secondCard?.text = ""

            firstCard?.setBackgroundResource(R.drawable.card_back)
            secondCard?.setBackgroundResource(R.drawable.card_back)
        }

        firstCard = null
        secondCard = null
        isBusy = false
    }
    private fun showWinAndRestart() {
        winText.visibility = View.VISIBLE

        handler.postDelayed({
            winText.visibility = TextView.GONE
            setupGame()
        }, 2000) // 2 seconds delay
    }
}