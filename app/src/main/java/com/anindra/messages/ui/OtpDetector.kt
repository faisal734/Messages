package com.anindra.messages.ui

object OtpDetector {

    private const val DIGIT = "0-9\\u0660-\\u0669\\u06F0-\\u06F9"
    private const val OPT_SEP = """[\s:\-#=،,]*"""

    // ── Tier 1: STRONG keywords (high precision, English + Arabic) ──
    private const val EN_STRONG = """(?:otp|one[\s-]?time|verification|verify|passcode|2fa|security[\s-]?code)"""
    private const val AR_STRONG =
        """(?:رمز\s+التحقق|كود\s+التحقق|رمز\s+التفعيل|كود\s+التفعيل|رمز\s+التوثيق|كود\s+التوثيق|رمز\s+الأمان|رمز\s+الدخول|كود\s+الدخول|كلمة\s+المرور\s+المؤقتة|كلمة\s+مرور\s+لمرة\s+واحدة|التحقق|تفعيل|توثيق)"""
    private val STRONG_KEYWORD = Regex(
        """(?i)(?:\b$EN_STRONG\b|$AR_STRONG)"""
    )

    // ── Tier 2: WEAK keywords (English + Arabic; need tighter context) ──
    private const val EN_WEAK = """(?:code|pin|token|password)"""
    private const val AR_WEAK = """(?:الرمز|الكود|رمز|كود|سري|رقم\s+سري|كلمة\s+المرور|مرور)"""
    private val WEAK_KEYWORD = Regex(
        """(?i)(?:\b$EN_WEAK\b|$AR_WEAK)"""
    )

    // ── Alphanumeric OTP: mix of letters + digits, 4-8 chars ──
    private val ALPHA_NUM_OTP = Regex(
        """(?<![a-zA-Z\d])([a-zA-Z]\d[a-zA-Z0-9]{2,6}[a-zA-Z0-9]?)(?![a-zA-Z\d])"""
    )

    // ── Digit patterns (ASCII, Arabic-Indic, Persian) ──
    private val GROUPED_6 = Regex("""(?<![$DIGIT-])([$DIGIT]{3})[ -]([$DIGIT]{3})(?![$DIGIT-])""")
    private val GROUPED_8 = Regex("""(?<![$DIGIT-])([$DIGIT]{4})[ -]([$DIGIT]{4})(?![$DIGIT-])""")
    private val BARE_6 = Regex("""(?<![$DIGIT])([$DIGIT]{6})(?![$DIGIT])""")
    private val YEAR = Regex("""(19|20)\d{2}""")

    // ── Filter: exclude money prefixes ──
    private val MONEY_PREFIX = Regex("""(?:₹|€|£|\$|Rs\.?|INR|SAR|AED|YER|EGP|ر\.س|د\.إ|ج\.م)\P{L}*""", RegexOption.IGNORE_CASE)

    private data class Candidate(val range: IntRange, val distance: Int)

    fun findRanges(body: String): List<IntRange> {
        val candidates = mutableListOf<Candidate>()

        // ── 1. STRONG keyword + digit window (including 0-gap word attachment like "OTP1234", "التحقق5544") ──
        _strongKeywordBefore(body, candidates)
        _strongKeywordAfter(body, candidates)
        _strongKeywordNearby(body, candidates)
        _strongKeywordGrouped(body, candidates)

        // ── 2. WEAK keyword tight window (including 0-gap attachment like "Code1234", "كود1234", "رمز582910") ──
        _weakKeywordTight(body, candidates)
        _weakKeywordAfter(body, candidates)

        // ── 3. Fallback: strong keyword + bare 6-digit ──
        _strongFallbackBare6(body, candidates)

        // ── 4. Fallback: alphanumeric OTP (only with strong keyword) ──
        _alphanumericFallback(body, candidates)

        // ── Deduplicate + filter + pick closest ──
        return _resolveCandidates(body, candidates)
    }

