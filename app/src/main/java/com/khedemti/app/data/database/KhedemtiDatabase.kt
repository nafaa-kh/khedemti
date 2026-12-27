package com.khedemti.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.khedemti.app.data.dao.CategoryDao
import com.khedemti.app.data.dao.CompanyProfileDao
import com.khedemti.app.data.dao.CustomerDao
import com.khedemti.app.data.dao.DeliveryNoteDao
import com.khedemti.app.data.dao.DevisDao
import com.khedemti.app.data.dao.InvoiceDao
import com.khedemti.app.data.dao.PaymentDao
import com.khedemti.app.data.dao.ProductDao
import com.khedemti.app.data.dao.ProductPurchaseDao
import com.khedemti.app.data.dao.PurchaseOrderDao
import com.khedemti.app.data.dao.VendorDao
import com.khedemti.app.data.dao.WorkTaskDao
import com.khedemti.app.data.entity.CategoryEntity
import com.khedemti.app.data.entity.CategoryType
import com.khedemti.app.data.entity.CompanyProfileEntity
import com.khedemti.app.data.entity.CustomerEntity
import com.khedemti.app.data.entity.DeliveryNoteEntity
import com.khedemti.app.data.entity.DeliveryNoteItemEntity
import com.khedemti.app.data.entity.DeliveryNoteStatus
import com.khedemti.app.data.entity.DevisEntity
import com.khedemti.app.data.entity.DevisItemEntity
import com.khedemti.app.data.entity.DevisStatus
import com.khedemti.app.data.entity.InvoiceEntity
import com.khedemti.app.data.entity.InvoiceItemEntity
import com.khedemti.app.data.entity.InvoiceStatus
import com.khedemti.app.data.entity.LineItemType
import com.khedemti.app.data.entity.PaymentEntity
import com.khedemti.app.data.entity.PaymentMethod
import com.khedemti.app.data.entity.ProductEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.ProductType
import com.khedemti.app.data.entity.PurchaseOrderEntity
import com.khedemti.app.data.entity.PurchaseOrderItemEntity
import com.khedemti.app.data.entity.PurchaseOrderStatus
import com.khedemti.app.data.entity.TaskPriority
import com.khedemti.app.data.entity.TaskStatus
import com.khedemti.app.data.entity.VendorEntity
import com.khedemti.app.data.entity.WorkTaskEntity
import com.khedemti.app.domain.CostCalculator
import java.time.LocalDate

