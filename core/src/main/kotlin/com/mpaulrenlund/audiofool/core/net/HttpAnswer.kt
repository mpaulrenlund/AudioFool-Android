package com.mpaulrenlund.audiofool.core.net

/** One HTTP answer: the status and the body as text (Genius, LRCLIB, YouTube, GitHub). */
class HttpAnswer(val status: Int, val body: String)
