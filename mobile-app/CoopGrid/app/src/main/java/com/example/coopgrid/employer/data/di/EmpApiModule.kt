package com.example.coopgrid.employer.data.di

import com.example.coopgrid.employer.dashboard.features.job_post.data.JobPostApiService
import com.example.coopgrid.employer.data.apiservice.EmpApiService
import com.example.coopgrid.employer.registration.data.auth.EmployerAuthApiService
import com.example.coopgrid.employer.registration.data.details.EmpApiRgtService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object EmpApiModule {

    @Provides
    @Singleton
    fun provideEmployerAuthApiService(
        @EmployerNetwork retrofit: Retrofit
    ): EmployerAuthApiService {
        return retrofit.create(EmployerAuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideEmpApiRgtService(
        @EmployerNetwork retrofit: Retrofit
    ): EmpApiRgtService {
        return retrofit.create(EmpApiRgtService::class.java)
    }

    @Provides
    @Singleton
    fun provideJobPostApiService(
        @EmployerNetwork retrofit: Retrofit
    ): JobPostApiService {
        return retrofit.create(JobPostApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideEmpApiService(
        @EmployerNetwork retrofit: Retrofit
    ): EmpApiService {
        return retrofit.create(EmpApiService::class.java)
    }

}