plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.0"
    id("org.jetbrains.intellij") version "1.17.3"
}

// 使用 findProperty 获取属性并转换为 String
group = project.findProperty("pluginGroup")?.toString() ?: ""
version = project.findProperty("pluginVersion")?.toString() ?: ""

repositories {
    maven { url = uri("https://maven.aliyun.com/repository/public") }
    mavenCentral()
}

dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.okhttp3:okhttp-urlconnection:4.11.0")
    implementation("com.google.code.gson:gson:2.10.1")
}

intellij {
    version.set(project.findProperty("platformVersion")?.toString())
    type.set(project.findProperty("platformType")?.toString())
    plugins.set(listOf("git4idea"))
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        kotlinOptions.jvmTarget = "17"
    }

    patchPluginXml {
        sinceBuild.set(project.findProperty("pluginSinceBuild")?.toString())
        untilBuild.set(project.findProperty("pluginUntilBuild")?.toString())
    }
}
