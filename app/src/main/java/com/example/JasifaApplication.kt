package com.example

import android.app.Application
import com.example.data.BibleComparisonRepository
import com.example.data.BibleDictionaryRepository
import com.example.data.BibleJsonRepository
import com.example.data.CrossReferencesRepository
import com.example.data.RevelacionRepository
import com.google.firebase.firestore.FirebaseFirestore

class JasifaApplication : Application() {

    val firestore: FirebaseFirestore by lazy {
        val databaseId = getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(databaseId)
    }

    val revelacionRepository: RevelacionRepository by lazy {
        RevelacionRepository(firestore)
    }

    val bibleJsonRepository: BibleJsonRepository by lazy {
        BibleJsonRepository(applicationContext)
    }

    val bibleComparisonRepository: BibleComparisonRepository by lazy {
        BibleComparisonRepository(bibleJsonRepository)
    }

    val dictionaryRepository: BibleDictionaryRepository by lazy {
        BibleDictionaryRepository(applicationContext)
    }

    val crossReferencesRepository: CrossReferencesRepository by lazy {
        CrossReferencesRepository(applicationContext)
    }
}
