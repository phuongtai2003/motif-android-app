package dev.taiphuong.motif.domain.taste.repository

import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.model.DesignMaterial

suspend fun TemplateRepository.designMaterial(): DesignMaterial = DesignMaterial(templates(), presets(), themeTexts())
