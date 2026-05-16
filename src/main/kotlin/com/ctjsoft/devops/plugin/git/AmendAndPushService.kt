package com.ctjsoft.devops.plugin.git

import com.intellij.openapi.project.Project
import git4idea.GitUtil
import git4idea.commands.Git
import git4idea.commands.GitCommand
import git4idea.commands.GitLineHandler
import git4idea.repo.GitRepositoryManager

class AmendAndPushService(private val project: Project) {
    private val git = Git.getInstance()

    fun getUnpushedCommitsCount(): Int {
        val repository = GitRepositoryManager.getInstance(project).repositories.firstOrNull() ?: return 0
        val handler = GitLineHandler(project, repository.root, GitCommand.REV_LIST)
        handler.addParameters("--count", "@{u}..HEAD")
        val result = git.runCommand(handler)
        return if (result.success()) {
            result.outputAsJoinedString.trim().toIntOrNull() ?: 0
        } else 0
    }

    fun amendLatestCommit(message: String) {
        val repository = GitRepositoryManager.getInstance(project).repositories.firstOrNull() ?: throw Exception("未找到 Git 仓库")
        val handler = GitLineHandler(project, repository.root, GitCommand.COMMIT)
        handler.addParameters("--amend", "--only", "-m", message)
        val result = git.runCommand(handler)
        if (!result.success()) {
            throw Exception("Amend 失败: ${result.errorOutputAsJoinedString}")
        }
    }

    fun push(): Boolean {
        val repository = GitRepositoryManager.getInstance(project).repositories.firstOrNull() ?: return false
        val handler = GitLineHandler(project, repository.root, GitCommand.PUSH)
        val result = git.runCommand(handler)
        return result.success()
    }
}
