package com.khedemti.app.data.repository

import androidx.room.withTransaction
import com.khedemti.app.data.database.DemoDataSeeder
import com.khedemti.app.data.database.KhedemtiDatabase
import com.khedemti.app.data.entity.CategoryEntity
import com.khedemti.app.data.entity.CompanyProfileEntity
import com.khedemti.app.data.entity.CustomerEntity
import com.khedemti.app.data.entity.DeliveryNoteEntity
import com.khedemti.app.data.entity.DeliveryNoteItemEntity
import com.khedemti.app.data.entity.DeliveryNoteStatus
import com.khedemti.app.data.entity.DeliveryNoteWithItems
import com.khedemti.app.data.entity.DevisEntity
import com.khedemti.app.data.entity.DevisItemEntity
import com.khedemti.app.data.entity.DevisStatus
import com.khedemti.app.data.entity.DevisWithItems
import com.khedemti.app.data.entity.InvoiceEntity
import com.khedemti.app.data.entity.InvoiceItemEntity
import com.khedemti.app.data.entity.InvoiceStatus
import com.khedemti.app.data.entity.InvoiceWithDetails
import com.khedemti.app.data.entity.PaymentEntity
import com.khedemti.app.data.entity.ProductEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.PurchaseOrderEntity
import com.khedemti.app.data.entity.PurchaseOrderItemEntity
import com.khedemti.app.data.entity.PurchaseOrderStatus
import com.khedemti.app.data.entity.PurchaseOrderWithItems
import com.khedemti.app.data.entity.TaskStatus
import com.khedemti.app.data.entity.VendorEntity
import com.khedemti.app.data.entity.WorkTaskEntity
import com.khedemti.app.domain.CostCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.Year

enum class DeleteBlockReason {
    CUSTOMER_IN_USE,
    VENDOR_IN_USE,
    PRODUCT_IN_USE,
    CATEGORY_IN_USE,
    DEVIS_IN_USE,
    INVOICE_IN_USE
}

sealed class DeleteResult {
    data object Success : DeleteResult()
    data class Blocked(val reason: DeleteBlockReason, val usageCount: Int) : DeleteResult()
}

class KhedemtiRepository(private val db: KhedemtiDatabase) {

    val companyProfile: Flow<CompanyProfileEntity> =
        db.companyProfileDao().observeProfile().map { it ?: CompanyProfileEntity() }

    val categories: Flow<List<CategoryEntity>> = db.categoryDao().observeAll()
    val vendors: Flow<List<VendorEntity>> = db.vendorDao().observeAll()
    val customers: Flow<List<CustomerEntity>> = db.customerDao().observeAll()
    val products: Flow<List<ProductEntity>> = db.productDao().observeAll()
    val purchases: Flow<List<ProductPurchaseEntity>> = db.productPurchaseDao().observeAll()
    val devisList: Flow<List<DevisWithItems>> = db.devisDao().observeAllWithItems()
    val invoices: Flow<List<InvoiceWithDetails>> = db.invoiceDao().observeAllWithDetails()
    val payments: Flow<List<PaymentEntity>> = db.paymentDao().observeAll()
    val purchaseOrders: Flow<List<PurchaseOrderWithItems>> = db.purchaseOrderDao().observeAllWithItems()
    val deliveryNotes: Flow<List<DeliveryNoteWithItems>> = db.deliveryNoteDao().observeAllWithItems()
    val tasks: Flow<List<WorkTaskEntity>> = db.workTaskDao().observeAll()

    suspend fun ensureSeeded() {
        DemoDataSeeder.seedIfEmpty(db)
    }

    suspend fun saveCompanyProfile(profile: CompanyProfileEntity) {
        db.companyProfileDao().upsert(profile.copy(id = 1))
    }

    suspend fun updateLanguage(languageCode: String) {
        val current = db.companyProfileDao().getProfile() ?: CompanyProfileEntity()
        db.companyProfileDao().upsert(current.copy(id = 1, languageCode = languageCode))
    }

