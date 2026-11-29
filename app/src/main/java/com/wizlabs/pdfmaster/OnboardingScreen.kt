package com.wizlabs.pdfmaster

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wizlabs.pdfmaster.engine.Action
import com.wizlabs.pdfmaster.engine.Expression
import com.wizlabs.pdfmaster.ui.mascot.Paige
import kotlinx.coroutines.launch

/** First-run welcome (handoff 12.1): three cards with Paige. No ads, no permission requests here (the camera asks when first used). */
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val pager = rememberPagerState { 3 }
    val scope = rememberCoroutineScope()
    val titles = listOf(R.string.ob1_title, R.string.ob2_title, R.string.ob3_title)
    val bodies = listOf(R.string.ob1_body, R.string.ob2_body, R.string.ob3_body)
    val moods = listOf(Expression.HAPPY, Expression.PROUD, Expression.EXCITED)
    Column(Modifier.fillMaxSize().background(WizBg).statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDone) { Text(stringResource(R.string.ob_skip), color = WizMuted) }
        }
        HorizontalPager(pager, Modifier.weight(1f)) { i ->
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Paige(moods[i], size = 140.dp, action = if (i == 0) Action.WAVE else Action.NONE, actionToken = if (pager.currentPage == i) 1 else 0)
                Spacer(Modifier.height(28.dp))
                Text(stringResource(titles[i]), style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text(stringResource(bodies[i]), style = MaterialTheme.typography.bodyLarge, color = WizMuted, textAlign = TextAlign.Center)
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center) {
            repeat(3) { i ->
                Box(Modifier.padding(4.dp).size(if (i == pager.currentPage) 22.dp else 8.dp, 8.dp).clip(CircleShape).background(if (i == pager.currentPage) WizYellow else WizLine))
            }
        }
        Button(
            onClick = { if (pager.currentPage < 2) scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } else onDone() },
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(bottom = 0.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = WizYellow, contentColor = WizInk)
        ) { Text(stringResource(if (pager.currentPage < 2) R.string.ob_next else R.string.ob_start), style = MaterialTheme.typography.labelLarge) }
        Spacer(Modifier.height(16.dp))
    }
}
