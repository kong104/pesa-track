package com.example.domain

import com.example.data.TransactionCategory
import com.example.data.TransactionType
import java.util.Locale

data class ParsedMpesaResult(
    val amount: Double,
    val type: TransactionType,
    val category: TransactionCategory,
    val note: String,
    val referenceCode: String?,
    val dateIso: String,
    val balanceAfter: Double?
)

object MpesaSmsParser {
    private val refCodeRegex = Regex("""^\s*([A-Z0-9]{8,12})\s+[Cc]onfirmed""")
    private val amountRegex = Regex(
        """(?i)(?:ksh|kes|ksh\.)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)"""
    )
    private val balanceRegex = Regex(
        """(?i)balance\s+is\s+(?:ksh|kes|ksh\.)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)"""
    )
    private val dateRegex = Regex("""\b(\d{1,2})/(\d{1,2})/(\d{2,4})\b""")
    private val receivedFromRegex = Regex(
        """(?i)received\s+(?:ksh|kes|ksh\.)\s*[0-9,]+\.?\d*\s+from\s+(.+?)(?:\s+on\s+|\s+\d{10}|\s+New|\.)"""
    )
    private val sentToRegex = Regex(
        """(?i)sent\s+to\s+(.+?)(?:\s+for\s+account|\s+on\s+|\.)"""
    )
    private val paidToRegex = Regex(
        """(?i)paid\s+to\s+(.+?)(?:\.\s+on|\s+on\s+|\.)"""
    )
    private val withdrawFromRegex = Regex(
        """(?i)withdraw\s+(?:ksh|kes|ksh\.)\s*[0-9,]+\.?\d*\s+from\s+(.+?)(?:\s+on\s+|\.)"""
    )

    fun parse(rawSms: String): ParsedMpesaResult? {
        val cleaned = rawSms.trim().replace(Regex("""\s+"""), " ")
        if (cleaned.isBlank()) return null

        val lower = cleaned.lowercase(Locale.US)

        // Extract primary amount (avoid picking the balance amount if possible)
        val firstAmountMatch = amountRegex.find(cleaned) ?: return null
        val parsedAmount = firstAmountMatch.groupValues[1]
            .replace(",", "")
            .toDoubleOrNull()
        if (parsedAmount == null || parsedAmount <= 0.0) return null

        // Optional M-Pesa balance after transaction
        val balanceAfter = balanceRegex.find(cleaned)?.groupValues?.getOrNull(1)
            ?.replace(",", "")
            ?.toDoubleOrNull()

        // Optional transaction reference code
        val refCode = refCodeRegex.find(cleaned)?.groupValues?.getOrNull(1)

        // Detect transaction date (e.g. 21/12/26 or 21/12/2026)
        val dateIso = dateRegex.find(cleaned)?.let { match ->
            val d = match.groupValues[1].toIntOrNull()
            val m = match.groupValues[2].toIntOrNull()
            val y = match.groupValues[3].toIntOrNull()
            if (d != null && m != null && y != null) DateUtils.parseNumericDate(d, m, y) else null
        } ?: DateUtils.todayIso()

        // Detect income vs expense
        val type = when {
            lower.contains("you have received") ||
                lower.contains("received ksh") ||
                lower.contains("received kes") ||
                lower.contains("give ksh") && lower.contains("cash to") ||
                lower.contains("deposit") -> TransactionType.INCOME

            else -> TransactionType.EXPENSE
        }

        // Extract counterparty / concise note
        val note = when {
            lower.contains("bought") && lower.contains("airtime") -> "Airtime purchase"
            receivedFromRegex.containsMatchIn(cleaned) -> {
                val party = receivedFromRegex.find(cleaned)?.groupValues?.get(1)?.trim()
                if (!party.isNullOrBlank()) "From ${cleanupParty(party)}" else "M-Pesa received"
            }
            paidToRegex.containsMatchIn(cleaned) -> {
                val party = paidToRegex.find(cleaned)?.groupValues?.get(1)?.trim()
                if (!party.isNullOrBlank()) "Paid to ${cleanupParty(party)}" else "M-Pesa payment"
            }
            sentToRegex.containsMatchIn(cleaned) -> {
                val party = sentToRegex.find(cleaned)?.groupValues?.get(1)?.trim()
                if (!party.isNullOrBlank()) "Sent to ${cleanupParty(party)}" else "M-Pesa transfer"
            }
            withdrawFromRegex.containsMatchIn(cleaned) -> {
                val party = withdrawFromRegex.find(cleaned)?.groupValues?.get(1)?.trim()
                if (!party.isNullOrBlank()) "Withdraw: ${cleanupParty(party)}" else "M-Pesa withdrawal"
            }
            refCode != null -> "M-Pesa $refCode"
            else -> "M-Pesa transaction"
        }

        // Smart category guessing for Kenyan businesses
        val category = detectCategory(lower)

        return ParsedMpesaResult(
            amount = parsedAmount,
            type = type,
            category = category,
            note = note.take(80),
            referenceCode = refCode,
            dateIso = dateIso,
            balanceAfter = balanceAfter
        )
    }

    private fun detectCategory(lowerSms: String): TransactionCategory {
        return when {
            lowerSms.containsAny("airtime", "bundles", "data bundle", "safaricom prepaid", "okoa") ->
                TransactionCategory.AIRTIME

            lowerSms.containsAny("zuku", "faiba", "starlink", "wifi", "wi-fi", "fiber", "fibre", "poa internet", "savannah") ->
                TransactionCategory.WIFI

            lowerSms.containsAny("uber", "bolt", "little cab", "matatu", "fuel", "shell", "totalenergies", "rubis", "ola energy", "fare", "boda", "bus", "sgr", "parking") ->
                TransactionCategory.TRANSPORT

            lowerSms.containsAny("java", "kfc", "artcaffe", "chicken inn", "pizza inn", "naivas", "carrefour", "quickmart", "chandarana", "food", "lunch", "dinner", "cafe", "restaurant", "hotel", "bakery", "supermarket", "nyama") ->
                TransactionCategory.FOOD

            else -> TransactionCategory.BUSINESS
        }
    }

    private fun cleanupParty(raw: String): String {
        return raw.replace(Regex("""\b\d{10,12}\b"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim(' ', '-', '.', ',')
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it) }
}
