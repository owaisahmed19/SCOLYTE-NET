package com.example.barkbattle.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.R
import com.example.barkbattle.databinding.FragmentPartOfTreeBinding
import com.example.barkbattle.ui.customView.TreePartSelectionView
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.ui.viewModels.QuestionnaireSharedViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick


class PartOfTreeFragment : Fragment() {
    private var binding: FragmentPartOfTreeBinding? = null
    private val appViewModel: AppViewModel by activityViewModels()

    private val sharedViewModel: QuestionnaireSharedViewModel by activityViewModels()
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentPartOfTreeBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityContext { myContext ->
            binding?.apply {
                sharedViewModel.setQuestionProgress(50)
                toolbar.setNavigationOnClickListener {
                    delayClick {
                        findNavController().popBackStack()
                    }
                }

                toolbar.setScolytNetTitle()

                treePartView.onPartSelected = { part ->
                    sharedViewModel.setPLaceOfTree(part.ordinal)
                    /*Toast.makeText(
                        requireContext(),
                        "${myContext.getString(R.string.selected)}: ${part.name}",
                        Toast.LENGTH_SHORT
                    ).show()*/
                }

                sharedViewModel.questionProgress.observe(viewLifecycleOwner) {
                    customProgressBar.setProgressPercent(it)
                }


                sharedViewModel.placeOfTree.observe(viewLifecycleOwner) {

                }


                val savedPartIndex = sharedViewModel.getPLaceOfTree()
                val allParts = TreePartSelectionView.TreePart.entries.toTypedArray()
                if (savedPartIndex in allParts.indices) {
                    treePartView.selectPart(allParts[savedPartIndex])
                }

                btnFinish.setOnClickListener {
                    val selected: TreePartSelectionView.TreePart? = treePartView.getSelectedPart()
                    if (selected == null) {
                        Toast.makeText(
                            requireContext(),
                            myContext.getString(R.string.please_select_an_option),
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    sharedViewModel.setTreePart(selected.name)
                    sharedViewModel.setPLaceOfTree(selected.ordinal)
                    findNavController().navigate(PartOfTreeFragmentDirections.actionPartOfTreeFragmentToMapFragment())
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