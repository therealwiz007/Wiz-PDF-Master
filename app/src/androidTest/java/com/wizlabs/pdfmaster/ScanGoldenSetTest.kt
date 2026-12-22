package com.wizlabs.pdfmaster

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/** Instrumented wrapper (needs the online androidx.test cache); offline the same set runs via ScanGoldenReceiver. */
@RunWith(AndroidJUnit4::class)
class ScanGoldenSetTest {
    @Test fun everyScene_isFoundWarpedAndFilteredReadably() { println(ScanGolden.run()) }
}
