package com.manage.rent.di

import com.manage.rent.data.repository.FirebaseRentRepository
import com.manage.rent.data.repository.RentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindRentRepository(
        firebaseRentRepository: FirebaseRentRepository
    ): RentRepository
}
