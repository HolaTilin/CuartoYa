package com.example.cuartoya.di

import com.example.cuartoya.BuildConfig
import com.example.cuartoya.data.local.SesionManager
import com.example.cuartoya.data.remote.api.CaracteristicaApiService
import com.example.cuartoya.data.remote.api.ConversacionApiService
import com.example.cuartoya.data.remote.api.FavoritoApiService
import com.example.cuartoya.data.remote.api.HabitacionApiService
import com.example.cuartoya.data.remote.api.ImagenApiService
import com.example.cuartoya.data.remote.api.ResenaApiService
import com.example.cuartoya.data.remote.api.UsuarioApiService
import com.example.cuartoya.data.remote.api.VisitaApiService
import com.example.cuartoya.data.repository.ConversacionRepositoryImpl
import com.example.cuartoya.data.repository.FavoritoRepositoryImpl
import com.example.cuartoya.data.repository.HabitacionRepositoryImpl
import com.example.cuartoya.data.repository.ResenaRepositoryImpl
import com.example.cuartoya.data.repository.UsuarioRepositoryImpl
import com.example.cuartoya.data.repository.VisitaRepositoryImpl
import com.example.cuartoya.domain.repository.ConversacionRepository
import com.example.cuartoya.domain.repository.FavoritoRepository
import com.example.cuartoya.domain.repository.HabitacionRepository
import com.example.cuartoya.domain.repository.ResenaRepository
import com.example.cuartoya.domain.repository.UsuarioRepository
import com.example.cuartoya.domain.repository.VisitaRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(sesion: SesionManager): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                val accion = request.url.pathSegments.lastOrNull()
                val token = if (accion == "login" || accion == "registro") null else sesion.getToken()
                val autorizada = if (token == null) request else request.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
                val response = chain.proceed(autorizada)
                if (token != null && response.code == 401) sesion.invalidar(token)
                response
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                else HttpLoggingInterceptor.Level.NONE
            })
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @CuartoYaRetrofit
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideUsuarioApiService(@CuartoYaRetrofit retrofit: Retrofit): UsuarioApiService = retrofit.create(UsuarioApiService::class.java)

    @Provides
    @Singleton
    fun provideHabitacionApiService(@CuartoYaRetrofit retrofit: Retrofit): HabitacionApiService = retrofit.create(HabitacionApiService::class.java)

    @Provides
    @Singleton
    fun provideCaracteristicaApiService(@CuartoYaRetrofit retrofit: Retrofit): CaracteristicaApiService =
        retrofit.create(CaracteristicaApiService::class.java)

    @Provides
    @Singleton
    fun provideImagenApiService(@CuartoYaRetrofit retrofit: Retrofit): ImagenApiService = retrofit.create(ImagenApiService::class.java)

    @Provides
    @Singleton
    fun provideFavoritoApiService(@CuartoYaRetrofit retrofit: Retrofit): FavoritoApiService = retrofit.create(FavoritoApiService::class.java)

    @Provides
    @Singleton
    fun provideConversacionApiService(@CuartoYaRetrofit retrofit: Retrofit): ConversacionApiService =
        retrofit.create(ConversacionApiService::class.java)

    @Provides
    @Singleton
    fun provideVisitaApiService(@CuartoYaRetrofit retrofit: Retrofit): VisitaApiService = retrofit.create(VisitaApiService::class.java)

    @Provides
    @Singleton
    fun provideResenaApiService(@CuartoYaRetrofit retrofit: Retrofit): ResenaApiService = retrofit.create(ResenaApiService::class.java)

    @Provides
    @Singleton
    fun provideUsuarioRepository(impl: UsuarioRepositoryImpl): UsuarioRepository = impl

    @Provides
    @Singleton
    fun provideHabitacionRepository(impl: HabitacionRepositoryImpl): HabitacionRepository = impl

    @Provides
    @Singleton
    fun provideFavoritoRepository(impl: FavoritoRepositoryImpl): FavoritoRepository = impl

    @Provides
    @Singleton
    fun provideConversacionRepository(impl: ConversacionRepositoryImpl): ConversacionRepository = impl

    @Provides
    @Singleton
    fun provideVisitaRepository(impl: VisitaRepositoryImpl): VisitaRepository = impl

    @Provides
    @Singleton
    fun provideResenaRepository(impl: ResenaRepositoryImpl): ResenaRepository = impl
}
