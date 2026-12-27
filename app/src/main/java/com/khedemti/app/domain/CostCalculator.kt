package com.khedemti.app.domain

import com.khedemti.app.data.entity.DevisItemEntity
import com.khedemti.app.data.entity.InvoiceEntity
import com.khedemti.app.data.entity.InvoiceStatus
import com.khedemti.app.data.entity.InvoiceWithDetails
import com.khedemti.app.data.entity.PaymentEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.TaskStatus
import com.khedemti.app.data.entity.WorkTaskEntity
import kotlin.math.max
import kotlin.math.min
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

data class PurchaseAmortizationInfo(
    val purchaseId: Long,
    val itemName: String,
    val purchaseCost: Double,
    val salvageValue: Double,
    val depreciableBase: Double,
    val usefulLifeMonths: Int,
    val elapsedMonths: Double,
    val monthlyAmortization: Double,
    val accumulatedAmortization: Double,
    val netBookValue: Double,
    val progressFraction: Float
)

data class AmortizationSummary(
    val assetCount: Int,
    val totalAcquisitionValue: Double,
    val totalMonthlyAmortization: Double,
    val totalAccumulatedAmortization: Double,
    val totalNetBookValue: Double,
    val items: List<PurchaseAmortizationInfo>
)

data class InvoiceCostBreakdown(
    val invoiceId: Long,
    val invoiceNumber: String,
    val customerName: String,
    val invoiceSubtotal: Double,
    val invoiceGrandTotal: Double,
    val directItemsCost: Double,
    val linkedPurchasesCost: Double,
    val effectiveMaterialsCost: Double,
    val laborTotal: Double,
    val extraExpenses: Double,
    val allocatedAmortization: Double,
    val totalCost: Double,
    val netBenefit: Double,
    val marginPercent: Double
)

