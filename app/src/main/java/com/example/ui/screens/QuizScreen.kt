package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SacredCard
import com.example.ui.components.SacredHeaderPill
import com.example.ui.theme.AuspiciousGreen
import com.example.ui.theme.AuspiciousGreenBg
import com.example.ui.theme.CardBorderWarm
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.CreamTileBg
import com.example.ui.theme.DeepInk
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonBg
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldPillBg
import com.example.ui.theme.MutedStone
import com.example.ui.theme.NeutralTileBg
import com.example.ui.theme.NotoSansDevanagariFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronDark
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SaffronSoftTile
import com.example.util.shareSpiritualText
import com.example.viewmodel.QuizSessionState

@Composable
fun QuizScreen(
    quizState: QuizSessionState,
    streakCount: Long,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onStartPracticeRound: () -> Unit,
    onRestartDailyQuiz: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SacredHeaderPill(
            title = "Daily Quiz",
            subtitle = "5 fresh Jain knowledge questions every day",
            icon = Icons.Filled.HelpOutline
        )

        // Streak & Progress Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = SaffronSoftTile,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CardBorderWarm)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = "Quiz Streak",
                        tint = SaffronPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "$streakCount day streak",
                        fontWeight = FontWeight.Bold,
                        color = SaffronDark,
                        fontSize = 13.sp
                    )
                }
            }

            if (quizState.questions.isNotEmpty() && !quizState.finished) {
                Text(
                    text = "Question ${quizState.currentIndex + 1} of ${quizState.questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MutedStone
                )
            }
        }

        if (quizState.questions.isEmpty()) {
            SacredCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Loading today's Jain quiz...", color = MutedStone)
                }
            }
            return
        }

        if (quizState.finished) {
            val total = quizState.questions.size.coerceAtLeast(1)
            val pct = (quizState.score * 100) / total
            SacredCard(modifier = Modifier.testTag("quiz_result_card")) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(SaffronLight, SaffronDark))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Quiz Completed",
                            tint = PureWhite,
                            modifier = Modifier.size(42.dp)
                        )
                    }

                    Text(
                        text = if (quizState.score >= 4) "अद्भुत! Wonderful Wisdom" else "Great Practice!",
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = DeepInk,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "${quizState.score} / $total",
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 52.sp,
                        color = SaffronPrimary
                    )

                    Text(
                        text = "$pct% accuracy · Current streak: $streakCount day${if (streakCount == 1L) "" else "s"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedStone
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = onStartPracticeRound,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronPrimary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quiz_practice_more_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Play Bonus Practice Round", fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRestartDailyQuiz,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, CardBorderWarm),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Retake Daily", color = DeepInk, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                shareSpiritualText(
                                    context,
                                    "Jin Vani Daily Quiz",
                                    "I scored ${quizState.score}/$total on today's Jin Vani Pathshala Daily Quiz! 🔥 $streakCount-day streak · जय जिनेन्द्र"
                                )
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, SaffronPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quiz_share_score_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share", color = SaffronPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return
        }

        val currentQ = quizState.questions[quizState.currentIndex]
        val progress = (quizState.currentIndex + 1).toFloat() / quizState.questions.size.toFloat()

        LinearProgressIndicator(
            progress = { progress },
            color = SaffronPrimary,
            trackColor = NeutralTileBg,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        SacredCard {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = GoldPillBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = currentQ.category,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = currentQ.question,
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    lineHeight = 29.sp,
                    color = DeepInk
                )

                if (currentQ.questionHindi.isNotBlank()) {
                    Text(
                        text = currentQ.questionHindi,
                        fontFamily = NotoSansDevanagariFontFamily,
                        fontSize = 15.sp,
                        color = GoldAccent
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                currentQ.options.forEachIndexed { idx, optionText ->
                    val answered = quizState.selectedOption != null
                    val isSelected = quizState.selectedOption == idx
                    val isCorrect = idx.toLong() == currentQ.correctIndex

                    val bgTarget = when {
                        !answered -> PureWhite
                        isCorrect -> AuspiciousGreenBg
                        isSelected && !isCorrect -> ErrorCrimsonBg
                        else -> NeutralTileBg.copy(alpha = 0.6f)
                    }
                    val borderTarget = when {
                        !answered -> CardBorderWarm
                        isCorrect -> AuspiciousGreen
                        isSelected && !isCorrect -> ErrorCrimson
                        else -> CardBorderWarm
                    }

                    val bg by animateColorAsState(targetValue = bgTarget, label = "opt_bg_$idx")
                    val border by animateColorAsState(targetValue = borderTarget, label = "opt_border_$idx")

                    Surface(
                        color = bg,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = !answered) { onSelectOption(idx) }
                            .testTag("quiz_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            answered && isCorrect -> AuspiciousGreen
                                            answered && isSelected -> ErrorCrimson
                                            else -> SaffronSoftTile
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ('A' + idx).toString(),
                                    color = if (answered && (isCorrect || isSelected)) PureWhite else SaffronPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepInk,
                                modifier = Modifier.weight(1f)
                            )
                            if (answered && isCorrect) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Correct",
                                    tint = AuspiciousGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else if (answered && isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Cancel,
                                    contentDescription = "Incorrect",
                                    tint = ErrorCrimson,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (quizState.selectedOption != null) {
                    Surface(
                        color = CreamTileBg,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CardBorderWarm),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val gotItRight = quizState.selectedOption.toLong() == currentQ.correctIndex
                            Text(
                                text = if (gotItRight) "Correct! · सही उत्तर" else "Insight · ज्ञान बिंदु",
                                color = if (gotItRight) AuspiciousGreen else GoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = currentQ.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepInk
                            )
                        }
                    }

                    Button(
                        onClick = onNextQuestion,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SaffronPrimary,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quiz_next_button")
                    ) {
                        Text(
                            text = if (quizState.currentIndex + 1 >= quizState.questions.size) "View Final Score" else "Next Question",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