    // Categories
    suspend fun saveCategory(category: CategoryEntity) {
        if (category.id == 0L) db.categoryDao().insert(category) else db.categoryDao().update(category)
    }

    suspend fun deleteCategory(category: CategoryEntity): DeleteResult {
        val usage = db.productDao().countByCategory(category.id, category.name)
        if (usage > 0) return DeleteResult.Blocked(DeleteBlockReason.CATEGORY_IN_USE, usage)
        db.categoryDao().delete(category)
        return DeleteResult.Success
    }

    // Vendors
    suspend fun saveVendor(vendor: VendorEntity) {
        if (vendor.id == 0L) db.vendorDao().insert(vendor) else db.vendorDao().update(vendor)
    }

    suspend fun deleteVendor(vendor: VendorEntity): DeleteResult {
        val usage = db.productDao().countByVendorId(vendor.id) +
            db.purchaseOrderDao().countByVendorId(vendor.id) +
            db.productPurchaseDao().countByVendorId(vendor.id)
        if (usage > 0) return DeleteResult.Blocked(DeleteBlockReason.VENDOR_IN_USE, usage)
        db.vendorDao().delete(vendor)
        return DeleteResult.Success
    }

    // Customers
    suspend fun saveCustomer(customer: CustomerEntity) {
        if (customer.id == 0L) db.customerDao().insert(customer) else db.customerDao().update(customer)
    }

    suspend fun deleteCustomer(customer: CustomerEntity): DeleteResult {
        val usage = db.invoiceDao().countByCustomerId(customer.id) +
            db.devisDao().countByCustomerId(customer.id) +
            db.deliveryNoteDao().countByCustomerId(customer.id) +
            db.workTaskDao().countByCustomerId(customer.id)
        if (usage > 0) return DeleteResult.Blocked(DeleteBlockReason.CUSTOMER_IN_USE, usage)
        db.customerDao().delete(customer)
        return DeleteResult.Success
    }

    // Products
    suspend fun saveProduct(product: ProductEntity) {
        val categoryName = if (product.categoryId != null) {
            db.categoryDao().getById(product.categoryId)?.name ?: product.category
        } else {
            product.category
        }
        val updated = product.copy(category = categoryName, updatedAt = System.currentTimeMillis())
        if (updated.id == 0L) db.productDao().insert(updated) else db.productDao().update(updated)
    }

    suspend fun deleteProduct(product: ProductEntity): DeleteResult {
        val usage = db.invoiceDao().countItemsByProductId(product.id) +
            db.devisDao().countItemsByProductId(product.id) +
            db.deliveryNoteDao().countItemsByProductId(product.id) +
            db.purchaseOrderDao().countItemsByProductId(product.id) +
            db.productPurchaseDao().countByProductId(product.id)
        if (usage > 0) return DeleteResult.Blocked(DeleteBlockReason.PRODUCT_IN_USE, usage)
        db.productDao().delete(product)
        return DeleteResult.Success
    }

