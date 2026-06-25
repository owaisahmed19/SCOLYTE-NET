package com.example.barkbattle.classes

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import android.preference.PreferenceManager
import android.text.TextUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Arrays

class MYSharedPreferences(mContext: Context) {
    private val myPreferences: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(mContext)
    private var APP_IMAGEDATA_DEFAULT_DIRECTORY: String? = null

    var ImageSavedPath = ""
        private set

    fun getImage(path: String?): Bitmap? {
        var bitmapFromPath: Bitmap? = null
        try {
            bitmapFromPath = BitmapFactory.decodeFile(path)
        } catch (e: Exception) {
            // TODO: handle exception
            e.printStackTrace()
        }
        return bitmapFromPath
    }


    fun putImage(theFolder: String?, theImageName: String?, theBitmap: Bitmap?): String? {
        if (theFolder == null || theImageName == null || theBitmap == null) return null
        APP_IMAGEDATA_DEFAULT_DIRECTORY = theFolder
        val mFullPath = setupFullPath(theImageName)
        if (mFullPath != "") {
            ImageSavedPath = mFullPath
            saveBitmap(mFullPath, theBitmap)
        }
        return mFullPath
    }

    fun putImageWithFullPath(fullPath: String?, theBitmap: Bitmap?): Boolean {
        return !(fullPath == null || theBitmap == null) && saveBitmap(fullPath, theBitmap)
    }
    // Getters

    private fun setupFullPath(imageName: String): String {
        val mFolder =
            File(Environment.getExternalStorageDirectory(), APP_IMAGEDATA_DEFAULT_DIRECTORY)
        if (isExternalStorageReadable && isExternalStorageWritable && !mFolder.exists()) {
            if (!mFolder.mkdirs()) {
                return ""
            }
        }
        return mFolder.path + '/' + imageName
    }

