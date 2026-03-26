package com.akcijehr.app.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.akcijehr.app.R
import com.akcijehr.app.adapter.DealAdapter
import com.akcijehr.app.databinding.ActivityMainBinding
import com.akcijehr.app.model.Category
import com.akcijehr.app.model.Deal
import com.akcijehr.app.model.DealRepository
import com.akcijehr.app.model.Store
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity(), SearchFragment.SearchListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dealAdapter: DealAdapter

    private var selectedCategory: Category = Category.SVE
    private var selectedStore: Store? = null
    private var searchQuery: String = ""
    private var filterMinDiscount: Int = 0
    private var filterStoreName: String = ""
    private var isFragmentVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupCategoryChips()
        setupStoreChips()
        setupSearchInput()
        setupButtons()
        setupBottomNavigation()
        updateDeals()
    }

    private fun setupRecyclerView() {
        dealAdapter = DealAdapter { deal -> openDealDetail(deal) }
        binding.rvDeals.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = dealAdapter
        }
    }


    private fun setupSearchInput() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString() ?: ""
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }


    private fun setupButtons() {
        binding.btnSearch.setOnClickListener {
            updateDeals()
            toggleSearchFragment()
        }

        binding.btnClear.setOnClickListener {
            showClearFilterDialog()
        }
    }


    private fun showClearFilterDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialog_filter_title))
            .setMessage("Sigurno želiš ukloniti sve filtre i prikazati sve akcije?")
            .setIcon(R.drawable.ic_empty_cart)
            .setNegativeButton(getString(R.string.dialog_cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton(getString(R.string.dialog_ok)) { _, _ ->
                clearAllFilters()
            }
            .show()
    }

    private fun clearAllFilters() {
        binding.etSearch.text?.clear()
        searchQuery = ""
        filterMinDiscount = 0
        filterStoreName = ""
        selectedCategory = Category.SVE
        selectedStore = null

        (binding.chipGroupCategories.getChildAt(0) as? Chip)?.isChecked = true
        (binding.chipGroupStores.getChildAt(0) as? Chip)?.isChecked = true

        hideSearchFragment()
        updateDeals()
    }


    private fun toggleSearchFragment() {
        if (isFragmentVisible) hideSearchFragment() else showSearchFragment()
    }

    private fun showSearchFragment() {
        binding.fragmentContainer.visibility = View.VISIBLE
        isFragmentVisible = true
        if (supportFragmentManager.findFragmentByTag("SEARCH_FRAGMENT") == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, SearchFragment.newInstance(), "SEARCH_FRAGMENT")
                .commit()
        }
    }

    private fun hideSearchFragment() {
        binding.fragmentContainer.visibility = View.GONE
        isFragmentVisible = false
        supportFragmentManager.findFragmentByTag("SEARCH_FRAGMENT")?.let {
            supportFragmentManager.beginTransaction().remove(it).commit()
        }
    }


    override fun onFilterApplied(storeName: String, minDiscount: Int) {
        filterStoreName = storeName
        filterMinDiscount = minDiscount
        hideSearchFragment()
        updateDeals()
    }

    override fun onFilterReset() {
        filterStoreName = ""
        filterMinDiscount = 0
        updateDeals()
    }


    private fun setupCategoryChips() {
        Category.values().forEach { category ->
            val chip = Chip(this).apply {
                text = category.displayName
                isCheckable = true
                isChecked = category == Category.SVE
                setChipBackgroundColorResource(R.color.chip_background_selector)
                setTextColor(resources.getColorStateList(R.color.chip_text_selector, theme))
                chipStrokeWidth = 1f
                setChipStrokeColorResource(R.color.chip_stroke_selector)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) { selectedCategory = category; updateDeals() }
                }
            }
            binding.chipGroupCategories.addView(chip)
        }
    }

    private fun setupStoreChips() {
        Chip(this).apply {
            text = getString(R.string.all_stores)
            isCheckable = true; isChecked = true
            setChipBackgroundColorResource(R.color.chip_background_selector)
            setTextColor(resources.getColorStateList(R.color.chip_text_selector, theme))
            chipStrokeWidth = 1f
            setChipStrokeColorResource(R.color.chip_stroke_selector)
            setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) { selectedStore = null; updateDeals() }
            }
            binding.chipGroupStores.addView(this)
        }

        Store.values().forEach { store ->
            Chip(this).apply {
                text = store.displayName
                isCheckable = true
                setChipBackgroundColorResource(R.color.chip_background_selector)
                setTextColor(resources.getColorStateList(R.color.chip_text_selector, theme))
                chipStrokeWidth = 1f
                setChipStrokeColorResource(R.color.chip_stroke_selector)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) { selectedStore = store; updateDeals() }
                }
                binding.chipGroupStores.addView(this)
            }
        }
    }


    private fun updateDeals() {
        var filtered = DealRepository.filterDeals(
            category = selectedCategory,
            store = selectedStore,
            searchQuery = searchQuery
        )
        if (filterMinDiscount > 0) {
            filtered = filtered.filter { it.discountPercent >= filterMinDiscount }
        }
        if (filterStoreName.isNotBlank()) {
            filtered = filtered.filter {
                it.store.displayName.contains(filterStoreName, ignoreCase = true)
            }
        }

        dealAdapter.submitList(filtered)
        binding.tvDealCount.text = "${filtered.size} artikla"

        if (filtered.isEmpty()) {
            binding.rvDeals.visibility = View.GONE
            binding.layoutEmpty.visibility = View.VISIBLE
        } else {
            binding.rvDeals.visibility = View.VISIBLE
            binding.layoutEmpty.visibility = View.GONE
        }
    }


    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_favorites -> {
                    startActivity(Intent(this, FavoritesActivity::class.java))
                    binding.bottomNav.selectedItemId = R.id.nav_home
                    true
                }
                R.id.nav_map -> {
                    startActivity(Intent(this, MapActivity::class.java))
                    binding.bottomNav.selectedItemId = R.id.nav_home
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    binding.bottomNav.selectedItemId = R.id.nav_home
                    true
                }
                else -> false
            }
        }
    }

    private fun openDealDetail(deal: Deal) {
        startActivity(
            Intent(this, DealDetailActivity::class.java)
                .putExtra(DealDetailActivity.EXTRA_DEAL_ID, deal.id)
        )
    }
}