    // Product purchases (materials bought for jobs)
    suspend fun savePurchase(purchase: ProductPurchaseEntity, addToProductStock: Boolean = true) {
        db.withTransaction {
            val computed = purchase.copy(
                totalCost = CostCalculator.roundCurrency(purchase.quantity * purchase.unitCost)
            )
            if (computed.id == 0L) {
                db.productPurchaseDao().insert(computed)
                if (addToProductStock && computed.productId != null) {
                    db.productDao().getById(computed.productId)?.let { prod ->
                        db.productDao().update(
                            prod.copy(
                                stockQuantity = prod.stockQuantity + computed.quantity,
                                purchasePrice = computed.unitCost,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    }
                }
            } else {
                db.productPurchaseDao().update(computed)
            }
        }
    }

    suspend fun deletePurchase(purchase: ProductPurchaseEntity) = db.productPurchaseDao().delete(purchase)

    // Devis (Quotes)
    suspend fun nextDevisNumber(): String {
        val count = db.devisDao().count() + 1
        return "DEV-${Year.now().value}-${count.toString().padStart(3, '0')}"
    }

    suspend fun nextInvoiceNumber(): String {
        val count = db.invoiceDao().count() + 1
        return "FAC-${Year.now().value}-${count.toString().padStart(3, '0')}"
    }

    suspend fun saveDevis(devis: DevisEntity, items: List<DevisItemEntity>): Long {
        return db.withTransaction {
            val normalizedItems = items.map { item ->
                item.copy(
                    lineCost = CostCalculator.roundCurrency(item.quantity * item.costUnitPrice),
                    lineTotal = CostCalculator.roundCurrency(item.quantity * item.unitPrice)
                )
            }
            val calc = CostCalculator.calculateQuote(
                items = normalizedItems,
                laborHours = devis.laborHours,
                laborRate = devis.laborRate,
                extraExpenses = devis.extraExpenses,
                discount = devis.discount,
                taxRate = devis.taxRate
            )
            val number = devis.devisNumber.ifBlank { nextDevisNumber() }
            val customerName = if (devis.customerId != null) {
                db.customerDao().getById(devis.customerId)?.name ?: devis.customerNameSnapshot
            } else {
                devis.customerNameSnapshot
            }
            val finalDevis = devis.copy(
                devisNumber = number,
                customerNameSnapshot = customerName,
                materialsCost = calc.materialsCost,
                materialsTotal = calc.materialsTotal,
                laborTotal = calc.laborTotal,
                extraExpenses = calc.extraExpenses,
                discount = calc.discount,
                subtotal = calc.subtotal,
                taxAmount = calc.taxAmount,
                grandTotal = calc.grandTotal,
                estimatedProfit = calc.estimatedProfit
            )
            val devisId = if (finalDevis.id == 0L) {
                db.devisDao().insertDevis(finalDevis)
            } else {
                db.devisDao().updateDevis(finalDevis)
                db.devisDao().deleteItemsByDevisId(finalDevis.id)
                finalDevis.id
            }
            db.devisDao().insertItems(normalizedItems.map { it.copy(id = 0, devisId = devisId) })
            devisId
        }
    }

    suspend fun updateDevisStatus(devis: DevisEntity, newStatus: String) {
        db.devisDao().updateDevis(devis.copy(status = newStatus))
    }

    suspend fun deleteDevis(devis: DevisEntity): DeleteResult {
        val usage = db.invoiceDao().countByDevisId(devis.id) +
            db.deliveryNoteDao().countByDevisId(devis.id) +
            db.workTaskDao().countByDevisId(devis.id)
        if (usage > 0) return DeleteResult.Blocked(DeleteBlockReason.DEVIS_IN_USE, usage)
        db.devisDao().deleteDevis(devis)
        return DeleteResult.Success
    }

    suspend fun convertDevisToInvoice(devisWithItems: DevisWithItems): Long {
        return db.withTransaction {
            val d = devisWithItems.devis
            val number = nextInvoiceNumber()
            val now = System.currentTimeMillis()
            val due = now + 15L * 24 * 60 * 60 * 1000
            val invoice = InvoiceEntity(
                invoiceNumber = number,
                devisId = d.id,
                customerId = d.customerId,
                customerNameSnapshot = d.customerNameSnapshot,
                title = d.title,
                issueDate = now,
                dueDate = due,
                materialsCost = d.materialsCost,
                materialsTotal = d.materialsTotal,
                laborTotal = d.laborTotal,
                extraExpenses = d.extraExpenses,
                discount = d.discount,
                taxRate = d.taxRate,
                subtotal = d.subtotal,
                taxAmount = d.taxAmount,
                grandTotal = d.grandTotal,
                paidAmount = 0.0,
                status = InvoiceStatus.UNPAID,
                notes = d.notes
            )
            val invoiceId = db.invoiceDao().insertInvoice(invoice)
            val invItems = devisWithItems.items.map { item ->
                InvoiceItemEntity(
                    invoiceId = invoiceId,
                    productId = item.productId,
                    itemType = item.itemType,
                    productType = item.productType,
                    description = item.description,
                    unit = item.unit,
                    dimensionLength = item.dimensionLength,
                    dimensionWidth = item.dimensionWidth,
                    quantity = item.quantity,
                    costUnitPrice = item.costUnitPrice,
                    unitPrice = item.unitPrice,
                    lineCost = item.lineCost,
                    lineTotal = item.lineTotal
                )
            }
            db.invoiceDao().insertItems(invItems)
            db.devisDao().updateDevis(d.copy(status = DevisStatus.CONVERTED))
            invoiceId
        }
    }

    // Invoices & Payments
    suspend fun saveDirectInvoice(
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
        laborHours: Double,
        laborRate: Double
    ): Long {
        return db.withTransaction {
            val normalizedItems = items.map { item ->
                item.copy(
                    lineCost = CostCalculator.roundCurrency(item.quantity * item.costUnitPrice),
                    lineTotal = CostCalculator.roundCurrency(item.quantity * item.unitPrice)
                )
            }
            val devisLikeItems = normalizedItems.map {
                DevisItemEntity(
                    description = it.description,
                    quantity = it.quantity,
                    costUnitPrice = it.costUnitPrice,
                    unitPrice = it.unitPrice
                )
            }
            val calc = CostCalculator.calculateQuote(
                items = devisLikeItems,
                laborHours = laborHours,
                laborRate = laborRate,
                extraExpenses = invoice.extraExpenses,
                discount = invoice.discount,
                taxRate = invoice.taxRate
            )
            val number = invoice.invoiceNumber.ifBlank { nextInvoiceNumber() }
            val customerName = if (invoice.customerId != null) {
                db.customerDao().getById(invoice.customerId)?.name ?: invoice.customerNameSnapshot
            } else {
                invoice.customerNameSnapshot
            }
            val paid = if (invoice.id != 0L) db.paymentDao().sumByInvoiceId(invoice.id) else invoice.paidAmount
            val status = CostCalculator.computeInvoiceStatus(calc.grandTotal, paid, invoice.dueDate)
            val finalInvoice = invoice.copy(
                invoiceNumber = number,
                customerNameSnapshot = customerName,
                materialsCost = calc.materialsCost,
                materialsTotal = calc.materialsTotal,
                laborTotal = calc.laborTotal,
                extraExpenses = calc.extraExpenses,
                discount = calc.discount,
                subtotal = calc.subtotal,
                taxAmount = calc.taxAmount,
                grandTotal = calc.grandTotal,
                paidAmount = paid,
                status = status
            )
            val invoiceId = if (finalInvoice.id == 0L) {
                db.invoiceDao().insertInvoice(finalInvoice)
            } else {
                db.invoiceDao().updateInvoice(finalInvoice)
                db.invoiceDao().deleteItemsByInvoiceId(finalInvoice.id)
                finalInvoice.id
            }
            db.invoiceDao().insertItems(normalizedItems.map { it.copy(id = 0, invoiceId = invoiceId) })
            invoiceId
        }
    }

    suspend fun deleteInvoice(invoice: InvoiceEntity): DeleteResult {
        val usage = db.paymentDao().countByInvoiceId(invoice.id) +
            db.deliveryNoteDao().countByInvoiceId(invoice.id) +
            db.productPurchaseDao().countByInvoiceId(invoice.id) +
            db.workTaskDao().countByInvoiceId(invoice.id)
        if (usage > 0) return DeleteResult.Blocked(DeleteBlockReason.INVOICE_IN_USE, usage)
        db.invoiceDao().deleteInvoice(invoice)
        return DeleteResult.Success
    }

    // Purchase Orders (Bons de commande)
    suspend fun nextPurchaseOrderNumber(): String {
        val count = db.purchaseOrderDao().count() + 1
        return "BC-${Year.now().value}-${count.toString().padStart(3, '0')}"
    }

    suspend fun savePurchaseOrder(order: PurchaseOrderEntity, items: List<PurchaseOrderItemEntity>): Long {
        return db.withTransaction {
            val normalizedItems = items.map { item ->
                item.copy(lineTotal = CostCalculator.roundCurrency(item.quantity * item.unitCost))
            }
            val subtotal = CostCalculator.roundCurrency(normalizedItems.sumOf { it.lineTotal })
            val taxRate = order.taxRate.coerceAtLeast(0.0)
            val taxAmount = CostCalculator.roundCurrency(subtotal * (taxRate / 100.0))
            val grandTotal = CostCalculator.roundCurrency(subtotal + taxAmount)
            val number = order.orderNumber.ifBlank { nextPurchaseOrderNumber() }
            val vendorName = if (order.vendorId != null) {
                db.vendorDao().getById(order.vendorId)?.name ?: order.vendorNameSnapshot
            } else {
                order.vendorNameSnapshot
            }
            val finalOrder = order.copy(
                orderNumber = number,
                vendorNameSnapshot = vendorName,
                subtotal = subtotal,
                taxRate = taxRate,
                taxAmount = taxAmount,
                grandTotal = grandTotal
            )
            val orderId = if (finalOrder.id == 0L) {
                db.purchaseOrderDao().insertOrder(finalOrder)
            } else {
                db.purchaseOrderDao().updateOrder(finalOrder)
                db.purchaseOrderDao().deleteItemsByOrderId(finalOrder.id)
                finalOrder.id
            }
            db.purchaseOrderDao().insertItems(normalizedItems.map { it.copy(id = 0, purchaseOrderId = orderId) })
            orderId
        }
    }

    suspend fun deletePurchaseOrder(order: PurchaseOrderEntity) = db.purchaseOrderDao().deleteOrder(order)

    // Delivery Notes (Bons de livraison / BL)
    suspend fun nextDeliveryNoteNumber(): String {
        val count = db.deliveryNoteDao().count() + 1
        return "BL-${Year.now().value}-${count.toString().padStart(3, '0')}"
    }

    suspend fun saveDeliveryNote(note: DeliveryNoteEntity, items: List<DeliveryNoteItemEntity>): Long {
        return db.withTransaction {
            val normalizedItems = items.map { item ->
                item.copy(lineTotal = CostCalculator.roundCurrency(item.quantity * item.unitPrice))
            }
            val number = note.blNumber.ifBlank { nextDeliveryNoteNumber() }
            val customer = note.customerId?.let { db.customerDao().getById(it) }
            val customerName = customer?.name ?: note.customerNameSnapshot
            val address = note.deliveryAddress.ifBlank { customer?.address ?: "" }
            val finalNote = note.copy(
                blNumber = number,
                customerNameSnapshot = customerName,
                deliveryAddress = address
            )
            val noteId = if (finalNote.id == 0L) {
                db.deliveryNoteDao().insertDeliveryNote(finalNote)
            } else {
                db.deliveryNoteDao().updateDeliveryNote(finalNote)
                db.deliveryNoteDao().deleteItemsByDeliveryNoteId(finalNote.id)
                finalNote.id
            }
            db.deliveryNoteDao().insertItems(normalizedItems.map { it.copy(id = 0, deliveryNoteId = noteId) })
            noteId
        }
    }

    suspend fun createDeliveryNoteFromInvoice(invoiceWithDetails: InvoiceWithDetails): Long {
        val inv = invoiceWithDetails.invoice
        val bl = DeliveryNoteEntity(
            blNumber = "",
            customerId = inv.customerId,
            customerNameSnapshot = inv.customerNameSnapshot,
            devisId = inv.devisId,
            invoiceId = inv.id,
            title = inv.title,
            deliveryDate = System.currentTimeMillis(),
            status = DeliveryNoteStatus.PREPARED,
            notes = inv.notes
        )
        val items = invoiceWithDetails.items.map { item ->
            DeliveryNoteItemEntity(
                productId = item.productId,
                productType = item.productType,
                description = item.description,
                unit = item.unit,
                dimensionLength = item.dimensionLength,
                dimensionWidth = item.dimensionWidth,
                quantity = item.quantity,
                unitPrice = item.unitPrice,
                lineTotal = item.lineTotal
            )
        }
        return saveDeliveryNote(bl, items)
    }

    suspend fun deleteDeliveryNote(note: DeliveryNoteEntity) = db.deliveryNoteDao().deleteDeliveryNote(note)

    suspend fun addPayment(payment: PaymentEntity) {
        db.withTransaction {
            db.paymentDao().insert(payment)
            recalculateInvoicePaymentStatus(payment.invoiceId)
        }
    }

    suspend fun deletePayment(payment: PaymentEntity) {
        db.withTransaction {
            db.paymentDao().delete(payment)
            recalculateInvoicePaymentStatus(payment.invoiceId)
        }
    }

    private suspend fun recalculateInvoicePaymentStatus(invoiceId: Long) {
        val invoice = db.invoiceDao().getById(invoiceId) ?: return
        val totalPaid = CostCalculator.roundCurrency(db.paymentDao().sumByInvoiceId(invoiceId))
        val newStatus = CostCalculator.computeInvoiceStatus(invoice.grandTotal, totalPaid, invoice.dueDate)
        db.invoiceDao().updateInvoice(invoice.copy(paidAmount = totalPaid, status = newStatus))
    }

    // Calendar & Tasks
    suspend fun saveTask(task: WorkTaskEntity) {
        val customerName = if (task.customerId != null) {
            db.customerDao().getById(task.customerId)?.name ?: task.customerNameSnapshot
        } else {
            task.customerNameSnapshot
        }
        val toSave = task.copy(customerNameSnapshot = customerName)
        if (toSave.id == 0L) db.workTaskDao().insert(toSave) else db.workTaskDao().update(toSave)
    }

    suspend fun replanTask(task: WorkTaskEntity, newDate: LocalDate, newStartHour: Int = task.startHour, markPostponed: Boolean = false) {
        val nextStatus = when {
            markPostponed -> TaskStatus.POSTPONED
            task.status == TaskStatus.POSTPONED -> TaskStatus.PLANNED
            else -> task.status
        }
        db.workTaskDao().update(
            task.copy(
                scheduledEpochDay = newDate.toEpochDay(),
                startHour = newStartHour.coerceIn(6, 21),
                status = nextStatus
            )
        )
    }

    suspend fun updateTaskStatus(task: WorkTaskEntity, newStatus: String) {
        db.workTaskDao().update(task.copy(status = newStatus))
    }

    suspend fun deleteTask(task: WorkTaskEntity) = db.workTaskDao().delete(task)

    // Data management
    suspend fun resetWithDemoData() {
        clearAllBusinessData()
        DemoDataSeeder.seedSampleData(db)
    }

    suspend fun clearAllBusinessData() {
        db.withTransaction {
            db.paymentDao().deleteAll()
            db.deliveryNoteDao().deleteAll()
            db.purchaseOrderDao().deleteAll()
            db.workTaskDao().deleteAll()
            db.productPurchaseDao().deleteAll()
            db.invoiceDao().deleteAll()
            db.devisDao().deleteAll()
            db.productDao().deleteAll()
            db.categoryDao().deleteAll()
            db.customerDao().deleteAll()
            db.vendorDao().deleteAll()
        }
    }
}
