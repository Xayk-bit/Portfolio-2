package com.akcijehr.app.ui

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.akcijehr.app.R
import com.akcijehr.app.databinding.ActivityDealDetailBinding
import com.akcijehr.app.db.AppDatabase
import com.akcijehr.app.db.FavoriteEntity
import com.akcijehr.app.model.DealRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class DealDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDealDetailBinding
    private lateinit var db: AppDatabase
    private var dealId: Int = -1
    private var isFavorite: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDealDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        setupToolbar()

        dealId = intent.getIntExtra(EXTRA_DEAL_ID, -1)
        val deal = DealRepository.getAllDeals().find { it.id == dealId }
        if (deal == null) { finish(); return }

        binding.tvDetailEmoji.text = deal.emoji
        binding.tvDetailName.text = deal.name
        binding.tvDetailDiscount.text = "-${deal.discountPercent}%"
        binding.tvDetailNewPrice.text = String.format("%.2f €", deal.newPrice)
        binding.tvDetailOldPrice.text = String.format("%.2f €", deal.oldPrice)
        binding.tvDetailOldPrice.paintFlags =
            binding.tvDetailOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        binding.tvDetailStore.text = deal.store.displayName
        binding.tvDetailCategory.text = deal.category.displayName
        binding.tvDetailValid.text = "Do ${deal.validUntil}"
        val saving = deal.oldPrice - deal.newPrice
        binding.tvDetailSaving.text = String.format("Uštedite %.2f €", saving)

        lifecycleScope.launch {
            isFavorite = db.favoriteDao().isFavorite(dealId)
            updateFavoriteButton()
        }

        binding.btnAddToFavorites.setOnClickListener {
            val note = binding.etNote.text?.toString()?.trim() ?: ""
            lifecycleScope.launch {
                if (isFavorite) {
                    db.favoriteDao().deleteFavoriteById(dealId)
                    isFavorite = false
                    updateFavoriteButton()
                    Snackbar.make(binding.root, "Uklonjeno iz favorita", Snackbar.LENGTH_SHORT).show()
                } else {
                    val entity = FavoriteEntity(
                        dealId    = deal.id,
                        name      = deal.name,
                        storeName = deal.store.displayName,
                        categoryName = deal.category.displayName,
                        emoji     = deal.emoji,
                        newPrice  = deal.newPrice,
                        oldPrice  = deal.oldPrice,
                        validUntil = deal.validUntil,
                        note      = note
                    )
                    db.favoriteDao().insertFavorite(entity)
                    isFavorite = true
                    updateFavoriteButton()
                    Snackbar.make(binding.root, "✓ Dodano u favorite!", Snackbar.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnShare.setOnClickListener {
            val shareText = buildString {
                append("🛒 ${deal.name}\n")
                append("🏪 ${deal.store.displayName}\n")
                append("💰 ${String.format("%.2f €", deal.newPrice)}")
                append(" (bilo ${String.format("%.2f €", deal.oldPrice)})\n")
                append("🏷️ -${deal.discountPercent}% popust!\n")
                append("📅 Vrijedi do: ${deal.validUntil}\n")
                append("\nNađeno na AkcijeHR aplikaciji!")
            }
            startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    },
                    getString(R.string.btn_share)
                )
            )
        }
    }

    private fun updateFavoriteButton() {
        if (isFavorite) {
            binding.btnAddToFavorites.text = "★ Ukloni iz favorita"
        } else {
            binding.btnAddToFavorites.text = getString(R.string.btn_add_to_favorites)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.detail_title)
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { onBackPressedDispatcher.onBackPressed(); return true }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_DEAL_ID = "extra_deal_id"
    }
}
