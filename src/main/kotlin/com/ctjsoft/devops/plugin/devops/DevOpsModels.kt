package com.ctjsoft.devops.plugin.devops

data class Product(
    val id: String,
    val name: String
)

data class WorkItem(
    val id: String, // Database primary key ID
    val code: String, // taskNo or bugCode
    val title: String,
    val status: String,
    val planTaskTime: String = "0",
    val spentTime: String = "0",
    val completion: String = "0"
)

data class DictValue(
    val id: String,
    val name: String
)

enum class WorkItemType(val value: String, val configFlag: String) {
    TASK("task", "Task"),
    BUG("bug", "Bug")
}
