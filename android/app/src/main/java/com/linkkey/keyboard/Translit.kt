package com.linkkey.keyboard

import java.text.Normalizer

/** Hindi script -> English letters. Used for Hinglish and Roman Urdu output. */
object Translit {
    private fun m(s: String) = s.split(" ").associate { it[0] to it.substring(2) }
    private val V = m("अ:a आ:aa इ:i ई:ee उ:u ऊ:oo ऋ:ri ए:e ऐ:ai ओ:o औ:au ऑ:o")
    private val M = m("ा:aa ि:i ी:ee ु:u ू:oo ृ:ri े:e ै:ai ो:o ौ:au ॉ:o")
    private val C = m("क:k ख:kh ग:g घ:gh ङ:ng च:ch छ:chh ज:j झ:jh ञ:n ट:t ठ:th ड:d ढ:dh ण:n त:t थ:th द:d ध:dh न:n प:p फ:f ब:b भ:bh म:m य:y र:r ल:l व:v श:sh ष:sh स:s ह:h")
    private val N = m("क:q ख:kh ग:gh ज:z फ:f ड:r ढ:rh")
    private val X = m("ं:n ँ:n ः:h ।:. ॥:.")

    fun roman(text: String): String {
        val s = Normalizer.normalize(text, Normalizer.Form.NFD)
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            val c = C[ch]
            if (c != null) {
                var base = c
                if (i + 1 < s.length && s[i + 1] == '\u093C') { base = N[ch] ?: base; i++ }
                val nx = if (i + 1 < s.length) s[i + 1] else ' '
                if (M.containsKey(nx)) { sb.append(base).append(M[nx]); i++ }
                else if (nx == '\u094D') { sb.append(base); i++ }
                else sb.append(base).append('\u0001')
            } else if (V.containsKey(ch)) sb.append(V[ch])
            else if (X.containsKey(ch)) sb.append(X[ch])
            else if (ch != '\u093C') sb.append(ch)
            i++
        }
        return sb.toString().replace(Regex("\u0001(?![\\p{L}\u0001])"), "").replace('\u0001', 'a')
    }
}
