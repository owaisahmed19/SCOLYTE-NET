package com.example.barkbattle.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.databinding.FragmentFinishBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.ui.viewModels.QuestionnaireSharedViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setClickListener
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick


class FinishFragment : Fragment() {
    private var binding: FragmentFinishBinding? = null

    private val sharedViewModel: QuestionnaireSharedViewModel by activityViewModels()
    private val appViewModel: AppViewModel by activityViewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentFinishBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityContext { myContext ->
            binding?.apply {
                toolbar.setScolytNetTitle()

                tvFinish.setClickListener {
                    sharedViewModel.setspotOfTre(6)
                    sharedViewModel.setTreeSpecies(14)
                    sharedViewModel.setPLaceOfTree(5)
                    appViewModel.setRequestSend(false)
                    findNavController().navigate(FinishFragmentDirections.actionFinishFragmentToMainAppFragment())
                }

                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick {
                        findNavController().navigate(FinishFragmentDirections.actionFinishFragmentToMainAppFragment())
                    }
                }
            }
        }
    }
}