package com.ctjsoft.devops.plugin.ui

import com.ctjsoft.devops.plugin.devops.*
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import java.awt.event.ItemEvent
import javax.swing.JComponent
import javax.swing.JPanel

class DevOpsTaskDialog(
    project: Project,
    private val products: List<Product>,
    private val client: CompanyDevOpsClient
) : DialogWrapper(project) {

    private val productCombo = ComboBox(products.map { it.name }.toTypedArray())
    private val typeCombo = ComboBox(arrayOf("task", "bug"))
    private val workItemCombo = ComboBox<String>()
    private val commitTypeCombo = ComboBox(arrayOf("feat", "fix", "perf", "refactor", "test", "style", "build", "chore", "upd", "Merge", "doc"))
    private val subjectField = JBTextField()
    private val hoursField = JBTextField()
    private val completionField = JBTextField()
    private val taskTypeCombo = ComboBox<String>() // For task work hour type
    
    private val infoLabel = JBLabel("参考信息: 请选择工作项")
    
    private var currentWorkItems = listOf<WorkItem>()
    private var currentTaskTypes = listOf<DictValue>()

    init {
        title = "关联 DevOps 任务"
        
        productCombo.addItemListener { if (it.stateChange == ItemEvent.SELECTED) updateWorkItems() }
        typeCombo.addItemListener { if (it.stateChange == ItemEvent.SELECTED) updateWorkItems() }
        workItemCombo.addItemListener { if (it.stateChange == ItemEvent.SELECTED) updateInfo() }
        
        updateWorkItems()
        init()
    }

    private fun updateWorkItems() {
        val product = products[productCombo.selectedIndex]
        val type = if (typeCombo.selectedItem == "task") WorkItemType.TASK else WorkItemType.BUG
        
        // In a real plugin, this should be done in background to avoid freezing UI
        currentWorkItems = client.getWorkItems(product.id, type)
        workItemCombo.removeAllItems()
        currentWorkItems.forEach { workItemCombo.addItem("${it.code} - ${it.title}") }
        
        if (type == WorkItemType.TASK) {
            currentTaskTypes = client.getTaskTypes()
            taskTypeCombo.removeAllItems()
            currentTaskTypes.forEach { taskTypeCombo.addItem(it.name) }
            taskTypeCombo.isVisible = true
        } else {
            taskTypeCombo.isVisible = false
        }
        
        updateInfo()
    }

    private fun updateInfo() {
        val index = workItemCombo.selectedIndex
        if (index >= 0 && index < currentWorkItems.size) {
            val item = currentWorkItems[index]
            infoLabel.text = "参考: 预计 ${item.planTaskTime}h, 已用 ${item.spentTime}h, 完成度 ${item.completion}%"
            completionField.text = item.completion
        } else {
            infoLabel.text = "无可用工作项"
        }
    }

    override fun createCenterPanel(): JComponent {
        return FormBuilder.createFormBuilder()
            .addLabeledComponent("选择产品:", productCombo)
            .addLabeledComponent("工作项类型:", typeCombo)
            .addLabeledComponent("选择工作项:", workItemCombo)
            .addComponent(infoLabel)
            .addSeparator()
            .addLabeledComponent("Commit Type:", commitTypeCombo)
            .addLabeledComponent("Subject:", subjectField)
            .addLabeledComponent("本次工时 (h):", hoursField)
            .addLabeledComponent("当前完成度 (%):", completionField)
            .addLabeledComponent("工时类型 (Task):", taskTypeCombo)
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    data class Result(
        val workItem: WorkItem,
        val workItemType: WorkItemType,
        val commitType: String,
        val subject: String,
        val hours: Double,
        val completion: Int,
        val taskTypeId: String?
    )

    fun getResult(): Result {
        val item = currentWorkItems[workItemCombo.selectedIndex]
        val taskType = if (taskTypeCombo.isVisible && taskTypeCombo.selectedIndex >= 0) 
            currentTaskTypes[taskTypeCombo.selectedIndex].id else null
            
        return Result(
            workItem = item,
            workItemType = if (typeCombo.selectedItem == "task") WorkItemType.TASK else WorkItemType.BUG,
            commitType = commitTypeCombo.selectedItem as String,
            subject = subjectField.text,
            hours = hoursField.text.toDoubleOrNull() ?: 0.0,
            completion = completionField.text.toIntOrNull() ?: 0,
            taskTypeId = taskType
        )
    }
}
