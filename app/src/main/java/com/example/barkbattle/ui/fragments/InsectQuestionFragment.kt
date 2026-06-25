package com.example.barkbattle.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RadioButton
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.R
import com.example.barkbattle.databinding.FragmentInsectQuestionBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.ui.viewModels.QuestionnaireSharedViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.extensions.showToast
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick

class InsectQuestionFragment : Fragment() {

    private var binding: FragmentInsectQuestionBinding? = null
    private val sharedViewModel: QuestionnaireSharedViewModel by activityViewModels()

    // Track selected radio button
    private var selectedRadioButton: RadioButton? = null

    private val appViewModel: AppViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentInsectQuestionBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityContext { myContext ->
            binding?.apply {
                toolbar.setScolytNetTitle()

                toolbar.setNavigationOnClickListener {
                    delayClick { findNavController().popBackStack() }
                }

                sharedViewModel.setQuestionProgress(5)

                val containerRadioMap: List<Pair<LinearLayout, RadioButton>> = listOf(
                    Pair(con1, con1.getRadioButton()),
                    Pair(con2, con2.getRadioButton()),
                    Pair(con3, con3.getRadioButton()),
                    Pair(con4, con4.getRadioButton()),
                    Pair(con5, con5.getRadioButton()),
                    Pair(con6, con6.getRadioButton()),
                )

                val allRadioButtons = containerRadioMap.map { it.second }

                containerRadioMap.forEachIndexed { index, (container, radioButton) ->
                    container.setOnClickListener {
                        allRadioButtons.forEach { it.isChecked = false }
                        radioButton.isChecked = true
                        selectedRadioButton = radioButton
                        sharedViewModel.setspotOfTre(index)
                    }
                    radioButton.setOnClickListener {
                        allRadioButtons.forEach { it.isChecked = false }
                        radioButton.isChecked = true
                        selectedRadioButton = radioButton
                        sharedViewModel.setspotOfTre(index)
                    }
                }

                // Restore selection from before, if any
                val savedSpotIndex = sharedViewModel.getspotOfTre()
                if (savedSpotIndex in containerRadioMap.indices) {
                    val (_, radioButton) = containerRadioMap[savedSpotIndex]
                    allRadioButtons.forEach { it.isChecked = false }
                    radioButton.isChecked = true
                    selectedRadioButton = radioButton
                }

                tvNext.setOnClickListener {
                    val selected = selectedRadioButton?.tag?.toString()
                        ?: selectedRadioButton?.let {
                            val idx = allRadioButtons.indexOf(it)
                            containerRadioMap.getOrNull(idx)?.first?.getTextView()?.text?.toString()
                        }

                    if (selected == null) {
                        myContext.showToast(myContext.getString(R.string.please_select_an_option))
                        return@setOnClickListener
                    }

                    sharedViewModel.setSpotLocation(selected)
                    findNavController().navigate(InsectQuestionFragmentDirections.actionInsectQuestionFragmentToTypeOfTreeFragment())
                }

                sharedViewModel.questionProgress.observe(viewLifecycleOwner) {
                    customProgressBar.setProgressPercent(it)
                }

                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick { findNavController().popBackStack() }
                }
            }
        }
    }
    private fun LinearLayout.getRadioButton(): RadioButton {
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child is RadioButton) return child
        }
        throw IllegalStateException("$=$id")
    }

    // ── Helper: find the first TextView child (label) of a LinearLayout ───────
    private fun LinearLayout.getTextView(): android.widget.TextView? {
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child is android.widget.TextView) return child
        }
        return null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}