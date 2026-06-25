package com.example.barkbattle.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.barkbattle.databinding.FragmentImageCropingBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick
import com.example.barkbattle.utils.objfuns.ObjFun.saveBitmapAndGetUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ImageCropingFragment : Fragment() {
    private val navArgs: ImageCropingFragmentArgs by navArgs()
    private val appViewModel: AppViewModel by activityViewModels()

    // private var imageUri: Uri? = null

    private var binding: FragmentImageCropingBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentImageCropingBinding.inflate(inflater, container, false)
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

                tvFinish.setOnClickListener {
                    delayClick {
                        val cropped = cropImageView.getCroppedImage()
                        if (cropped != null) {
                            lifecycleScope.launch(Dispatchers.IO) {
                                val imageUri = saveBitmapAndGetUri(myContext, cropped)
                                withContext(Dispatchers.Main) {
                                    findNavController().navigate(
                                        ImageCropingFragmentDirections.actionImageCropingFragmentToViewImageFragment(
                                            imageUri.toString()
                                        )
                                    )
                                }
                            }

                            // appViewModel.setCropedBitmap(cropped)

                        }
                    }
                }

                /*   cropImageView.setOnCropImageCompleteListener { view, result ->
                       if (result.isSuccessful) {
                           imageUri = result.uriContent

                       } else {
                           val error = result.error
                           error?.printStackTrace()
                       }
                   }
   */

                cropImageView.setImageUriAsync(navArgs.imageUrlString.toUri())
                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick {
                        findNavController().popBackStack()

                    }
                }
            }
        }
    }

}