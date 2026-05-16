package com.ctjsoft.devops.plugin.devops

import com.ctjsoft.devops.plugin.settings.DevOpsCredentialStore
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.CookieManager
import java.net.CookiePolicy
import java.util.concurrent.TimeUnit

class CompanyDevOpsClient {
    private val baseUrl = "https://devops.ctjsoft.com"
    private val gson = Gson()
    private val cookieManager = CookieManager().apply { setCookiePolicy(CookiePolicy.ACCEPT_ALL) }
    private val client = OkHttpClient.Builder()
        .cookieJar(JavaNetCookieJar(cookieManager))
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private var userId: String? = null

    fun login(): Boolean {
        val username = DevOpsCredentialStore.getUsername() ?: return false
        val password = DevOpsCredentialStore.getPassword() ?: return false

        val formBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("version", "3.0")
            .addFormDataPart("loginType", "password")
            .addFormDataPart("username", username)
            .addFormDataPart("password", password)
            .addFormDataPart("year", java.time.LocalDate.now().year.toString())
            .build()

        val request = Request.Builder()
            .url("$baseUrl/login")
            .post(formBody)
            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .build()

        return try {
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: ""
            userId = DevOpsResponseParser.parseUserId(body)
            response.isSuccessful && userId != null
        } catch (e: Exception) {
            false
        }
    }

    fun getProducts(): List<Product> {
        val uid = userId ?: return emptyList()
        val request = Request.Builder()
            .url("$baseUrl/devops-server/config/commonQuery/query/product/listByUserRight?userId=$uid&pageId=AbY8d4R")
            .get()
            .addHeader("user-context", "{\"userId\":\"$uid\",\"pageId\":\"AbY8d4R\"}")
            .build()

        return try {
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: ""
            val json = gson.fromJson(body, JsonObject::class.java)
            val data = json.getAsJsonArray("data")
            data.map {
                val obj = it.asJsonObject
                Product(
                    id = obj.get("prodId")?.asString ?: obj.get("productId")?.asString ?: obj.get("id")?.asString ?: "",
                    name = obj.get("prodCname")?.asString ?: "Unknown Product"
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getWorkItems(productId: String, type: WorkItemType): List<WorkItem> {
        val uid = userId ?: return emptyList()
        val payload = mapOf(
            "simpleFieldCondition" to mapOf(
                "topMenuId" to "DevPro",
                "pageId" to "AbY8d4R",
                "currentUser" to uid,
                "currentProductId" to "undefined",
                "configFlag" to type.configFlag,
                "parentId" to "createTime6259$0",
                "taskTypeQueryRule" to "0",
                "progressStatus" to "incomplete",
                "prodId" to listOf(productId)
            ),
            "groupId" to "1",
            "groupField" to "createTime",
            "groupFieldValue" to "createTime6259$0"
        )

        val request = Request.Builder()
            .url("$baseUrl/devops-server/config/v3/task/query/loadTaskListWithGroup")
            .post(gson.toJson(payload).toRequestBody("application/json".toMediaType()))
            .addHeader("user-context", "{\"userId\":\"$uid\",\"pageId\":\"AbY8d4R\"}")
            .build()

        return try {
            val response = client.newCall(request).execute()
            val rawBody = response.body?.string() ?: ""
            // Handle the potential JS expression in data field if necessary, 
            // but usually GSON might fail if it's not valid JSON.
            // For now assume standard JSON or use the cleaner.
            val json = gson.fromJson(rawBody, JsonObject::class.java)
            val dataArray = json.get("data").asJsonArray // Simplified for demo
            dataArray.map {
                val obj = it.asJsonObject
                WorkItem(
                    id = obj.get("id")?.asString ?: obj.get("taskId")?.asString ?: "",
                    code = obj.get("taskNo")?.asString ?: obj.get("bugCode")?.asString ?: "",
                    title = obj.get("taskName")?.asString ?: obj.get("bugName")?.asString ?: "",
                    status = obj.get("status")?.asString ?: "",
                    planTaskTime = DevOpsResponseParser.cleanNumberString(obj.get("planTaskTime")?.asString),
                    spentTime = DevOpsResponseParser.cleanNumberString(obj.get("devWorkload")?.asString),
                    completion = DevOpsResponseParser.cleanNumberString(obj.get("completion")?.asString)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getTaskTypes(): List<DictValue> {
        val uid = userId ?: return emptyList()
        val request = Request.Builder()
            .url("$baseUrl/platform-server/run/dictValue/query/queryDictValueByCode?eleCatalogCode=taskCatalog")
            .get()
            .addHeader("user-context", "{\"userId\":\"$uid\",\"pageId\":\"AbY8d4R\"}")
            .build()

        return try {
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: ""
            val json = gson.fromJson(body, JsonArray::class.java)
            json.map {
                val obj = it.asJsonObject
                DictValue(
                    id = obj.get("value")?.asString ?: "",
                    name = obj.get("valueName")?.asString ?: ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addWorkHour(
        date: String,
        typeId: String,
        hours: Double,
        completion: Int,
        content: String,
        taskId: String
    ): Boolean {
        val uid = userId ?: return false
        val payload = mapOf(
            "createTime" to date,
            "taskWorkhourType" to typeId,
            "spendTaskTime" to hours,
            "dayCompletion" to "$completion%",
            "workContent" to content,
            "taskId" to taskId,
            "createUser" to uid
        )

        val request = Request.Builder()
            .url("$baseUrl/devops-server/config/v3/task/add/addWorkHour")
            .post(gson.toJson(payload).toRequestBody("application/json".toMediaType()))
            .addHeader("user-context", "{\"userId\":\"$uid\",\"pageId\":\"AbY8d4R\"}")
            .build()

        return try {
            val response = client.newCall(request).execute()
            response.isSuccessful
        } catch (e: IOException) {
            false
        }
    }
}
