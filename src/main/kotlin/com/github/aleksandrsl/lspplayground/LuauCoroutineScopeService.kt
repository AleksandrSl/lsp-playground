package com.github.aleksandrsl.lspplayground

import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import kotlinx.coroutines.CoroutineScope

@Service(Service.Level.PROJECT)
class LuauCoroutineScopeService(
    private val project: Project,
    val coroutineScope: CoroutineScope
) {
    companion object {
        @JvmStatic
        fun getInstance(project: Project): LuauCoroutineScopeService = project.service()
    }
}
