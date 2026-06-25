package com.example.barkbattle.utils.objfuns

import android.app.Activity
import android.content.ContentResolver
import android.content.Context
import android.content.Context.LOCATION_SERVICE
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import com.example.barkbattle.R
import com.example.barkbattle.classes.AlertDialog
import com.example.barkbattle.databinding.SettingLocationDialogBinding
import com.example.barkbattle.dataclass.BarkBeetle
import com.example.barkbattle.dataclass.LanguageDataClass
import com.example.barkbattle.utils.commons.CLICK_DELAY
import com.example.barkbattle.utils.commons.LAST_CLICK_TIME
import com.example.barkbattle.utils.enums.SettingDialogs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object ObjFun {

    fun delayClick(callback: () -> Unit) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - LAST_CLICK_TIME >= CLICK_DELAY) {
            LAST_CLICK_TIME = currentTime
            callback.invoke()
        }
    }

    fun getBitmapFromUri(contentResolver: ContentResolver, uri: Uri): Bitmap? {
        return try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.isMutableRequired = true
                }
            } else {
                contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                }
            }
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private lateinit var locationManager: LocationManager

    fun isGPSEnabled(activity: Activity): Boolean {
        locationManager = activity.getSystemService(LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }


    suspend fun saveBitmapAndGetUri(context: Context, bitmap: Bitmap): Uri? {
        return withContext(Dispatchers.IO) {
            try {
                // Create a temporary file in the cache folder
                val file =
                    File(context.cacheDir, "cropped_upload_${System.currentTimeMillis()}.jpg")

                file.outputStream().use { outStream ->
                    // 100 = Max quality. You can reduce this (e.g., 80) to compress the file further before upload
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outStream)
                    outStream.flush()
                }

                bitmap.recycle()

                Uri.fromFile(file)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }


    fun settingPermissionDialogs(
        activity: Activity,
        settingDialogs: SettingDialogs,
        ok: () -> Unit,

        ) {
        val dialog = AlertDialog.getInstance() ?: return
        val dialogBinding = SettingLocationDialogBinding.inflate(activity.layoutInflater)
        dialogBinding.apply {
            when (settingDialogs) {

                SettingDialogs.LOCATION -> {
                    imagePermissionSetting.setImageResource(R.drawable.icon_storage_setting)
                    tvTitle.text = activity.getString(R.string.location_permission)
                    tvDesc.text =
                        activity.getString(R.string.Needed_to_capture_photos_videos_with_location_tap_settings_to_allow)
                }

                SettingDialogs.GPS -> {
                    imagePermissionSetting.setImageResource(R.drawable.icon_setting_gps)
                    tvTitle.text = activity.getString(R.string.GPS_permission)
                    tvDesc.text =
                        activity.getString(R.string.Needed_to_tag_photos_videos_with_location_tag_stamp_tap_settings_to_allow)
                }

            }
            tvCancel.setOnClickListener {
                dialog.dismissDialog(activity)
            }
            tvSettings.setOnClickListener {
                dialog.dismissDialog(activity)
                ok.invoke()
            }

            dialog.setContentView(dialogBinding.root, false, activity)?.showDialog()
        }
    }

    fun findBeetleByPrediction(activity: Activity, prediction: String): BarkBeetle? {
        val targetSpecies = prediction.replace("_", ".")
        return getBarkBeetles(activity).find { it.species.equals(targetSpecies, ignoreCase = true) }
    }

    fun getBarkBeetles(context: Context): List<BarkBeetle> {
        return listOf(
            BarkBeetle(
                genus = "Gnathotrichus",
                species = "G.materiarius",
                author = "(Fitch, 1858)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_g_materiarius),
                listOf(
                    R.drawable.g_materiarius1,
                    R.drawable.g_materiarius2,
                    R.drawable.g_materiarius3
                )
            ),
            BarkBeetle(
                genus = "Pityophthorus",
                species = "P.pityographus",
                author = "(Ratzeburg, 1837)",
                abundance = 3.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_p_pityographus),
                listOf(
                    R.drawable.p_pityographus1,
                    R.drawable.p_pityographus2,
                    R.drawable.p_pityographus3,
                )
            ),
            BarkBeetle(
                genus = "Cryphalus",
                species = "C.abietis",
                author = "(Ratzeburg, 1837)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_c_abietis),
                listOf(
                    R.drawable.c_abietis1,
                    R.drawable.c_abietis2,
                    R.drawable.c_abietis3,
                )
            ),
            BarkBeetle(
                genus = "Cryphalus",
                species = "C.piceae",
                author = "(Ratzeburg, 1837)",
                abundance = 1.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_c_piceae),
                listOf(
                    R.drawable.c_piceae1,
                    R.drawable.c_piceae2,
                    R.drawable.c_piceae3
                )
            ),
            BarkBeetle(
                genus = "Crypturgus",
                species = "C.cinereus",
                author = "(Herbst, 1793)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_c_cinereus),
                listOf(
                    R.drawable.c_cinereus1,
                    R.drawable.c_cinereus2,
                    R.drawable.c_cinereus3
                )
            ),
            BarkBeetle(
                genus = "Dryocoetes",
                species = "D.autographus",
                author = "(Ratzeburg, 1837)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_d_autographus),
                listOf(
                    R.drawable.d_autographus1,
                    R.drawable.d_autographus2,
                    R.drawable.d_autographus3
                )
            ),
            BarkBeetle(
                genus = "Taphrorychus",
                species = "T.bicolor",
                author = "(Herbst, 1793)",
                abundance = 1.0,
                aggressive = 1.0,
                impact = 1.0,
                shortDescription = context.getString(R.string.desc_t_bicolor),
                listOf(
                    R.drawable.t_bicolor1,
                    R.drawable.t_bicolor2,
                    R.drawable.t_bicolor3
                )
            ),
            BarkBeetle(
                genus = "Hylastes",
                species = "H.ater",
                author = "(Paykull, 1800)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_h_ater),
                listOf(
                    R.drawable.h_ater1,
                    R.drawable.h_ater2,
                    R.drawable.h_ater3
                )
            ),
            BarkBeetle(
                genus = "Hylastes",
                species = "H.attenuatus",
                author = "(Erichson, 1836)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_h_attenuatus),
                listOf(
                    R.drawable.h_attenuatus1,
                    R.drawable.h_attenuatus2,
                    R.drawable.h_attenuatus3
                )
            ),
            BarkBeetle(
                genus = "Hylastes",
                species = "H.cunicularius",
                author = "(Erichson, 1836)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_h_cunicularius),
                listOf(
                    R.drawable.h_cunicularius1,
                    R.drawable.h_cunicularius2,
                    R.drawable.h_cunicularius3
                )
            ),
            BarkBeetle(
                genus = "Hylurgops",
                species = "H.palliatus",
                author = "(Gyllenhal, 1813)",
                abundance = 1.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_h_palliatus),
                listOf(
                    R.drawable.h_palliatus1,
                    R.drawable.h_palliatus2,
                    R.drawable.h_palliatus3
                )
            ),
            BarkBeetle(
                genus = "Hylesinus",
                species = "H.crenatus",
                author = "(Fabricius, 1787)",
                abundance = 2.0,
                aggressive = 2.0,
                impact = 1.0,
                shortDescription = context.getString(R.string.desc_h_crenatus),
                listOf(
                    R.drawable.h_crenatus1,
                    R.drawable.h_crenatus2,
                    R.drawable.h_crenatus3
                )
            ),
            BarkBeetle(
                genus = "Hylesinus",
                species = "H.varius",
                author = "(Fabricius, 1775)",
                abundance = 2.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_h_varius),
                listOf(
                    R.drawable.h_varius1,
                    R.drawable.h_varius2,
                    R.drawable.h_varius3
                )
            ),
            BarkBeetle(
                genus = "Dendroctonus",
                species = "D.micans",
                author = "(Kugelann, 1794)",
                abundance = 3.0,
                aggressive = 2.0,
                impact = null,
                shortDescription = context.getString(R.string.desc_d_micans),
                listOf(
                    R.drawable.d_micans1,
                    R.drawable.d_micans2,
                    R.drawable.d_micans3
                )
            ),
            BarkBeetle(
                genus = "Tomicus",
                species = "T.destruens",
                author = "(Wollaston 1865)",
                abundance = 3.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_t_destruens),
                listOf(
                    R.drawable.t_destruens1,
                    R.drawable.t_destruens2,
                    R.drawable.t_destruens3
                )
            ),
            BarkBeetle(
                genus = "Tomicus",
                species = "T.minor",
                author = "(Hartig, 1834)",
                abundance = 3.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_t_minor),
                listOf(
                    R.drawable.t_minor1,
                    R.drawable.t_minor2,
                    R.drawable.t_minor3
                )
            ),
            BarkBeetle(
                genus = "Tomicus",
                species = "T.piniperda",
                author = "(Linnaeus, 1758)",
                abundance = 3.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_t_piniperda),
                listOf(
                    R.drawable.t_piniperda1,
                    R.drawable.t_piniperda2,
                    R.drawable.t_piniperda3
                )
            ),
            BarkBeetle(
                genus = "Ips",
                species = "I.acuminatus",
                author = "(Gyllenhal, 1827)",
                abundance = 1.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_i_acuminatus),
                listOf(
                    R.drawable.i_acuminatus1,
                    R.drawable.i_acuminatus2,
                    R.drawable.i_acuminatus3
                )
            ),
            BarkBeetle(
                genus = "Ips",
                species = "I.cembrae",
                author = "(Heer, 1836)",
                abundance = 1.0,
                aggressive = 1.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_i_cembrae),
                listOf(
                    R.drawable.i_cembrae1,
                    R.drawable.i_cembrae2,
                    R.drawable.i_cembrae3
                )
            ),
            BarkBeetle(
                genus = "Ips",
                species = "I.duplicatus",
                author = "(Sahlberg, 1836)",
                abundance = null,
                aggressive = 1.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_i_duplicatus),
                listOf(
                    R.drawable.i_duplicatus1,
                    R.drawable.i_duplicatus2,
                    R.drawable.i_duplicatus3
                )
            ),
            BarkBeetle(
                genus = "Ips",
                species = "I.sexdentatus",
                author = "(Boerner, 1776)",
                abundance = 3.0,
                aggressive = 2.0,
                impact = 3.0,
                shortDescription = context.getString(R.string.desc_i_sexdentatus),
                listOf(
                    R.drawable.i_sexdentatus1,
                    R.drawable.i_sexdentatus2,
                    R.drawable.i_sexdentatus3
                )
            ),
            BarkBeetle(
                genus = "Ips",
                species = "I.typographus",
                author = "(Linnaeus, 1758)",
                abundance = 3.0,
                aggressive = 3.0,
                impact = 3.0,
                shortDescription = context.getString(R.string.desc_i_typographus),
                listOf(
                    R.drawable.i_typographus1,
                    R.drawable.i_typographus2,
                    R.drawable.i_typographus3
                )
            ),
            BarkBeetle(
                genus = "Orthotomicus",
                species = "O.erosus",
                author = "(Wollaston, 1857)",
                abundance = 2.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_o_erosus),
                listOf(
                    R.drawable.o_erosus1,
                    R.drawable.o_erosus2,
                    R.drawable.o_erosus3
                )
            ),
            BarkBeetle(
                genus = "Orthotomicus",
                species = "O.laricis",
                author = "(Fabricius, 1792)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_o_laricis),
                listOf(
                    R.drawable.o_laricis1,
                    R.drawable.o_laricis2,
                    R.drawable.o_laricis3
                )
            ),
            BarkBeetle(
                genus = "Pityogenes",
                species = "P.bidentatus",
                author = "(Herbst, 1783)",
                abundance = 2.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_p_bidentatus),
                listOf(
                    R.drawable.p_bidentatus1,
                    R.drawable.p_bidentatus2,
                    R.drawable.p_bidentatus3
                )
            ),
            BarkBeetle(
                genus = "Pityogenes",
                species = "P.chalcographus",
                author = "(Linnaeus, 1760)",
                abundance = 3.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_p_chalcographus),
                listOf(
                    R.drawable.p_chalcographus1,
                    R.drawable.p_chalcographus2,
                    R.drawable.p_chalcographus3
                )
            ),
            BarkBeetle(
                genus = "Pityogenes",
                species = "P.quadridens",
                author = "(Hartig, 1834)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_p_quadridens),
                listOf(
                    R.drawable.p_quadridens1,
                    R.drawable.p_quadridens2,
                    R.drawable.p_quadridens3
                )
            ),
            BarkBeetle(
                genus = "Pityokteines",
                species = "P.curvidens",
                author = "(Germar, 1823)",
                abundance = 3.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_p_curvidens),
                listOf(
                    R.drawable.p_curvidens1,
                    R.drawable.p_curvidens2,
                    R.drawable.p_curvidens3
                )
            ),
            BarkBeetle(
                genus = "Pityokteines",
                species = "P.spinidens",
                author = "(Reitter, 1895)",
                abundance = 3.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_p_spinidens),
                listOf(
                    R.drawable.p_spinidens1,
                    R.drawable.p_spinidens2,
                    R.drawable.p_spinidens3
                )
            ),
            BarkBeetle(
                genus = "Pityokteines",
                species = "P.vorontzowi",
                author = "(Jakobson, 1896)",
                abundance = 1.0,
                aggressive = 1.0,
                impact = 1.0,
                shortDescription = context.getString(R.string.desc_p_vorontzowi),
                listOf(
                    R.drawable.p_vorontzowi1,
                    R.drawable.p_vorontzowi2,
                    R.drawable.p_vorontzowi3
                )
            ),
            BarkBeetle(
                genus = "Polygraphus",
                species = "P.poligraphus",
                author = "(Linnaeus, 1758)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_p_poligraphus),
                listOf(
                    R.drawable.p_poligraphus1,
                    R.drawable.p_poligraphus2,
                    R.drawable.p_poligraphus3
                )
            ),
            BarkBeetle(
                genus = "Scolytus",
                species = "S.intricatus",
                author = "(Ratzeburg, 1837)",
                abundance = 2.0,
                aggressive = 2.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_s_intricatus),
                listOf(
                    R.drawable.s_intricatus1,
                    R.drawable.s_intricatus2,
                    R.drawable.s_intricatus3
                )
            ),
            BarkBeetle(
                genus = "Trypophloeus",
                species = "T.binodulus",
                author = "(Ratzeburg, 1837)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_t_binodulus),
                listOf(
                    R.drawable.t_binodulus1,
                    R.drawable.t_binodulus2,
                    R.drawable.t_binodulus3
                )
            ),
            BarkBeetle(
                genus = "Xyleborus",
                species = "X. cryptographus",
                author = "(Ratzeburg, 1837)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_x_cryptographus),
                listOf(
                    R.drawable.x_cryptographus1,
                    R.drawable.x_cryptographus2,
                    R.drawable.x_cryptographus3
                )
            ),
            BarkBeetle(
                genus = "Xyleborus",
                species = "X.dispar",
                author = "(Fabricius, 1792)",
                abundance = 1.0,
                aggressive = 1.0,
                impact = 1.0,
                shortDescription = context.getString(R.string.desc_x_dispar),
                listOf(
                    R.drawable.x_dispar1,
                    R.drawable.x_dispar2,
                    R.drawable.x_dispar3
                )
            ),
            BarkBeetle(
                genus = "Xyleborus",
                species = "X.dryographus",
                author = "(Ratzeburg, 1837)",
                abundance = null,
                aggressive = null,
                impact = null,
                shortDescription = context.getString(R.string.desc_x_dryographus),
                listOf(
                    R.drawable.x_dryographus1,
                    R.drawable.x_dryographus2,
                    R.drawable.x_dryographus3
                )
            ),
            BarkBeetle(
                genus = "Xylosandrus",
                species = "X.germanus",
                author = "(Blandford, 1894)",
                abundance = 1.0,
                aggressive = 1.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_x_germanus),
                listOf(
                    R.drawable.x_germanus1,
                    R.drawable.x_germanus2,
                    R.drawable.x_germanus3
                )
            ),
            BarkBeetle(
                genus = "Trypodendron",
                species = "T.domesticum",
                author = "(Linnaeus, 1758)",
                abundance = 1.0,
                aggressive = 1.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_t_domesticum),
                listOf(
                    R.drawable.t_binodulus1,
                    R.drawable.t_binodulus2,
                    R.drawable.t_binodulus3
                )
            ),
            BarkBeetle(
                genus = "Trypodendron",
                species = "T.lineatum",
                author = "(Olivier 1795)",
                abundance = 1.0,
                aggressive = 1.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_t_lineatum),
                listOf(
                    R.drawable.t_lineatum1,
                    R.drawable.t_lineatum2,
                    R.drawable.t_lineatum3
                )
            ),
            BarkBeetle(
                genus = "Trypodendron",
                species = "T.signatum",
                author = "(Fabricius, 1792)",
                abundance = 1.0,
                aggressive = 1.0,
                impact = 2.0,
                shortDescription = context.getString(R.string.desc_t_signatum),
                listOf(
                    R.drawable.t_signatum1,
                    R.drawable.t_signatum2,
                    R.drawable.t_signatum3
                )
            )
        )
    }

    fun returnCategory(activity: Context, int: Int): String {
        return when (int) {
            0 -> activity.getString(R.string.forestry_professional)
            1 -> activity.getString(R.string.scientist)
            2 -> activity.getString(R.string.passionate_entomologist)
            else -> ""
        }
    }


    fun returnLanguageName(code: String): String {
        val foundLanguage = language.find { it.languageCode == code }
        return foundLanguage?.languageName ?: "Unknown Language"
    }


    val language = arrayListOf(
        LanguageDataClass("Albanian", "sq"),
        LanguageDataClass("Belarusian", "be"),
        LanguageDataClass("Bosnian", "bs"),
        LanguageDataClass("Bulgarian", "bg"),
        LanguageDataClass("Croatian", "hr"),
        LanguageDataClass("Czech", "cs"),
        LanguageDataClass("Danish", "da"),
        LanguageDataClass("Dutch", "nl"),
        LanguageDataClass("English", "en"),
        LanguageDataClass("Estonian", "et"),
        LanguageDataClass("Finnish", "fi"),
        LanguageDataClass("French", "fr"),
        LanguageDataClass("German", "de"),
        LanguageDataClass("Greek", "el"),
        LanguageDataClass("Hungarian", "hu"),
        LanguageDataClass("Icelandic", "is"),
        LanguageDataClass("Indonesian", "in"),
        LanguageDataClass("Irish", "ga"),
        LanguageDataClass("Italian", "it"),
        LanguageDataClass("Latvian", "lv"),
        LanguageDataClass("Malaysian", "ms"),
        LanguageDataClass("Maltese", "mt"),
        LanguageDataClass("Norwegian", "no"),
        LanguageDataClass("Polish", "pl"),
        LanguageDataClass("Portuguese", "pt"),
        LanguageDataClass("Romanian", "ro"),
        LanguageDataClass("Russian", "ru"),
        LanguageDataClass("Serbian", "sr"),
        LanguageDataClass("Slovak", "sk"),
        LanguageDataClass("Slovenian", "sl"),
        LanguageDataClass("Spanish", "es"),
        LanguageDataClass("Swedish", "sv"),
        LanguageDataClass("Turkish", "tr"),
        LanguageDataClass("Ukrainian", "uk")
    )
}