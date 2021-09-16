package com.ivacy.modules

import com.ivacy.data.source.IvacyRepository
import com.ivacy.uiTV.authentication.signup.SignUpTVRepository
import com.ivacy.uiTV.plans.PaymentPlansTVRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object RepositoryModule {

    @Singleton
    @Provides
    fun getSignUpRepository(ivacyRepository: IvacyRepository
    ): SignUpTVRepository = SignUpTVRepository(ivacyRepository)

    @Singleton
    @Provides
    fun getPaymentPlansRepository(ivacyRepository: IvacyRepository
    ): PaymentPlansTVRepository = PaymentPlansTVRepository(ivacyRepository)
}