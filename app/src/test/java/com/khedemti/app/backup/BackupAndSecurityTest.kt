package com.khedemti.app.backup

import com.khedemti.app.data.entity.CompanyProfileEntity
import com.khedemti.app.data.entity.CustomerEntity
import com.khedemti.app.data.entity.DevisEntity
import com.khedemti.app.data.entity.DevisItemEntity
import com.khedemti.app.data.entity.InvoiceEntity
import com.khedemti.app.data.entity.InvoiceItemEntity
import com.khedemti.app.data.entity.PaymentEntity
import com.khedemti.app.data.entity.ProductEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.ProductType
import com.khedemti.app.data.entity.VendorEntity
import com.khedemti.app.data.entity.WorkTaskEntity
import com.khedemti.app.security.PasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupAndSecurityTest {

    @Test
    fun backupSerializer_roundTripsAllTablesAndMeasurementDimensions() {
        val original = KhedemtiBackupPayload(
            formatVersion = 2,
            exportedAt = 123456789L,
            company = CompanyProfileEntity(companyName = "Khedemti Pro", currencySymbol = "DA", languageCode = "ar"),
            vendors = listOf(VendorEntity(id = 1, name = "El-Bahdja")),
            customers = listOf(CustomerEntity(id = 2, name = "Ahmed Mansouri")),
            products = listOf(
                ProductEntity(
                    id = 3,
                    name = "Installation Placo BA13",
                    productType = ProductType.AREA,
                    unit = "m²",
                    vendorId = 1,
                    purchasePrice = 950.0,
                    sellingPrice = 1650.0
                ),
                ProductEntity(
                    id = 4,
                    name = "Tuyau Multicouche",
                    productType = ProductType.LENGTH,
                    unit = "m",
                    vendorId = 1,
                    purchasePrice = 160.0,
                    sellingPrice = 240.0
                )
            ),
            purchases = listOf(
                ProductPurchaseEntity(id = 5, productId = 3, vendorId = 1, itemName = "Placo", productType = ProductType.AREA, unit = "m²", quantity = 20.0, unitCost = 950.0, totalCost = 19000.0)
            ),
            devis = listOf(DevisEntity(id = 6, devisNumber = "DEV-2026-001", customerId = 2, title = "Placo Salon", grandTotal = 23760.0)),
            devisItems = listOf(
                DevisItemEntity(
                    id = 7,
                    devisId = 6,
                    productId = 3,
                    productType = ProductType.AREA,
                    description = "Installation Placo BA13",
                    unit = "m²",
                    dimensionLength = 4.5,
                    dimensionWidth = 3.2,
                    quantity = 14.4,
                    costUnitPrice = 950.0,
                    unitPrice = 1650.0,
                    lineCost = 13680.0,
                    lineTotal = 23760.0
                )
            ),
            invoices = listOf(InvoiceEntity(id = 8, invoiceNumber = "FAC-2026-001", devisId = 6, customerId = 2, title = "Placo Salon", grandTotal = 23760.0, paidAmount = 10000.0)),
            invoiceItems = listOf(
                InvoiceItemEntity(
                    id = 9,
                    invoiceId = 8,
                    productId = 3,
                    productType = ProductType.AREA,
                    description = "Installation Placo BA13",
                    unit = "m²",
                    dimensionLength = 4.5,
                    dimensionWidth = 3.2,
                    quantity = 14.4,
                    costUnitPrice = 950.0,
                    unitPrice = 1650.0,
                    lineCost = 13680.0,
                    lineTotal = 23760.0
                )
            ),
            payments = listOf(PaymentEntity(id = 10, invoiceId = 8, amount = 10000.0)),
            tasks = listOf(WorkTaskEntity(id = 11, title = "Pose Placo", customerId = 2, scheduledEpochDay = 20000L))
        )

        val json = BackupSerializer.toJson(original)
        val restored = BackupSerializer.fromJson(json)

        assertEquals("Khedemti Pro", restored.company.companyName)
        assertEquals("ar", restored.company.languageCode)
        assertEquals(2, restored.products.size)
        assertEquals(ProductType.AREA, restored.products[0].productType)
        assertEquals(ProductType.LENGTH, restored.products[1].productType)
        assertEquals(4.5, restored.devisItems[0].dimensionLength ?: 0.0, 0.001)
        assertEquals(3.2, restored.devisItems[0].dimensionWidth ?: 0.0, 0.001)
        assertEquals(14.4, restored.invoiceItems[0].quantity, 0.001)
        assertEquals(10000.0, restored.payments[0].amount, 0.001)
        assertEquals("Pose Placo", restored.tasks[0].title)
    }

    @Test
    fun passwordHasher_hashesVerifiesAndGeneratesRecoveryKey() {
        val hash1 = PasswordHasher.hashSecret("MyArtisanPass99")
        val hash2 = PasswordHasher.hashSecret("MyArtisanPass99")
        assertNotEquals(hash1, hash2) // Random salt produces distinct hashes
        assertTrue(PasswordHasher.verifySecret("MyArtisanPass99", hash1))
        assertFalse(PasswordHasher.verifySecret("WrongPass", hash1))

        val answerHash = PasswordHasher.hashSecret("Alger", normalizeCase = true)
        assertTrue(PasswordHasher.verifySecret("  alger  ", answerHash, normalizeCase = true))
        assertFalse(PasswordHasher.verifySecret("Oran", answerHash, normalizeCase = true))

        val key = PasswordHasher.generateRecoveryKey()
        assertTrue(key.matches(Regex("KHD-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}")))
    }

    @Test
    fun productType_defaultUnitsMatchMeasurementTypes() {
        assertEquals("m²", ProductType.defaultUnit(ProductType.AREA))
        assertEquals("m", ProductType.defaultUnit(ProductType.LENGTH))
        assertEquals("L", ProductType.defaultUnit(ProductType.VOLUME))
        assertEquals("kg", ProductType.defaultUnit(ProductType.WEIGHT))
        assertEquals("forfait", ProductType.defaultUnit(ProductType.PACKAGE))
        assertEquals("pcs", ProductType.defaultUnit(ProductType.UNIT))
    }
}
