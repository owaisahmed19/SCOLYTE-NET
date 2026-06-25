package com.example.barkbattle.ui.fragments

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.R
import com.example.barkbattle.databinding.FragmentSplashBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick


class SplashFragment : Fragment() {
    private var binding: FragmentSplashBinding? = null
    var handler = Handler(Looper.getMainLooper())

    private val appViewModel: AppViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {

        binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityContext { myContext ->
            binding?.apply {
                activityContext { myContext ->
                    myContext.setFragmentLocalization(appViewModel.getLanguageCode())
                }
                handler.postDelayed({
                    if (findNavController().currentDestination?.id == R.id.splashFragment) {
                        if (appViewModel.getLanguageONBoarding()) {
                            if (appViewModel.getUserCategory() > 2) findNavController().navigate(
                                SplashFragmentDirections.actionSplashFragmentToUserCategoryScreen()
                            )
                            else findNavController().navigate(SplashFragmentDirections.actionSplashFragmentToMainAppFragment())
                        } else findNavController().navigate(SplashFragmentDirections.actionSplashFragmentToLanguageFragment())
                    }
                }, 3000L)


                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick {
                        findNavController().popBackStack()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        handler.postDelayed({
            if (findNavController().currentDestination?.id == R.id.splashFragment) {
                if (appViewModel.getLanguageONBoarding()) {
                    if (appViewModel.getUserCategory() > 2) findNavController().navigate(
                        SplashFragmentDirections.actionSplashFragmentToUserCategoryScreen()
                    )
                    else findNavController().navigate(SplashFragmentDirections.actionSplashFragmentToMainAppFragment())
                } else findNavController().navigate(SplashFragmentDirections.actionSplashFragmentToLanguageFragment())
            }
        }, 3000L)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}