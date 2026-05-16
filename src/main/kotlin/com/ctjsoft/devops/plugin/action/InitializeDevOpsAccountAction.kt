package com.ctjsoft.devops.plugin.action

import com.ctjsoft.devops.plugin.settings.DevOpsCredentialStore
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages

class InitializeDevOpsAccountAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        
        val username = Messages.showInputDialog(
            project,
            "请输入 DevOps 用户名",
            "初始化 DevOps 账号",
            null,
            DevOpsCredentialStore.getUsername(),
            null
        ) ?: return

        val password = Messages.showPasswordDialog(
            project,
            "请输入 DevOps password 字段值 (F12 login 接口获取的密文)",
            "初始化 DevOps 账号",
            null
        ) ?: return

        DevOpsCredentialStore.saveCredentials(username, password)
        Messages.showInfoMessage(project, "DevOps 账号信息已保存", "成功")
    }
}
