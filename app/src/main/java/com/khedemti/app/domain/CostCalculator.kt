package com.khedemti.app.domain

import com.khedemti.app.data.entity.DevisItemEntity
import com.khedemti.app.data.entity.InvoiceEntity
import com.khedemti.app.data.entity.InvoiceStatus
import com.khedemti.app.data.entity.PaymentEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.TaskStatus
import com.khedemti.app.data.entity.WorkTaskEntity
import kotlin.math.max
import kotlin.math.roundToLong

data class QuoteCalculation(
    val materialsCost: Double,
    val materialsTotal: Double,
    val laborTotal: Double,
    val extraExpenses: Double,
    val discount: Double,
    val subtotal: Double,
    val taxAmount: Double,
    val grandTotal: Double,
    val totalInternalCost: Double,
    val estimatedProfit: Double,
    val profitMarginPercent: Double
)

data class FinancialReportSummary(
    val totalBilled: Double,
    val totalCollected: Double,
    val totalPending: Double,
    val totalInvoiceMaterialsCost: Double,
    val totalDirectPurchasesCost: Double,
    val totalExtraExpenses: Double,
    val totalCosts: Double,
    val realizedBenefit: Double,
    val projectedBenefit: Double,
    val profitMarginPercent: Double,
    val paidCount: Int,
    val partialCount: Int,
    val unpaidCount: Int,
    val overdueCount: Int,
    val tasksPlanned: Int,
    val tasksInProgress: Int,
    val tasksCompleted: Int,
    val tasksPostponed: Int
)

object CostCalculator {

    fun roundCurrency(value: Double): Double = (value * 100.0).roundToLong() / 100.0

    fun unitMargin(purchasePrice: Double, sellingPrice: Double): Double =
        roundCurrency(sellingPrice - purchasePrice)

    fun marginPercent(purchasePrice: Double, sellingPrice: Double): Double {
        if (sellingPrice <= 0.0) return 0.0
        return roundCurrency(((sellingPrice - purchasePrice) / sellingPrice) * 100.0)
    }

    fun calculateQuote(
        items: List<DevisItemEntity>,
        laborHours: Double,
        laborRate: Double,
        extraExpenses: Double,
        discount: Double,
        taxRate: Double
    ): QuoteCalculation {
        val matCost = roundCurrency(items.sumOf { it.quantity * it.costUnitPrice })
        val matTotal = roundCurrency(items.sumOf { it.quantity * it.unitPrice })
        val labTotal = roundCurrency(max(0.0, laborHours) * max(0.0, laborRate))
        val extra = roundCurrency(max(0.0, extraExpenses))
        val safeDiscount = roundCurrency(max(0.0, discount))

        val grossBeforeDiscount = matTotal + labTotal + extra
        val subtotal = roundCurrency(max(0.0, grossBeforeDiscount - safeDiscount))
        val safeTaxRate = max(0.0, taxRate)
        val taxAmount = roundCurrency(subtotal * (safeTaxRate / 100.0))
        val grandTotal = roundCurrency(subtotal + taxAmount)

        val totalInternalCost = roundCurrency(matCost + extra)
        val estimatedProfit = roundCurrency(subtotal - totalInternalCost)
        val marginPct = if (subtotal > 0.0) roundCurrency((estimatedProfit / subtotal) * 100.0) else 0.0

        return QuoteCalculation(
            materialsCost = matCost,
            materialsTotal = matTotal,
            laborTotal = labTotal,
            extraExpenses = extra,
            discount = safeDiscount,
            subtotal = subtotal,
            taxAmount = taxAmount,
            grandTotal = grandTotal,
            totalInternalCost = totalInternalCost,
            estimatedProfit = estimatedProfit,
            profitMarginPercent = marginPct
        )
    }

    fun computeInvoiceStatus(
        grandTotal: Double,
        paidAmount: Double,
        dueDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val roundedTotal = roundCurrency(grandTotal)
        val roundedPaid = roundCurrency(paidAmount)
        return when {
            roundedTotal > 0.0 && roundedPaid >= roundedTotal - 0.01 -> InvoiceStatus.PAID
            roundedPaid > 0.01 -> InvoiceStatus.PARTIAL
            dueDateMillis < nowMillis && roundedTotal > 0.0 -> InvoiceStatus.OVERDUE
            else -> InvoiceStatus.UNPAID
        }
    }

