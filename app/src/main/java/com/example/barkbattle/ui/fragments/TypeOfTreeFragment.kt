package com.example.barkbattle.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.R
import com.example.barkbattle.databinding.FragmentTypeOfTreeBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.ui.viewModels.QuestionnaireSharedViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.extensions.showToast
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick


class TypeOfTreeFragment : Fragment() {
    private var binding: FragmentTypeOfTreeBinding? = null

    private val sharedViewModel: QuestionnaireSharedViewModel by activityViewModels()
    private val appViewModel: AppViewModel by activityViewModels()

    private var selectedContainer: LinearLayout? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentTypeOfTreeBinding.inflate(inflater, container, false)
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

                sharedViewModel.setQuestionProgress(25)

                sharedViewModel.questionProgress.observe(viewLifecycleOwner) {
                    customProgressBar.setProgressPercent(it)
                }

                val containerRadioMap: List<Pair<LinearLayout, RadioButton>> = listOf(
                    Pair(con1, con1.getRadioButton()),
                    Pair(con2, con2.getRadioButton()),
                    Pair(con3, con3.getRadioButton()),
                    Pair(con4, con4.getRadioButton()),
                    Pair(con5, con5.getRadioButton()),
                    Pair(con6, con6.getRadioButton()),
                    Pair(con7, con7.getRadioButton()),
                    Pair(con8, con8.getRadioButton()),
                    Pair(con9, con9.getRadioButton()),
                    Pair(con10, con10.getRadioButton()),
                    Pair(con11, con11.getRadioButton()),
                    Pair(con12, con12.getRadioButton()),
                    Pair(con13, con13.getRadioButton()),
                    Pair(con14, con14.getRadioButton()),
                )

                val allRadioButtons = containerRadioMap.map { it.second }

                containerRadioMap.forEachIndexed { index, (container, radioButton) ->
                    container.setOnClickListener {
                        allRadioButtons.forEach { it.isChecked = false }
                        radioButton.isChecked = true
                        selectedContainer = container
                        sharedViewModel.setTreeSpecies(index) // Int overload — saves position
                    }
                    radioButton.setOnClickListener {
                        allRadioButtons.forEach { it.isChecked = false }
                        radioButton.isChecked = true
                        selectedContainer = container
                        sharedViewModel.setTreeSpecies(index)
                    }
                }

                // Restore selection from before, if any
                val savedSpeciesIndex = sharedViewModel.getTreeSpecies()
                if (savedSpeciesIndex in containerRadioMap.indices) {
                    val (container, radioButton) = containerRadioMap[savedSpeciesIndex]
                    allRadioButtons.forEach { it.isChecked = false }
                    radioButton.isChecked = true
                    selectedContainer = container
                }

                tvNext.setOnClickListener {
                    val selected = selectedContainer?.getLabelText()

                    if (selected == null) {
                        myContext.showToast(myContext.getString(R.string.please_select_an_option))
                        return@setOnClickListener
                    }
                    sharedViewModel.setTreeSpecies(selected) // String overload — saves the answer text
                    findNavController().navigate(TypeOfTreeFragmentDirections.actionTypeOfTreeFragmentToPartOfTreeFragment())
                }

                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick {
                        findNavController().navigate(FinishFragmentDirections.actionFinishFragmentToMainAppFragment())
                    }
                }
            }
        }
    }

    private fun LinearLayout.getRadioButton(): RadioButton {
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child is RadioButton) return child
        }
        throw IllegalStateException("$tag")
    }

    private fun LinearLayout.getLabelText(): String {
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child is TextView) return child.text.toString()
        }
        throw IllegalStateException("$tag")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}