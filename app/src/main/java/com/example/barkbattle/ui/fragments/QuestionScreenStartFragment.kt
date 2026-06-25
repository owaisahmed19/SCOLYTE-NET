package com.example.barkbattle.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.databinding.FragmentQuestionScreenStartBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.ui.viewModels.QuestionnaireSharedViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick


class QuestionScreenStartFragment : Fragment() {
    private var binding: FragmentQuestionScreenStartBinding? = null

    private val sharedViewModel: QuestionnaireSharedViewModel by activityViewModels()
    private val appViewModel: AppViewModel by activityViewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentQuestionScreenStartBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityContext { myContext ->
            binding?.apply {
                toolbar.setScolytNetTitle()

                toolbar.setNavigationOnClickListener {
                    delayClick {
                        findNavController().popBackStack()
                    }
                }

                imgBark.setOnClickListener {
                    findNavController().navigate(QuestionScreenStartFragmentDirections.actionQuestionScreenStartFragmentToInsectQuestionFragment())

                }
                tvExit.setOnClickListener {

                    appViewModel.setRequestSend(false)
                    findNavController().navigate(QuestionScreenStartFragmentDirections.actionQuestionScreenStartFragmentToMainAppFragment())
                }

                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick {
                        findNavController().navigate(QuestionScreenStartFragmentDirections.actionQuestionScreenStartFragmentToMainAppFragment())
                    }
                }
            }

        }
    }
}