    // ── Strong: "Your otp 1234", "OTP1234", "رمز التحقق: 554433", "التحقق1234" ──
    private fun _strongKeywordBefore(body: String, out: MutableList<Candidate>) {
        val enPat = Regex("""(?i)\b$EN_STRONG(?=\b|\d)[^0-9\u0660-\u0669\u06F0-\u06F9]{0,8}([$DIGIT]{4,8})(?![$DIGIT])""")
        for (m in enPat.findAll(body)) {
            val g = m.groups[1]!!
            out += Candidate(g.range, g.range.first - m.range.first)
        }
        val arPat = Regex("""$AR_STRONG[^0-9\u0660-\u0669\u06F0-\u06F9]{0,8}([$DIGIT]{4,8})(?![$DIGIT])""")
        for (m in arPat.findAll(body)) {
            val g = m.groups[1]!!
            out += Candidate(g.range, g.range.first - m.range.first)
        }
    }

    // ── Strong: "1234 is your verification code", "1234 هو رمز التحقق", "1234التحقق" ──
    private fun _strongKeywordAfter(body: String, out: MutableList<Candidate>) {
        val enPat = Regex(
            """(?i)(?<![$DIGIT])([$DIGIT]{4,8})(?![$DIGIT])(?:\s*(?:is|:))?\s+(?:(?:your|the|my|google|app|login|bank)\s+){0,3}(?:verification[\s-]?code|one[\s-]?time[\s-]?code|otp|passcode|2fa|security[\s-]?code|verify)\b"""
        )
        for (m in enPat.findAll(body)) {
            val g = m.groups[1]!!
            out += Candidate(g.range, m.range.last - g.range.last)
        }
        val arPat = Regex(
            """(?<![$DIGIT])([$DIGIT]{4,8})(?![$DIGIT])(?:\s*(?:هو|هي|:)\s*)?(?:\s*(?:الخاص\s+بك|لك))?\s*$AR_STRONG"""
        )
        for (m in arPat.findAll(body)) {
            val g = m.groups[1]!!
            out += Candidate(g.range, m.range.last - g.range.last)
        }
    }

    // ── Strong: "Use 1234 to verify your number", "استخدم 1234 للتحقق" ──
    private fun _strongKeywordNearby(body: String, out: MutableList<Candidate>) {
        val enPat = Regex(
            """(?i)(?<![$DIGIT])([$DIGIT]{4,8})(?![$DIGIT])[^\p{L}$DIGIT]{0,3}(?:\p{L}{2,10}\s+){0,2}$EN_STRONG\b"""
        )
        for (m in enPat.findAll(body)) {
            val g = m.groups[1]!!
            out += Candidate(g.range, m.range.last - g.range.last)
        }
        val arPat = Regex(
            """(?<![$DIGIT])([$DIGIT]{4,8})(?![$DIGIT])[^\p{L}$DIGIT]{0,3}(?:\p{L}{2,12}\s+){0,2}$AR_STRONG"""
        )
        for (m in arPat.findAll(body)) {
            val g = m.groups[1]!!
            out += Candidate(g.range, m.range.last - g.range.last)
        }
    }

    // ── Strong: any keyword present → also scan grouped digits ──
    private fun _strongKeywordGrouped(body: String, out: MutableList<Candidate>) {
        if (!STRONG_KEYWORD.containsMatchIn(body) && !WEAK_KEYWORD.containsMatchIn(body)) return
        val strong = STRONG_KEYWORD.containsMatchIn(body)
        if (!strong) return
        for (regex in listOf(GROUPED_6, GROUPED_8)) {
            for (m in regex.findAll(body)) {
                out += Candidate(m.range, 999)
            }
        }
    }