@Database(
    entities = [
        CompanyProfileEntity::class,
        CategoryEntity::class,
        VendorEntity::class,
        CustomerEntity::class,
        ProductEntity::class,
        ProductPurchaseEntity::class,
        DevisEntity::class,
        DevisItemEntity::class,
        InvoiceEntity::class,
        InvoiceItemEntity::class,
        PaymentEntity::class,
        PurchaseOrderEntity::class,
        PurchaseOrderItemEntity::class,
        DeliveryNoteEntity::class,
        DeliveryNoteItemEntity::class,
        WorkTaskEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class KhedemtiDatabase : RoomDatabase() {
    abstract fun companyProfileDao(): CompanyProfileDao
    abstract fun categoryDao(): CategoryDao
    abstract fun vendorDao(): VendorDao
    abstract fun customerDao(): CustomerDao
    abstract fun productDao(): ProductDao
    abstract fun productPurchaseDao(): ProductPurchaseDao
    abstract fun devisDao(): DevisDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun paymentDao(): PaymentDao
    abstract fun purchaseOrderDao(): PurchaseOrderDao
    abstract fun deliveryNoteDao(): DeliveryNoteDao
    abstract fun workTaskDao(): WorkTaskDao

    companion object {
        @Volatile
        private var INSTANCE: KhedemtiDatabase? = null

        private fun hasColumn(db: SupportSQLiteDatabase, table: String, column: String): Boolean {
            db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIdx = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIdx >= 0 && cursor.getString(nameIdx).equals(column, ignoreCase = true)) {
                        return true
                    }
                }
            }
            return false
        }

        private fun addColumnIfMissing(db: SupportSQLiteDatabase, table: String, column: String, definition: String) {
            if (!hasColumn(db, table, column)) {
                db.execSQL("ALTER TABLE `$table` ADD COLUMN `$column` $definition")
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                addColumnIfMissing(db, "products", "productType", "TEXT NOT NULL DEFAULT 'UNIT'")
                addColumnIfMissing(db, "product_purchases", "productType", "TEXT NOT NULL DEFAULT 'UNIT'")
                addColumnIfMissing(db, "devis_items", "productType", "TEXT NOT NULL DEFAULT 'UNIT'")
                addColumnIfMissing(db, "devis_items", "dimensionLength", "REAL")
                addColumnIfMissing(db, "devis_items", "dimensionWidth", "REAL")
                addColumnIfMissing(db, "invoice_items", "productType", "TEXT NOT NULL DEFAULT 'UNIT'")
                addColumnIfMissing(db, "invoice_items", "dimensionLength", "REAL")
                addColumnIfMissing(db, "invoice_items", "dimensionWidth", "REAL")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Create categories table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                // Seed distinct categories from existing products if categories table is empty
                db.execSQL(
                    """
                    INSERT INTO `categories` (`name`, `description`, `type`, `createdAt`)
                    SELECT DISTINCT TRIM(`category`), '', 'PRODUCT', CAST(strftime('%s','now') AS INTEGER) * 1000
                    FROM `products`
                    WHERE TRIM(`category`) != ''
                      AND NOT EXISTS (SELECT 1 FROM `categories` WHERE LOWER(TRIM(`categories`.`name`)) = LOWER(TRIM(`products`.`category`)))
                    """.trimIndent()
                )

                // 2. Rebuild products table to include categoryId + ForeignKey to categories
                db.execSQL("PRAGMA foreign_keys=OFF")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `products_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `sku` TEXT NOT NULL,
                        `categoryId` INTEGER,
                        `category` TEXT NOT NULL,
                        `productType` TEXT NOT NULL,
                        `unit` TEXT NOT NULL,
                        `vendorId` INTEGER,
                        `purchasePrice` REAL NOT NULL,
                        `sellingPrice` REAL NOT NULL,
                        `stockQuantity` REAL NOT NULL,
                        `notes` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`vendorId`) REFERENCES `vendors`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
                        FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `products_new` (`id`, `name`, `sku`, `categoryId`, `category`, `productType`, `unit`, `vendorId`, `purchasePrice`, `sellingPrice`, `stockQuantity`, `notes`, `updatedAt`)
                    SELECT p.`id`, p.`name`, p.`sku`,
                           (SELECT c.`id` FROM `categories` c WHERE LOWER(TRIM(c.`name`)) = LOWER(TRIM(p.`category`)) LIMIT 1),
                           p.`category`, p.`productType`, p.`unit`, p.`vendorId`, p.`purchasePrice`, p.`sellingPrice`, p.`stockQuantity`, p.`notes`, p.`updatedAt`
                    FROM `products` p
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `products`")
                db.execSQL("ALTER TABLE `products_new` RENAME TO `products`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_products_vendorId` ON `products` (`vendorId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_products_categoryId` ON `products` (`categoryId`)")

                // 3. Rebuild product_purchases table to include invoiceId FK + amortization columns
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `product_purchases_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `productId` INTEGER,
                        `vendorId` INTEGER,
                        `invoiceId` INTEGER,
                        `jobRef` TEXT NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `productType` TEXT NOT NULL,
                        `unit` TEXT NOT NULL,
                        `quantity` REAL NOT NULL,
                        `unitCost` REAL NOT NULL,
                        `totalCost` REAL NOT NULL,
                        `purchaseDate` INTEGER NOT NULL,
                        `isAmortizable` INTEGER NOT NULL,
                        `usefulLifeMonths` INTEGER NOT NULL,
                        `salvageValue` REAL NOT NULL,
                        `notes` TEXT NOT NULL,
                        FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
                        FOREIGN KEY(`vendorId`) REFERENCES `vendors`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
                        FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `product_purchases_new` (`id`, `productId`, `vendorId`, `invoiceId`, `jobRef`, `itemName`, `category`, `productType`, `unit`, `quantity`, `unitCost`, `totalCost`, `purchaseDate`, `isAmortizable`, `usefulLifeMonths`, `salvageValue`, `notes`)
                    SELECT `id`, `productId`, `vendorId`, NULL, `jobRef`, `itemName`, `category`, `productType`, `unit`, `quantity`, `unitCost`, `totalCost`, `purchaseDate`, 0, 12, 0.0, `notes`
                    FROM `product_purchases`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `product_purchases`")
                db.execSQL("ALTER TABLE `product_purchases_new` RENAME TO `product_purchases`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_purchases_productId` ON `product_purchases` (`productId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_purchases_vendorId` ON `product_purchases` (`vendorId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_purchases_invoiceId` ON `product_purchases` (`invoiceId`)")
                db.execSQL("PRAGMA foreign_keys=ON")

                // 4. Create purchase_orders & purchase_order_items (Bons de commande)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `purchase_orders` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `orderNumber` TEXT NOT NULL,
                        `vendorId` INTEGER,
                        `vendorNameSnapshot` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `orderDate` INTEGER NOT NULL,
                        `expectedDate` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `subtotal` REAL NOT NULL,
                        `taxRate` REAL NOT NULL,
                        `taxAmount` REAL NOT NULL,
                        `grandTotal` REAL NOT NULL,
                        `notes` TEXT NOT NULL,
                        FOREIGN KEY(`vendorId`) REFERENCES `vendors`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_orders_vendorId` ON `purchase_orders` (`vendorId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `purchase_order_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `purchaseOrderId` INTEGER NOT NULL,
                        `productId` INTEGER,
                        `productType` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `unit` TEXT NOT NULL,
                        `dimensionLength` REAL,
                        `dimensionWidth` REAL,
                        `quantity` REAL NOT NULL,
                        `unitCost` REAL NOT NULL,
                        `lineTotal` REAL NOT NULL,
                        FOREIGN KEY(`purchaseOrderId`) REFERENCES `purchase_orders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_order_items_purchaseOrderId` ON `purchase_order_items` (`purchaseOrderId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_order_items_productId` ON `purchase_order_items` (`productId`)")

                // 5. Create delivery_notes & delivery_note_items (Bons de livraison / BL)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `delivery_notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `blNumber` TEXT NOT NULL,
                        `customerId` INTEGER,
                        `customerNameSnapshot` TEXT NOT NULL,
                        `devisId` INTEGER,
                        `invoiceId` INTEGER,
                        `title` TEXT NOT NULL,
                        `deliveryDate` INTEGER NOT NULL,
                        `deliveryAddress` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
                        FOREIGN KEY(`devisId`) REFERENCES `devis`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
                        FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_delivery_notes_customerId` ON `delivery_notes` (`customerId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_delivery_notes_devisId` ON `delivery_notes` (`devisId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_delivery_notes_invoiceId` ON `delivery_notes` (`invoiceId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `delivery_note_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `deliveryNoteId` INTEGER NOT NULL,
                        `productId` INTEGER,
                        `productType` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `unit` TEXT NOT NULL,
                        `dimensionLength` REAL,
                        `dimensionWidth` REAL,
                        `quantity` REAL NOT NULL,
                        `unitPrice` REAL NOT NULL,
                        `lineTotal` REAL NOT NULL,
                        FOREIGN KEY(`deliveryNoteId`) REFERENCES `delivery_notes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_delivery_note_items_deliveryNoteId` ON `delivery_note_items` (`deliveryNoteId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_delivery_note_items_productId` ON `delivery_note_items` (`productId`)")
            }
        }

        fun getInstance(context: Context): KhedemtiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KhedemtiDatabase::class.java,
                    "khedemti.db"
                )
                    .setJournalMode(JournalMode.AUTOMATIC)
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object DemoDataSeeder {
    suspend fun seedIfEmpty(db: KhedemtiDatabase) {
        if (db.companyProfileDao().getProfile() != null) return
        seedSampleData(db)
    }

    suspend fun seedSampleData(db: KhedemtiDatabase) {
        db.withTransaction {
            seedSampleDataInternal(db)
        }
    }

    private suspend fun seedSampleDataInternal(db: KhedemtiDatabase) {
        val now = System.currentTimeMillis()
        val dayMs = 24L * 60 * 60 * 1000
        val today = LocalDate.now()

        val catPlomberie = db.categoryDao().insert(CategoryEntity(name = "Plomberie", description = "Tuyauterie, sanitaire et raccords", type = CategoryType.PRODUCT))
        val catPeinture = db.categoryDao().insert(CategoryEntity(name = "Peinture", description = "Peintures murales, enduits et primaires", type = CategoryType.PRODUCT))
        val catDecoration = db.categoryDao().insert(CategoryEntity(name = "Décoration", description = "Placo, stucco et revêtements", type = CategoryType.PRODUCT))
        val catQuincaillerie = db.categoryDao().insert(CategoryEntity(name = "Quincaillerie", description = "Visserie, mastics et consommables", type = CategoryType.PRODUCT))
        db.categoryDao().insert(CategoryEntity(name = "Outillage & Équipement", description = "Matériel amortissable de chantier", type = CategoryType.PRODUCT))

        db.companyProfileDao().upsert(
            CompanyProfileEntity(
                id = 1,
                companyName = "Khedemti Pro Services",
                ownerName = "Karim Benali",
                tradeType = "Plomberie, Peinture & Décoration",
                phone = "+213 550 12 34 56",
                email = "contact@khedemti.dz",
                address = "Rue Didouche Mourad, Hydra",
                city = "Alger",
                taxId = "NIF 001916098765432",
                currencySymbol = "DA",
                defaultTaxRate = 0.0,
                defaultHourlyLaborRate = 1800.0,
                languageCode = "fr"
            )
        )

        val v1 = db.vendorDao().insert(
            VendorEntity(
                name = "EURL Sanitaire El-Bahdja",
                companyName = "El-Bahdja Plomberie",
                category = "Plomberie",
                phone = "0551 22 44 88",
                email = "ventes@elbahdja-sanitaire.dz",
                address = "Zone Industrielle Oued Smar, Alger",
                notes = "Remise artisan 10% sur tuyauterie multicouche"
            )
        )
        val v2 = db.vendorDao().insert(
            VendorEntity(
                name = "Maison Couleurs & Déco",
                companyName = "Peinture Atlas",
                category = "Peinture & Décoration",
                phone = "0661 88 33 11",
                email = "contact@peinture-atlas.dz",
                address = "Birkhadem, Alger",
                notes = "Peinture satinée, stuc, enduit et rouleaux pro"
            )
        )
        val v3 = db.vendorDao().insert(
            VendorEntity(
                name = "Quincaillerie Moderne",
                companyName = "QM Outillage",
                category = "Quincaillerie",
                phone = "0770 45 90 12",
                address = "Bab Ezzouar, Alger",
                notes = "Visserie, silicone, colle carrelage"
            )
        )

        val c1 = db.customerDao().insert(
            CustomerEntity(
                name = "M. Ahmed Mansouri",
                phone = "0552 30 14 78",
                email = "a.mansouri@email.dz",
                address = "Cité 1200 Logts, Bt B4",
                city = "Bab Ezzouar",
                notes = "Appartement F4 - rénovation salle de bain"
            )
        )
        val c2 = db.customerDao().insert(
            CustomerEntity(
                name = "Mme Samira Khelifi",
                phone = "0662 71 90 23",
                email = "samira.k@email.dz",
                address = "Villa 14, Lotissement Ben Aknoun",
                city = "Alger",
                notes = "Peinture salon + décoration murale effet marbre"
            )
        )
        val c3 = db.customerDao().insert(
            CustomerEntity(
                name = "Café Le Jasmin (Yacine)",
                phone = "0771 19 65 40",
                address = "Boulevard Zighoud Youcef",
                city = "Alger Centre",
                notes = "Entretien plomberie et rafraîchissement façade"
            )
        )

        val p1 = db.productDao().insert(
            ProductEntity(
                name = "Installation Plomberie Multicouche Ø16",
                sku = "PLB-MC16",
                categoryId = catPlomberie,
                category = "Plomberie",
                productType = ProductType.LENGTH,
                unit = "m",
                vendorId = v1,
                purchasePrice = 160.0,
                sellingPrice = 240.0,
                stockQuantity = 80.0
            )
        )
        val p2 = db.productDao().insert(
            ProductEntity(
                name = "Mitigeur Douche Chromé Pro",
                sku = "PLB-MIT01",
                categoryId = catPlomberie,
                category = "Plomberie",
                productType = ProductType.UNIT,
                unit = "pcs",
                vendorId = v1,
                purchasePrice = 6500.0,
                sellingPrice = 9200.0,
                stockQuantity = 4.0
            )
        )
        val p3 = db.productDao().insert(
            ProductEntity(
                name = "Peinture Murale Satinée (Aire murs)",
                sku = "PNT-MUR-M2",
                categoryId = catPeinture,
                category = "Peinture",
                productType = ProductType.AREA,
                unit = "m²",
                vendorId = v2,
                purchasePrice = 420.0,
                sellingPrice = 750.0,
                stockQuantity = 120.0
            )
        )
        val p4 = db.productDao().insert(
            ProductEntity(
                name = "Installation Placo BA13 (Aire plafond/cloison)",
                sku = "PLC-BA13-M2",
                categoryId = catDecoration,
                category = "Décoration",
                productType = ProductType.AREA,
                unit = "m²",
                vendorId = v2,
                purchasePrice = 950.0,
                sellingPrice = 1650.0,
                stockQuantity = 60.0
            )
        )
        val p5 = db.productDao().insert(
            ProductEntity(
                name = "Silicone Sanitaire Anti-Moisissure",
                sku = "QNC-SIL01",
                category = "Quincaillerie",
                productType = ProductType.UNIT,
                unit = "pcs",
                vendorId = v3,
                purchasePrice = 650.0,
                sellingPrice = 1100.0,
                stockQuantity = 12.0
            )
        )

        // Purchases bought for ongoing jobs
        db.productPurchaseDao().insert(
            ProductPurchaseEntity(
                productId = p1,
                vendorId = v1,
                jobRef = "FAC-2026-001",
                itemName = "Tube Multicouche Ø16 + Raccords",
                category = "Plomberie",
                unit = "m",
                quantity = 30.0,
                unitCost = 160.0,
                totalCost = 4800.0,
                purchaseDate = now - 6 * dayMs,
                notes = "Achat pour chantier Mansouri"
            )
        )
        db.productPurchaseDao().insert(
            ProductPurchaseEntity(
                productId = p2,
                vendorId = v1,
                jobRef = "FAC-2026-001",
                itemName = "Mitigeur Douche Chromé Pro",
                category = "Plomberie",
                unit = "pcs",
                quantity = 1.0,
                unitCost = 6500.0,
                totalCost = 6500.0,
                purchaseDate = now - 5 * dayMs
            )
        )
        db.productPurchaseDao().insert(
            ProductPurchaseEntity(
                productId = p3,
                vendorId = v2,
                jobRef = "FAC-2026-002",
                itemName = "Peinture Satinée Lavable 15L Blanc",
                category = "Peinture",
                unit = "pot",
                quantity = 3.0,
                unitCost = 7800.0,
                totalCost = 23400.0,
                purchaseDate = now - 3 * dayMs,
                notes = "Chantier Villa Ben Aknoun"
            )
        )

        // Devis #1 (Converted to Invoice #1)
        val d1Items = listOf(
            DevisItemEntity(
                productId = p1,
                itemType = LineItemType.MATERIAL,
                description = "Tube Multicouche Ø16",
                unit = "m",
                quantity = 30.0,
                costUnitPrice = 160.0,
                unitPrice = 240.0,
                lineCost = 4800.0,
                lineTotal = 7200.0
            ),
            DevisItemEntity(
                productId = p2,
                itemType = LineItemType.MATERIAL,
                description = "Mitigeur Douche Chromé Pro",
                unit = "pcs",
                quantity = 1.0,
                costUnitPrice = 6500.0,
                unitPrice = 9200.0,
                lineCost = 6500.0,
                lineTotal = 9200.0
            ),
            DevisItemEntity(
                productId = p5,
                itemType = LineItemType.MATERIAL,
                description = "Silicone Sanitaire Anti-Moisissure",
                unit = "pcs",
                quantity = 2.0,
                costUnitPrice = 650.0,
                unitPrice = 1100.0,
                lineCost = 1300.0,
                lineTotal = 2200.0
            )
        )
        val calc1 = CostCalculator.calculateQuote(d1Items, laborHours = 12.0, laborRate = 1800.0, extraExpenses = 2000.0, discount = 1000.0, taxRate = 0.0)
        val d1Id = db.devisDao().insertDevis(
            DevisEntity(
                devisNumber = "DEV-2026-001",
                customerId = c1,
                customerNameSnapshot = "M. Ahmed Mansouri",
                title = "Rénovation Plomberie Salle de Bain",
                description = "Remplacement réseau eau chaude/froide + pose mitigeur et joints",
                createdAt = now - 8 * dayMs,
                validUntil = now + 22 * dayMs,
                status = DevisStatus.CONVERTED,
                materialsCost = calc1.materialsCost,
                materialsTotal = calc1.materialsTotal,
                laborHours = 12.0,
                laborRate = 1800.0,
                laborTotal = calc1.laborTotal,
                extraExpenses = calc1.extraExpenses,
                discount = calc1.discount,
                taxRate = 0.0,
                subtotal = calc1.subtotal,
                taxAmount = calc1.taxAmount,
                grandTotal = calc1.grandTotal,
                estimatedProfit = calc1.estimatedProfit
            )
        )
        db.devisDao().insertItems(d1Items.map { it.copy(devisId = d1Id) })

        // Devis #2 (Sent - awaiting approval)
        val d2Items = listOf(
            DevisItemEntity(
                productId = p3,
                itemType = LineItemType.MATERIAL,
                description = "Peinture Satinée Lavable 15L Blanc",
                unit = "pot",
                quantity = 2.0,
                costUnitPrice = 7800.0,
                unitPrice = 10500.0,
                lineCost = 15600.0,
                lineTotal = 21000.0
            ),
            DevisItemEntity(
                productId = p4,
                itemType = LineItemType.MATERIAL,
                description = "Enduit Décoratif Stucco 5kg",
                unit = "pot",
                quantity = 3.0,
                costUnitPrice = 4200.0,
                unitPrice = 6000.0,
                lineCost = 12600.0,
                lineTotal = 18000.0
            )
        )
        val calc2 = CostCalculator.calculateQuote(d2Items, laborHours = 20.0, laborRate = 1800.0, extraExpenses = 3000.0, discount = 0.0, taxRate = 0.0)
        val d2Id = db.devisDao().insertDevis(
            DevisEntity(
                devisNumber = "DEV-2026-002",
                customerId = c3,
                customerNameSnapshot = "Café Le Jasmin (Yacine)",
                title = "Décoration Murale & Peinture Intérieure",
                description = "Préparation murs, application 2 couches satiné + mur d'accent Stucco",
                createdAt = now - 2 * dayMs,
                validUntil = now + 28 * dayMs,
                status = DevisStatus.SENT,
                materialsCost = calc2.materialsCost,
                materialsTotal = calc2.materialsTotal,
                laborHours = 20.0,
                laborRate = 1800.0,
                laborTotal = calc2.laborTotal,
                extraExpenses = calc2.extraExpenses,
                discount = calc2.discount,
                taxRate = 0.0,
                subtotal = calc2.subtotal,
                taxAmount = calc2.taxAmount,
                grandTotal = calc2.grandTotal,
                estimatedProfit = calc2.estimatedProfit
            )
        )
        db.devisDao().insertItems(d2Items.map { it.copy(devisId = d2Id) })

        // Invoice #1 (PAID)
        val inv1Id = db.invoiceDao().insertInvoice(
            InvoiceEntity(
                invoiceNumber = "FAC-2026-001",
                devisId = d1Id,
                customerId = c1,
                customerNameSnapshot = "M. Ahmed Mansouri",
                title = "Rénovation Plomberie Salle de Bain",
                issueDate = now - 6 * dayMs,
                dueDate = now + 9 * dayMs,
                materialsCost = calc1.materialsCost,
                materialsTotal = calc1.materialsTotal,
                laborTotal = calc1.laborTotal,
                extraExpenses = calc1.extraExpenses,
                discount = calc1.discount,
                taxRate = 0.0,
                subtotal = calc1.subtotal,
                taxAmount = calc1.taxAmount,
                grandTotal = calc1.grandTotal,
                paidAmount = calc1.grandTotal,
                status = InvoiceStatus.PAID,
                notes = "Réglé intégralement à la fin du chantier"
            )
        )
        db.invoiceDao().insertItems(
            d1Items.map {
                InvoiceItemEntity(
                    invoiceId = inv1Id,
                    productId = it.productId,
                    itemType = it.itemType,
                    description = it.description,
                    unit = it.unit,
                    quantity = it.quantity,
                    costUnitPrice = it.costUnitPrice,
                    unitPrice = it.unitPrice,
                    lineCost = it.lineCost,
                    lineTotal = it.lineTotal
                )
            }
        )
        db.paymentDao().insert(
            PaymentEntity(
                invoiceId = inv1Id,
                amount = 15000.0,
                paymentDate = now - 6 * dayMs,
                method = PaymentMethod.CASH,
                notes = "Acompte démarrage"
            )
        )
        db.paymentDao().insert(
            PaymentEntity(
                invoiceId = inv1Id,
                amount = calc1.grandTotal - 15000.0,
                paymentDate = now - 2 * dayMs,
                method = PaymentMethod.CCP_BARIDIMOB,
                reference = "BM-88421",
                notes = "Solde fin travaux"
            )
        )

        // Invoice #2 (PARTIAL)
        val inv2Total = 68500.0
        val inv2Id = db.invoiceDao().insertInvoice(
            InvoiceEntity(
                invoiceNumber = "FAC-2026-002",
                customerId = c2,
                customerNameSnapshot = "Mme Samira Khelifi",
                title = "Peinture Salon & Couloir (Villa)",
                issueDate = now - 4 * dayMs,
                dueDate = now + 11 * dayMs,
                materialsCost = 23400.0,
                materialsTotal = 31500.0,
                laborTotal = 34000.0,
                extraExpenses = 3000.0,
                discount = 0.0,
                taxRate = 0.0,
                subtotal = inv2Total,
                taxAmount = 0.0,
                grandTotal = inv2Total,
                paidAmount = 30000.0,
                status = InvoiceStatus.PARTIAL,
                notes = "Acompte reçu, solde prévu à la réception"
            )
        )
        db.invoiceDao().insertItems(
            listOf(
                InvoiceItemEntity(
                    invoiceId = inv2Id,
                    productId = p3,
                    itemType = LineItemType.MATERIAL,
                    description = "Peinture Satinée Lavable 15L Blanc",
                    unit = "pot",
                    quantity = 3.0,
                    costUnitPrice = 7800.0,
                    unitPrice = 10500.0,
                    lineCost = 23400.0,
                    lineTotal = 31500.0
                )
            )
        )
        db.paymentDao().insert(
            PaymentEntity(
                invoiceId = inv2Id,
                amount = 30000.0,
                paymentDate = now - 3 * dayMs,
                method = PaymentMethod.CASH,
                notes = "Acompte 45%"
            )
        )

        // Weekly tasks around today
        db.workTaskDao().insert(
            WorkTaskEntity(
                title = "Finition peinture salon Villa Khelifi",
                description = "Deuxième couche mur principal + nettoyage",
                customerId = c2,
                customerNameSnapshot = "Mme Samira Khelifi",
                invoiceId = inv2Id,
                scheduledEpochDay = today.toEpochDay(),
                startHour = 9,
                durationHours = 4,
                location = "Ben Aknoun, Alger",
                priority = TaskPriority.HIGH,
                status = TaskStatus.IN_PROGRESS,
                colorTag = 1
            )
        )
        db.workTaskDao().insert(
            WorkTaskEntity(
                title = "Prise de mesures & visite Café Le Jasmin",
                description = "Confirmer teinte Stucco avec le gérant",
                customerId = c3,
                customerNameSnapshot = "Café Le Jasmin (Yacine)",
                devisId = d2Id,
                scheduledEpochDay = today.toEpochDay(),
                startHour = 15,
                durationHours = 2,
                location = "Alger Centre",
                priority = TaskPriority.MEDIUM,
                status = TaskStatus.PLANNED,
                colorTag = 2
            )
        )
        db.workTaskDao().insert(
            WorkTaskEntity(
                title = "Achat fournitures Sanitaire El-Bahdja",
                description = "Récupérer raccords et flexibles inox",
                scheduledEpochDay = today.plusDays(1).toEpochDay(),
                startHour = 8,
                durationHours = 2,
                location = "Oued Smar",
                priority = TaskPriority.MEDIUM,
                status = TaskStatus.PLANNED,
                colorTag = 0
            )
        )
        db.workTaskDao().insert(
            WorkTaskEntity(
                title = "Pose décoration Stucco Café Le Jasmin",
                description = "Application enduit décoratif mur comptoir",
                customerId = c3,
                customerNameSnapshot = "Café Le Jasmin (Yacine)",
                devisId = d2Id,
                scheduledEpochDay = today.plusDays(2).toEpochDay(),
                startHour = 9,
                durationHours = 5,
                location = "Alger Centre",
                priority = TaskPriority.HIGH,
                status = TaskStatus.PLANNED,
                colorTag = 3
            )
        )
        db.workTaskDao().insert(
            WorkTaskEntity(
                title = "Contrôle étanchéité SDB Mansouri",
                description = "Vérification finale pression & joints",
                customerId = c1,
                customerNameSnapshot = "M. Ahmed Mansouri",
                invoiceId = inv1Id,
                scheduledEpochDay = today.minusDays(1).toEpochDay(),
                startHour = 10,
                durationHours = 2,
                location = "Bab Ezzouar",
                priority = TaskPriority.LOW,
                status = TaskStatus.COMPLETED,
                colorTag = 0
            )
        )

        // Sample amortizable equipment purchase (amortissement matériel)
        db.productPurchaseDao().insert(
            ProductPurchaseEntity(
                vendorId = v3,
                invoiceId = inv1Id,
                jobRef = "EQUIP-2026",
                itemName = "Perforateur & Sertisseuse Multicouche Pro",
                category = "Outillage & Équipement",
                productType = ProductType.UNIT,
                unit = "pcs",
                quantity = 1.0,
                unitCost = 48000.0,
                totalCost = 48000.0,
                purchaseDate = now - 90L * dayMs,
                isAmortizable = true,
                usefulLifeMonths = 24,
                salvageValue = 4800.0,
                notes = "Outillage professionnel amorti sur 24 mois"
            )
        )

        // Sample Bon de commande (BC)
        val bc1Id = db.purchaseOrderDao().insertOrder(
            PurchaseOrderEntity(
                orderNumber = "BC-2026-001",
                vendorId = v1,
                vendorNameSnapshot = "EURL Sanitaire El-Bahdja",
                title = "Réapprovisionnement multicouche & mitigeurs",
                orderDate = now - 2L * dayMs,
                expectedDate = now + 3L * dayMs,
                status = PurchaseOrderStatus.SENT,
                subtotal = 29000.0,
                taxRate = 0.0,
                taxAmount = 0.0,
                grandTotal = 29000.0,
                notes = "Livraison dépôt Hydra"
            )
        )
        db.purchaseOrderDao().insertItems(
            listOf(
                PurchaseOrderItemEntity(
                    purchaseOrderId = bc1Id,
                    productId = p1,
                    productType = ProductType.LENGTH,
                    description = "Installation Plomberie Multicouche Ø16",
                    unit = "m",
                    dimensionLength = 100.0,
                    quantity = 100.0,
                    unitCost = 160.0,
                    lineTotal = 16000.0
                ),
                PurchaseOrderItemEntity(
                    purchaseOrderId = bc1Id,
                    productId = p2,
                    productType = ProductType.UNIT,
                    description = "Mitigeur Douche Chromé Pro",
                    unit = "pcs",
                    quantity = 2.0,
                    unitCost = 6500.0,
                    lineTotal = 13000.0
                )
            )
        )

        // Sample Bon de livraison (BL)
        val bl1Id = db.deliveryNoteDao().insertDeliveryNote(
            DeliveryNoteEntity(
                blNumber = "BL-2026-001",
                customerId = c1,
                customerNameSnapshot = "M. Ahmed Mansouri",
                invoiceId = inv1Id,
                title = "Livraison matériel SDB Mansouri",
                deliveryDate = now - 5L * dayMs,
                deliveryAddress = "Cité 1200 Logts, Bt B4, Bab Ezzouar",
                status = DeliveryNoteStatus.DELIVERED,
                notes = "Réceptionné sur chantier"
            )
        )
        db.deliveryNoteDao().insertItems(
            listOf(
                DeliveryNoteItemEntity(
                    deliveryNoteId = bl1Id,
                    productId = p1,
                    productType = ProductType.LENGTH,
                    description = "Installation Plomberie Multicouche Ø16",
                    unit = "m",
                    dimensionLength = 25.0,
                    quantity = 25.0,
                    unitPrice = 240.0,
                    lineTotal = 6000.0
                ),
                DeliveryNoteItemEntity(
                    deliveryNoteId = bl1Id,
                    productId = p2,
                    productType = ProductType.UNIT,
                    description = "Mitigeur Douche Chromé Pro",
                    unit = "pcs",
                    quantity = 1.0,
                    unitPrice = 9200.0,
                    lineTotal = 9200.0
                )
            )
        )
    }
}
