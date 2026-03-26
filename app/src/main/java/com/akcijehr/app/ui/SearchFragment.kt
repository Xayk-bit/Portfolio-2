package com.akcijehr.app.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.akcijehr.app.databinding.FragmentSearchBinding

class SearchFragment : Fragment() {

    interface SearchListener {
        fun onFilterApplied(storeName: String, minDiscount: Int)
        fun onFilterReset()
    }

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private var listener: SearchListener? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is SearchListener) {
            listener = context
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Button 3: Primijeni filtar
        binding.btnApplyFilter.setOnClickListener {
            val storeName = binding.etStoreFilter.text?.toString()?.trim() ?: ""
            val minDiscountStr = binding.etMinDiscount.text?.toString()?.trim() ?: "0"
            val minDiscount = minDiscountStr.toIntOrNull() ?: 0

            // Validacija
            if (minDiscount < 0 || minDiscount > 100) {
                binding.tilMinDiscount.error = "Unesite vrijednost između 0 i 100"
                return@setOnClickListener
            }
            binding.tilMinDiscount.error = null

            listener?.onFilterApplied(storeName, minDiscount)
        }

        // Button 4: Resetiraj filtar
        binding.btnResetFilter.setOnClickListener {
            binding.etStoreFilter.text?.clear()
            binding.etMinDiscount.text?.clear()
            binding.tilMinDiscount.error = null
            binding.tilStoreFilter.error = null
            listener?.onFilterReset()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = SearchFragment()
    }
}
