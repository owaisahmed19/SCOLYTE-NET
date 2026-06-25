package com.example.barkbattle.ui.fragments

import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.R
import com.example.barkbattle.databinding.FragmentUserCategoryScreenBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setClickListener
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.extensions.showToast
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick


class UserCategoryScreen : Fragment() {

    private var binding: FragmentUserCategoryScreenBinding? = null

    private val appViewModel: AppViewModel by activityViewModels()


    // Store selected index
    private var selectedIndex = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentUserCategoryScreenBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        activityContext { myContext ->

            binding?.apply {
                toolbar.setScolytNetTitle()

                val images = listOf(imgProfessional, imageScrientist, imgEntomologist)
                val strokeWidthSelected = resources.getDimension(R.dimen.margin)
                val strokeColor = ColorStateList.valueOf(
                    ContextCompat.getColor(myContext, R.color.btn_bg_color)
                )

                fun selectImage(index: Int) {
                    images.forEachIndexed { i, imageView ->
                        val isSelected = i == index
                        imageView.isSelected = isSelected
                        imageView.strokeColor = strokeColor
                        imageView.strokeWidth = if (isSelected) strokeWidthSelected else 0f
                    }
                    selectedIndex = index
                }

                imgProfessional.setClickListener { selectImage(0) }
                imageScrientist.setClickListener { selectImage(1) }
                imgEntomologist.setClickListener { selectImage(2) }

                tvNext.setClickListener {
                    if (selectedIndex == -1) {
                        myContext.showToast(myContext.getString(R.string.please_select_one_category))
                        return@setClickListener
                    }
                    appViewModel.setUserCategory(selectedIndex)
                    findNavController().navigate(
                        UserCategoryScreenDirections.actionUserCategoryScreenToMainAppFragment()
                    )
                }

                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick {
                        backPressClick()
                    }
                }
            }
        }
    }

    private var backPressedOnce = false

    private fun backPressClick() {
        activityContext { mContext ->
            if (backPressedOnce) {
                mContext.finishAffinity()
            }

            backPressedOnce = true

            mContext.showToast(mContext.getString(R.string.press_again_to_exit))

            Handler(Looper.getMainLooper()).postDelayed({
                backPressedOnce = false
            }, 2000L)
        }
    }
}