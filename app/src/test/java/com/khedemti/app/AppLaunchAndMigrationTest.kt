package com.khedemti.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.khedemti.app.backup.BackupManager
import com.khedemti.app.backup.BackupSchedule
import com.khedemti.app.data.database.DemoDataSeeder
import com.khedemti.app.data.database.KhedemtiDatabase
import com.khedemti.app.security.AuthManager
import com.khedemti.app.security.LoginResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppLaunchAndMigrationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun migration1To2_upgradesRealV1DatabaseWithoutCrashing(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_khedemti_mig.db"
        context.deleteDatabase(dbName)

        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `company_profile` (`id` INTEGER NOT NULL, `companyName` TEXT NOT NULL, `ownerName` TEXT NOT NULL, `tradeType` TEXT NOT NULL, `phone` TEXT NOT NULL, `email` TEXT NOT NULL, `address` TEXT NOT NULL, `city` TEXT NOT NULL, `taxId` TEXT NOT NULL, `currencySymbol` TEXT NOT NULL, `defaultTaxRate` REAL NOT NULL, `defaultHourlyLaborRate` REAL NOT NULL, `languageCode` TEXT NOT NULL, `devisNotes` TEXT NOT NULL, `invoiceNotes` TEXT NOT NULL, PRIMARY KEY(`id`))")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `vendors` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `companyName` TEXT NOT NULL, `category` TEXT NOT NULL, `phone` TEXT NOT NULL, `email` TEXT NOT NULL, `address` TEXT NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `customers` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `phone` TEXT NOT NULL, `email` TEXT NOT NULL, `address` TEXT NOT NULL, `city` TEXT NOT NULL, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `products` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `sku` TEXT NOT NULL, `category` TEXT NOT NULL, `unit` TEXT NOT NULL, `vendorId` INTEGER, `purchasePrice` REAL NOT NULL, `sellingPrice` REAL NOT NULL, `stockQuantity` REAL NOT NULL, `notes` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, FOREIGN KEY(`vendorId`) REFERENCES `vendors`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_products_vendorId` ON `products` (`vendorId`)")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `product_purchases` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productId` INTEGER, `vendorId` INTEGER, `jobRef` TEXT NOT NULL, `itemName` TEXT NOT NULL, `category` TEXT NOT NULL, `unit` TEXT NOT NULL, `quantity` REAL NOT NULL, `unitCost` REAL NOT NULL, `totalCost` REAL NOT NULL, `purchaseDate` INTEGER NOT NULL, `notes` TEXT NOT NULL, FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL , FOREIGN KEY(`vendorId`) REFERENCES `vendors`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_product_purchases_productId` ON `product_purchases` (`productId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_product_purchases_vendorId` ON `product_purchases` (`vendorId`)")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `devis` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `devisNumber` TEXT NOT NULL, `customerId` INTEGER, `customerNameSnapshot` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `validUntil` INTEGER NOT NULL, `status` TEXT NOT NULL, `materialsCost` REAL NOT NULL, `materialsTotal` REAL NOT NULL, `laborHours` REAL NOT NULL, `laborRate` REAL NOT NULL, `laborTotal` REAL NOT NULL, `extraExpenses` REAL NOT NULL, `discount` REAL NOT NULL, `taxRate` REAL NOT NULL, `subtotal` REAL NOT NULL, `taxAmount` REAL NOT NULL, `grandTotal` REAL NOT NULL, `estimatedProfit` REAL NOT NULL, `notes` TEXT NOT NULL, FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_devis_customerId` ON `devis` (`customerId`)")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `devis_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `devisId` INTEGER NOT NULL, `productId` INTEGER, `itemType` TEXT NOT NULL, `description` TEXT NOT NULL, `unit` TEXT NOT NULL, `quantity` REAL NOT NULL, `costUnitPrice` REAL NOT NULL, `unitPrice` REAL NOT NULL, `lineCost` REAL NOT NULL, `lineTotal` REAL NOT NULL, FOREIGN KEY(`devisId`) REFERENCES `devis`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_devis_items_devisId` ON `devis_items` (`devisId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_devis_items_productId` ON `devis_items` (`productId`)")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `invoices` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `invoiceNumber` TEXT NOT NULL, `devisId` INTEGER, `customerId` INTEGER, `customerNameSnapshot` TEXT NOT NULL, `title` TEXT NOT NULL, `issueDate` INTEGER NOT NULL, `dueDate` INTEGER NOT NULL, `materialsCost` REAL NOT NULL, `materialsTotal` REAL NOT NULL, `laborTotal` REAL NOT NULL, `extraExpenses` REAL NOT NULL, `discount` REAL NOT NULL, `taxRate` REAL NOT NULL, `subtotal` REAL NOT NULL, `taxAmount` REAL NOT NULL, `grandTotal` REAL NOT NULL, `paidAmount` REAL NOT NULL, `status` TEXT NOT NULL, `notes` TEXT NOT NULL, FOREIGN KEY(`devisId`) REFERENCES `devis`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL , FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_devisId` ON `invoices` (`devisId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_customerId` ON `invoices` (`customerId`)")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `invoice_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `invoiceId` INTEGER NOT NULL, `productId` INTEGER, `itemType` TEXT NOT NULL, `description` TEXT NOT NULL, `unit` TEXT NOT NULL, `quantity` REAL NOT NULL, `costUnitPrice` REAL NOT NULL, `unitPrice` REAL NOT NULL, `lineCost` REAL NOT NULL, `lineTotal` REAL NOT NULL, FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`productId`) REFERENCES `products`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_invoice_items_invoiceId` ON `invoice_items` (`invoiceId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_invoice_items_productId` ON `invoice_items` (`productId`)")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `payments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `invoiceId` INTEGER NOT NULL, `amount` REAL NOT NULL, `paymentDate` INTEGER NOT NULL, `method` TEXT NOT NULL, `reference` TEXT NOT NULL, `notes` TEXT NOT NULL, FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_invoiceId` ON `payments` (`invoiceId`)")
        sqlite.execSQL("CREATE TABLE IF NOT EXISTS `work_tasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `customerId` INTEGER, `customerNameSnapshot` TEXT NOT NULL, `devisId` INTEGER, `invoiceId` INTEGER, `scheduledEpochDay` INTEGER NOT NULL, `startHour` INTEGER NOT NULL, `durationHours` INTEGER NOT NULL, `location` TEXT NOT NULL, `priority` TEXT NOT NULL, `status` TEXT NOT NULL, `colorTag` INTEGER NOT NULL, FOREIGN KEY(`customerId`) REFERENCES `customers`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL , FOREIGN KEY(`devisId`) REFERENCES `devis`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL , FOREIGN KEY(`invoiceId`) REFERENCES `invoices`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_work_tasks_customerId` ON `work_tasks` (`customerId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_work_tasks_devisId` ON `work_tasks` (`devisId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_work_tasks_invoiceId` ON `work_tasks` (`invoiceId`)")
        sqlite.execSQL("CREATE INDEX IF NOT EXISTS `index_work_tasks_scheduledEpochDay` ON `work_tasks` (`scheduledEpochDay`)")
        sqlite.execSQL("INSERT INTO products (id, name, sku, category, unit, purchasePrice, sellingPrice, stockQuantity, notes, updatedAt) VALUES (1, 'Old Tube', 'SKU1', 'Plomberie', 'm', 100, 150, 10, '', 1000)")
        sqlite.version = 1
        sqlite.close()

        val roomDb = Room.databaseBuilder(context, KhedemtiDatabase::class.java, dbName)
            .addMigrations(KhedemtiDatabase.MIGRATION_1_2, KhedemtiDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()

        val migratedProducts = roomDb.productDao().getAll()
        assertEquals(1, migratedProducts.size)
        assertEquals("UNIT", migratedProducts[0].productType)
        val migratedCategories = roomDb.categoryDao().getAll()
        assertTrue(migratedCategories.any { it.name == "Plomberie" })
        assertEquals(migratedCategories.first { it.name == "Plomberie" }.id, migratedProducts[0].categoryId)

        // Verify delete restrictions via KhedemtiRepository
        val repo = com.khedemti.app.data.repository.KhedemtiRepository(roomDb)
        val catResult = repo.deleteCategory(migratedCategories.first { it.name == "Plomberie" })
        assertTrue(catResult is com.khedemti.app.data.repository.DeleteResult.Blocked)

        val custId = roomDb.customerDao().insert(com.khedemti.app.data.entity.CustomerEntity(name = "Client Facturé"))
        val customer = roomDb.customerDao().getById(custId)!!
        repo.saveDirectInvoice(
            com.khedemti.app.data.entity.InvoiceEntity(invoiceNumber = "", customerId = custId, title = "Chantier test"),
            listOf(
                com.khedemti.app.data.entity.InvoiceItemEntity(
                    productId = migratedProducts[0].id,
                    description = "Old Tube",
                    quantity = 5.0,
                    costUnitPrice = 100.0,
                    unitPrice = 150.0
                )
            ),
            laborHours = 2.0,
            laborRate = 1000.0
        )
        val custDelete = repo.deleteCustomer(customer)
        assertTrue(custDelete is com.khedemti.app.data.repository.DeleteResult.Blocked)
        val prodDelete = repo.deleteProduct(migratedProducts[0])
        assertTrue(prodDelete is com.khedemti.app.data.repository.DeleteResult.Blocked)

        val unusedCustId = roomDb.customerDao().insert(com.khedemti.app.data.entity.CustomerEntity(name = "Client Libre"))
        val unusedDelete = repo.deleteCustomer(roomDb.customerDao().getById(unusedCustId)!!)
        assertTrue(unusedDelete is com.khedemti.app.data.repository.DeleteResult.Success)

        roomDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun mainActivity_navigatesAllTabsAndLanguagesAndBackupAndAuth(): Unit = runBlocking {
        val activity = composeRule.activity
        val app = activity.application as KhedemtiApp
        DemoDataSeeder.seedIfEmpty(app.database)
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Avancement des travaux").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Avancement des travaux").assertIsDisplayed()
        composeRule.onNodeWithText("Client en cours").assertIsDisplayed()
        composeRule.onNodeWithText("Prochain client").assertIsDisplayed()

        // Navigate through all 5 bottom navigation tabs
        composeRule.onNodeWithText("Planning").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Devis/Fac.").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Répertoire").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Rapports").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Accueil").performClick()
        composeRule.waitForIdle()

        // Cycle languages FR -> AR (RTL) -> EN -> FR
        composeRule.onNodeWithText("FR").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("تقدم الأشغال").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("ع").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Work Progress").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("EN").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Avancement des travaux").fetchSemanticsNodes().isNotEmpty()
        }

        // Open Backup & Security screen
        composeRule.onNodeWithContentDescription("Sauvegarde & Sécurité").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Connexion & Sécurité").performClick()
        composeRule.waitForIdle()

        val backupRes = BackupManager.createLocalBackup(activity, app.database)
        assertTrue(backupRes.isSuccess)
        val backups = BackupManager.listLocalBackups(activity)
        assertTrue(backups.isNotEmpty())
        val restoreRes = BackupManager.restoreBackupFromFile(app.database, backups.first().filePath)
        assertTrue(restoreRes.isSuccess)

        val key = AuthManager.enableLogin(activity, "karim", "pass1234", 0, "Alger", 1, "Fatima")
        assertTrue(AuthManager.verifyLogin(activity, "karim", "pass1234") is LoginResult.Success)
        assertTrue(AuthManager.verifySecurityQuestions(activity, "alger", "fatima"))
        assertTrue(AuthManager.verifyRecoveryKey(activity, key))
        assertTrue(AuthManager.disableLogin(activity, "pass1234"))

        BackupManager.updateSchedule(activity, BackupSchedule.WEEKLY)
        BackupManager.updateSchedule(activity, BackupSchedule.OFF)
    }
}
