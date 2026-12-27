package com.khedemti.app.data.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

object DevisStatus {
    const val DRAFT = "DRAFT"
    const val SENT = "SENT"
    const val ACCEPTED = "ACCEPTED"
    const val REJECTED = "REJECTED"
    const val CONVERTED = "CONVERTED"

    val all = listOf(DRAFT, SENT, ACCEPTED, REJECTED, CONVERTED)
}

object InvoiceStatus {
    const val UNPAID = "UNPAID"
    const val PARTIAL = "PARTIAL"
    const val PAID = "PAID"
    const val OVERDUE = "OVERDUE"

    val all = listOf(UNPAID, PARTIAL, PAID, OVERDUE)
}

object PaymentMethod {
    const val CASH = "CASH"
    const val CCP_BARIDIMOB = "CCP_BARIDIMOB"
    const val BANK_TRANSFER = "BANK_TRANSFER"
    const val CHECK = "CHECK"
    const val CARD = "CARD"
    const val OTHER = "OTHER"

    val all = listOf(CASH, CCP_BARIDIMOB, BANK_TRANSFER, CHECK, CARD, OTHER)
}

object TaskStatus {
    const val PLANNED = "PLANNED"
    const val IN_PROGRESS = "IN_PROGRESS"
    const val COMPLETED = "COMPLETED"
    const val POSTPONED = "POSTPONED"
    const val CANCELLED = "CANCELLED"

    val all = listOf(PLANNED, IN_PROGRESS, COMPLETED, POSTPONED, CANCELLED)
}

object TaskPriority {
    const val LOW = "LOW"
    const val MEDIUM = "MEDIUM"
    const val HIGH = "HIGH"
    const val URGENT = "URGENT"

    val all = listOf(LOW, MEDIUM, HIGH, URGENT)
}

object LineItemType {
    const val MATERIAL = "MATERIAL"
    const val LABOR = "LABOR"
    const val SERVICE = "SERVICE"
    const val EXPENSE = "EXPENSE"

    val all = listOf(MATERIAL, LABOR, SERVICE, EXPENSE)
}

object ProductType {
    const val UNIT = "UNIT"          // Pièce / Unité (ex: Mitigeur, Robinet)
    const val AREA = "AREA"          // Surface m² (ex: Aire Placo, Murs à peindre, Carrelage)
    const val LENGTH = "LENGTH"      // Longueur m / ml (ex: Installation plomberie, Tuyauterie, Corniche)
    const val VOLUME = "VOLUME"      // Volume L / m³ (ex: Peinture, Béton)
    const val WEIGHT = "WEIGHT"      // Poids kg / sac (ex: Enduit, Ciment, Plâtre)
    const val PACKAGE = "PACKAGE"    // Forfait / Ensemble

    val all = listOf(UNIT, AREA, LENGTH, VOLUME, WEIGHT, PACKAGE)

    fun defaultUnit(type: String): String = when (type) {
        AREA -> "m²"
        LENGTH -> "m"
        VOLUME -> "L"
        WEIGHT -> "kg"
        PACKAGE -> "forfait"
        else -> "pcs"
    }
}

object CategoryType {
    const val PRODUCT = "PRODUCT"
    const val VENDOR = "VENDOR"
    const val GENERAL = "GENERAL"

    val all = listOf(PRODUCT, VENDOR, GENERAL)
}

object PurchaseOrderStatus {
    const val DRAFT = "DRAFT"
    const val SENT = "SENT"
    const val RECEIVED = "RECEIVED"
    const val CANCELLED = "CANCELLED"

    val all = listOf(DRAFT, SENT, RECEIVED, CANCELLED)
}

object DeliveryNoteStatus {
    const val PREPARED = "PREPARED"
    const val DELIVERED = "DELIVERED"
    const val SIGNED = "SIGNED"
    const val CANCELLED = "CANCELLED"

    val all = listOf(PREPARED, DELIVERED, SIGNED, CANCELLED)
}

@Entity(tableName = "company_profile")
data class CompanyProfileEntity(
    @PrimaryKey val id: Int = 1,
    val companyName: String = "Khedemti Services",
    val ownerName: String = "",
    val tradeType: String = "Plomberie / Peinture / Décoration",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val city: String = "Alger",
    val taxId: String = "",
    val currencySymbol: String = "DA",
    val defaultTaxRate: Double = 0.0,
    val defaultHourlyLaborRate: Double = 1500.0,
    val languageCode: String = "fr",
    val devisNotes: String = "Devis valable 30 jours. Acompte de 40% au démarrage des travaux.",
    val invoiceNotes: String = "Merci pour votre confiance. Règlement à réception."
)

