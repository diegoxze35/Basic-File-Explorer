package com.damm.files.di

import android.content.Context
import androidx.room.Room
import com.damm.files.data.database.RecentsDatabase
import com.damm.files.data.database.dao.RecentsDao
import com.damm.files.data.repository.FileRepository
import com.damm.files.data.repository.impl.FileRepositoryImpl
import com.damm.files.ui.favoritesDataStore
import com.damm.files.ui.viewmodel.FileBrowserViewModel
import com.damm.files.ui.viewmodel.FileEditorViewModel
import com.damm.files.ui.viewmodel.FileViewerViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {

    single<RecentsDatabase> {
        Room.databaseBuilder(
            get(),
            RecentsDatabase::class.java,
            "recents_database"
        ).fallbackToDestructiveMigration(false)
         .build()
    }

    single<RecentsDao> {
        get<RecentsDatabase>().recentsDao()
    }

    single<FileRepository> {
        val context = get<Context>()
        FileRepositoryImpl(
            context = context,
            favoritesDataStore = context.favoritesDataStore,
            recentsDao = get()
        )
    }

    viewModelOf(::FileBrowserViewModel)
    viewModelOf(::FileViewerViewModel)
    viewModelOf(::FileEditorViewModel)
}
