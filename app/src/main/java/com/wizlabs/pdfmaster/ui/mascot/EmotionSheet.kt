package com.wizlabs.pdfmaster.ui.mascot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wizlabs.pdfmaster.WizBg
import com.wizlabs.pdfmaster.WizMuted
import com.wizlabs.pdfmaster.engine.Expression

/** Debug-only (opened with `--ez wiz_sheet true` on a debuggable build): every emotion side by side, for the QA emotion sheet. */
@Composable
fun EmotionSheet() {
    LazyVerticalGrid(
        GridCells.Fixed(2), Modifier.fillMaxSize().background(WizBg).statusBarsPadding().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(Expression.entries.toList()) { e ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Paige(e, size = 120.dp, glasses = e == Expression.FOCUSED, lockProp = false)
                Text(e.name.lowercase(), style = MaterialTheme.typography.labelMedium, color = WizMuted)
            }
        }
    }
}
