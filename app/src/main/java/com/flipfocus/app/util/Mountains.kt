package com.flipfocus.app.util

data class Mountain(val name: String, val heightM: Int)

object Mountains {
    private val list = listOf(
        Mountain("Everest", 8849),
        Mountain("K2", 8611),
        Mountain("Kilimanjaro", 5895),
        Mountain("Ağrı Dağı", 5137),
        Mountain("Mont Blanc", 4806),
        Mountain("Kaçkar", 3937),
        Mountain("Erciyes", 3917),
        Mountain("Uludağ", 2543)
    )

    fun forSubject(subjectId: Long): Mountain = list[(subjectId % list.size).toInt()]
}