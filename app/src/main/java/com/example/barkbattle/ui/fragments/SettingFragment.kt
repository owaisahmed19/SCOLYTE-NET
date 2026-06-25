package com.example.barkbattle.ui.fragments

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.R
import com.example.barkbattle.databinding.FragmentSettingBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setClickListener
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick
import com.example.barkbattle.utils.objfuns.ObjFun.returnLanguageName


class SettingFragment : Fragment() {
    private var binding: FragmentSettingBinding? = null

    private val appViewModel: AppViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentSettingBinding.inflate(inflater, container, false)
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


                appViewModel.getLanguageCode()

                tvLanguage.text = returnLanguageName(appViewModel.getLanguageCode())
                constraintAboutScolyenet.setClickListener {
                    val url = "https://sites.google.com/view/aboutscolytenet/home"
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())

                    try {
                        startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(
                            requireContext(),
                            myContext.getString(R.string.no_browser_app_found),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                constraintLangauge.setClickListener {
                    findNavController().navigate(SettingFragmentDirections.actionSettingFragmentToLanguageFragment())
                }
                constraintTerm.setClickListener {
                    val url = "https://sites.google.com/view/scolytenet/home"
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())

                    try {
                        startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(
                            requireContext(),
                            myContext.getString(R.string.no_browser_app_found),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                constraintAcknowledgements.setClickListener {
                    val url =
                        "https://sites.google.com/view/scolytenetacknowledgements/home"
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())

                    try {
                        startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(
                            requireContext(),
                            myContext.getString(R.string.no_browser_app_found),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                constraintFAQ.setClickListener {
                    val url =
                        "https://sites.google.com/view/scolytenetfaqs/home"
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())

                    try {
                        startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(
                            requireContext(),
                            myContext.getString(R.string.no_browser_app_found),
                            Toast.LENGTH_SHORT
                        ).show()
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