    private fun saveBitmap(fullPath: String?, bitmap: Bitmap?): Boolean {
        if (fullPath == null || bitmap == null) return false
        var fileCreated = false
        var bitmapCompressed = false
        var streamClosed = false
        val imageFile = File(fullPath)
        if (imageFile.exists()) if (!imageFile.delete()) return false
        try {
            fileCreated = imageFile.createNewFile()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        var out: FileOutputStream? = null
        try {
            out = FileOutputStream(imageFile)
            bitmapCompressed = bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        } catch (e: Exception) {
            e.printStackTrace()
            bitmapCompressed = false
        } finally {
            if (out != null) {
                try {
                    out.flush()
                    out.close()
                    streamClosed = true
                } catch (e: IOException) {
                    e.printStackTrace()
                    streamClosed = false
                }
            }
        }
        return fileCreated && bitmapCompressed && streamClosed
    }


    fun getInt(key: String?): Int {
        return myPreferences.getInt(key, 0)
    }

    fun getInt(key: String?, defaultValue: Int): Int {
        return myPreferences.getInt(key, defaultValue)
    }

    fun getListInt(key: String?): ArrayList<Int> {
        val myList = TextUtils.split(myPreferences.getString(key, ""), "‚‗‚")
        val arrayToList = ArrayList(Arrays.asList(*myList))
        val newList = ArrayList<Int>()
        for (item in arrayToList) newList.add(item.toInt())
        return newList
    }


    fun getLong(key: String?, defaultValue: Long): Long {
        return myPreferences.getLong(key, defaultValue)
    }

    fun getFloat(key: String?): Float {
        return myPreferences.getFloat(key, 0f)
    }


    fun getDouble(key: String?, defaultValue: Double): Double {
        val number = getString(key)
        return try {
            number!!.toDouble()
        } catch (e: NumberFormatException) {
            defaultValue
        }
    }


    fun getListDouble(key: String?): ArrayList<Double> {
        val myList = TextUtils.split(myPreferences.getString(key, ""), "‚‗‚")
        val arrayToList = ArrayList(Arrays.asList(*myList))
        val newList = ArrayList<Double>()
        for (item in arrayToList) newList.add(item.toDouble())
        return newList
    }

    fun getString(key: String?): String? {
        return myPreferences.getString(key, "")
    }

    fun getString(key: String?, def: String?): String? {
        return myPreferences.getString(key, def)
    }
    //    public ArrayList<Object> getListObject(String key, Class<?> mClass){
    //    	Gson gson = new Gson();
    //
    //    	ArrayList<String> objStrings = getListString(key);
    //    	ArrayList<Object> objects =  new ArrayList<Object>();
    //
    //    	for(String jObjString : objStrings){
    //    		Object value  = gson.fromJson(jObjString,  mClass);
    //    		objects.add(value);
    //    	}
    //    	return objects;
    //    }

    fun getListString(key: String?): ArrayList<String> {
        return ArrayList(Arrays.asList(*TextUtils.split(myPreferences.getString(key, ""), "‚‗‚")))
    }


    fun getBoolean(key: String?, boolean: Boolean): Boolean {
        return myPreferences.getBoolean(key, boolean)
    }

    fun getBoolean(key: String?): Boolean {
        return myPreferences.getBoolean(key, false)
    }


    fun putInt(key: String?, value: Int) {
        checkForNullKey(key)
        myPreferences.edit().putInt(key, value).apply()
    }


    fun putListInt(key: String?, intList: ArrayList<Int>) {
        checkForNullKey(key)
        val myIntList = intList.toTypedArray()
        myPreferences.edit().putString(key, TextUtils.join("‚‗‚", myIntList)).apply()
    }


    fun putLong(key: String?, value: Long) {
        checkForNullKey(key)
        myPreferences.edit().putLong(key, value).apply()
    }


    fun putFloat(key: String?, value: Float) {
        checkForNullKey(key)
        myPreferences.edit().putFloat(key, value).apply()
    }


    fun putDouble(key: String?, value: Double) {
        checkForNullKey(key)
        putString(key, value.toString())
    }

    fun putListDouble(key: String?, doubleList: ArrayList<Double>) {
        checkForNullKey(key)
        val myDoubleList = doubleList.toTypedArray()
        myPreferences.edit().putString(key, TextUtils.join("‚‗‚", myDoubleList)).apply()
    }


    fun putString(key: String?, value: String?) {
        checkForNullKey(key)
        checkForNullValue(value)
        myPreferences.edit().putString(key, value).apply()
    }


    fun putListString(key: String?, stringList: ArrayList<String>) {
        checkForNullKey(key)
        val myStringList = stringList.toTypedArray()
        myPreferences.edit().putString(key, TextUtils.join("‚‗‚", myStringList)).apply()
    }


    fun putBoolean(key: String?, value: Boolean) {
        checkForNullKey(key)
        myPreferences.edit().putBoolean(key, value).apply()
    }

    /*    fun putObject(key: String?, obj: Any?) {
            checkForNullKey(key)
            val gson = Gson()
            putString(key, gson.toJson(obj))
        }*/

    /*
        fun <T> putListObject(key: String?, objArray: ArrayList<T>) {
            checkForNullKey(key)
            val gson = Gson()
            val objStrings = ArrayList<String>()
            for (obj in objArray) {
                objStrings.add(gson.toJson(obj))
            }
            putListString(key, objStrings)
        }
    */


    fun remove(key: String?) {
        myPreferences.edit().remove(key).apply()
    }

    fun deleteImage(path: String?): Boolean {
        return File(path).delete()
    }


    fun clear() {
        myPreferences.edit().clear().apply()
    }


    val all: Map<String, *>
        get() = myPreferences.all

    fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?,
    ) {
        myPreferences.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener?,
    ) {
        myPreferences.unregisterOnSharedPreferenceChangeListener(listener)
    }

    fun checkForNullKey(key: String?) {
        if (key == null) {
            throw NullPointerException()
        }
    }

    fun checkForNullValue(value: String?) {
        if (value == null) {
            throw NullPointerException()
        }
    }

    companion object {
        private var instance: MYSharedPreferences? = null
        fun getInstance(context: Context): MYSharedPreferences {
            return instance ?: MYSharedPreferences(context).also {
                instance = it
            }
        }


        val isExternalStorageWritable: Boolean
            get() = (Environment.MEDIA_MOUNTED == Environment.getExternalStorageState())


        val isExternalStorageReadable: Boolean
            get() {
                val state = Environment.getExternalStorageState()
                return Environment.MEDIA_MOUNTED == state || Environment.MEDIA_MOUNTED_READ_ONLY == state
            }
    }
}