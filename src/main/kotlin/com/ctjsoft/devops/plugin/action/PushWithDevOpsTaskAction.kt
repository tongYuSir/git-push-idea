package com.ctjsoft.devops.plugin.action

import com.ctjsoft.devops.plugin.devops.CompanyDevOpsClient
import com.ctjsoft.devops.plugin.devops.WorkItemType
import com.ctjsoft.devops.plugin.git.AmendAndPushService
import com.ctjsoft.devops.plugin.ui.DevOpsTaskDialog
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages

class PushWithDevOpsTaskAction : AnAction() {
    private val client = CompanyDevOpsClient()

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        ProgressManager.getInstance().run(object : Task.Modal(project, "正在登录 DevOps...", false) {
            override fun run(indicator: ProgressIndicator) {
                if (client.login()) {
                    indicator.text = "正在获取产品列表..."
                    val products = client.getProducts()
                    
                    com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
                        val dialog = DevOpsTaskDialog(project, products, client)
                        if (dialog.showAndGet()) {
                            val result = dialog.getResult()
                            executePush(project, result)
                        }
                    }
                } else {
                    com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
                        Messages.showErrorDialog(project, "登录失败，请检查账号信息或网络", "错误")
                    }
                }
            }
        })
    }

    private fun executePush(project: Project, data: DevOpsTaskDialog.Result) {
        val gitService = AmendAndPushService(project)
        
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "正在重写 Commit 并推送...", true) {
            override fun run(indicator: ProgressIndicator) {
                try {
                    // 1. Check unpushed commits
                    val unpushedCount = gitService.getUnpushedCommitsCount()
                    if (unpushedCount == 0) {
                        showNotify(project, "没有未推送的 Commit", NotificationType.WARNING)
                        return
                    }

                    // 2. Generate message
                    val commitMsg = generateCommitMsg(data)
                    
                    // 3. Amend
                    gitService.amendLatestCommit(commitMsg)
                    
                    // 4. Push
                    if (gitService.push()) {
                        showNotify(project, "Push 成功，正在登记工时...", NotificationType.INFORMATION)
                        
                        // 5. Register Work Hour
                        val success = client.addWorkHour(
                            date = java.time.LocalDate.now().toString(),
                            typeId = if (data.workItemType == WorkItemType.BUG) "13" else data.taskTypeId ?: "13",
                            hours = data.hours,
                            completion = data.completion,
                            content = data.subject,
                            taskId = data.workItem.id
                        )
                        
                        if (success) {
                            showNotify(project, "工时登记成功！", NotificationType.INFORMATION)
                        } else {
                            showNotify(project, "Push 成功，但工时登记失败", NotificationType.ERROR)
                        }
                    } else {
                        showNotify(project, "Push 失败", NotificationType.ERROR)
                    }
                } catch (e: Exception) {
                    showNotify(project, "操作失败: ${e.message}", NotificationType.ERROR)
                }
            }
        })
    }

    private fun generateCommitMsg(data: DevOpsTaskDialog.Result): String {
        return if (data.commitType == "Merge") {
            "Merge ${data.subject} scrum -e ${data.workItem.code} -h:${data.hours} -s:${data.completion}"
        } else {
            "${data.commitType.lowercase()}:${data.subject} scrum -e ${data.workItem.code} -h:${data.hours} -s:${data.completion}"
        }
    }

    private fun showNotify(project: Project, content: String, type: NotificationType) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("Issue Link Push Notification")
            .createNotification(content, type)
            .notify(project)
    }
}
