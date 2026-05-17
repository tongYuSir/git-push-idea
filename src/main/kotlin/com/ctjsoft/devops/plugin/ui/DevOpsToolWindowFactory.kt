package com.ctjsoft.devops.plugin.ui

import com.ctjsoft.devops.plugin.action.PushWithDevOpsTaskAction
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.content.ContentFactory
import java.awt.BorderLayout
import java.awt.GridLayout
import javax.swing.JButton
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.border.EmptyBorder

class DevOpsToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val content = ContentFactory.getInstance().createContent(
            createMainPanel(project),
            "DevOps 推送",
            false
        )
        toolWindow.contentManager.addContent(content)
    }

    private fun createMainPanel(project: Project): JPanel {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = EmptyBorder(15, 15, 15, 15)

        // 顶部信息
        val infoLabel = JLabel("<html><body style='width: 250px'>" +
            "<h3>🚀 Issue Link Push</h3>" +
            "<p>规范化 Git Push 流程</p>" +
            "<p>关联 DevOps 工作项</p>" +
            "<p>自动登记工时</p>" +
            "</body></html>")

        // 快捷操作按钮
        val pushBtn = JButton("⚡ 关联任务并推送").apply {
            addActionListener {
                val action = ActionManager.getInstance()
                    .getAction("com.ctjsoft.devops.plugin.action.PushWithDevOpsTaskAction")
                action?.actionPerformed(
                    AnActionEvent.createFromDataContext(
                        "", null, project
                    )
                )
            }
        }

        val settingsBtn = JButton("⚙️ 配置 DevOps 账号").apply {
            addActionListener {
                val action = ActionManager.getInstance()
                    .getAction("com.ctjsoft.devops.plugin.action.InitializeDevOpsAccountAction")
                action?.actionPerformed(
                    AnActionEvent.createFromDataContext(
                        "", null, project
                    )
                )
            }
        }

        // 布局
        val btnPanel = JPanel(GridLayout(2, 1, 5, 10)).apply {
            add(pushBtn)
            add(settingsBtn)
        }

        panel.add(infoLabel, BorderLayout.NORTH)
        panel.add(btnPanel, BorderLayout.CENTER)

        return panel
    }
}
