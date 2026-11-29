package com.github.ojacquemart.adventofcode.plugin.execution

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.github.ojacquemart.adventofcode.plugin.AocTasks
import com.github.ojacquemart.adventofcode.plugin.BUNDLE
import com.github.ojacquemart.adventofcode.plugin.Messages
import com.intellij.execution.process.BaseOSProcessHandler
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.process.ProcessListener
import com.intellij.execution.process.ProcessOutputType
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Key
import org.jetbrains.annotations.PropertyKey

class ProcessResultHandler(
    private val project: Project,
    private val mainClass: String? = null,
) : ProcessListener {

    // Written by the output reader thread, read on termination: StringBuffer is synchronized
    private val stdout = StringBuffer()

    override fun processTerminated(event: ProcessEvent) {
        // A run stopped by the user is not a failure worth reporting
        if (event.processHandler.getUserData(ProcessHandler.TERMINATION_REQUESTED) == true) return

        when (val outcome = decide(event.exitCode, stdout.toString(), getYearDay(event))) {
            // Network work must not block the process termination thread
            is Outcome.Submit -> AocTasks.getInstance(project).submit(outcome.answer)
            is Outcome.Skip -> notifySkipped(outcome)
        }
    }

    /**
     * Prefer the main class resolved by the run configuration; fall back to parsing the command line,
     * which is only available for local processes.
     */
    private fun getYearDay(event: ProcessEvent): Answer.YearDay? =
        mainClass?.let { Answer.YearDay.fromMainClass(it) }
            ?: (event.source as? BaseOSProcessHandler)?.commandLine?.let { Answer.YearDay.fromCommandLine(it) }

    private fun notifySkipped(skip: Outcome.Skip) {
        val reason = Messages.message(skip.reasonKey, *skip.params.toTypedArray())

        NotificationGroupManager.getInstance()
            .getNotificationGroup(Aoc.ID)
            .createNotification(
                Messages.message("submit.notification.title"),
                Messages.message("submit.skipped", reason),
                NotificationType.WARNING,
            )
            .notify(project)
    }

    override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
        val processOutputType = outputType as? ProcessOutputType ?: return

        if (processOutputType.baseOutputType == ProcessOutputType.STDOUT) {
            stdout.append(event.text)
        }
    }

    sealed interface Outcome {
        data class Submit(val answer: Answer) : Outcome
        /** The reason is a message bundle key, resolved only when notifying. */
        data class Skip(
            @PropertyKey(resourceBundle = BUNDLE) val reasonKey: String,
            val params: List<String> = emptyList(),
        ) : Outcome
    }

    companion object {
        /** Submitting a wrong answer costs a lockout on Advent of Code, so anything doubtful is skipped. */
        fun decide(exitCode: Int, stdout: String, yearDay: Answer.YearDay?): Outcome {
            if (exitCode != 0) return Outcome.Skip("submit.skipped.exit.code", listOf(exitCode.toString()))

            val answer = extractAnswer(stdout) ?: return Outcome.Skip("submit.skipped.no.output")
            if (yearDay?.year == null || yearDay.day == null) {
                return Outcome.Skip("submit.skipped.no.year.day")
            }

            return Outcome.Submit(Answer(yearDay = yearDay, answer = answer))
        }

        /**
         * The answer is the last non-blank line printed on stdout.
         * Output arrives in arbitrary chunks, so lines are rebuilt from the whole text; trimming drops CR and spaces.
         */
        fun extractAnswer(stdout: String): String? =
            stdout.lineSequence()
                .map { it.trim() }
                .lastOrNull { it.isNotEmpty() }
    }

}
