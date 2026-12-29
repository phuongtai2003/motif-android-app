package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.mapper.parseTemplateManifest
import dev.taiphuong.motif.domain.design.model.TemplateManifest

internal fun readManifests(): List<TemplateManifest> = TEMPLATE_JSON_BY_FILE.values.map(::parseTemplateManifest)
