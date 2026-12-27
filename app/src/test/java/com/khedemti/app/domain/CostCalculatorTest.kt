package com.khedemti.app.domain

import com.khedemti.app.data.entity.DevisItemEntity
import com.khedemti.app.data.entity.InvoiceEntity
import com.khedemti.app.data.entity.InvoiceStatus
import com.khedemti.app.data.entity.PaymentEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.TaskStatus
import com.khedemti.app.data.entity.WorkTaskEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class CostCalculatorTest {

    @Test
    fun unitMarginAndPercent_computedAccurately() {
        assertEquals(2700.0, CostCalculator.unitMargin(6500.0, 9200.0), 0.01)
        assertEquals(29.35, CostCalculator.marginPercent(6500.0, 9200.0), 0.01)
        assertEquals(0.0, CostCalculator.marginPercent(500.0, 0.0), 0.01)
    }

    @Test
    fun calculateQuote_computesMaterialsLaborTaxDiscountAndProfit() {
        val items = listOf(
            DevisItemEntity(description = "Tube", quantity = 10.0, costUnitPrice = 150.0, unitPrice = 250.0),
            DevisItemEntity(description = "Mitigeur", quantity = 1.0, costUnitPrice = 6000.0, unitPrice = 9000.0)
        )
        // materialsCost = 1500 + 6000 = 7500
        // materialsTotal = 2500 + 9000 = 11500
        // labor = 10 * 1500 = 15000
        // extra = 1500, discount = 1000
        // subtotal = 11500 + 15000 + 1500 - 1000 = 27000
        // tax (19%) = 5130
        // grandTotal = 32130
        // internalCost = 7500 + 1500 = 9000
        // estimatedProfit = 27000 - 9000 = 18000 (66.67%)
        val calc = CostCalculator.calculateQuote(
            items = items,
            laborHours = 10.0,
            laborRate = 1500.0,
            extraExpenses = 1500.0,
            discount = 1000.0,
            taxRate = 19.0
        )

        assertEquals(7500.0, calc.materialsCost, 0.01)
        assertEquals(11500.0, calc.materialsTotal, 0.01)
        assertEquals(15000.0, calc.laborTotal, 0.01)
        assertEquals(27000.0, calc.subtotal, 0.01)
        assertEquals(5130.0, calc.taxAmount, 0.01)
        assertEquals(32130.0, calc.grandTotal, 0.01)
        assertEquals(9000.0, calc.totalInternalCost, 0.01)
        assertEquals(18000.0, calc.estimatedProfit, 0.01)
        assertEquals(66.67, calc.profitMarginPercent, 0.01)
    }

    @Test
    fun computeInvoiceStatus_transitionsCorrectly() {
        val now = 1_000_000L
        assertEquals(InvoiceStatus.PAID, CostCalculator.computeInvoiceStatus(10000.0, 10000.0, now + 1000, now))
        assertEquals(InvoiceStatus.PARTIAL, CostCalculator.computeInvoiceStatus(10000.0, 4000.0, now + 1000, now))
        assertEquals(InvoiceStatus.UNPAID, CostCalculator.computeInvoiceStatus(10000.0, 0.0, now + 1000, now))
        assertEquals(InvoiceStatus.OVERDUE, CostCalculator.computeInvoiceStatus(10000.0, 0.0, now - 1000, now))
    }

    @Test
    fun buildFinancialReport_aggregatesRevenueCostsPaymentsAndTasks() {
        val now = 10_000_000L
        val invoices = listOf(
            InvoiceEntity(
                id = 1,
                invoiceNumber = "FAC-1",
                title = "Job 1",
                dueDate = now + 5000,
                materialsCost = 10000.0,
                extraExpenses = 2000.0,
                grandTotal = 30000.0,
                paidAmount = 30000.0
            ),
            InvoiceEntity(
                id = 2,
                invoiceNumber = "FAC-2",
                title = "Job 2",
                dueDate = now + 5000,
                materialsCost = 5000.0,
                extraExpenses = 1000.0,
                grandTotal = 20000.0,
                paidAmount = 8000.0
            )
        )
        val payments = listOf(
            PaymentEntity(invoiceId = 1, amount = 30000.0),
            PaymentEntity(invoiceId = 2, amount = 8000.0)
        )
        val purchases = listOf(
            ProductPurchaseEntity(itemName = "Paint", totalCost = 12000.0)
        )
        val tasks = listOf(
            WorkTaskEntity(title = "T1", scheduledEpochDay = 100, status = TaskStatus.COMPLETED),
            WorkTaskEntity(title = "T2", scheduledEpochDay = 101, status = TaskStatus.IN_PROGRESS),
            WorkTaskEntity(title = "T3", scheduledEpochDay = 102, status = TaskStatus.PLANNED)
        )

        val report = CostCalculator.buildFinancialReport(invoices, payments, purchases, tasks, now)
        assertEquals(50000.0, report.totalBilled, 0.01)
        assertEquals(38000.0, report.totalCollected, 0.01)
        assertEquals(12000.0, report.totalPending, 0.01)
        // max(invoiceMatCost=15000, purchases=12000) + extra=3000 = 18000
        assertEquals(18000.0, report.totalCosts, 0.01)
        assertEquals(20000.0, report.realizedBenefit, 0.01)
        assertEquals(32000.0, report.projectedBenefit, 0.01)
        assertEquals(1, report.paidCount)
        assertEquals(1, report.partialCount)
        assertEquals(1, report.tasksCompleted)
        assertEquals(1, report.tasksInProgress)
        assertEquals(1, report.tasksPlanned)
    }

    @Test
    fun workProgress_andClientSelectors_returnAccurateCurrentAndNextClient() {
        val today = 20_000L
        val tasks = listOf(
            WorkTaskEntity(id = 1, title = "Done job", customerNameSnapshot = "Client A", scheduledEpochDay = today - 1, startHour = 9, status = TaskStatus.COMPLETED),
            WorkTaskEntity(id = 2, title = "Painting", customerNameSnapshot = "Mme Khelifi", scheduledEpochDay = today, startHour = 9, status = TaskStatus.IN_PROGRESS),
            WorkTaskEntity(id = 3, title = "Visit", customerNameSnapshot = "Café Le Jasmin", scheduledEpochDay = today, startHour = 15, status = TaskStatus.PLANNED),
            WorkTaskEntity(id = 4, title = "Placo", customerNameSnapshot = "M. Mansouri", scheduledEpochDay = today + 1, startHour = 8, status = TaskStatus.PLANNED),
            WorkTaskEntity(id = 5, title = "Cancelled", customerNameSnapshot = "Client X", scheduledEpochDay = today, startHour = 12, status = TaskStatus.CANCELLED)
        )

        val progress = CostCalculator.computeWorkProgress(tasks)
        assertEquals(1, progress.completed)
        assertEquals(1, progress.inProgress)
        assertEquals(2, progress.planned)
        assertEquals(4, progress.total) // excludes CANCELLED
        assertEquals(25, progress.progressPercent)

        val current = CostCalculator.findCurrentTask(tasks, today)
        assertEquals("Mme Khelifi", current?.customerNameSnapshot)

        val nextAtNoon = CostCalculator.findNextScheduledTask(tasks, today, currentHour = 12)
        assertEquals("Café Le Jasmin", nextAtNoon?.customerNameSnapshot)

        val nextAtEvening = CostCalculator.findNextScheduledTask(tasks, today, currentHour = 18)
        assertEquals("M. Mansouri", nextAtEvening?.customerNameSnapshot)
    }

    @Test
    fun amortization_andInvoiceCostBreakdown_computeAccurateValues() {
        val now = 1_750_000_000_000L
        val monthMs = (30.4375 * 24 * 60 * 60 * 1000).toLong()
        val drill = ProductPurchaseEntity(
            id = 10,
            invoiceId = 1,
            itemName = "Perforateur Pro",
            quantity = 1.0,
            unitCost = 24000.0,
            totalCost = 24000.0,
            purchaseDate = now - 6L * monthMs,
            isAmortizable = true,
            usefulLifeMonths = 12,
            salvageValue = 0.0
        )
        val amort = CostCalculator.calculatePurchaseAmortization(drill, now)
        assertEquals(2000.0, amort.monthlyAmortization, 0.01)
        assertEquals(12000.0, amort.accumulatedAmortization, 10.0)
        assertEquals(12000.0, amort.netBookValue, 10.0)

        val invoiceDetails = com.khedemti.app.data.entity.InvoiceWithDetails(
            invoice = InvoiceEntity(
                id = 1,
                invoiceNumber = "FAC-2026-001",
                customerNameSnapshot = "Client A",
                title = "Installation",
                materialsCost = 5000.0,
                laborTotal = 10000.0,
                extraExpenses = 1000.0,
                subtotal = 20000.0,
                grandTotal = 20000.0
            ),
            items = listOf(
                com.khedemti.app.data.entity.InvoiceItemEntity(
                    invoiceId = 1,
                    description = "Tube",
                    quantity = 10.0,
                    costUnitPrice = 500.0,
                    unitPrice = 900.0,
                    lineCost = 5000.0,
                    lineTotal = 9000.0
                )
            ),
            payments = emptyList()
        )
        val breakdown = CostCalculator.calculateInvoiceCostBreakdown(
            invoiceWithDetails = invoiceDetails,
            purchases = listOf(drill),
            totalInvoiceCount = 1,
            nowMillis = now
        )
        // materials=5000 + extra=1000 + dedicated monthly amort=2000 => totalCost=8000, netBenefit=12000 (60%)
        assertEquals(2000.0, breakdown.allocatedAmortization, 0.01)
        assertEquals(8000.0, breakdown.totalCost, 0.01)
        assertEquals(12000.0, breakdown.netBenefit, 0.01)
        assertEquals(60.0, breakdown.marginPercent, 0.01)
    }
}
