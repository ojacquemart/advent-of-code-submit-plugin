package com.github.ojacquemart.adventofcode.plugin.http

import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.intellij.credentialStore.Credentials
import com.intellij.ide.passwordSafe.PasswordSafe
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Owns the Advent of Code session cookie stored in the IDE password safe, and the "logged in" state derived from it.
 *
 * Password safe access is blocking, so writes run in the background on a single-threaded dispatcher:
 * they reach the store in call order. [isLoggedIn] is updated immediately and is safe to read from any thread.
 */
@Service(Service.Level.APP)
class CredentialsManager(
    private val cs: CoroutineScope,
) {

    companion object {
        private val LOGGER = logger<CredentialsManager>()

        @JvmStatic
        val instance: CredentialsManager
            get() = service()
    }

    @Suppress("OPT_IN_USAGE")
    private val storeDispatcher = Dispatchers.IO.limitedParallelism(1)

    private val initialized = AtomicBoolean(false)

    @Volatile
    var isLoggedIn: Boolean = false
        private set

    /** Loads the login state once per IDE session; later calls (one per opened project) do nothing. */
    fun init() {
        if (!initialized.compareAndSet(false, true)) return

        cs.launch(storeDispatcher) {
            LOGGER.debug("Init credentials")

            isLoggedIn = getCredentials()?.password != null
        }
    }

    fun update(credentials: Credentials) {
        LOGGER.debug("Update credentials")

        isLoggedIn = credentials.password != null
        cs.launch(storeDispatcher) { PasswordSafe.instance.set(Aoc.CREDENTIAL_ATTRS, credentials) }
    }

    fun clear() {
        LOGGER.debug("Clear credentials")

        isLoggedIn = false
        cs.launch(storeDispatcher) { PasswordSafe.instance.set(Aoc.CREDENTIAL_ATTRS, null) }
    }

    /** Blocking: call off the EDT. */
    fun getCredentials(): Credentials? =
        PasswordSafe.instance.get(Aoc.CREDENTIAL_ATTRS)

    // TODO try to use again getAsync after resolution of https://youtrack.jetbrains.com/issue/IJPL-217715/CredentialStoregetAsync-Missing-ApiStatus.Experimental-annotation-in-implementing-classes
    //private suspend fun getCredentials(): Credentials? =
    //  PasswordSafe.instance.getAsync(Aoc.CREDENTIAL_ATTRS).await()

}
