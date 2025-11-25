package com.puzzle.datastore.mapper

import com.puzzle.datastore.proto.ProtoTerm
import com.puzzle.datastore.proto.TermData
import com.puzzle.domain.model.terms.Term
import java.time.LocalDateTime

internal fun Term.toProto(): ProtoTerm = ProtoTerm.newBuilder()
    .setId(id)
    .setTitle(title)
    .setContent(content)
    .setRequired(required)
    .setStartDate(startDate.toString())
    .build()

internal fun ProtoTerm.toDomain(): Term = Term(
    id = id,
    title = title,
    content = content,
    required = required,
    startDate = LocalDateTime.parse(startDate)
)

internal fun List<Term>.toTermData(): TermData = TermData.newBuilder()
    .addAllTerms(this.map { it.toProto() })
    .build()

internal fun TermData.toTerms(): List<Term>? =
    if (termsList.isEmpty()) null else termsList.map { it.toDomain() }