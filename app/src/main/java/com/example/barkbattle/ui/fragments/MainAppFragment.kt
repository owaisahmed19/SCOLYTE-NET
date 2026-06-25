package com.example.barkbattle.ui.fragments

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.barkbattle.R
import com.example.barkbattle.databinding.FragmentMainAppBinding
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setClickListener
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.extensions.showToast
import com.example.barkbattle.utils.objfuns.ImageQualityChecker
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick
import com.example.barkbattle.utils.objfuns.ObjFun.getBitmapFromUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File


class MainAppFragment : Fragment() {


    private var imageUri: Uri? = null
    private var binding: FragmentMainAppBinding? = null
    private val appViewModel: AppViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentMainAppBinding.inflate(inflater, container, false)
        return binding?.root
    }

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        activityContext { myContext ->
            if (uri != null) {
                val bitmap = getBitmapFromUri(myContext.contentResolver, uri)
                imageUri = uri
                bitmap?.let {
                    checkBitmap(bitmap, myContext, imageUri)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityContext { myContext ->
            binding?.apply {

                toolbar.setScolytNetTitle()
                iconSetting.setClickListener {
                    findNavController().navigate(
                        MainAppFragmentDirections.actionMainAppFragmentToSettingFragment()
                    )
                }

                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    delayClick {
                        backPressClick()
                    }
                }

                imgCamera.setClickListener {
                    openCamera(myContext)
                }

                imgGallery.setClickListener {
                    pickImageLauncher.launch("image/*")
                }
            }
        }
    }

    private fun openCamera(activity: Activity) {
        val imageFile = File(
            activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "photo_${System.currentTimeMillis()}.jpg"
        )

        imageUri = FileProvider.getUriForFile(
            activity, "${activity.packageName}.provider", imageFile
        )

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri)

        cameraLauncher.launch(intent)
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

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            activityContext { myContext ->
                if (result.resultCode == Activity.RESULT_OK) {
                    imageUri?.let {
                        val bitmap = BitmapFactory.decodeStream(
                            myContext.contentResolver.openInputStream(it)
                        )
                        checkBitmap(bitmap, myContext, it)
                    }

                }
            }
        }


    fun checkBitmap(bitmap: Bitmap, myContext: Activity, uri: Uri?) {
        lifecycleScope.launch(Dispatchers.IO) {

            val result = ImageQualityChecker.check(bitmap)

            withContext(Dispatchers.Main) {
                when {
                    result.isAllWhite -> myContext.showToast("Image is all white")
                    result.isAllBlack -> myContext.showToast("Image is all black / too dark")
                    result.isBlurry -> myContext.showToast("Image is blurry (score: ${result.blurScore})")
                    else -> {}
                }

                if (imageUri == null || imageUri == Uri.EMPTY) myContext.showToast("PLease select image")
                else {
                    findNavController().navigate(
                        MainAppFragmentDirections.actionMainAppFragmentToImageCropingFragment(
                            imageUri.toString()
                        )
                    )
                }
            }
        }
    }
}