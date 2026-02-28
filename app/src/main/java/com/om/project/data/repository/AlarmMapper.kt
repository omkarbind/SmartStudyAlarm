package com.om.project.data.repository

import com.om.project.data.local.entity.AlarmEntity
import com.om.project.domain.model.AlarmCategory
import com.om.project.domain.model.AlarmModel

/** Convert Room entity → domain model. */
fun AlarmEntity.toDomain(): AlarmModel = AlarmModel(
    id           = id,
    timeInMillis = time,
    subject      = subject,
    category     = AlarmCategory.fromKey(category),
    isEnabled    = isEnabled
)

/** Convert domain model → Room entity. */
fun AlarmModel.toEntity(): AlarmEntity = AlarmEntity(
    id        = id,
    time      = timeInMillis,
    subject   = subject,
    category  = category.key,
    isEnabled = isEnabled
)
