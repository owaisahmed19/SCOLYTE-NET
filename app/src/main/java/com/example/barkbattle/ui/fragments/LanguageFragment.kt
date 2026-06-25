package com.example.barkbattle.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.barkbattle.R
import com.example.barkbattle.databinding.FragmentLanguageBinding
import com.example.barkbattle.ui.adapter.LanguageAdapter
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setClickListener
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick

class LanguageFragment : Fragment() {

    private var binding: FragmentLanguageBinding? = null
    private val appViewModel: AppViewModel by activityViewModels()

    private lateinit var languageAdapter: LanguageAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?,
    ): View? {
        activityContext { mContext ->
            mContext.setFragmentLocalization(appViewModel.getLanguageCode())
            binding = FragmentLanguageBinding.inflate(inflater, container, false)
        }
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityContext { mContext ->
            binding?.apply {
                var languageCode = appViewModel.getLanguageCode()
                toolbar.setScolytNetTitle()

                languageAdapter = LanguageAdapter(mContext) { code, position ->
                    languageCode = code
                    languageAdapter.setLanguageSelection(code)
                    languageAdapter.notifyDataSetChanged()
                }
                languageAdapter.setLanguageSelection(languageCode)

                recycleLanguage.layoutManager = LinearLayoutManager(mContext)
                recycleLanguage.adapter = languageAdapter

                if (appViewModel.getLanguageONBoarding()) toolbar.setNavigationIcon(R.drawable.icon_back_fragment) else toolbar.navigationIcon =
                    null


                tvApply.setClickListener {
                    if (appViewModel.getLanguageONBoarding()) {
                        appViewModel.putLanguageCode(languageCode)
                        findNavController().popBackStack()
                    } else {
                        appViewModel.putLanguageONBoarding(true)
                        findNavController().navigate(LanguageFragmentDirections.actionLanguageFragmentToUserCategoryScreen())
                    }


                }

                toolbar.setNavigationOnClickListener {
                    delayClick {
                        findNavController().popBackStack()
                    }
                }

                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick {
                        findNavController().popBackStack()
                    }
                }
            }
        }
    }

}