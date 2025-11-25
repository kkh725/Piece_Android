package com.puzzle.datastore.serializer

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.google.protobuf.InvalidProtocolBufferException
import com.puzzle.datastore.proto.ProfileData
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileDataSerializer @Inject constructor() : Serializer<ProfileData> {
    override val defaultValue: ProfileData = ProfileData.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): ProfileData {
        try {
            return ProfileData.parseFrom(input)
        } catch (exception: InvalidProtocolBufferException) {
            throw CorruptionException("Cannot read proto.", exception)
        }
    }

    override suspend fun writeTo(t: ProfileData, output: OutputStream) {
        t.writeTo(output)
    }
}