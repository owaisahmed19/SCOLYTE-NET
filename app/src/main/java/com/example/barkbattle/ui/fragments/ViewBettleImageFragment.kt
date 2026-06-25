package com.example.barkbattle.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.barkbattle.databinding.FragmentViewBettleImageBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick
import kotlin.getValue

class ViewBettleImageFragment : Fragment() {
    private var binding: FragmentViewBettleImageBinding? = null
    private val navArgs: ViewBettleImageFragmentArgs by navArgs()

    private val appViewModel: AppViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentViewBettleImageBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityContext { myContext ->
            binding?.apply {
                toolbar.setScolytNetTitle()

                Glide.with(myContext)
                    .load(navArgs.imageInt.toInt())
                    .into(imageView)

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