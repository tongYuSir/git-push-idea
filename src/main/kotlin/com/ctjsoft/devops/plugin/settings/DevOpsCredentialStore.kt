package com.ctjsoft.devops.plugin.settings

import com.intellij.credentialStore.CredentialAttributes
import com.intellij.credentialStore.generateServiceName
import com.intellij.ide.passwordSafe.PasswordSafe

object DevOpsCredentialStore {
    private const val SUBSYSTEM = "IssueLinkPush"
    private const val USERNAME_KEY = "issue-link-push.devops.username"
    private const val PASSWORD_KEY = "issue-link-push.devops.password"

    fun saveCredentials(username: String, password: String) {
        val attributes = createAttributes(USERNAME_KEY)
        PasswordSafe.instance.setPassword(attributes, password)
        // Store username in properties or as a non-password secret if needed, 
        // but PasswordSafe can also store it if we use Credentials object.
        // For simplicity, we'll use PasswordSafe for both or standard PropertiesComponent for username.
        com.intellij.ide.util.PropertiesComponent.getInstance().setValue(USERNAME_KEY, username)
    }

    fun getUsername(): String? {
        return com.intellij.ide.util.PropertiesComponent.getInstance().getValue(USERNAME_KEY)
    }

    fun getPassword(): String? {
        val attributes = createAttributes(USERNAME_KEY)
        return PasswordSafe.instance.getPassword(attributes)
    }

    private fun createAttributes(key: String): CredentialAttributes {
        return CredentialAttributes(generateServiceName(SUBSYSTEM, key))
    }
}