    // ── Weak keyword: tight window 0..3 non-digits (so "Code1234", "كود1234", "PIN: 4829", "رمز:582910" match) ──
    private fun _weakKeywordTight(body: String, out: MutableList<Candidate>) {
        val hasStrong = STRONG_KEYWORD.containsMatchIn(body)
        val tightEn = Regex("""(?i)\b$EN_WEAK(?=\b|\d|[:\-#=])[^0-9\u0660-\u0669\u06F0-\u06F9]{0,3}([$DIGIT]{4,8})(?![$DIGIT])""")
        val tightAr = Regex("""$AR_WEAK[^0-9\u0660-\u0669\u06F0-\u06F9]{0,3}([$DIGIT]{4,8})(?![$DIGIT])""")
        val matches = tightEn.findAll(body).toList() + tightAr.findAll(body).toList()
        for (m in matches) {
            val g = m.groups[1]!!
            // Require attached or close non-letter punctuation/space (skip plain 2-word gaps if neither attached nor punctuation? Keep existing <=3 chars behavior)
            out += Candidate(g.range, g.range.first - m.range.first)
        }
        if (hasStrong && matches.isEmpty()) {
            val looseEn = Regex("""(?i)\b$EN_WEAK\b[^0-9\u0660-\u0669\u06F0-\u06F9]{0,5}([$DIGIT]{4,8})(?![$DIGIT])""")
            val looseAr = Regex("""$AR_WEAK[^0-9\u0660-\u0669\u06F0-\u06F9]{0,5}([$DIGIT]{4,8})(?![$DIGIT])""")
            for (m in looseEn.findAll(body) + looseAr.findAll(body)) {
                out += Candidate(m.groups[1]!!.range, 5)
            }
        }
    }

    // ── Weak keyword AFTER digits with explicit connector ("1122 is your PIN", "1122 هو الكود") ──
    private fun _weakKeywordAfter(body: String, out: MutableList<Candidate>) {
        val enPat = Regex(
            """(?i)(?<![$DIGIT])([$DIGIT]{4,8})(?![$DIGIT])\s*(?:is|:)\s+(?:(?:your|the|my)\s+){0,2}$EN_WEAK\b"""
        )
        for (m in enPat.findAll(body)) {
            val g = m.groups[1]!!
            out += Candidate(g.range, m.range.last - g.range.last)
        }
        val arPat = Regex(
            """(?<![$DIGIT])([$DIGIT]{4,8})(?![$DIGIT])\s*(?:هو|هي|:)\s+(?:$AR_WEAK)"""
        )
        for (m in arPat.findAll(body)) {
            val g = m.groups[1]!!
            out += Candidate(g.range, m.range.last - g.range.last)
        }
    }

    // ── Fallback: strong keyword + bare 6 digits ──
    private fun _strongFallbackBare6(body: String, out: MutableList<Candidate>) {
        if (out.isNotEmpty()) return
        if (!STRONG_KEYWORD.containsMatchIn(body)) return
        for (m in BARE_6.findAll(body)) {
            out += Candidate(m.range, 999)
        }
    }

    // ── Fallback: alphanumeric OTP with strong keyword ──
    private fun _alphanumericFallback(body: String, out: MutableList<Candidate>) {
        if (out.isNotEmpty()) return
        if (!STRONG_KEYWORD.containsMatchIn(body)) return
        for (m in ALPHA_NUM_OTP.findAll(body)) {
            out += Candidate(m.range, 999)
        }
    }

    private fun asciiDigits(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            append(
                when (ch) {
                    in '\u0660'..'\u0669' -> ('0' + (ch - '\u0660'))
                    in '\u06F0'..'\u06F9' -> ('0' + (ch - '\u06F0'))
                    else -> ch
                }
            )
        }
    }

    // ── Resolve: deduplicate, filter false-positives, pick closest to keyword ──
    private fun _resolveCandidates(body: String, raw: List<Candidate>): List<IntRange> {
        if (raw.isEmpty()) return emptyList()

        val sorted = raw.sortedBy { it.distance }.distinctBy { it.range }
        val ranges = sorted.map { it.range }
        val nonOverlapping = sorted.filter { c ->
            ranges.none { o -> o != c.range && o.first <= c.range.first && o.last >= c.range.last }
        }

        return nonOverlapping.filter { c ->
            val digits = asciiDigits(body.substring(c.range))
            if (digits.length == 4 && YEAR.matches(digits)) {
                val nearbyKeyword = body.substring(0, c.range.first).takeLast(24).let {
                    it.contains(Regex("""(?i)(otp|code|pin|verification|passcode|2fa|رمز|كود|التحقق|تفعيل)"""))
                }
                if (!nearbyKeyword) return@filter false
            }
            val beforeRange = maxOf(0, c.range.first - 6)
            if (MONEY_PREFIX.containsMatchIn(body.substring(beforeRange, c.range.first))) return@filter false
            true
        }.map { it.range }
    }
}
