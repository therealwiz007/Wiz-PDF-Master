package com.wizlabs.pdfmaster.data

import java.net.URLEncoder

/** Pure helpers for the Rate, Send feedback and Share rows (PLAN §10, §12.6); no Android types so they are unit-tested. */
object WizLinks {
    const val PACKAGE = "com.wizlabs.pdfmaster"
    const val CONTACT = "valvetecho77@gmail.com"

    fun marketUri(pkg: String) = "market://details?id=$pkg"
    fun webUri(pkg: String) = "https://play.google.com/store/apps/details?id=$pkg"

    /** Play link of this app for the share text; the referrer tags installs that came from a share (no extra permission). */
    fun shareLink(pkg: String = PACKAGE, medium: String = "pdfmaster") =
        webUri(pkg) + "&referrer=" + enc("utm_source=share&utm_medium=$medium")

    /** Text next to a shared PDF. Null when the user switched it off: the PDF itself is never changed either way. */
    fun shareText(enabled: Boolean, appName: String, link: String = shareLink()): String? =
        if (enabled) "$appName\n$link" else null

    /** The other live Wiz Labs apps shown under Settings > More Wiz apps (never this app). Keep in step with WIZAPPS_PUBLISHED.md. */
    val FAMILY = listOf("com.wizlabs.gpscamera", "com.wizlabs.billbox", "com.wizlabs.photofit", "com.wizlabs.wizdipcharts", "com.wizlabs.fueldensity")

    fun feedbackSubject(appName: String, versionName: String) = "$appName $versionName feedback"

    /** Only the app version, Android version and device model: no ids, no logs. */
    fun feedbackBody(versionName: String, androidRelease: String, sdk: Int, model: String) =
        "\n\n---\nApp version: $versionName\nAndroid: $androidRelease (API $sdk)\nDevice: $model\n"

    /** mailto: URI with percent-encoded subject and body ('+' would be read as a plus in a mailto). */
    fun mailto(to: String, subject: String, body: String) = "mailto:$to?subject=${enc(subject)}&body=${enc(body)}"

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")
}
