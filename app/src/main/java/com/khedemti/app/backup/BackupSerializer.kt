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
import org.json.JSONArray
import org.json.JSONObject

data class KhedemtiBackupPayload(
    val formatVersion: Int = 2,
    val exportedAt: Long = System.currentTimeMillis(),
    val company: CompanyProfileEntity,
    val vendors: List<VendorEntity>,
    val customers: List<CustomerEntity>,
    val products: List<ProductEntity>,
    val purchases: List<ProductPurchaseEntity>,
    val devis: List<DevisEntity>,
    val devisItems: List<DevisItemEntity>,
    val invoices: List<InvoiceEntity>,
    val invoiceItems: List<InvoiceItemEntity>,
    val payments: List<PaymentEntity>,
    val tasks: List<WorkTaskEntity>
)

object BackupSerializer {

    fun toJson(payload: KhedemtiBackupPayload): String {
        val root = JSONObject()
        root.put("app", "Khedemti")
        root.put("formatVersion", payload.formatVersion)
        root.put("exportedAt", payload.exportedAt)

        root.put("company", JSONObject().apply {
            val c = payload.company
            put("id", 1)
            put("companyName", c.companyName)
            put("ownerName", c.ownerName)
            put("tradeType", c.tradeType)
            put("phone", c.phone)
            put("email", c.email)
            put("address", c.address)
            put("city", c.city)
            put("taxId", c.taxId)
            put("currencySymbol", c.currencySymbol)
            put("defaultTaxRate", c.defaultTaxRate)
            put("defaultHourlyLaborRate", c.defaultHourlyLaborRate)
            put("languageCode", c.languageCode)
            put("devisNotes", c.devisNotes)
            put("invoiceNotes", c.invoiceNotes)
        })

        root.put("vendors", JSONArray().apply {
            payload.vendors.forEach { v ->
                put(JSONObject().apply {
                    put("id", v.id)
                    put("name", v.name)
                    put("companyName", v.companyName)
                    put("category", v.category)
                    put("phone", v.phone)
                    put("email", v.email)
                    put("address", v.address)
                    put("notes", v.notes)
                    put("createdAt", v.createdAt)
                })
            }
        })

        root.put("customers", JSONArray().apply {
            payload.customers.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("phone", c.phone)
                    put("email", c.email)
                    put("address", c.address)
                    put("city", c.city)
                    put("notes", c.notes)
                    put("createdAt", c.createdAt)
                })
            }
        })

        root.put("products", JSONArray().apply {
            payload.products.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("sku", p.sku)
                    put("category", p.category)
                    put("productType", p.productType)
                    put("unit", p.unit)
                    put("vendorId", p.vendorId ?: JSONObject.NULL)
                    put("purchasePrice", p.purchasePrice)
                    put("sellingPrice", p.sellingPrice)
                    put("stockQuantity", p.stockQuantity)
                    put("notes", p.notes)
                    put("updatedAt", p.updatedAt)
                })
            }
        })

        root.put("purchases", JSONArray().apply {
            payload.purchases.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("productId", p.productId ?: JSONObject.NULL)
                    put("vendorId", p.vendorId ?: JSONObject.NULL)
                    put("jobRef", p.jobRef)
                    put("itemName", p.itemName)
                    put("category", p.category)
                    put("productType", p.productType)
                    put("unit", p.unit)
                    put("quantity", p.quantity)
                    put("unitCost", p.unitCost)
                    put("totalCost", p.totalCost)
                    put("purchaseDate", p.purchaseDate)
                    put("notes", p.notes)
                })
            }
        })

        root.put("devis", JSONArray().apply {
            payload.devis.forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id)
                    put("devisNumber", d.devisNumber)
                    put("customerId", d.customerId ?: JSONObject.NULL)
                    put("customerNameSnapshot", d.customerNameSnapshot)
                    put("title", d.title)
                    put("description", d.description)
                    put("createdAt", d.createdAt)
                    put("validUntil", d.validUntil)
                    put("status", d.status)
                    put("materialsCost", d.materialsCost)
                    put("materialsTotal", d.materialsTotal)
                    put("laborHours", d.laborHours)
                    put("laborRate", d.laborRate)
                    put("laborTotal", d.laborTotal)
                    put("extraExpenses", d.extraExpenses)
                    put("discount", d.discount)
                    put("taxRate", d.taxRate)
                    put("subtotal", d.subtotal)
                    put("taxAmount", d.taxAmount)
                    put("grandTotal", d.grandTotal)
                    put("estimatedProfit", d.estimatedProfit)
                    put("notes", d.notes)
                })
            }
        })

        root.put("devisItems", JSONArray().apply {
            payload.devisItems.forEach { it ->
                put(JSONObject().apply {
                    put("id", it.id)
                    put("devisId", it.devisId)
                    put("productId", it.productId ?: JSONObject.NULL)
                    put("itemType", it.itemType)
                    put("productType", it.productType)
                    put("description", it.description)
                    put("unit", it.unit)
                    put("dimensionLength", it.dimensionLength ?: JSONObject.NULL)
                    put("dimensionWidth", it.dimensionWidth ?: JSONObject.NULL)
                    put("quantity", it.quantity)
                    put("costUnitPrice", it.costUnitPrice)
                    put("unitPrice", it.unitPrice)
                    put("lineCost", it.lineCost)
                    put("lineTotal", it.lineTotal)
                })
            }
        })

        root.put("invoices", JSONArray().apply {
            payload.invoices.forEach { inv ->
                put(JSONObject().apply {
                    put("id", inv.id)
                    put("invoiceNumber", inv.invoiceNumber)
                    put("devisId", inv.devisId ?: JSONObject.NULL)
                    put("customerId", inv.customerId ?: JSONObject.NULL)
                    put("customerNameSnapshot", inv.customerNameSnapshot)
                    put("title", inv.title)
                    put("issueDate", inv.issueDate)
                    put("dueDate", inv.dueDate)
                    put("materialsCost", inv.materialsCost)
                    put("materialsTotal", inv.materialsTotal)
                    put("laborTotal", inv.laborTotal)
                    put("extraExpenses", inv.extraExpenses)
                    put("discount", inv.discount)
                    put("taxRate", inv.taxRate)
                    put("subtotal", inv.subtotal)
                    put("taxAmount", inv.taxAmount)
                    put("grandTotal", inv.grandTotal)
                    put("paidAmount", inv.paidAmount)
                    put("status", inv.status)
                    put("notes", inv.notes)
                })
            }
        })

        root.put("invoiceItems", JSONArray().apply {
            payload.invoiceItems.forEach { it ->
                put(JSONObject().apply {
                    put("id", it.id)
                    put("invoiceId", it.invoiceId)
                    put("productId", it.productId ?: JSONObject.NULL)
                    put("itemType", it.itemType)
                    put("productType", it.productType)
                    put("description", it.description)
                    put("unit", it.unit)
                    put("dimensionLength", it.dimensionLength ?: JSONObject.NULL)
                    put("dimensionWidth", it.dimensionWidth ?: JSONObject.NULL)
                    put("quantity", it.quantity)
                    put("costUnitPrice", it.costUnitPrice)
                    put("unitPrice", it.unitPrice)
                    put("lineCost", it.lineCost)
                    put("lineTotal", it.lineTotal)
                })
            }
        })

        root.put("payments", JSONArray().apply {
            payload.payments.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("invoiceId", p.invoiceId)
                    put("amount", p.amount)
                    put("paymentDate", p.paymentDate)
                    put("method", p.method)
                    put("reference", p.reference)
                    put("notes", p.notes)
                })
            }
        })

        root.put("tasks", JSONArray().apply {
            payload.tasks.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("description", t.description)
                    put("customerId", t.customerId ?: JSONObject.NULL)
                    put("customerNameSnapshot", t.customerNameSnapshot)
                    put("devisId", t.devisId ?: JSONObject.NULL)
                    put("invoiceId", t.invoiceId ?: JSONObject.NULL)
                    put("scheduledEpochDay", t.scheduledEpochDay)
                    put("startHour", t.startHour)
                    put("durationHours", t.durationHours)
                    put("location", t.location)
                    put("priority", t.priority)
                    put("status", t.status)
                    put("colorTag", t.colorTag)
                })
            }
        })

        return root.toString(2)
    }

    fun fromJson(json: String): KhedemtiBackupPayload {
        val root = JSONObject(json)
        require(root.optString("app") == "Khedemti") { "Invalid Khedemti backup file" }

        val cObj = root.optJSONObject("company") ?: JSONObject()
        val company = CompanyProfileEntity(
            id = 1,
            companyName = cObj.optString("companyName", "Khedemti Services"),
            ownerName = cObj.optString("ownerName", ""),
            tradeType = cObj.optString("tradeType", ""),
            phone = cObj.optString("phone", ""),
            email = cObj.optString("email", ""),
            address = cObj.optString("address", ""),
            city = cObj.optString("city", ""),
            taxId = cObj.optString("taxId", ""),
            currencySymbol = cObj.optString("currencySymbol", "DA"),
            defaultTaxRate = cObj.optDouble("defaultTaxRate", 0.0),
            defaultHourlyLaborRate = cObj.optDouble("defaultHourlyLaborRate", 1500.0),
            languageCode = cObj.optString("languageCode", "fr"),
            devisNotes = cObj.optString("devisNotes", ""),
            invoiceNotes = cObj.optString("invoiceNotes", "")
        )

        val vendors = root.optJSONArray("vendors").mapObjects { o ->
            VendorEntity(
                id = o.getLong("id"),
                name = o.getString("name"),
                companyName = o.optString("companyName", ""),
                category = o.optString("category", ""),
                phone = o.optString("phone", ""),
                email = o.optString("email", ""),
                address = o.optString("address", ""),
                notes = o.optString("notes", ""),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }

        val customers = root.optJSONArray("customers").mapObjects { o ->
            CustomerEntity(
                id = o.getLong("id"),
                name = o.getString("name"),
                phone = o.optString("phone", ""),
                email = o.optString("email", ""),
                address = o.optString("address", ""),
                city = o.optString("city", ""),
                notes = o.optString("notes", ""),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }

        val products = root.optJSONArray("products").mapObjects { o ->
            ProductEntity(
                id = o.getLong("id"),
                name = o.getString("name"),
                sku = o.optString("sku", ""),
                category = o.optString("category", "Matériaux"),
                productType = o.optString("productType", ProductType.UNIT),
                unit = o.optString("unit", "pcs"),
                vendorId = o.optNullableLong("vendorId"),
                purchasePrice = o.optDouble("purchasePrice", 0.0),
                sellingPrice = o.optDouble("sellingPrice", 0.0),
                stockQuantity = o.optDouble("stockQuantity", 0.0),
                notes = o.optString("notes", ""),
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
            )
        }

        val purchases = root.optJSONArray("purchases").mapObjects { o ->
            ProductPurchaseEntity(
                id = o.getLong("id"),
                productId = o.optNullableLong("productId"),
                vendorId = o.optNullableLong("vendorId"),
                jobRef = o.optString("jobRef", ""),
                itemName = o.getString("itemName"),
                category = o.optString("category", "Matériaux"),
                productType = o.optString("productType", ProductType.UNIT),
                unit = o.optString("unit", "pcs"),
                quantity = o.optDouble("quantity", 1.0),
                unitCost = o.optDouble("unitCost", 0.0),
                totalCost = o.optDouble("totalCost", 0.0),
                purchaseDate = o.optLong("purchaseDate", System.currentTimeMillis()),
                notes = o.optString("notes", "")
            )
        }

        val devis = root.optJSONArray("devis").mapObjects { o ->
            DevisEntity(
                id = o.getLong("id"),
                devisNumber = o.getString("devisNumber"),
                customerId = o.optNullableLong("customerId"),
                customerNameSnapshot = o.optString("customerNameSnapshot", ""),
                title = o.getString("title"),
                description = o.optString("description", ""),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                validUntil = o.optLong("validUntil", System.currentTimeMillis()),
                status = o.optString("status", "DRAFT"),
                materialsCost = o.optDouble("materialsCost", 0.0),
                materialsTotal = o.optDouble("materialsTotal", 0.0),
                laborHours = o.optDouble("laborHours", 0.0),
                laborRate = o.optDouble("laborRate", 1500.0),
                laborTotal = o.optDouble("laborTotal", 0.0),
                extraExpenses = o.optDouble("extraExpenses", 0.0),
                discount = o.optDouble("discount", 0.0),
                taxRate = o.optDouble("taxRate", 0.0),
                subtotal = o.optDouble("subtotal", 0.0),
                taxAmount = o.optDouble("taxAmount", 0.0),
                grandTotal = o.optDouble("grandTotal", 0.0),
                estimatedProfit = o.optDouble("estimatedProfit", 0.0),
                notes = o.optString("notes", "")
            )
        }

        val devisItems = root.optJSONArray("devisItems").mapObjects { o ->
            DevisItemEntity(
                id = o.getLong("id"),
                devisId = o.getLong("devisId"),
                productId = o.optNullableLong("productId"),
                itemType = o.optString("itemType", "MATERIAL"),
                productType = o.optString("productType", ProductType.UNIT),
                description = o.getString("description"),
                unit = o.optString("unit", "pcs"),
                dimensionLength = o.optNullableDouble("dimensionLength"),
                dimensionWidth = o.optNullableDouble("dimensionWidth"),
                quantity = o.optDouble("quantity", 1.0),
                costUnitPrice = o.optDouble("costUnitPrice", 0.0),
                unitPrice = o.optDouble("unitPrice", 0.0),
                lineCost = o.optDouble("lineCost", 0.0),
                lineTotal = o.optDouble("lineTotal", 0.0)
            )
        }

        val invoices = root.optJSONArray("invoices").mapObjects { o ->
            InvoiceEntity(
                id = o.getLong("id"),
                invoiceNumber = o.getString("invoiceNumber"),
                devisId = o.optNullableLong("devisId"),
                customerId = o.optNullableLong("customerId"),
                customerNameSnapshot = o.optString("customerNameSnapshot", ""),
                title = o.getString("title"),
                issueDate = o.optLong("issueDate", System.currentTimeMillis()),
                dueDate = o.optLong("dueDate", System.currentTimeMillis()),
                materialsCost = o.optDouble("materialsCost", 0.0),
                materialsTotal = o.optDouble("materialsTotal", 0.0),
                laborTotal = o.optDouble("laborTotal", 0.0),
                extraExpenses = o.optDouble("extraExpenses", 0.0),
                discount = o.optDouble("discount", 0.0),
                taxRate = o.optDouble("taxRate", 0.0),
                subtotal = o.optDouble("subtotal", 0.0),
                taxAmount = o.optDouble("taxAmount", 0.0),
                grandTotal = o.optDouble("grandTotal", 0.0),
                paidAmount = o.optDouble("paidAmount", 0.0),
                status = o.optString("status", "UNPAID"),
                notes = o.optString("notes", "")
            )
        }

        val invoiceItems = root.optJSONArray("invoiceItems").mapObjects { o ->
            InvoiceItemEntity(
                id = o.getLong("id"),
                invoiceId = o.getLong("invoiceId"),
                productId = o.optNullableLong("productId"),
                itemType = o.optString("itemType", "MATERIAL"),
                productType = o.optString("productType", ProductType.UNIT),
                description = o.getString("description"),
                unit = o.optString("unit", "pcs"),
                dimensionLength = o.optNullableDouble("dimensionLength"),
                dimensionWidth = o.optNullableDouble("dimensionWidth"),
                quantity = o.optDouble("quantity", 1.0),
                costUnitPrice = o.optDouble("costUnitPrice", 0.0),
                unitPrice = o.optDouble("unitPrice", 0.0),
                lineCost = o.optDouble("lineCost", 0.0),
                lineTotal = o.optDouble("lineTotal", 0.0)
            )
        }

        val payments = root.optJSONArray("payments").mapObjects { o ->
            PaymentEntity(
                id = o.getLong("id"),
                invoiceId = o.getLong("invoiceId"),
                amount = o.getDouble("amount"),
                paymentDate = o.optLong("paymentDate", System.currentTimeMillis()),
                method = o.optString("method", "CASH"),
                reference = o.optString("reference", ""),
                notes = o.optString("notes", "")
            )
        }

        val tasks = root.optJSONArray("tasks").mapObjects { o ->
            WorkTaskEntity(
                id = o.getLong("id"),
                title = o.getString("title"),
                description = o.optString("description", ""),
                customerId = o.optNullableLong("customerId"),
                customerNameSnapshot = o.optString("customerNameSnapshot", ""),
                devisId = o.optNullableLong("devisId"),
                invoiceId = o.optNullableLong("invoiceId"),
                scheduledEpochDay = o.getLong("scheduledEpochDay"),
                startHour = o.optInt("startHour", 9),
                durationHours = o.optInt("durationHours", 2),
                location = o.optString("location", ""),
                priority = o.optString("priority", "MEDIUM"),
                status = o.optString("status", "PLANNED"),
                colorTag = o.optInt("colorTag", 0)
            )
        }

        return KhedemtiBackupPayload(
            formatVersion = root.optInt("formatVersion", 2),
            exportedAt = root.optLong("exportedAt", System.currentTimeMillis()),
            company = company,
            vendors = vendors,
            customers = customers,
            products = products,
            purchases = purchases,
            devis = devis,
            devisItems = devisItems,
            invoices = invoices,
            invoiceItems = invoiceItems,
            payments = payments,
            tasks = tasks
        )
    }

    private fun <T> JSONArray?.mapObjects(transform: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        val list = ArrayList<T>(length())
        for (i in 0 until length()) {
            list.add(transform(getJSONObject(i)))
        }
        return list
    }

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (!has(key) || isNull(key)) null else optLong(key)

    private fun JSONObject.optNullableDouble(key: String): Double? =
        if (!has(key) || isNull(key)) null else optDouble(key)
}
