package uz.mrkhayrullo.demo.di


import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import uz.mrkhayrullo.demo.ActivityProvider
import uz.mrkhayrullo.demo.bio.BiometricAuthenticator

val androidModule = module {
    // BiometricAuthenticator — Context talab qiladi, shuning uchun androidMain da


    single {

            BiometricAuthenticator(androidContext())

    }
}

