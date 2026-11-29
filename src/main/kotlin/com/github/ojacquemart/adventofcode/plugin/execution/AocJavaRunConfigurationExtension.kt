package com.github.ojacquemart.adventofcode.plugin.execution

import com.github.ojacquemart.adventofcode.plugin.Messages
import com.intellij.execution.RunConfigurationExtension
import com.intellij.execution.configurations.JavaParameters
import com.intellij.execution.configurations.RunConfigurationBase
import com.intellij.execution.configurations.RunnerSettings
import com.intellij.execution.process.ProcessHandler
import com.intellij.openapi.util.Key

class AocJavaRunConfigurationExtension : RunConfigurationExtension() {

    companion object {
        const val SERIALIZATION = "AOC_RUNNER"

        private val MAIN_CLASS = Key.create<String>("aoc.mainClass")
    }

    override fun getEditorTitle(): String = Messages.message("run.extension.title")

    override fun getSerializationId(): String = SERIALIZATION

    override fun isApplicableFor(configuration: RunConfigurationBase<*>): Boolean = true

    override fun isEnabledFor(
        applicableConfiguration: RunConfigurationBase<*>,
        runnerSettings: RunnerSettings?,
    ): Boolean {
        val enabled = super.isEnabledFor(applicableConfiguration, runnerSettings)
        val isRunningSettingSupported = runnerSettings is AocJavaRunner.Data

        return enabled && isRunningSettingSupported
    }

    override fun attachToProcess(
        configuration: RunConfigurationBase<*>,
        handler: ProcessHandler,
        runnerSettings: RunnerSettings?,
    ) {
        // One listener per process: output must never leak from one run into the next
        handler.addProcessListener(ProcessResultHandler(
                project = configuration.project,
                mainClass = configuration.getUserData(MAIN_CLASS),
            ))

        super.attachToProcess(configuration, handler, runnerSettings)
    }

    /**
     * Called right before the process starts, with the main class resolved by the run configuration
     * (Java or Kotlin). It is remembered on the configuration so [attachToProcess] can derive the year and day from it.
     */
    override fun <T : RunConfigurationBase<*>> updateJavaParameters(
        t: T,
        javaParameters: JavaParameters,
        runnerSettings: RunnerSettings?,
    ) {
        t.putUserData(MAIN_CLASS, javaParameters.mainClass)
    }

}