    fun buildFinancialReport(
        invoices: List<InvoiceEntity>,
        payments: List<PaymentEntity>,
        purchases: List<ProductPurchaseEntity>,
        tasks: List<WorkTaskEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): FinancialReportSummary {
        val totalBilled = roundCurrency(invoices.sumOf { it.grandTotal })
        val totalCollected = roundCurrency(payments.sumOf { it.amount })
        val totalPending = roundCurrency(invoices.sumOf { max(0.0, it.grandTotal - it.paidAmount) })

        val invoiceMatCost = roundCurrency(invoices.sumOf { it.materialsCost })
        val directPurchases = roundCurrency(purchases.sumOf { it.totalCost })
        val extraExpenses = roundCurrency(invoices.sumOf { it.extraExpenses })
        // Total operational cost uses the higher of direct material purchases logged or invoice material cost + extra expenses
        val effectiveMaterialCost = max(invoiceMatCost, directPurchases)
        val totalCosts = roundCurrency(effectiveMaterialCost + extraExpenses)

        val realizedBenefit = roundCurrency(totalCollected - totalCosts)
        val projectedBenefit = roundCurrency(totalBilled - totalCosts)
        val marginPct = if (totalBilled > 0.0) roundCurrency((projectedBenefit / totalBilled) * 100.0) else 0.0

        var paidCount = 0
        var partialCount = 0
        var unpaidCount = 0
        var overdueCount = 0

        invoices.forEach { inv ->
            val st = computeInvoiceStatus(inv.grandTotal, inv.paidAmount, inv.dueDate, nowMillis)
            when (st) {
                InvoiceStatus.PAID -> paidCount++
                InvoiceStatus.PARTIAL -> partialCount++
                InvoiceStatus.OVERDUE -> overdueCount++
                else -> unpaidCount++
            }
        }

        val tasksPlanned = tasks.count { it.status == TaskStatus.PLANNED }
        val tasksInProgress = tasks.count { it.status == TaskStatus.IN_PROGRESS }
        val tasksCompleted = tasks.count { it.status == TaskStatus.COMPLETED }
        val tasksPostponed = tasks.count { it.status == TaskStatus.POSTPONED }

        return FinancialReportSummary(
            totalBilled = totalBilled,
            totalCollected = totalCollected,
            totalPending = totalPending,
            totalInvoiceMaterialsCost = invoiceMatCost,
            totalDirectPurchasesCost = directPurchases,
            totalExtraExpenses = extraExpenses,
            totalCosts = totalCosts,
            realizedBenefit = realizedBenefit,
            projectedBenefit = projectedBenefit,
            profitMarginPercent = marginPct,
            paidCount = paidCount,
            partialCount = partialCount,
            unpaidCount = unpaidCount,
            overdueCount = overdueCount,
            tasksPlanned = tasksPlanned,
            tasksInProgress = tasksInProgress,
            tasksCompleted = tasksCompleted,
            tasksPostponed = tasksPostponed
        )
    }

    fun computeWorkProgress(tasks: List<WorkTaskEntity>): WorkProgressSummary {
        val activeTasks = tasks.filter { it.status != TaskStatus.CANCELLED }
        val completed = activeTasks.count { it.status == TaskStatus.COMPLETED }
        val inProgress = activeTasks.count { it.status == TaskStatus.IN_PROGRESS }
        val planned = activeTasks.count { it.status == TaskStatus.PLANNED || it.status == TaskStatus.POSTPONED }
        val total = activeTasks.size
        val fraction = if (total > 0) completed.toFloat() / total.toFloat() else 0f
        val percent = if (total > 0) ((completed * 100.0) / total).roundToLong().toInt() else 0
        return WorkProgressSummary(
            completed = completed,
            inProgress = inProgress,
            planned = planned,
            total = total,
            progressFraction = fraction,
            progressPercent = percent
        )
    }

    fun findCurrentTask(tasks: List<WorkTaskEntity>, todayEpochDay: Long): WorkTaskEntity? {
        val inProgressTasks = tasks
            .filter { it.status == TaskStatus.IN_PROGRESS }
            .sortedWith(compareBy<WorkTaskEntity> { it.scheduledEpochDay != todayEpochDay }.thenBy { it.scheduledEpochDay }.thenBy { it.startHour })
        return inProgressTasks.firstOrNull()
    }

    fun findNextScheduledTask(
        tasks: List<WorkTaskEntity>,
        todayEpochDay: Long,
        currentHour: Int
    ): WorkTaskEntity? {
        val upcoming = tasks
            .filter { it.status == TaskStatus.PLANNED || it.status == TaskStatus.POSTPONED }
            .filter {
                it.scheduledEpochDay > todayEpochDay ||
                    (it.scheduledEpochDay == todayEpochDay && it.startHour >= currentHour)
            }
            .sortedWith(compareBy<WorkTaskEntity> { it.scheduledEpochDay }.thenBy { it.startHour })
        if (upcoming.isNotEmpty()) return upcoming.first()

        // Fallback: any planned task today (even earlier hour) if nothing later is scheduled
        return tasks
            .filter { (it.status == TaskStatus.PLANNED || it.status == TaskStatus.POSTPONED) && it.scheduledEpochDay == todayEpochDay }
            .minByOrNull { it.startHour }
    }
}

data class WorkProgressSummary(
    val completed: Int,
    val inProgress: Int,
    val planned: Int,
    val total: Int,
    val progressFraction: Float,
    val progressPercent: Int
)
