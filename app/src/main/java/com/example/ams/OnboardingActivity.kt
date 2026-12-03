package com.example.ams

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import android.widget.ImageView

private data class OnboardingPage(
    @DrawableRes val icon: Int,
    val title: String,
    val description: String
)

class OnboardingActivity : AppCompatActivity() {

    private val pages = listOf(
        OnboardingPage(
            R.drawable.splash1,
            "Administrasi Terintegrasi",
            "Mendukung tata kelola persuratan yang efektif."
        ),
        OnboardingPage(
            R.drawable.splash2,
            "Proses cepat & transparan",
            "Pantau status persuratan secara real-time dan temukan informasi yang kamu perlukan."
        ),
        OnboardingPage(
            R.drawable.splash3,
            "Akuntabel & terdokumentasi",
            "Setiap surat dan aset tercatat aman, rapi, dan mudah ditelusuri."
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        val pager = findViewById<ViewPager2>(R.id.viewPager)
        val title = findViewById<TextView>(R.id.tvTitle)
        val description = findViewById<TextView>(R.id.tvDescription)
        val skip = findViewById<Button>(R.id.btnSkip)
        val next = findViewById<Button>(R.id.btnNext)

        pager.adapter = object : androidx.recyclerview.widget.RecyclerView.Adapter<PageHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageHolder {
                val view = layoutInflater.inflate(R.layout.item_onboarding, parent, false)
                return PageHolder(view)
            }

            override fun onBindViewHolder(holder: PageHolder, position: Int) {
                holder.bind(pages[position])
            }

            override fun getItemCount(): Int = pages.size
        }

        fun showPage(position: Int) {
            val page = pages[position]
            title.text = page.title
            description.text = page.description
            skip.visibility = if (position == pages.lastIndex) android.view.View.INVISIBLE else android.view.View.VISIBLE
            next.text = if (position == pages.lastIndex) "Mulai" else "Lanjut"
        }

        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = showPage(position)
        })
        showPage(0)

        skip.setOnClickListener { openMain() }
        next.setOnClickListener {
            if (pager.currentItem < pages.lastIndex) {
                pager.currentItem += 1
            } else {
                openMain()
            }
        }
    }

    private fun openMain() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private class PageHolder(root: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(root) {
        fun bind(page: OnboardingPage) {
            itemView.findViewById<ImageView>(R.id.ivIllustration).setImageResource(page.icon)
        }
    }
}
