package com.puzzle.datastore.serializer

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.google.protobuf.InvalidProtocolBufferException
import com.puzzle.datastore.proto.TermData
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TermDataSerializer @Inject constructor() : Serializer<TermData> {
    override val defaultValue: TermData = TermData.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): TermData {
        try {
            return TermData.parseFrom(input)
        } catch (exception: InvalidProtocolBufferException) {
            throw CorruptionException("Cannot read proto.", exception)
        }
    }

    override suspend fun writeTo(t: TermData, output: OutputStream) {
        t.writeTo(output)
    }
}