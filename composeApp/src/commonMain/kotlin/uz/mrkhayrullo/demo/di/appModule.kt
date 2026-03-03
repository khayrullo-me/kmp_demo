package uz.mrkhayrullo.demo.di

import uz.mrkhayrullo.demo.presentation.auth.viewmodule.AuthViewModel
import uz.mrkhayrullo.demo.presentation.history.viewModule.HistoryViewModel
import uz.mrkhayrullo.demo.presentation.loyalty.viewModule.LoyaltyViewModel

// shared/src/commonMain/kotlin/uz/mrkhayrullo/demo/di/AppModule.kt

import org.koin.dsl.module
import uz.mrkhayrullo.demo.data.MockDataSource
import uz.mrkhayrullo.demo.data.repository.AuthRepositoryImpl
import uz.mrkhayrullo.demo.data.repository.LoyaltyRepositoryImpl
import uz.mrkhayrullo.demo.data.repository.PurchaseRepositoryImpl
import uz.mrkhayrullo.demo.domain.repository.AuthRepository
import uz.mrkhayrullo.demo.domain.repository.LoyaltyRepository
import uz.mrkhayrullo.demo.domain.repository.PurchaseRepository
import uz.mrkhayrullo.demo.domain.usecase.CalculateCashbackUseCase
import uz.mrkhayrullo.demo.domain.usecase.GetCurrentUserUseCase
import uz.mrkhayrullo.demo.domain.usecase.GetLoyaltyBalanceUseCase
import uz.mrkhayrullo.demo.domain.usecase.GetPurchaseDetailUseCase
import uz.mrkhayrullo.demo.domain.usecase.GetPurchaseHistoryUseCase
import uz.mrkhayrullo.demo.domain.usecase.LoginUseCase
import uz.mrkhayrullo.demo.domain.usecase.LogoutUseCase

// ── Data ──────────────────────────────────────────────────────────────────────

val dataModule = module {
    single { MockDataSource() }
    single<AuthRepository>     { AuthRepositoryImpl(get()) }
    single<PurchaseRepository> { PurchaseRepositoryImpl(get()) }
    single<LoyaltyRepository>  { LoyaltyRepositoryImpl(get()) }
}

// ── Domain ────────────────────────────────────────────────────────────────────

val domainModule = module {
    factory { LoginUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { GetCurrentUserUseCase(get()) }
    factory { GetPurchaseHistoryUseCase(get()) }
    factory { GetPurchaseDetailUseCase(get()) }
    factory { GetLoyaltyBalanceUseCase(get(), get()) }
    factory { CalculateCashbackUseCase() }
}

// ── Presentation ──────────────────────────────────────────────────────────────

val presentationModule = module {
    factory {
        AuthViewModel(
            loginUseCase = get(),
            logoutUseCase = get(),
            biometricAuthenticator = get()
        )
    }
    factory {
        HistoryViewModel(
            getHistoryUseCase = get(),
            getDetailUseCase = get()
        )
    }
    factory {
        LoyaltyViewModel(
            getLoyaltyBalanceUseCase = get(),
            getPurchaseHistoryUseCase = get(),
            calculateCashbackUseCase = get()
        )
    }
}

// ── Barcha modullar birlashtirilgan ───────────────────────────────────────────

val sharedModules = listOf(dataModule, domainModule, presentationModule)