@Entity(tableName = "vendors")
data class VendorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val companyName: String = "",
    val category: String = "Plomberie",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val city: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val type: String = CategoryType.PRODUCT,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = VendorEntity::class,
            parentColumns = ["id"],
            childColumns = ["vendorId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("vendorId"), Index("categoryId")]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sku: String = "",
    val categoryId: Long? = null,
    val category: String = "Matériaux",
    val productType: String = ProductType.UNIT,
    val unit: String = "pcs",
    val vendorId: Long? = null,
    val purchasePrice: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val stockQuantity: Double = 0.0,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "product_purchases",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = VendorEntity::class,
            parentColumns = ["id"],
            childColumns = ["vendorId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("productId"), Index("vendorId"), Index("invoiceId")]
)
data class ProductPurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long? = null,
    val vendorId: Long? = null,
    val invoiceId: Long? = null,
    val jobRef: String = "",
    val itemName: String,
    val category: String = "Matériaux",
    val productType: String = ProductType.UNIT,
    val unit: String = "pcs",
    val quantity: Double = 1.0,
    val unitCost: Double = 0.0,
    val totalCost: Double = 0.0,
    val purchaseDate: Long = System.currentTimeMillis(),
    val isAmortizable: Boolean = false,
    val usefulLifeMonths: Int = 12,
    val salvageValue: Double = 0.0,
    val notes: String = ""
)

@Entity(
    tableName = "devis",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("customerId")]
)
data class DevisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val devisNumber: String,
    val customerId: Long? = null,
    val customerNameSnapshot: String = "",
    val title: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val validUntil: Long = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000,
    val status: String = DevisStatus.DRAFT,
    val materialsCost: Double = 0.0,
    val materialsTotal: Double = 0.0,
    val laborHours: Double = 0.0,
    val laborRate: Double = 1500.0,
    val laborTotal: Double = 0.0,
    val extraExpenses: Double = 0.0,
    val discount: Double = 0.0,
    val taxRate: Double = 0.0,
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val grandTotal: Double = 0.0,
    val estimatedProfit: Double = 0.0,
    val notes: String = ""
)

@Entity(
    tableName = "devis_items",
    foreignKeys = [
        ForeignKey(
            entity = DevisEntity::class,
            parentColumns = ["id"],
            childColumns = ["devisId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("devisId"), Index("productId")]
)
data class DevisItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val devisId: Long = 0,
    val productId: Long? = null,
    val itemType: String = LineItemType.MATERIAL,
    val productType: String = ProductType.UNIT,
    val description: String,
    val unit: String = "pcs",
    val dimensionLength: Double? = null,
    val dimensionWidth: Double? = null,
    val quantity: Double = 1.0,
    val costUnitPrice: Double = 0.0,
    val unitPrice: Double = 0.0,
    val lineCost: Double = 0.0,
    val lineTotal: Double = 0.0
)

@Entity(
    tableName = "invoices",
    foreignKeys = [
        ForeignKey(
            entity = DevisEntity::class,
            parentColumns = ["id"],
            childColumns = ["devisId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("devisId"), Index("customerId")]
)
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val devisId: Long? = null,
    val customerId: Long? = null,
    val customerNameSnapshot: String = "",
    val title: String,
    val issueDate: Long = System.currentTimeMillis(),
    val dueDate: Long = System.currentTimeMillis() + 15L * 24 * 60 * 60 * 1000,
    val materialsCost: Double = 0.0,
    val materialsTotal: Double = 0.0,
    val laborTotal: Double = 0.0,
    val extraExpenses: Double = 0.0,
    val discount: Double = 0.0,
    val taxRate: Double = 0.0,
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val grandTotal: Double = 0.0,
    val paidAmount: Double = 0.0,
    val status: String = InvoiceStatus.UNPAID,
    val notes: String = ""
)

@Entity(
    tableName = "invoice_items",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("invoiceId"), Index("productId")]
)
data class InvoiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long = 0,
    val productId: Long? = null,
    val itemType: String = LineItemType.MATERIAL,
    val productType: String = ProductType.UNIT,
    val description: String,
    val unit: String = "pcs",
    val dimensionLength: Double? = null,
    val dimensionWidth: Double? = null,
    val quantity: Double = 1.0,
    val costUnitPrice: Double = 0.0,
    val unitPrice: Double = 0.0,
    val lineCost: Double = 0.0,
    val lineTotal: Double = 0.0
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("invoiceId")]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val amount: Double,
    val paymentDate: Long = System.currentTimeMillis(),
    val method: String = PaymentMethod.CASH,
    val reference: String = "",
    val notes: String = ""
)

@Entity(
    tableName = "work_tasks",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = DevisEntity::class,
            parentColumns = ["id"],
            childColumns = ["devisId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("customerId"), Index("devisId"), Index("invoiceId"), Index("scheduledEpochDay")]
)
data class WorkTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val customerId: Long? = null,
    val customerNameSnapshot: String = "",
    val devisId: Long? = null,
    val invoiceId: Long? = null,
    val scheduledEpochDay: Long,
    val startHour: Int = 9,
    val durationHours: Int = 2,
    val location: String = "",
    val priority: String = TaskPriority.MEDIUM,
    val status: String = TaskStatus.PLANNED,
    val colorTag: Int = 0
)

data class DevisWithItems(
    @Embedded val devis: DevisEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "devisId"
    )
    val items: List<DevisItemEntity>
)

