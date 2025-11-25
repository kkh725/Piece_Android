package com.puzzle.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.dataStoreFile
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.puzzle.datastore.datasource.matching.LocalMatchingDataSource
import com.puzzle.datastore.datasource.matching.LocalMatchingDataSourceImpl
import com.puzzle.datastore.datasource.profile.LocalProfileDataSource
import com.puzzle.datastore.datasource.profile.LocalProfileDataSourceImpl
import com.puzzle.datastore.datasource.term.LocalTermDataSource
import com.puzzle.datastore.datasource.term.LocalTermDataSourceImpl
import com.puzzle.datastore.datasource.token.LocalTokenDataSource
import com.puzzle.datastore.datasource.token.LocalTokenDataSourceImpl
import com.puzzle.datastore.datasource.user.LocalUserDataSource
import com.puzzle.datastore.datasource.user.LocalUserDataSourceImpl
import com.puzzle.datastore.proto.ProfileData
import com.puzzle.datastore.proto.TermData
import com.puzzle.datastore.serializer.ProfileDataSerializer
import com.puzzle.datastore.serializer.TermDataSerializer
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreProvidesModule {
    private const val TOKEN_DATASTORE_NAME = "TOKENS_PREFERENCES"
    private val Context.tokenDataStore by preferencesDataStore(name = TOKEN_DATASTORE_NAME)

    private const val USER_DATASTORE_NAME = "USERS_PREFERENCES"
    private val Context.userDataStore by preferencesDataStore(name = USER_DATASTORE_NAME)

    private const val MATCHING_DATASTORE_NAME = "MATCHING_PREFERENCES"
    private val Context.matchingDataStore by preferencesDataStore(name = MATCHING_DATASTORE_NAME)

    private const val TERM_PROTO_FILE = "term_datastore_proto.pb"
    private const val PROFILE_PROTO_FILE = "profile_datastore_proto.pb"

    @Provides
    @Singleton
    @Named("token")
    fun provideTokenDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.tokenDataStore

    @Provides
    @Singleton
    @Named("user")
    fun provideUserDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.userDataStore

    @Provides
    @Singleton
    @Named("matching")
    fun provideMatchingDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.matchingDataStore

    @Provides
    @Singleton
    fun provideTermDataSerializer(): TermDataSerializer = TermDataSerializer()

    @Provides
    @Singleton
    fun provideProfileDataSerializer(): ProfileDataSerializer = ProfileDataSerializer()

    @Provides
    @Singleton
    fun provideTermProtoDataStore(
        @ApplicationContext context: Context,
        serializer: TermDataSerializer
    ): DataStore<TermData> =
        DataStoreFactory.create(
            serializer = serializer,
            produceFile = { context.dataStoreFile(TERM_PROTO_FILE) }
        )

    @Provides
    @Singleton
    fun provideProfileProtoDataStore(
        @ApplicationContext context: Context,
        serializer: ProfileDataSerializer
    ): DataStore<ProfileData> =
        DataStoreFactory.create(
            serializer = serializer,
            produceFile = { context.dataStoreFile(PROFILE_PROTO_FILE) }
        )
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DatastoreBindsModule {

    @Binds
    @Singleton
    abstract fun bindsLocalTokenDataSource(
        localTokenDataSourceImpl: LocalTokenDataSourceImpl,
    ): LocalTokenDataSource

    @Binds
    @Singleton
    abstract fun bindsLocalUserDataSource(
        localUserDataSourceImpl: LocalUserDataSourceImpl,
    ): LocalUserDataSource

    @Binds
    @Singleton
    abstract fun bindsLocalMatchingDataSource(
        localMatchingDataSourceImpl: LocalMatchingDataSourceImpl,
    ): LocalMatchingDataSource

    @Binds
    @Singleton
    abstract fun bindsLocalTermDataSource(
        localTermDataSourceImpl: LocalTermDataSourceImpl
    ): LocalTermDataSource

    @Binds
    @Singleton
    abstract fun bindsLocalProfileDataSource(
        localProfileDataSourceImpl: LocalProfileDataSourceImpl
    ): LocalProfileDataSource

}