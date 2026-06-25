package com.example.barkbattle.ui.fragments

import android.app.Activity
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
import com.bumptech.glide.Glide
import com.example.barkbattle.R
import com.example.barkbattle.classes.AlertDialog
import com.example.barkbattle.classes.ImageUploader
import com.example.barkbattle.databinding.DialogLoadingBinding
import com.example.barkbattle.databinding.FragmentViewImageBinding
import com.example.barkbattle.dataclass.BarkBeetle
import com.example.barkbattle.dataclass.PredictionResultData
import com.example.barkbattle.sealedclass.PredictionResult
import com.example.barkbattle.ui.viewModels.AppViewModel
import com.example.barkbattle.ui.viewModels.QuestionnaireSharedViewModel
import com.example.barkbattle.utils.commons.black
import com.example.barkbattle.utils.commons.emptyColor
import com.example.barkbattle.utils.commons.fillColor
import com.example.barkbattle.utils.commons.fillColor3
import com.example.barkbattle.utils.commons.strokeColor
import com.example.barkbattle.utils.extensions.activityContext
import com.example.barkbattle.utils.extensions.setClickListener
import com.example.barkbattle.utils.extensions.setFragmentLocalization
import com.example.barkbattle.utils.extensions.setScolytNetTitle
import com.example.barkbattle.utils.extensions.showToast
import com.example.barkbattle.utils.objfuns.ObjFun.delayClick
import com.example.barkbattle.utils.objfuns.ObjFun.findBeetleByPrediction
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ViewImageFragment : Fragment() {
    private var binding: FragmentViewImageBinding? = null
    private val navArgs: ViewImageFragmentArgs by navArgs()
    var error = false


    var data: BarkBeetle? = null
    private val sharedViewModel: QuestionnaireSharedViewModel by activityViewModels()
    private val appViewModel: AppViewModel by activityViewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        activityContext { myContext ->
            myContext.setFragmentLocalization(appViewModel.getLanguageCode())
        }
        binding = FragmentViewImageBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activityContext { myContext ->
            binding?.apply {
                toolbar.setScolytNetTitle()

                setTextPrediction(myContext, appViewModel.getRequestReceivedData())

                Glide.with(myContext)
                    .load(navArgs.uri.toUri())
                    .override(1024, 1024)
                    .into(imageView)

                toolbar.setNavigationOnClickListener {
                    back(myContext)

                }

                if (!appViewModel.getRequestSend()) {
                    val dialog = AlertDialog.getInstance()
                    val dialogBinding = DialogLoadingBinding.inflate(myContext.layoutInflater)

                    dialog?.setContentView(dialogBinding.root, false, myContext, 0.7f)
                    dialog?.showDialog()

                    lifecycleScope.launch(Dispatchers.IO) {
                        val result = ImageUploader(myContext).uploadImage(navArgs.uri.toUri())
                        withContext(Dispatchers.Main) {
                            sharedViewModel.setLocalImage(navArgs.uri.toUri())
                            dialog?.dismissDialog(myContext)
                            appViewModel.setRequestSend(true)

                            when (result) {
                                is PredictionResult.Success -> {
                                    error = false
                                    setTextPrediction(myContext, result.prediction)
                                    appViewModel.setRequestReceivedData(result.prediction)
                                }

                                is PredictionResult.Error -> {
                                    error = true
                                    appViewModel.setRequestReceivedData(result.message)
                                    tvName.text = result.message
                                }
                            }
                        }
                    }
                }
                toolbar.setNavigationOnClickListener {
                    back(myContext)
                }

                tvNext.setClickListener {
                    if (error) {
                        myContext.showToast("Error Occur Try Again")
                        return@setClickListener
                    }
                    findNavController().navigate(ViewImageFragmentDirections.actionViewImageFragmentToQuestionScreenStartFragment())
                }

                imageOne.setClickListener {
                    data?.let {
                        findNavController().navigate(
                            ViewImageFragmentDirections.actionViewImageFragmentToViewBettleImageFragment(
                                it.images[0].toLong()
                            )
                        )
                    }
                }

                imageTwo.setClickListener {
                    data?.let {
                        findNavController().navigate(
                            ViewImageFragmentDirections.actionViewImageFragmentToViewBettleImageFragment(
                                it.images[1].toLong()
                            )
                        )
                    }
                }

                imageThree.setClickListener {
                    data?.let {
                        findNavController().navigate(
                            ViewImageFragmentDirections.actionViewImageFragmentToViewBettleImageFragment(
                                it.images[2].toLong()
                            )
                        )
                    }
                }


                activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner) {
                    back(myContext)
                }
            }
        }
    }

    fun back(myContext: Activity) {
        delayClick {
            appViewModel.setRequestSend(false)
            findNavController().navigate(ViewImageFragmentDirections.actionViewImageFragmentToMainAppFragment())
            setTextPrediction(myContext, "")
            setText(myContext)
        }
    }

    fun parsePredictionResult(json: String?): PredictionResultData? {
        if (json.isNullOrBlank()) return null
        return try {
            // Use explicit type to avoid NPE on bridge if json is the string "null"
            val data: PredictionResultData? =
                Gson().fromJson(json, PredictionResultData::class.java)
            data
        } catch (e: Exception) {
            null
        }
    }

    fun setTextPrediction(activity: Activity, json: String?) {
        binding?.apply {
            val result = parsePredictionResult(json)
            if (result == null) {
                // If parsing failed but string is not empty, it might be a raw error message
                if (!json.isNullOrBlank()) tvName.text = json
                return
            }

            val getData = findBeetleByPrediction(activity, result.prediction)
            getData?.let {

                data = getData
                tvName.text = it.species
                imageOne.setImageResource(getData.images[0])
                imageTwo.setImageResource(getData.images[1])
                imageThree.setImageResource(getData.images[2])
                tvDescription.text = it.shortDescription
                tvClassIndex.text = it.author
                stepIndicator.updateDots(
                    it.aggressive?.toInt() ?: 0,
                    strokeColor,
                    fillColor,
                    emptyColor
                )
                stepIndicatorTwo.updateDots(it.abundance?.toInt() ?: 0, black, black, emptyColor)
                stepIndicatorThree.updateDots(
                    it.impact?.toInt() ?: 0,
                    black,
                    fillColor3,
                    emptyColor
                )
            }

            circularPercentageView.setPercentage((result.confidence * 100).toInt())

        }
    }

    fun setText(
        activity: Activity,
        textName: String = "",
        textIndex: String = "",
        textAccuracy: String = "",
    ) {
        binding?.apply {
            tvName.text = textName
            tvClassIndex.text = "${activity.getString(R.string.class_id)}: $textIndex"

            // FIX: Ensure correct calculation order for percentage
            val accuracy = textAccuracy.toDoubleOrNull() ?: 0.0
            val percentageInt = (accuracy * 100).toInt()
            circularPercentageView.setPercentage(percentageInt)
        }
    }
}
