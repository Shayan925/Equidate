package dev.cs346.equidate.model

import kotlin.test.Test
import kotlin.test.assertEquals

class AuthModeTest {
    @Test
    fun signInModeProvidesExistingUserCopy() {
        assertEquals("Sign In", AuthMode.SignIn.title)
        assertEquals("Welcome back", AuthMode.SignIn.description)
    }

    @Test
    fun signUpModeProvidesAccountCreationCopy() {
        assertEquals("Sign Up", AuthMode.SignUp.title)
        assertEquals("Create your account", AuthMode.SignUp.description)
    }
}