data class InvoiceWithDetails(
    @Embedded val invoice: InvoiceEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "invoiceId"
    )
    val items: List<InvoiceItemEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "invoiceId"
    )
    val payments: List<PaymentEntity>
)

@Entity(
    tableName = "purchase_orders",
    foreignKeys = [
        ForeignKey(
            entity = VendorEntity::class,
            parentColumns = ["id"],
            childColumns = ["vendorId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("vendorId")]
)
data class PurchaseOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val vendorId: Long? = null,
    val vendorNameSnapshot: String = "",
    val title: String,
    val orderDate: Long = System.currentTimeMillis(),
    val expectedDate: Long = System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000,
    val status: String = PurchaseOrderStatus.DRAFT,
    val subtotal: Double = 0.0,
    val taxRate: Double = 0.0,
    val taxAmount: Double = 0.0,
    val grandTotal: Double = 0.0,
    val notes: String = ""
)

@Entity(
    tableName = "purchase_order_items",
    foreignKeys = [
        ForeignKey(
            entity = PurchaseOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["purchaseOrderId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("purchaseOrderId"), Index("productId")]
)
data class PurchaseOrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purchaseOrderId: Long = 0,
    val productId: Long? = null,
    val productType: String = ProductType.UNIT,
    val description: String,
    val unit: String = "pcs",
    val dimensionLength: Double? = null,
    val dimensionWidth: Double? = null,
    val quantity: Double = 1.0,
    val unitCost: Double = 0.0,
    val lineTotal: Double = 0.0
)

@Entity(
    tableName = "delivery_notes",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = DevisEntity::class,
            parentColumns = ["id"],
            childColumns = ["devisId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("customerId"), Index("devisId"), Index("invoiceId")]
)
data class DeliveryNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val blNumber: String,
    val customerId: Long? = null,
    val customerNameSnapshot: String = "",
    val devisId: Long? = null,
    val invoiceId: Long? = null,
    val title: String,
    val deliveryDate: Long = System.currentTimeMillis(),
    val deliveryAddress: String = "",
    val status: String = DeliveryNoteStatus.PREPARED,
    val notes: String = ""
)

@Entity(
    tableName = "delivery_note_items",
    foreignKeys = [
        ForeignKey(
            entity = DeliveryNoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["deliveryNoteId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("deliveryNoteId"), Index("productId")]
)
data class DeliveryNoteItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deliveryNoteId: Long = 0,
    val productId: Long? = null,
    val productType: String = ProductType.UNIT,
    val description: String,
    val unit: String = "pcs",
    val dimensionLength: Double? = null,
    val dimensionWidth: Double? = null,
    val quantity: Double = 1.0,
    val unitPrice: Double = 0.0,
    val lineTotal: Double = 0.0
)

data class PurchaseOrderWithItems(
    @Embedded val order: PurchaseOrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "purchaseOrderId"
    )
    val items: List<PurchaseOrderItemEntity>
)

data class DeliveryNoteWithItems(
    @Embedded val deliveryNote: DeliveryNoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "deliveryNoteId"
    )
    val items: List<DeliveryNoteItemEntity>
)

