package com.akcijehr.app.ui

import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.akcijehr.app.R
import com.akcijehr.app.databinding.ActivityFavoritesBinding
import com.akcijehr.app.db.AppDatabase
import com.akcijehr.app.db.FavoriteEntity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class FavoritesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritesBinding
    private lateinit var db: AppDatabase
    private lateinit var adapter: FavoriteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = getString(R.string.nav_favorites)
        }

        db = AppDatabase.getDatabase(this)

        adapter = FavoriteAdapter { favorite ->
            lifecycleScope.launch {
                db.favoriteDao().deleteFavoriteById(favorite.dealId)
                Snackbar.make(binding.root, "Uklonjeno iz favorita", Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.rvFavorites.layoutManager = LinearLayoutManager(this)
        binding.rvFavorites.adapter = adapter

        lifecycleScope.launch {
            db.favoriteDao().getAllFavorites().collect { favorites ->
                adapter.submitList(favorites)
                if (favorites.isEmpty()) {
                    binding.rvFavorites.visibility = View.GONE
                    binding.layoutEmpty.visibility = View.VISIBLE
                } else {
                    binding.rvFavorites.visibility = View.VISIBLE
                    binding.layoutEmpty.visibility = View.GONE
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { finish(); return true }
        return super.onOptionsItemSelected(item)
    }
}


class FavoriteAdapter(
    private val onRemoveClick: (FavoriteEntity) -> Unit
) : androidx.recyclerview.widget.ListAdapter<FavoriteEntity, FavoriteAdapter.FavViewHolder>(
    object : androidx.recyclerview.widget.DiffUtil.ItemCallback<FavoriteEntity>() {
        override fun areItemsTheSame(a: FavoriteEntity, b: FavoriteEntity) = a.dealId == b.dealId
        override fun areContentsTheSame(a: FavoriteEntity, b: FavoriteEntity) = a == b
    }
) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite, parent, false)
        return FavViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FavViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(fav: FavoriteEntity) {
            itemView.findViewById<TextView>(R.id.tvFavEmoji).text = fav.emoji
            itemView.findViewById<TextView>(R.id.tvFavName).text = fav.name
            itemView.findViewById<TextView>(R.id.tvFavStore).text = fav.storeName
            itemView.findViewById<TextView>(R.id.tvFavNewPrice).text =
                String.format("%.2f €", fav.newPrice)
            val tvOld = itemView.findViewById<TextView>(R.id.tvFavOldPrice)
            tvOld.text = String.format("%.2f €", fav.oldPrice)
            tvOld.paintFlags = tvOld.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            itemView.findViewById<TextView>(R.id.tvFavValid).text = "Do ${fav.validUntil}"

            val tvNote = itemView.findViewById<TextView>(R.id.tvFavNote)
            if (fav.note.isNotBlank()) {
                tvNote.visibility = View.VISIBLE
                tvNote.text = "📝 ${fav.note}"
            } else {
                tvNote.visibility = View.GONE
            }

            itemView.findViewById<View>(R.id.btnRemoveFavorite).setOnClickListener {
                onRemoveClick(fav)
            }
        }
    }
}
