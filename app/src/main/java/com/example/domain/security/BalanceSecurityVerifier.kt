package com.example.domain.security

import com.example.domain.model.ParsedTransaction
import com.example.domain.model.TransactionDirection
import java.util.Locale
import kotlin.math.abs

sealed class BalanceCheckResult {
    object Disabled : BalanceCheckResult()
    object FirstBaselineSet : BalanceCheckResult()
    object Valid : BalanceCheckResult()
    data class FailedMismatch(
        val previousBalance: Double,
        val expectedBalance: Double,
        val actualSmsBalance: Double,
        val difference: Double,
        val explanation: String
    ) : BalanceCheckResult()
}

object BalanceSecurityVerifier {
    // 0.05 tolerance to protect against rounding discrepancies
    const val DEFAULT_TOLERANCE = 0.05

    /**
     * Verifies balance continuity between previous verified balance and new SMS claim.
     * Prevents hackers/spoofers using custom SMS with forged balance.
     */
    fun verify(
        parsed: ParsedTransaction,
        previousBalance: Double?,
        isCheckEnabled: Boolean,
        tolerance: Double = DEFAULT_TOLERANCE
    ): BalanceCheckResult {
        if (!isCheckEnabled) {
            return BalanceCheckResult.Disabled
        }

        // If transaction has no valid balance or amount, pass through
        if (parsed.balanceAfter <= 0.0 || parsed.amount <= 0.0) {
            return BalanceCheckResult.Valid
        }

        // If no previous balance baseline has been set yet, initialize baseline
        if (previousBalance == null || previousBalance < 0.0) {
            return BalanceCheckResult.FirstBaselineSet
        }

        val expected = when (parsed.direction) {
            TransactionDirection.CREDIT -> previousBalance + parsed.amount - parsed.fee
            TransactionDirection.DEBIT -> previousBalance - parsed.amount - parsed.fee
        }

        val diff = abs(expected - parsed.balanceAfter)

        return if (diff <= tolerance) {
            BalanceCheckResult.Valid
        } else {
            val expStr = String.format(Locale.US, "%.2f", expected)
            val actStr = String.format(Locale.US, "%.2f", parsed.balanceAfter)
            val prevStr = String.format(Locale.US, "%.2f", previousBalance)
            val amtStr = String.format(Locale.US, "%.2f", parsed.amount)
            val dirStr = if (parsed.direction == TransactionDirection.CREDIT) "+" else "-"

            val explanation = "CK Balance Security Mismatch: Previous balance was ৳$prevStr. " +
                    "Transaction $dirStr৳$amtStr expected total balance to be ৳$expStr, " +
                    "but incoming SMS claims ৳$actStr. (Diff: ৳${String.format(Locale.US, "%.2f", diff)}). Potential spoofed SMS rejected."

            BalanceCheckResult.FailedMismatch(
                previousBalance = previousBalance,
                expectedBalance = expected,
                actualSmsBalance = parsed.balanceAfter,
                difference = diff,
                explanation = explanation
            )
        }
    }
}
