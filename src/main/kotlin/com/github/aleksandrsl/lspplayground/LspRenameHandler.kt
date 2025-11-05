package com.github.aleksandrsl.lspplayground

import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.platform.lsp.api.LspServerManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.refactoring.rename.RenameHandler
import kotlinx.coroutines.launch
import org.eclipse.lsp4j.Position
import org.eclipse.lsp4j.RenameParams
import org.eclipse.lsp4j.TextDocumentIdentifier
import java.net.URI
import java.nio.file.Paths

private val LOG = logger<LspRenameHandler>()

class LspRenameHandler : RenameHandler {
    override fun isAvailableOnDataContext(dataContext: DataContext): Boolean {
        val editor = CommonDataKeys.EDITOR.getData(dataContext)
        val file = CommonDataKeys.PSI_FILE.getData(dataContext)

        if (editor == null || file == null) {
            return false
        }

        return isLspFile(file)
    }

    override fun invoke(project: Project, editor: Editor?, file: PsiFile, dataContext: DataContext?) {
        if (editor == null) return

        val offset = editor.caretModel.offset

        val newName = showRenameDialog(project)
        if (newName == null || newName.isEmpty()) {
            return
        }

        // Send LSP rename request
        performLspRename(project, file, offset, newName, editor)
    }

    override fun invoke(project: Project, elements: Array<PsiElement?>, dataContext: DataContext?) {
        // Handle array of elements if needed
    }

    private fun isLspFile(file: PsiFile?): Boolean {
        // Implement your logic to check if this file should use LSP rename
        // e.g., check file extension or language
        return true
    }

    private fun showRenameDialog(project: Project?): String? {
        return Messages.showInputDialog(
            project,
            "Enter new name:",
            "Rename",
            null
        )
    }

    private fun performLspRename(project: Project?, file: PsiFile, offset: Int, newName: String?, editor: Editor) {
        val line = editor.document.getLineNumber(offset)
        val column = offset - editor.document.getLineStartOffset(line)

        sendLspRenameRequest(project, file, line, column, newName)
    }

    private fun applyWorkspaceEdit(project: Project, edit: org.eclipse.lsp4j.WorkspaceEdit) {
        com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
            com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project) {
                edit.changes?.forEach { (uri, textEdits) ->
                    applyTextEdits(uri, textEdits)
                }

                edit.documentChanges?.forEach { change ->
                    if (change.isLeft) {
                        val docEdit = change.left
                        applyTextEdits(docEdit.textDocument.uri, docEdit.edits)
                    }
                }
            }
        }
    }

    private fun positionToOffset(document: com.intellij.openapi.editor.Document, position: Position): Int {
        val line = position.line
        val character = position.character
        val lineStart = document.getLineStartOffset(line)
        return lineStart + character
    }

    private fun applyTextEdits(uri: String, edits: List<org.eclipse.lsp4j.TextEdit>) {
        val file = VfsUtil.findFileByURL(URI.create(uri).toURL()) ?: return
        val document = com.intellij.openapi.fileEditor.FileDocumentManager.getInstance().getDocument(file) ?: return

        // Sort edits in reverse order to apply from end to start
        val sortedEdits = edits.sortedWith(compareByDescending<org.eclipse.lsp4j.TextEdit> {
            it.range.start.line
        }.thenByDescending {
            it.range.start.character
        })

        for (edit in sortedEdits) {
            val startOffset = positionToOffset(document, edit.range.start)
            val endOffset = positionToOffset(document, edit.range.end)
            document.replaceString(startOffset, endOffset, edit.newText)
        }
    }

    private fun sendLspRenameRequest(project: Project?, file: PsiFile, line: Int, character: Int, newName: String?) {
        if (project == null || newName == null) {
            return
        }
        val server =
            LspServerManager.getInstance(project).getServersForProvider(LuauLspServerSupportProvider::class.java)
                .firstOrNull()

        if (server == null) {
            return
        }

        val params = RenameParams().apply {
            textDocument = TextDocumentIdentifier(Paths.get(file.virtualFile.path).toUri().toString())
            position = Position(line, character)
            this.newName = newName
        }

        LuauCoroutineScopeService.getInstance(project).coroutineScope.launch {
            val workspaceEdit = server.sendRequest {
                it.textDocumentService.rename(params)
            }
            workspaceEdit?.let { edit ->
                applyWorkspaceEdit(project, edit)
            }
        }
    }
}