data class FinancialReportSummary(
    val totalBilled: Double,
    val totalCollected: Double,
    val totalPending: Double,
    val totalInvoiceMaterialsCost: Double,
    val totalDirectPurchasesCost: Double,
    val totalExtraExpenses: Double,
    val totalMonthlyAmortization: Double = 0.0,
    val totalAccumulatedAmortization: Double = 0.0,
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

    private const val MONTH_MILLIS = 30.4375 * 24.0 * 60.0 * 60.0 * 1000.0

    fun calculatePurchaseAmortization(
        purchase: ProductPurchaseEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): PurchaseAmortizationInfo {
        val lifeMonths = max(1, purchase.usefulLifeMonths)
        val cost = max(0.0, purchase.totalCost)
        val salvage = purchase.salvageValue.coerceIn(0.0, cost)
        val depreciableBase = roundCurrency(max(0.0, cost - salvage))
        val monthly = roundCurrency(depreciableBase / lifeMonths.toDouble())
        val rawElapsed = max(0.0, (nowMillis - purchase.purchaseDate).toDouble() / MONTH_MILLIS)
        val elapsedMonths = roundCurrency(min(lifeMonths.toDouble(), rawElapsed))
        val accumulated = roundCurrency(min(depreciableBase, (depreciableBase / lifeMonths.toDouble()) * elapsedMonths))
        val netBookValue = roundCurrency(max(salvage, cost - accumulated))
        val progress = if (depreciableBase > 0.0) (accumulated / depreciableBase).toFloat().coerceIn(0f, 1f) else 1f
        return PurchaseAmortizationInfo(
            purchaseId = purchase.id,
            itemName = purchase.itemName,
            purchaseCost = roundCurrency(cost),
            salvageValue = roundCurrency(salvage),
            depreciableBase = depreciableBase,
            usefulLifeMonths = lifeMonths,
            elapsedMonths = elapsedMonths,
            monthlyAmortization = monthly,
            accumulatedAmortization = accumulated,
            netBookValue = netBookValue,
            progressFraction = progress
        )
    }

    fun buildAmortizationSummary(
        purchases: List<ProductPurchaseEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): AmortizationSummary {
        val amortizable = purchases.filter { it.isAmortizable && it.totalCost > 0.0 }
        val items = amortizable.map { calculatePurchaseAmortization(it, nowMillis) }
        return AmortizationSummary(
            assetCount = items.size,
            totalAcquisitionValue = roundCurrency(items.sumOf { it.purchaseCost }),
            totalMonthlyAmortization = roundCurrency(items.sumOf { it.monthlyAmortization }),
            totalAccumulatedAmortization = roundCurrency(items.sumOf { it.accumulatedAmortization }),
            totalNetBookValue = roundCurrency(items.sumOf { it.netBookValue }),
            items = items
        )
    }

    fun calculateInvoiceCostBreakdown(
        invoiceWithDetails: InvoiceWithDetails,
        purchases: List<ProductPurchaseEntity>,
        totalInvoiceCount: Int = 1,
        nowMillis: Long = System.currentTimeMillis()
    ): InvoiceCostBreakdown {
        val inv = invoiceWithDetails.invoice
        val itemsCostFromLines = roundCurrency(invoiceWithDetails.items.sumOf {
            if (it.lineCost > 0.0) it.lineCost else it.quantity * it.costUnitPrice
        })
        val directItemsCost = max(itemsCostFromLines, inv.materialsCost)

        val linkedPurchases = purchases.filter { p ->
            p.invoiceId == inv.id ||
                (inv.invoiceNumber.isNotBlank() && p.jobRef.contains(inv.invoiceNumber, ignoreCase = true))
        }
        val linkedConsumables = roundCurrency(linkedPurchases.filter { !it.isAmortizable }.sumOf { it.totalCost })
        val effectiveMaterialsCost = roundCurrency(max(directItemsCost, linkedConsumables))

        // Amortization allocation: dedicated linked amortizable assets (1 month share) + pro-rata share of unlinked equipment
        val linkedAmortizable = linkedPurchases.filter { it.isAmortizable }
        val dedicatedAmort = linkedAmortizable.sumOf { calculatePurchaseAmortization(it, nowMillis).monthlyAmortization }
        val sharedAmortizable = purchases.filter { it.isAmortizable && it.invoiceId == null }
        val sharedAmortTotal = sharedAmortizable.sumOf { calculatePurchaseAmortization(it, nowMillis).monthlyAmortization }
        val sharedShare = if (totalInvoiceCount > 0) sharedAmortTotal / totalInvoiceCount.toDouble() else 0.0
        val allocatedAmortization = roundCurrency(dedicatedAmort + sharedShare)

        val extraExpenses = roundCurrency(max(0.0, inv.extraExpenses))
        val totalCost = roundCurrency(effectiveMaterialsCost + extraExpenses + allocatedAmortization)
        val revenueBase = if (inv.subtotal > 0.0) inv.subtotal else inv.grandTotal
        val netBenefit = roundCurrency(revenueBase - totalCost)
        val marginPct = if (revenueBase > 0.0) roundCurrency((netBenefit / revenueBase) * 100.0) else 0.0

        return InvoiceCostBreakdown(
            invoiceId = inv.id,
            invoiceNumber = inv.invoiceNumber,
            customerName = inv.customerNameSnapshot,
            invoiceSubtotal = roundCurrency(inv.subtotal),
            invoiceGrandTotal = roundCurrency(inv.grandTotal),
            directItemsCost = roundCurrency(directItemsCost),
            linkedPurchasesCost = linkedConsumables,
            effectiveMaterialsCost = effectiveMaterialsCost,
            laborTotal = roundCurrency(inv.laborTotal),
            extraExpenses = extraExpenses,
            allocatedAmortization = allocatedAmortization,
            totalCost = totalCost,
            netBenefit = netBenefit,
            marginPercent = marginPct
        )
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
        val consumablePurchases = roundCurrency(purchases.filter { !it.isAmortizable }.sumOf { it.totalCost })
        val amortSummary = buildAmortizationSummary(purchases, nowMillis)
        val extraExpenses = roundCurrency(invoices.sumOf { it.extraExpenses })
        // Total operational cost: higher of consumable purchases or invoice materials cost + extra expenses + accumulated amortization
        val effectiveMaterialCost = max(invoiceMatCost, consumablePurchases)
        val totalCosts = roundCurrency(effectiveMaterialCost + extraExpenses + amortSummary.totalAccumulatedAmortization)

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
            totalDirectPurchasesCost = consumablePurchases,
            totalExtraExpenses = extraExpenses,
            totalMonthlyAmortization = amortSummary.totalMonthlyAmortization,
            totalAccumulatedAmortization = amortSummary.totalAccumulatedAmortization,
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
