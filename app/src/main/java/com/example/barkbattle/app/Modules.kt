package com.example.barkbattle.app


import android.content.Context
import com.example.barkbattle.classes.MYSharedPreferences
import com.example.barkbattle.repositery.DataRespository
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object Modules {

    @Provides
    @Singleton
    fun provideSharedPref(@ApplicationContext context: Context): MYSharedPreferences {
        return MYSharedPreferences.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideFirebaseDatabase(): FirebaseDatabase = FirebaseDatabase.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()

    @Provides
    @Singleton
    fun provideRecordingRepository(
        @ApplicationContext context: Context,
        tinyDb: MYSharedPreferences,
        firebaseDatabase: FirebaseDatabase,
        firebaseStorage: FirebaseStorage,
    ): DataRespository {
        return DataRespository(context, tinyDb, firebaseDatabase, firebaseStorage)
    }




}