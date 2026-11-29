package com.github.ojacquemart.adventofcode.plugin.execution

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.github.ojacquemart.adventofcode.plugin.Messages
import com.github.ojacquemart.adventofcode.plugin.http.AocGetLevel
import com.github.ojacquemart.adventofcode.plugin.http.AocSubmitAnswer
import com.github.ojacquemart.adventofcode.plugin.stars.StarsService
import com.intellij.notification.NotificationGroupManager
import com.intellij.openapi.project.Project

/** Blocking: resolves the level to submit, posts the answer and reports the feedback. Call off the EDT. */
class ProcessOutputSubmitter(private val project: Project) {

    fun submit(answer: Answer) {
        when (val level = AocGetLevel.getLevel(answer.yearDay)) {
            null -> notify(answer.yearDay, Answer.Feedback(Messages.message("submit.solved")))
            else -> doSubmit(answer.copy(level = level.level))
        }
    }

    private fun doSubmit(answer: Answer) {
        val feedback = AocSubmitAnswer.submit(answer)
        if (feedback.isCorrect) {
            StarsService.instance.recordAcceptedAnswer(answer.yearDay, answer.level)
        }

        notify(answer.yearDay, feedback)
    }

    private fun notify(yearDay: Answer.YearDay, feedback: Answer.Feedback) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(Aoc.ID)
            .createNotification(
                Messages.message("submit.notification.title.day", yearDay.toString()),
                feedback.message,
                feedback.getNotificationType(),
            )
            .notify(project)
    }

}
