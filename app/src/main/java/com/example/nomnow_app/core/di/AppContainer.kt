package com.example.nomnow_app.core.di

import android.content.Context
import com.example.nomnow_app.core.local.OnboardingPreferences
import com.example.nomnow_app.core.local.SessionPreferences
import com.example.nomnow_app.core.local.ThemePreferences
import com.example.nomnow_app.core.network.AuthInterceptor
import com.example.nomnow_app.core.network.NetworkMonitor
import com.example.nomnow_app.core.network.RetrofitClient
import com.example.nomnow_app.core.utils.DefaultDispatchers
import com.example.nomnow_app.core.utils.DispatcherProvider
import com.example.nomnow_app.data.remote.api.CategoryApi
import com.example.nomnow_app.data.remote.api.RestaurantApi
import com.example.nomnow_app.data.repository.AuthRepositoryImpl
import com.example.nomnow_app.data.repository.RestaurantRepositoryImpl
import com.example.nomnow_app.domain.repository.AuthRepository
import com.example.nomnow_app.domain.repository.RestaurantRepository
import com.example.nomnow_app.domain.usecase.auth.ForgotPasswordUseCase
import com.example.nomnow_app.domain.usecase.auth.ObserveSessionUseCase
import com.example.nomnow_app.domain.usecase.auth.SignInUseCase
import com.example.nomnow_app.domain.usecase.auth.SignOutUseCase
import com.example.nomnow_app.domain.usecase.auth.SignUpUseCase
import com.example.nomnow_app.domain.usecase.restaurant.GetCategoriesUseCase
import com.example.nomnow_app.domain.usecase.restaurant.GetOffersUseCase
import com.example.nomnow_app.domain.usecase.restaurant.GetRestaurantDetailsUseCase
import com.example.nomnow_app.domain.usecase.restaurant.GetRestaurantsUseCase
import com.example.nomnow_app.domain.usecase.restaurant.SearchRestaurantsUseCase
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import kotlin.getValue

class AppContainer(private val context: Context) {
    val dispatchers: DispatcherProvider by lazy { DefaultDispatchers() }

    val onboardingPreferences: OnboardingPreferences by lazy {
        OnboardingPreferences(context)
    }

    val sessionPreferences: SessionPreferences by lazy {
        SessionPreferences(context)
    }

    val themePreferences: ThemePreferences by lazy {
        ThemePreferences(context)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(sessionPreferences)
    }

    val signInUseCase: SignInUseCase by lazy {
        SignInUseCase(authRepository)
    }

    val signUpUseCase: SignUpUseCase by lazy {
        SignUpUseCase(authRepository)
    }

    val signOutUseCase: SignOutUseCase by lazy {
        SignOutUseCase(authRepository)
    }

    val forgotPasswordUseCase: ForgotPasswordUseCase by lazy {
        ForgotPasswordUseCase(authRepository)
    }

    val observeSessionUseCase: ObserveSessionUseCase by lazy {
        ObserveSessionUseCase(authRepository)
    }

    val authInterceptor: AuthInterceptor by lazy {
        AuthInterceptor(sessionPreferences)
    }

    val okHttpClient: OkHttpClient by lazy {
        RetrofitClient.createOkHttpClient(authInterceptor)
    }

    val retrofit: Retrofit by lazy {
        RetrofitClient.createRetrofit(okHttpClient)
    }

    val networkMonitor: NetworkMonitor by lazy {
        NetworkMonitor(context)
    }

    val categoryApi: CategoryApi by lazy {
        retrofit.create(CategoryApi::class.java)
    }

    val restaurantApi: RestaurantApi by lazy {
        retrofit.create(RestaurantApi::class.java)
    }

    val restaurantRepository: RestaurantRepository by lazy {
        RestaurantRepositoryImpl(
            restaurantApi = restaurantApi,
            categoryApi = categoryApi
        )
    }

    val getRestaurantsUseCase: GetRestaurantsUseCase by lazy {
        GetRestaurantsUseCase(restaurantRepository)
    }

    val getCategoriesUseCase: GetCategoriesUseCase by lazy {
        GetCategoriesUseCase(restaurantRepository)
    }

    val getOffersUseCase: GetOffersUseCase by lazy {
        GetOffersUseCase(restaurantRepository)
    }

    val searchRestaurantsUseCase: SearchRestaurantsUseCase by lazy {
        SearchRestaurantsUseCase(restaurantRepository)
    }

    val getRestaurantDetailsUseCase: GetRestaurantDetailsUseCase by lazy {
        GetRestaurantDetailsUseCase(restaurantRepository)
    }
}