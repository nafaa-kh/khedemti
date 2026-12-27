package com.khedemti.app.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val label: String, val isRtl: Boolean) {
    FR("fr", "Français", false),
    AR("ar", "العربية", true),
    EN("en", "English", false);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FR
    }
}

interface AppStrings {

    val appName: String
    val tagline: String
    // Bottom nav
    val navDashboard: String
    val navCalendar: String
    val navBilling: String
    val navCatalog: String
    val navReports: String
    // Common
    val save: String
    val cancel: String
    val delete: String
    val edit: String
    val add: String
    val close: String
    val search: String
    val all: String
    val none: String
    val notes: String
    val phone: String
    val email: String
    val address: String
    val city: String
    val category: String
    val name: String
    val title: String
    val description: String
    val status: String
    val date: String
    val quantity: String
    val unit: String
    val total: String
    val subtotal: String
    val discount: String
    val tax: String
    val profit: String
    val margin: String
    val cost: String
    val price: String
    val sharePdf: String
    val noDataYet: String
    val confirmDelete: String
    // Dashboard
    val todaySchedule: String
    val quickActions: String
    val newDevis: String
    val newInvoice: String
    val newTask: String
    val logPurchase: String
    val monthlyRevenue: String
    val totalCosts: String
    val netBenefit: String
    val pendingPayments: String
    val openDevis: String
    val noTasksToday: String
    val viewAll: String
    // Catalog: Products, Purchases, Customers, Vendors
    val tabProducts: String
    val tabPurchases: String
    val tabCustomers: String
    val tabVendors: String
    val addProduct: String
    val editProduct: String
    val productName: String
    val sku: String
    val purchasePrice: String
    val sellingPrice: String
    val stockQuantity: String
    val vendor: String
    val selectVendor: String
    val costCalculator: String
    val addPurchase: String
    val jobReference: String
    val unitCost: String
    val totalCost: String
    val updateStockOnBuy: String
    val addCustomer: String
    val editCustomer: String
    val customer: String
    val selectCustomer: String
    val addVendor: String
    val editVendor: String
    val companyName: String
    // Devis & Invoices & Payments
    val tabDevis: String
    val tabInvoices: String
    val tabPayments: String
    val devisBuilder: String
    val workTitle: String
    val lineItems: String
    val addProductLine: String
    val addCustomLine: String
    val laborHours: String
    val laborRate: String
    val laborTotal: String
    val extraExpenses: String
    val materialsCostInternal: String
    val materialsBillable: String
    val estimatedProfit: String
    val grandTotal: String
    val convertToInvoice: String
    val converted: String
    val validUntil: String
    val issueDate: String
    val dueDate: String
    val paidAmount: String
    val remainingBalance: String
    val recordPayment: String
    val paymentAmount: String
    val paymentMethod: String
    val paymentReference: String
    val paymentHistory: String
    val noPaymentsYet: String
    // Statuses
    val statusDraft: String
    val statusSent: String
    val statusAccepted: String
    val statusRejected: String
    val statusConverted: String
    val statusUnpaid: String
    val statusPartial: String
    val statusPaid: String
    val statusOverdue: String
    // Payment methods
    val methodCash: String
    val methodCcp: String
    val methodBank: String
    val methodCheck: String
    val methodCard: String
    val methodOther: String
    // Calendar & Tasks
    val weeklyPlanner: String
    val today: String
    val prevWeek: String
    val nextWeek: String
    val replan: String
    val replanTaskTitle: String
    val tomorrow: String
    val plusTwoDays: String
    val nextWeekSameDay: String
    val startHour: String
    val durationHours: String
    val location: String
    val priority: String
    val markDone: String
    val markInProgress: String
    val taskPlanned: String
    val taskInProgress: String
    val taskCompleted: String
    val taskPostponed: String
    val taskCancelled: String
    val priorityLow: String
    val priorityMedium: String
    val priorityHigh: String
    val priorityUrgent: String
    val dayNamesShort: List<String>
    val noTasksDay: String
    // Reports
    val reportsTitle: String
    val periodWeek: String
    val periodMonth: String
    val periodYear: String
    val periodAll: String
    val totalBilled: String
    val totalCollected: String
    val totalPending: String
    val realizedBenefit: String
    val projectedBenefit: String
    val costsBreakdown: String
    val workOverview: String
    val paymentStates: String
    val benefitsAnalysis: String
    val invoiceMaterialsCost: String
    val directPurchasesCost: String
    val jobProfitability: String
    val revenueVsCost: String
    // Settings / Company Profile
    val companySettings: String
    val ownerName: String
    val tradeType: String
    val taxId: String
    val currencySymbol: String
    val defaultTaxRate: String
    val defaultLaborRate: String
    val language: String
    val devisDefaultNotes: String
    val invoiceDefaultNotes: String
    val dataManagement: String
    val loadDemoData: String
    val clearAllData: String
    val savedSuccessfully: String
    val pdfExportError: String
    val pdfDevisHeader: String
    val pdfInvoiceHeader: String
    // Product measurement types & dimensions
    val productType: String
    val typeUnit: String
    val typeArea: String
    val typeLength: String
    val typeVolume: String
    val typeWeight: String
    val typePackage: String
    val lengthMeters: String
    val widthMeters: String
    val calculatedArea: String
    val calculatedLength: String
    val useDimensionsHelper: String
    // Backup, Google Drive & Scheduling
    val backupAndSecurity: String
    val tabBackup: String
    val tabSecurity: String
    val localBackupNow: String
    val saveToGoogleDrive: String
    val restoreFromFileOrDrive: String
    val backupSchedule: String
    val scheduleOff: String
    val scheduleDaily: String
    val scheduleWeekly: String
    val scheduleMonthly: String
    val autoSyncFolder: String
    val chooseSyncFolder: String
    val clearSyncFolder: String
    val noSyncFolderSelected: String
    val lastBackup: String
    val neverBackedUp: String
    val localBackupsHistory: String
    val noBackupsYet: String
    val restore: String
    val sendToDrive: String
    val backupSuccess: String
    val backupFailed: String
    val restoreSuccess: String
    val restoreFailed: String
    val confirmRestore: String
    // Login & Password Recovery
    val loginTitle: String
    val loginSubtitle: String
    val username: String
    val password: String
    val confirmPassword: String
    val currentPassword: String
    val newPassword: String
    val signIn: String
    val forgotPassword: String
    val lockApp: String
    val loginRequiredStatus: String
    val loginEnabled: String
    val loginDisabled: String
    val enableLoginProtection: String
    val disableLoginProtection: String
    val changePassword: String
    val securityQuestions: List<String>
    val securityQuestion1: String
    val securityQuestion2: String
    val securityAnswer: String
    val recoveryKeyTitle: String
    val recoveryKeyHint: String
    val recoveryKeyNotice: String
    val copyKey: String
    val copied: String
    val regenerateRecoveryKey: String
    val recoverViaQuestions: String
    val recoverViaKey: String
    val verifyAndContinue: String
    val resetPassword: String
    val invalidCredentials: String
    val lockedOutMessage: String
    val passwordsDoNotMatch: String
    val passwordTooShort: String
    val recoveryFailed: String
    val passwordUpdated: String
    // Dashboard work progress & active/next client
    val workProgress: String
    val currentClient: String
    val nextClient: String
    val noActiveClient: String
    val noUpcomingClient: String
    // Categories, BC (Purchase Orders), BL (Delivery Notes)
    val tabCategories: String
    val addCategory: String
    val editCategory: String
    val tabPurchaseOrders: String
    val newPurchaseOrder: String
    val editPurchaseOrder: String
    val poDraft: String
    val poSent: String
    val poReceived: String
    val poCancelled: String
    val tabDeliveryNotes: String
    val newDeliveryNote: String
    val editDeliveryNote: String
    val deliveryAddress: String
    val blPrepared: String
    val blDelivered: String
    val blSigned: String
    val blCancelled: String
    val createBlFromInvoice: String
    // Line editing
    val editProductLine: String
    val editCustomLine: String
    // Delete restrictions
    val deleteBlockedTitle: String
    val deleteBlockedCustomer: String
    val deleteBlockedVendor: String
    val deleteBlockedProduct: String
    val deleteBlockedCategory: String
    val deleteBlockedDevis: String
    val deleteBlockedInvoice: String
    // Invoice cost breakdown & amortization
    val invoiceCostAnalysis: String
    val linkedPurchases: String
    val allocatedAmortization: String
    val invoiceNetProfit: String
    val amortizationTitle: String
    val isAmortizableMaterial: String
    val usefulLifeMonths: String
    val salvageValue: String
    val monthlyAmortization: String
    val accumulatedAmortization: String
    val netBookValue: String
    val linkedInvoiceOptional: String
    val noLinkedInvoice: String
    // SQLite DB manager
    val sqliteDatabaseTitle: String
    val sqliteSchemaVersion: String
}

object StringsFr : AppStrings {

    override val appName = "Khedemti"
    override val tagline = "Gestion des chantiers & services"
    override val navDashboard = "Accueil"
    override val navCalendar = "Planning"
    override val navBilling = "Devis/Fac."
    override val navCatalog = "Répertoire"
    override val navReports = "Rapports"
    override val save = "Enregistrer"
    override val cancel = "Annuler"
    override val delete = "Supprimer"
    override val edit = "Modifier"
    override val add = "Ajouter"
    override val close = "Fermer"
    override val search = "Rechercher..."
    override val all = "Tous"
    override val none = "Aucun"
    override val notes = "Notes"
    override val phone = "Téléphone"
    override val email = "Email"
    override val address = "Adresse"
    override val city = "Ville"
    override val category = "Catégorie"
    override val name = "Nom"
    override val title = "Titre"
    override val description = "Description"
    override val status = "Statut"
    override val date = "Date"
    override val quantity = "Quantité"
    override val unit = "Unité"
    override val total = "Total"
    override val subtotal = "Sous-total HT"
    override val discount = "Remise"
    override val tax = "TVA (%)"
    override val profit = "Bénéfice"
    override val margin = "Marge"
    override val cost = "Coût"
    override val price = "Prix"
    override val sharePdf = "Partager PDF"
    override val noDataYet = "Aucune donnée pour le moment"
    override val confirmDelete = "Confirmer la suppression ?"
    override val todaySchedule = "Chantiers du jour"
    override val quickActions = "Actions rapides"
    override val newDevis = "Nouveau Devis"
    override val newInvoice = "Nouvelle Facture"
    override val newTask = "Nouvelle Tâche"
    override val logPurchase = "Achat Matériel"
    override val monthlyRevenue = "Encaissé"
    override val totalCosts = "Coûts totaux"
    override val netBenefit = "Bénéfice net"
    override val pendingPayments = "Reste à encaisser"
    override val openDevis = "Devis en cours"
    override val noTasksToday = "Aucune tâche planifiée aujourd'hui"
    override val viewAll = "Voir tout"
    override val tabProducts = "Produits"
    override val tabPurchases = "Achats"
    override val tabCustomers = "Clients"
    override val tabVendors = "Fournisseurs"
    override val addProduct = "Nouveau produit"
    override val editProduct = "Modifier produit"
    override val productName = "Nom du produit / matériel"
    override val sku = "Référence"
    override val purchasePrice = "Prix d'achat (Coût)"
    override val sellingPrice = "Prix client (Vente)"
    override val stockQuantity = "Quantité en stock"
    override val vendor = "Fournisseur"
    override val selectVendor = "Choisir un fournisseur"
    override val costCalculator = "Calcul de coûts"
    override val addPurchase = "Enregistrer un achat"
    override val jobReference = "Réf. chantier / facture"
    override val unitCost = "Coût unitaire"
    override val totalCost = "Coût total"
    override val updateStockOnBuy = "Ajouter au stock produit"
    override val addCustomer = "Nouveau client"
    override val editCustomer = "Modifier client"
    override val customer = "Client"
    override val selectCustomer = "Choisir un client"
    override val addVendor = "Nouveau fournisseur"
    override val editVendor = "Modifier fournisseur"
    override val companyName = "Nom de l'entreprise"
    override val tabDevis = "Devis"
    override val tabInvoices = "Factures"
    override val tabPayments = "Paiements"
    override val devisBuilder = "Création de Devis"
    override val workTitle = "Intitulé des travaux"
    override val lineItems = "Produits & Prestations"
    override val addProductLine = "Depuis Produits"
    override val addCustomLine = "Ligne libre"
    override val laborHours = "Heures main d'œuvre"
    override val laborRate = "Tarif horaire"
    override val laborTotal = "Main d'œuvre"
    override val extraExpenses = "Frais divers (Transport...)"
    override val materialsCostInternal = "Coût matériel (interne)"
    override val materialsBillable = "Matériel facturé"
    override val estimatedProfit = "Bénéfice estimé"
    override val grandTotal = "Total TTC"
    override val convertToInvoice = "Convertir en Facture"
    override val converted = "Converti"
    override val validUntil = "Valable jusqu'au"
    override val issueDate = "Date d'émission"
    override val dueDate = "Échéance"
    override val paidAmount = "Montant payé"
    override val remainingBalance = "Reste à payer"
    override val recordPayment = "Enregistrer paiement"
    override val paymentAmount = "Montant reçu"
    override val paymentMethod = "Mode de paiement"
    override val paymentReference = "Référence (CCP, Chèque...)"
    override val paymentHistory = "Historique des paiements"
    override val noPaymentsYet = "Aucun paiement enregistré"
    override val statusDraft = "Brouillon"
    override val statusSent = "Envoyé"
    override val statusAccepted = "Accepté"
    override val statusRejected = "Refusé"
    override val statusConverted = "Facturé"
    override val statusUnpaid = "Impayée"
    override val statusPartial = "Partielle"
    override val statusPaid = "Payée"
    override val statusOverdue = "En retard"
    override val methodCash = "Espèces"
    override val methodCcp = "CCP / BaridiMob"
    override val methodBank = "Virement bancaire"
    override val methodCheck = "Chèque"
    override val methodCard = "Carte CIB/Edahabia"
    override val methodOther = "Autre"
    override val weeklyPlanner = "Planning Hebdomadaire"
    override val today = "Aujourd'hui"
    override val prevWeek = "Sem. préc."
    override val nextWeek = "Sem. suiv."
    override val replan = "Replanifier"
    override val replanTaskTitle = "Replanifier la tâche"
    override val tomorrow = "Demain (+1j)"
    override val plusTwoDays = "Dans 2 jours (+2j)"
    override val nextWeekSameDay = "Semaine prochaine (+7j)"
    override val startHour = "Heure de début"
    override val durationHours = "Durée (heures)"
    override val location = "Lieu du chantier"
    override val priority = "Priorité"
    override val markDone = "Terminer"
    override val markInProgress = "Démarrer"
    override val taskPlanned = "Planifié"
    override val taskInProgress = "En cours"
    override val taskCompleted = "Terminé"
    override val taskPostponed = "Reporté"
    override val taskCancelled = "Annulé"
    override val priorityLow = "Basse"
    override val priorityMedium = "Normale"
    override val priorityHigh = "Haute"
    override val priorityUrgent = "Urgente"
    override val dayNamesShort = listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")
    override val noTasksDay = "Aucun chantier prévu ce jour"
    override val reportsTitle = "Rapports & Bénéfices"
    override val periodWeek = "Semaine"
    override val periodMonth = "Mois"
    override val periodYear = "Année"
    override val periodAll = "Tout"
    override val totalBilled = "Total Facturé"
    override val totalCollected = "Total Encaissé"
    override val totalPending = "Impayés / Solde"
    override val realizedBenefit = "Bénéfice Encaissé"
    override val projectedBenefit = "Bénéfice Projeté"
    override val costsBreakdown = "Détail des Coûts"
    override val workOverview = "État des Travaux"
    override val paymentStates = "États des Paiements"
    override val benefitsAnalysis = "Analyse des Bénéfices"
    override val invoiceMaterialsCost = "Coût matériel (factures)"
    override val directPurchasesCost = "Achats enregistrés"
    override val jobProfitability = "Rentabilité par chantier"
    override val revenueVsCost = "Revenus vs Coûts vs Bénéfices"
    override val companySettings = "Entreprise & Paramètres"
    override val ownerName = "Nom du gérant / artisan"
    override val tradeType = "Métier (Plombier, Peintre...)"
    override val taxId = "NIF / RC / NIS"
    override val currencySymbol = "Devise (DA, DZD, €...)"
    override val defaultTaxRate = "TVA par défaut (%)"
    override val defaultLaborRate = "Tarif horaire par défaut"
    override val language = "Langue de l'application"
    override val devisDefaultNotes = "Mentions par défaut (Devis)"
    override val invoiceDefaultNotes = "Mentions par défaut (Facture)"
    override val dataManagement = "Gestion des données"
    override val loadDemoData = "Charger données démo"
    override val clearAllData = "Effacer toutes les données"
    override val savedSuccessfully = "Enregistré avec succès"
    override val pdfExportError = "Erreur lors de la génération du PDF"
    override val pdfDevisHeader = "DEVIS ESTIMATIF"
    override val pdfInvoiceHeader = "FACTURE"
    override val productType = "Type de produit / mesure"
    override val typeUnit = "Pièce / Unité (pcs)"
    override val typeArea = "Surface / Aire (m² — Placo, Peinture...)"
    override val typeLength = "Longueur (m — Plomberie, Tuyau...)"
    override val typeVolume = "Volume (L / m³)"
    override val typeWeight = "Poids (kg / sac)"
    override val typePackage = "Forfait / Ensemble"
    override val lengthMeters = "Longueur (m)"
    override val widthMeters = "Largeur / Hauteur (m)"
    override val calculatedArea = "Surface calculée"
    override val calculatedLength = "Longueur totale"
    override val useDimensionsHelper = "Calculer par dimensions (L × l)"
    override val backupAndSecurity = "Sauvegarde & Sécurité"
    override val tabBackup = "Sauvegarde & Drive"
    override val tabSecurity = "Connexion & Sécurité"
    override val localBackupNow = "Sauvegarde locale"
    override val saveToGoogleDrive = "Enregistrer sur Google Drive / Fichier"
    override val restoreFromFileOrDrive = "Restaurer depuis Drive / Fichier"
    override val backupSchedule = "Planification automatique"
    override val scheduleOff = "Manuel"
    override val scheduleDaily = "Quotidien"
    override val scheduleWeekly = "Hebdomadaire"
    override val scheduleMonthly = "Mensuel"
    override val autoSyncFolder = "Dossier de synchronisation (Drive / Local)"
    override val chooseSyncFolder = "Choisir dossier"
    override val clearSyncFolder = "Retirer"
    override val noSyncFolderSelected = "Aucun dossier externe lié (sauvegarde locale uniquement)"
    override val lastBackup = "Dernière sauvegarde"
    override val neverBackedUp = "Jamais sauvegardé"
    override val localBackupsHistory = "Sauvegardes locales"
    override val noBackupsYet = "Aucune sauvegarde locale enregistrée"
    override val restore = "Restaurer"
    override val sendToDrive = "Envoyer vers Drive"
    override val backupSuccess = "Sauvegarde effectuée avec succès"
    override val backupFailed = "Échec de la sauvegarde"
    override val restoreSuccess = "Données restaurées avec succès"
    override val restoreFailed = "Fichier de sauvegarde invalide"
    override val confirmRestore = "Remplacer toutes les données actuelles par cette sauvegarde ?"
    override val loginTitle = "Connexion Khedemti"
    override val loginSubtitle = "Accès sécurisé à vos chantiers et finances"
    override val username = "Nom d'utilisateur"
    override val password = "Mot de passe"
    override val confirmPassword = "Confirmer le mot de passe"
    override val currentPassword = "Mot de passe actuel"
    override val newPassword = "Nouveau mot de passe"
    override val signIn = "Se connecter"
    override val forgotPassword = "Mot de passe oublié ?"
    override val lockApp = "Verrouiller"
    override val loginRequiredStatus = "Protection par connexion"
    override val loginEnabled = "Activée"
    override val loginDisabled = "Désactivée (accès libre)"
    override val enableLoginProtection = "Activer la connexion sécurisée"
    override val disableLoginProtection = "Désactiver la connexion"
    override val changePassword = "Changer le mot de passe"
    override val securityQuestions = listOf(
        "Quelle est votre ville de naissance ?",
        "Quel est le prénom de votre mère ?",
        "Quel était le nom de votre première école ?",
        "Quel est votre métier ou outil préféré ?",
        "Quelle est votre année de naissance ?"
    )
    override val securityQuestion1 = "Question de sécurité 1"
    override val securityQuestion2 = "Question de sécurité 2"
    override val securityAnswer = "Votre réponse"
    override val recoveryKeyTitle = "Clé de récupération"
    override val recoveryKeyHint = "Ex: KHD-XXXX-XXXX-XXXX"
    override val recoveryKeyNotice = "Conservez précieusement cette clé ! Elle permet de réinitialiser votre mot de passe si vous l'oubliez."
    override val copyKey = "Copier la clé"
    override val copied = "Copié"
    override val regenerateRecoveryKey = "Générer une nouvelle clé"
    override val recoverViaQuestions = "Questions de sécurité"
    override val recoverViaKey = "Clé de récupération"
    override val verifyAndContinue = "Vérifier"
    override val resetPassword = "Réinitialiser le mot de passe"
    override val invalidCredentials = "Identifiant ou mot de passe incorrect"
    override val lockedOutMessage = "Trop de tentatives. Réessayez dans"
    override val passwordsDoNotMatch = "Les mots de passe ne correspondent pas"
    override val passwordTooShort = "Le mot de passe doit contenir au moins 4 caractères"
    override val recoveryFailed = "Réponses ou clé de récupération incorrectes"
    override val passwordUpdated = "Mot de passe mis à jour avec succès"
    override val workProgress = "Avancement des travaux"
    override val currentClient = "Client en cours"
    override val nextClient = "Prochain client"
    override val noActiveClient = "Aucun en cours"
    override val noUpcomingClient = "Aucun planifié"
    override val tabCategories = "Catégories"
    override val addCategory = "Nouvelle catégorie"
    override val editCategory = "Modifier catégorie"
    override val tabPurchaseOrders = "Bons Cmd (BC)"
    override val newPurchaseOrder = "Nouveau bon de commande"
    override val editPurchaseOrder = "Modifier bon de commande"
    override val poDraft = "Brouillon"
    override val poSent = "Envoyé"
    override val poReceived = "Reçu"
    override val poCancelled = "Annulé"
    override val tabDeliveryNotes = "Bons Livr. (BL)"
    override val newDeliveryNote = "Nouveau bon de livraison"
    override val editDeliveryNote = "Modifier bon de livraison"
    override val deliveryAddress = "Adresse de livraison"
    override val blPrepared = "Préparé"
    override val blDelivered = "Livré"
    override val blSigned = "Signé"
    override val blCancelled = "Annulé"
    override val createBlFromInvoice = "Créer BL"
    override val editProductLine = "Modifier ligne article"
    override val editCustomLine = "Modifier ligne libre"
    override val deleteBlockedTitle = "Suppression impossible"
    override val deleteBlockedCustomer = "Ce client ne peut pas être supprimé car il est utilisé dans des factures, devis, BL ou tâches."
    override val deleteBlockedVendor = "Ce fournisseur ne peut pas être supprimé car il est lié à des articles, achats ou bons de commande."
    override val deleteBlockedProduct = "Cet article ne peut pas être supprimé car il est déjà utilisé dans une facture, un devis, un BL ou un achat."
    override val deleteBlockedCategory = "Cette catégorie ne peut pas être supprimée car elle est utilisée par des articles."
    override val deleteBlockedDevis = "Ce devis ne peut pas être supprimé car il est déjà lié à une facture, un BL ou une tâche."
    override val deleteBlockedInvoice = "Cette facture ne peut pas être supprimée car elle possède des paiements, BL ou achats associés."
    override val invoiceCostAnalysis = "Calcul des coûts (Facture)"
    override val linkedPurchases = "Achats liés à la facture"
    override val allocatedAmortization = "Amortissement imputé"
    override val invoiceNetProfit = "Marge nette facture"
    override val amortizationTitle = "Amortissement des matériaux"
    override val isAmortizableMaterial = "Matériel / outillage amortissable"
    override val usefulLifeMonths = "Durée d'amortissement (mois)"
    override val salvageValue = "Valeur résiduelle"
    override val monthlyAmortization = "Amortissement / mois"
    override val accumulatedAmortization = "Amortissement cumulé"
    override val netBookValue = "Valeur nette (VNC)"
    override val linkedInvoiceOptional = "Facture client liée (optionnel)"
    override val noLinkedInvoice = "Aucune facture liée"
    override val sqliteDatabaseTitle = "Base de données SQLite"
    override val sqliteSchemaVersion = "Schéma SQLite v3"
}

object StringsAr : AppStrings {

    override val appName = "خدمتي"
    override val tagline = "إدارة الورشات والخدمات الحرفية"
    override val navDashboard = "الرئيسية"
    override val navCalendar = "التخطيط"
    override val navBilling = "العروض والفواتير"
    override val navCatalog = "الدليل"
    override val navReports = "التقارير"
    override val save = "حفظ"
    override val cancel = "إلغاء"
    override val delete = "حذف"
    override val edit = "تعديل"
    override val add = "إضافة"
    override val close = "إغلاق"
    override val search = "بحث..."
    override val all = "الكل"
    override val none = "لا يوجد"
    override val notes = "ملاحظات"
    override val phone = "الهاتف"
    override val email = "البريد الإلكتروني"
    override val address = "العنوان"
    override val city = "المدينة"
    override val category = "الفئة"
    override val name = "الاسم"
    override val title = "العنوان"
    override val description = "الوصف"
    override val status = "الحالة"
    override val date = "التاريخ"
    override val quantity = "الكمية"
    override val unit = "الوحدة"
    override val total = "المجموع"
    override val subtotal = "المجموع الصافي"
    override val discount = "التخفيض"
    override val tax = "الضريبة (%)"
    override val profit = "الربح"
    override val margin = "الهامش"
    override val cost = "التكلفة"
    override val price = "السعر"
    override val sharePdf = "مشاركة PDF"
    override val noDataYet = "لا توجد بيانات حالياً"
    override val confirmDelete = "هل تريد تأكيد الحذف؟"
    override val todaySchedule = "أعمال اليوم"
    override val quickActions = "إجراءات سريعة"
    override val newDevis = "عرض سعر جديد"
    override val newInvoice = "فاتورة جديدة"
    override val newTask = "مهمة جديدة"
    override val logPurchase = "تسجيل شراء"
    override val monthlyRevenue = "المحصّل"
    override val totalCosts = "إجمالي التكاليف"
    override val netBenefit = "صافي الربح"
    override val pendingPayments = "مستحقات متبقية"
    override val openDevis = "عروض جارية"
    override val noTasksToday = "لا توجد مهام مبرمجة اليوم"
    override val viewAll = "عرض الكل"
    override val tabProducts = "المنتجات"
    override val tabPurchases = "المشتريات"
    override val tabCustomers = "الزبائن"
    override val tabVendors = "الموردون"
    override val addProduct = "منتج جديد"
    override val editProduct = "تعديل منتج"
    override val productName = "اسم المنتج / المادة"
    override val sku = "المرجع"
    override val purchasePrice = "سعر الشراء (التكلفة)"
    override val sellingPrice = "سعر البيع للزبون"
    override val stockQuantity = "الكمية المتوفرة"
    override val vendor = "المورد"
    override val selectVendor = "اختر مورداً"
    override val costCalculator = "حساب التكاليف"
    override val addPurchase = "تسجيل عملية شراء"
    override val jobReference = "مرجع الورشة / الفاتورة"
    override val unitCost = "تكلفة الوحدة"
    override val totalCost = "التكلفة الإجمالية"
    override val updateStockOnBuy = "إضافة الكمية للمخزون"
    override val addCustomer = "زبون جديد"
    override val editCustomer = "تعديل زبون"
    override val customer = "الزبون"
    override val selectCustomer = "اختر زبوناً"
    override val addVendor = "مورد جديد"
    override val editVendor = "تعديل مورد"
    override val companyName = "اسم المؤسسة"
    override val tabDevis = "عروض الأسعار"
    override val tabInvoices = "الفواتير"
    override val tabPayments = "المدفوعات"
    override val devisBuilder = "إنشاء عرض سعر"
    override val workTitle = "عنوان الأشغال"
    override val lineItems = "المواد والخدمات"
    override val addProductLine = "من المنتجات"
    override val addCustomLine = "بند مخصص"
    override val laborHours = "ساعات اليد العاملة"
    override val laborRate = "سعر الساعة"
    override val laborTotal = "اليد العاملة"
    override val extraExpenses = "مصاريف إضافية (نقل...)"
    override val materialsCostInternal = "تكلفة المواد (داخلية)"
    override val materialsBillable = "سعر المواد للزبون"
    override val estimatedProfit = "الربح التقديري"
    override val grandTotal = "المجموع الإجمالي"
    override val convertToInvoice = "تحويل إلى فاتورة"
    override val converted = "محوّل"
    override val validUntil = "صالح إلى غاية"
    override val issueDate = "تاريخ الإصدار"
    override val dueDate = "تاريخ الاستحقاق"
    override val paidAmount = "المبلغ المدفوع"
    override val remainingBalance = "المبلغ المتبقي"
    override val recordPayment = "تسجيل دفعة"
    override val paymentAmount = "المبلغ المستلم"
    override val paymentMethod = "طريقة الدفع"
    override val paymentReference = "المرجع (بريدي موب، شيك...)"
    override val paymentHistory = "سجل المدفوعات"
    override val noPaymentsYet = "لا توجد دفعات مسجلة"
    override val statusDraft = "مسودة"
    override val statusSent = "مُرسل"
    override val statusAccepted = "مقبول"
    override val statusRejected = "مرفوض"
    override val statusConverted = "مفوتر"
    override val statusUnpaid = "غير مدفوعة"
    override val statusPartial = "مدفوعة جزئياً"
    override val statusPaid = "مدفوعة"
    override val statusOverdue = "متأخرة"
    override val methodCash = "نقداً"
    override val methodCcp = "بريدي موب / CCP"
    override val methodBank = "تحويل بنكي"
    override val methodCheck = "شيك"
    override val methodCard = "بطاقة الذهبية/CIB"
    override val methodOther = "أخرى"
    override val weeklyPlanner = "التخطيط الأسبوعي"
    override val today = "اليوم"
    override val prevWeek = "الأسبوع السابق"
    override val nextWeek = "الأسبوع القادم"
    override val replan = "إعادة جدولة"
    override val replanTaskTitle = "إعادة جدولة المهمة"
    override val tomorrow = "غداً (+1 يوم)"
    override val plusTwoDays = "بعد يومين (+2 يوم)"
    override val nextWeekSameDay = "الأسبوع القادم (+7 أيام)"
    override val startHour = "ساعة البداية"
    override val durationHours = "المدة (ساعات)"
    override val location = "مكان الورشة"
    override val priority = "الأولوية"
    override val markDone = "إتمام"
    override val markInProgress = "بدء العمل"
    override val taskPlanned = "مخطط"
    override val taskInProgress = "قيد التنفيذ"
    override val taskCompleted = "مكتمل"
    override val taskPostponed = "مؤجل"
    override val taskCancelled = "ملغى"
    override val priorityLow = "منخفضة"
    override val priorityMedium = "عادية"
    override val priorityHigh = "عالية"
    override val priorityUrgent = "عاجلة"
    override val dayNamesShort = listOf("إثن", "ثلا", "أرب", "خمي", "جمع", "سبت", "أحد")
    override val noTasksDay = "لا توجد أعمال مبرمجة في هذا اليوم"
    override val reportsTitle = "التقارير والأرباح"
    override val periodWeek = "أسبوع"
    override val periodMonth = "شهر"
    override val periodYear = "سنة"
    override val periodAll = "الكل"
    override val totalBilled = "إجمالي الفواتير"
    override val totalCollected = "إجمالي المحصّل"
    override val totalPending = "المستحقات المتبقية"
    override val realizedBenefit = "الربح المحصّل"
    override val projectedBenefit = "الربح المتوقع"
    override val costsBreakdown = "تفصيل التكاليف"
    override val workOverview = "حالة الأشغال"
    override val paymentStates = "حالات الدفع"
    override val benefitsAnalysis = "تحليل الأرباح"
    override val invoiceMaterialsCost = "تكلفة مواد الفواتير"
    override val directPurchasesCost = "المشتريات المسجلة"
    override val jobProfitability = "ربحية كل ورشة"
    override val revenueVsCost = "المداخيل مقابل التكاليف والأرباح"
    override val companySettings = "معلومات المؤسسة والإعدادات"
    override val ownerName = "اسم الحرفي / المسير"
    override val tradeType = "المهنة (سباك، دهان، ديكور...)"
    override val taxId = "الرقم الجبائي / السجل التجاري"
    override val currencySymbol = "العملة (دج، DA، €...)"
    override val defaultTaxRate = "نسبة الضريبة الافتراضية (%)"
    override val defaultLaborRate = "سعر الساعة الافتراضي"
    override val language = "لغة التطبيق"
    override val devisDefaultNotes = "ملاحظات افتراضية (عرض السعر)"
    override val invoiceDefaultNotes = "ملاحظات افتراضية (الفاتورة)"
    override val dataManagement = "إدارة البيانات"
    override val loadDemoData = "تحميل بيانات تجريبية"
    override val clearAllData = "مسح جميع البيانات"
    override val savedSuccessfully = "تم الحفظ بنجاح"
    override val pdfExportError = "حدث خطأ أثناء إنشاء ملف PDF"
    override val pdfDevisHeader = "عرض سعر / DEVIS"
    override val pdfInvoiceHeader = "فاتورة / FACTURE"
    override val productType = "نوع المنتج / القياس"
    override val typeUnit = "قطعة / وحدة (pcs)"
    override val typeArea = "مساحة (م² — بلاكو، دهان الجدران...)"
    override val typeLength = "طول (م — سباكة، أنابيب...)"
    override val typeVolume = "حجم (لتر / م³)"
    override val typeWeight = "وزن (كغ / كيس)"
    override val typePackage = "باقة / جزافي"
    override val lengthMeters = "الطول (م)"
    override val widthMeters = "العرض / الارتفاع (م)"
    override val calculatedArea = "المساحة المحسوبة"
    override val calculatedLength = "الطول الإجمالي"
    override val useDimensionsHelper = "الحساب بالأبعاد (الطول × العرض)"
    override val backupAndSecurity = "النسخ الاحتياطي والأمان"
    override val tabBackup = "النسخ الاحتياطي و Drive"
    override val tabSecurity = "الدخول والأمان"
    override val localBackupNow = "نسخة احتياطية محلية"
    override val saveToGoogleDrive = "حفظ في Google Drive / ملف"
    override val restoreFromFileOrDrive = "استعادة من Drive / ملف"
    override val backupSchedule = "جدولة النسخ التلقائي"
    override val scheduleOff = "يدوي"
    override val scheduleDaily = "يومي"
    override val scheduleWeekly = "أسبوعي"
    override val scheduleMonthly = "شهري"
    override val autoSyncFolder = "مجلد المزامنة التلقائية (Drive / محلي)"
    override val chooseSyncFolder = "اختيار مجلد"
    override val clearSyncFolder = "إزالة"
    override val noSyncFolderSelected = "لا يوجد مجلد خارجي مرتبط (نسخ محلي فقط)"
    override val lastBackup = "آخر نسخة احتياطية"
    override val neverBackedUp = "لم يتم النسخ بعد"
    override val localBackupsHistory = "النسخ الاحتياطية المحلية"
    override val noBackupsYet = "لا توجد نسخ احتياطية محلية بعد"
    override val restore = "استعادة"
    override val sendToDrive = "إرسال إلى Drive"
    override val backupSuccess = "تم حفظ النسخة الاحتياطية بنجاح"
    override val backupFailed = "فشل حفظ النسخة الاحتياطية"
    override val restoreSuccess = "تمت استعادة البيانات بنجاح"
    override val restoreFailed = "ملف النسخة الاحتياطية غير صالح"
    override val confirmRestore = "هل تريد استبدال جميع البيانات الحالية بهذه النسخة؟"
    override val loginTitle = "تسجيل الدخول — خدمتي"
    override val loginSubtitle = "دخول آمن لبيانات ورشاتك وماليتك"
    override val username = "اسم المستخدم"
    override val password = "كلمة المرور"
    override val confirmPassword = "تأكيد كلمة المرور"
    override val currentPassword = "كلمة المرور الحالية"
    override val newPassword = "كلمة المرور الجديدة"
    override val signIn = "دخول"
    override val forgotPassword = "نسيت كلمة المرور؟"
    override val lockApp = "قفل"
    override val loginRequiredStatus = "الحماية بتسجيل الدخول"
    override val loginEnabled = "مفعّلة"
    override val loginDisabled = "معطّلة (دخول مباشر)"
    override val enableLoginProtection = "تفعيل تسجيل الدخول الآمن"
    override val disableLoginProtection = "تعطيل تسجيل الدخول"
    override val changePassword = "تغيير كلمة المرور"
    override val securityQuestions = listOf(
        "ما هي مدينة ميلادك؟",
        "ما هو اسم والدتك الأول؟",
        "ما هو اسم أول مدرسة درست بها؟",
        "ما هي مهنتك أو أداتك المفضلة؟",
        "ما هي سنة ميلادك؟"
    )
    override val securityQuestion1 = "سؤال الأمان 1"
    override val securityQuestion2 = "سؤال الأمان 2"
    override val securityAnswer = "إجابتك"
    override val recoveryKeyTitle = "مفتاح الاسترداد"
    override val recoveryKeyHint = "مثال: KHD-XXXX-XXXX-XXXX"
    override val recoveryKeyNotice = "احتفظ بهذا المفتاح في مكان آمن! يتيح لك استعادة كلمة المرور في حال نسيانها."
    override val copyKey = "نسخ المفتاح"
    override val copied = "تم النسخ"
    override val regenerateRecoveryKey = "توليد مفتاح جديد"
    override val recoverViaQuestions = "أسئلة الأمان"
    override val recoverViaKey = "مفتاح الاسترداد"
    override val verifyAndContinue = "تحقق"
    override val resetPassword = "إعادة تعيين كلمة المرور"
    override val invalidCredentials = "اسم المستخدم أو كلمة المرور غير صحيحة"
    override val lockedOutMessage = "محاولات خاطئة كثيرة. أعد المحاولة بعد"
    override val passwordsDoNotMatch = "كلمتا المرور غير متطابقتين"
    override val passwordTooShort = "يجب أن تحتوي كلمة المرور على 4 أحرف على الأقل"
    override val recoveryFailed = "إجابات الأمان أو مفتاح الاسترداد غير صحيح"
    override val passwordUpdated = "تم تحديث كلمة المرور بنجاح"
    override val workProgress = "تقدم الأشغال"
    override val currentClient = "الزبون الحالي"
    override val nextClient = "الزبون القادم"
    override val noActiveClient = "لا يوجد حالياً"
    override val noUpcomingClient = "لا يوجد مبرمج"
    override val tabCategories = "الفئات"
    override val addCategory = "فئة جديدة"
    override val editCategory = "تعديل الفئة"
    override val tabPurchaseOrders = "أوامر الشراء (BC)"
    override val newPurchaseOrder = "أمر شراء جديد"
    override val editPurchaseOrder = "تعديل أمر الشراء"
    override val poDraft = "مسودة"
    override val poSent = "مرسل"
    override val poReceived = "مستلم"
    override val poCancelled = "ملغى"
    override val tabDeliveryNotes = "وصل التسليم (BL)"
    override val newDeliveryNote = "وصل تسليم جديد"
    override val editDeliveryNote = "تعديل وصل التسليم"
    override val deliveryAddress = "عنوان التسليم"
    override val blPrepared = "محضّر"
    override val blDelivered = "مسلّم"
    override val blSigned = "موقّع"
    override val blCancelled = "ملغى"
    override val createBlFromInvoice = "إنشاء BL"
    override val editProductLine = "تعديل سطر المادة"
    override val editCustomLine = "تعديل سطر حر"
    override val deleteBlockedTitle = "لا يمكن الحذف"
    override val deleteBlockedCustomer = "لا يمكن حذف هذا العميل لأنه مستخدم في فواتير أو عروض أو وصل تسليم أو مهام."
    override val deleteBlockedVendor = "لا يمكن حذف هذا المورد لأنه مرتبط بمواد أو مشتريات أو أوامر شراء."
    override val deleteBlockedProduct = "لا يمكن حذف هذه المادة لأنها مستخدمة في فاتورة أو عرض سعر أو وصل تسليم."
    override val deleteBlockedCategory = "لا يمكن حذف هذه الفئة لأنها مستخدمة في مواد."
    override val deleteBlockedDevis = "لا يمكن حذف عرض السعر لأنه مرتبط بفاتورة أو وصل تسليم أو مهمة."
    override val deleteBlockedInvoice = "لا يمكن حذف هذه الفاتورة لأنها تحتوي على مدفوعات أو وصل تسليم أو مشتريات مرتبطة."
    override val invoiceCostAnalysis = "حساب تكاليف الفاتورة"
    override val linkedPurchases = "المشتريات المرتبطة بالفاتورة"
    override val allocatedAmortization = "الاهتلاك المخصّص"
    override val invoiceNetProfit = "صافي ربح الفاتورة"
    override val amortizationTitle = "اهتلاك المواد والمعدات"
    override val isAmortizableMaterial = "معدات / مواد قابلة للاهتلاك"
    override val usefulLifeMonths = "مدة الاهتلاك (أشهر)"
    override val salvageValue = "القيمة المتبقية"
    override val monthlyAmortization = "الاهتلاك الشهري"
    override val accumulatedAmortization = "الاهتلاك المتراكم"
    override val netBookValue = "القيمة الصافية (VNC)"
    override val linkedInvoiceOptional = "فاتورة عميل مرتبطة (اختياري)"
    override val noLinkedInvoice = "بدون فاتورة مرتبطة"
    override val sqliteDatabaseTitle = "قاعدة بيانات SQLite"
    override val sqliteSchemaVersion = "مخطط SQLite v3"
}

object StringsEn : AppStrings {

    override val appName = "Khedemti"
    override val tagline = "Field service & artisan manager"
    override val navDashboard = "Home"
    override val navCalendar = "Planner"
    override val navBilling = "Quotes & Inv."
    override val navCatalog = "Directory"
    override val navReports = "Reports"
    override val save = "Save"
    override val cancel = "Cancel"
    override val delete = "Delete"
    override val edit = "Edit"
    override val add = "Add"
    override val close = "Close"
    override val search = "Search..."
    override val all = "All"
    override val none = "None"
    override val notes = "Notes"
    override val phone = "Phone"
    override val email = "Email"
    override val address = "Address"
    override val city = "City"
    override val category = "Category"
    override val name = "Name"
    override val title = "Title"
    override val description = "Description"
    override val status = "Status"
    override val date = "Date"
    override val quantity = "Quantity"
    override val unit = "Unit"
    override val total = "Total"
    override val subtotal = "Subtotal"
    override val discount = "Discount"
    override val tax = "Tax (%)"
    override val profit = "Profit"
    override val margin = "Margin"
    override val cost = "Cost"
    override val price = "Price"
    override val sharePdf = "Share PDF"
    override val noDataYet = "No items yet"
    override val confirmDelete = "Confirm deletion?"
    override val todaySchedule = "Today's Jobs"
    override val quickActions = "Quick Actions"
    override val newDevis = "New Quote"
    override val newInvoice = "New Invoice"
    override val newTask = "New Task"
    override val logPurchase = "Buy Material"
    override val monthlyRevenue = "Collected"
    override val totalCosts = "Total Costs"
    override val netBenefit = "Net Profit"
    override val pendingPayments = "Unpaid Balance"
    override val openDevis = "Open Quotes"
    override val noTasksToday = "No tasks scheduled for today"
    override val viewAll = "View all"
    override val tabProducts = "Products"
    override val tabPurchases = "Purchases"
    override val tabCustomers = "Customers"
    override val tabVendors = "Vendors"
    override val addProduct = "New Product"
    override val editProduct = "Edit Product"
    override val productName = "Product / Material Name"
    override val sku = "SKU / Ref"
    override val purchasePrice = "Purchase Price (Cost)"
    override val sellingPrice = "Customer Price"
    override val stockQuantity = "Stock Quantity"
    override val vendor = "Vendor"
    override val selectVendor = "Select Vendor"
    override val costCalculator = "Cost Calculator"
    override val addPurchase = "Log Material Purchase"
    override val jobReference = "Job / Invoice Ref"
    override val unitCost = "Unit Cost"
    override val totalCost = "Total Cost"
    override val updateStockOnBuy = "Add to product stock"
    override val addCustomer = "New Customer"
    override val editCustomer = "Edit Customer"
    override val customer = "Customer"
    override val selectCustomer = "Select Customer"
    override val addVendor = "New Vendor"
    override val editVendor = "Edit Vendor"
    override val companyName = "Company Name"
    override val tabDevis = "Quotes (Devis)"
    override val tabInvoices = "Invoices"
    override val tabPayments = "Payments"
    override val devisBuilder = "Quote (Devis) Builder"
    override val workTitle = "Work / Job Title"
    override val lineItems = "Materials & Services"
    override val addProductLine = "From Products"
    override val addCustomLine = "Custom Line"
    override val laborHours = "Labor Hours"
    override val laborRate = "Hourly Rate"
    override val laborTotal = "Labor Total"
    override val extraExpenses = "Extra Expenses (Transport...)"
    override val materialsCostInternal = "Materials Cost (internal)"
    override val materialsBillable = "Materials Billed"
    override val estimatedProfit = "Estimated Profit"
    override val grandTotal = "Grand Total"
    override val convertToInvoice = "Convert to Invoice"
    override val converted = "Converted"
    override val validUntil = "Valid Until"
    override val issueDate = "Issue Date"
    override val dueDate = "Due Date"
    override val paidAmount = "Paid Amount"
    override val remainingBalance = "Remaining Balance"
    override val recordPayment = "Record Payment"
    override val paymentAmount = "Amount Received"
    override val paymentMethod = "Payment Method"
    override val paymentReference = "Reference (Bank, Check...)"
    override val paymentHistory = "Payment History"
    override val noPaymentsYet = "No payments recorded yet"
    override val statusDraft = "Draft"
    override val statusSent = "Sent"
    override val statusAccepted = "Accepted"
    override val statusRejected = "Rejected"
    override val statusConverted = "Invoiced"
    override val statusUnpaid = "Unpaid"
    override val statusPartial = "Partial"
    override val statusPaid = "Paid"
    override val statusOverdue = "Overdue"
    override val methodCash = "Cash"
    override val methodCcp = "CCP / BaridiMob"
    override val methodBank = "Bank Transfer"
    override val methodCheck = "Check"
    override val methodCard = "Card"
    override val methodOther = "Other"
    override val weeklyPlanner = "Weekly Planner"
    override val today = "Today"
    override val prevWeek = "Prev Week"
    override val nextWeek = "Next Week"
    override val replan = "Replan"
    override val replanTaskTitle = "Replan Task"
    override val tomorrow = "Tomorrow (+1d)"
    override val plusTwoDays = "In 2 Days (+2d)"
    override val nextWeekSameDay = "Next Week (+7d)"
    override val startHour = "Start Hour"
    override val durationHours = "Duration (hours)"
    override val location = "Job Location"
    override val priority = "Priority"
    override val markDone = "Complete"
    override val markInProgress = "Start"
    override val taskPlanned = "Planned"
    override val taskInProgress = "In Progress"
    override val taskCompleted = "Completed"
    override val taskPostponed = "Postponed"
    override val taskCancelled = "Cancelled"
    override val priorityLow = "Low"
    override val priorityMedium = "Medium"
    override val priorityHigh = "High"
    override val priorityUrgent = "Urgent"
    override val dayNamesShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    override val noTasksDay = "No jobs scheduled on this day"
    override val reportsTitle = "Reports & Benefits"
    override val periodWeek = "Week"
    override val periodMonth = "Month"
    override val periodYear = "Year"
    override val periodAll = "All"
    override val totalBilled = "Total Billed"
    override val totalCollected = "Total Collected"
    override val totalPending = "Pending Balance"
    override val realizedBenefit = "Realized Benefit"
    override val projectedBenefit = "Projected Benefit"
    override val costsBreakdown = "Costs Breakdown"
    override val workOverview = "Work Overview"
    override val paymentStates = "Payment States"
    override val benefitsAnalysis = "Benefits Analysis"
    override val invoiceMaterialsCost = "Invoice Materials Cost"
    override val directPurchasesCost = "Direct Purchases Logged"
    override val jobProfitability = "Profitability by Job"
    override val revenueVsCost = "Revenue vs Costs vs Benefits"
    override val companySettings = "Company & Settings"
    override val ownerName = "Owner / Artisan Name"
    override val tradeType = "Trade (Plumber, Painter, Decorator...)"
    override val taxId = "Tax ID / Registration"
    override val currencySymbol = "Currency Symbol (DA, DZD, €...)"
    override val defaultTaxRate = "Default Tax Rate (%)"
    override val defaultLaborRate = "Default Hourly Labor Rate"
    override val language = "App Language"
    override val devisDefaultNotes = "Default Quote Notes"
    override val invoiceDefaultNotes = "Default Invoice Notes"
    override val dataManagement = "Data Management"
    override val loadDemoData = "Load Demo Data"
    override val clearAllData = "Clear All Data"
    override val savedSuccessfully = "Saved successfully"
    override val pdfExportError = "Failed to generate PDF"
    override val pdfDevisHeader = "ESTIMATE / DEVIS"
    override val pdfInvoiceHeader = "INVOICE"
    override val productType = "Product / Measurement Type"
    override val typeUnit = "Unit / Piece (pcs)"
    override val typeArea = "Area / Surface (m² — Placo, Painting...)"
    override val typeLength = "Length (m — Plumbing, Pipe...)"
    override val typeVolume = "Volume (L / m³)"
    override val typeWeight = "Weight (kg / bag)"
    override val typePackage = "Package / Flat Rate"
    override val lengthMeters = "Length (m)"
    override val widthMeters = "Width / Height (m)"
    override val calculatedArea = "Calculated Area"
    override val calculatedLength = "Total Length"
    override val useDimensionsHelper = "Calculate from dimensions (L × W)"
    override val backupAndSecurity = "Backup & Security"
    override val tabBackup = "Backup & Drive"
    override val tabSecurity = "Login & Security"
    override val localBackupNow = "Local Backup Now"
    override val saveToGoogleDrive = "Save to Google Drive / File"
    override val restoreFromFileOrDrive = "Restore from Drive / File"
    override val backupSchedule = "Automatic Schedule"
    override val scheduleOff = "Manual"
    override val scheduleDaily = "Daily"
    override val scheduleWeekly = "Weekly"
    override val scheduleMonthly = "Monthly"
    override val autoSyncFolder = "Auto-Sync Folder (Drive / Local)"
    override val chooseSyncFolder = "Choose Folder"
    override val clearSyncFolder = "Clear"
    override val noSyncFolderSelected = "No external folder linked (local backups only)"
    override val lastBackup = "Last Backup"
    override val neverBackedUp = "Never backed up"
    override val localBackupsHistory = "Local Backups"
    override val noBackupsYet = "No local backups saved yet"
    override val restore = "Restore"
    override val sendToDrive = "Upload to Drive"
    override val backupSuccess = "Backup saved successfully"
    override val backupFailed = "Backup failed"
    override val restoreSuccess = "Data restored successfully"
    override val restoreFailed = "Invalid backup file"
    override val confirmRestore = "Replace all current data with this backup?"
    override val loginTitle = "Khedemti Sign In"
    override val loginSubtitle = "Secure access to your jobs and finances"
    override val username = "Username"
    override val password = "Password"
    override val confirmPassword = "Confirm Password"
    override val currentPassword = "Current Password"
    override val newPassword = "New Password"
    override val signIn = "Sign In"
    override val forgotPassword = "Forgot password?"
    override val lockApp = "Lock"
    override val loginRequiredStatus = "Login Protection"
    override val loginEnabled = "Enabled"
    override val loginDisabled = "Disabled (open access)"
    override val enableLoginProtection = "Enable Secure Login"
    override val disableLoginProtection = "Disable Login"
    override val changePassword = "Change Password"
    override val securityQuestions = listOf(
        "What city were you born in?",
        "What is your mother's first name?",
        "What was the name of your first school?",
        "What is your favorite trade or tool?",
        "What year were you born?"
    )
    override val securityQuestion1 = "Security Question 1"
    override val securityQuestion2 = "Security Question 2"
    override val securityAnswer = "Your Answer"
    override val recoveryKeyTitle = "Recovery Key"
    override val recoveryKeyHint = "e.g. KHD-XXXX-XXXX-XXXX"
    override val recoveryKeyNotice = "Save this key safely! It lets you reset your password if you ever forget it."
    override val copyKey = "Copy Key"
    override val copied = "Copied"
    override val regenerateRecoveryKey = "Generate New Key"
    override val recoverViaQuestions = "Security Questions"
    override val recoverViaKey = "Recovery Key"
    override val verifyAndContinue = "Verify"
    override val resetPassword = "Reset Password"
    override val invalidCredentials = "Incorrect username or password"
    override val lockedOutMessage = "Too many attempts. Try again in"
    override val passwordsDoNotMatch = "Passwords do not match"
    override val passwordTooShort = "Password must be at least 4 characters"
    override val recoveryFailed = "Incorrect security answers or recovery key"
    override val passwordUpdated = "Password updated successfully"
    override val workProgress = "Work Progress"
    override val currentClient = "Current Client"
    override val nextClient = "Next Client"
    override val noActiveClient = "None in progress"
    override val noUpcomingClient = "None scheduled"
    override val tabCategories = "Categories"
    override val addCategory = "New category"
    override val editCategory = "Edit category"
    override val tabPurchaseOrders = "Purchase Orders"
    override val newPurchaseOrder = "New purchase order"
    override val editPurchaseOrder = "Edit purchase order"
    override val poDraft = "Draft"
    override val poSent = "Sent"
    override val poReceived = "Received"
    override val poCancelled = "Cancelled"
    override val tabDeliveryNotes = "Delivery Notes (BL)"
    override val newDeliveryNote = "New delivery note"
    override val editDeliveryNote = "Edit delivery note"
    override val deliveryAddress = "Delivery address"
    override val blPrepared = "Prepared"
    override val blDelivered = "Delivered"
    override val blSigned = "Signed"
    override val blCancelled = "Cancelled"
    override val createBlFromInvoice = "Create BL"
    override val editProductLine = "Edit product line"
    override val editCustomLine = "Edit custom line"
    override val deleteBlockedTitle = "Cannot delete"
    override val deleteBlockedCustomer = "This customer cannot be deleted because it is used in invoices, quotes, delivery notes, or tasks."
    override val deleteBlockedVendor = "This vendor cannot be deleted because it is linked to products, purchases, or purchase orders."
    override val deleteBlockedProduct = "This product cannot be deleted because it is already used in an invoice, quote, delivery note, or purchase."
    override val deleteBlockedCategory = "This category cannot be deleted because it is used by products."
    override val deleteBlockedDevis = "This quote cannot be deleted because it is linked to an invoice, delivery note, or task."
    override val deleteBlockedInvoice = "This invoice cannot be deleted because it has linked payments, delivery notes, or purchases."
    override val invoiceCostAnalysis = "Invoice cost calculation"
    override val linkedPurchases = "Invoice-linked purchases"
    override val allocatedAmortization = "Allocated amortization"
    override val invoiceNetProfit = "Invoice net profit"
    override val amortizationTitle = "Material amortization"
    override val isAmortizableMaterial = "Amortizable material / equipment"
    override val usefulLifeMonths = "Useful life (months)"
    override val salvageValue = "Salvage value"
    override val monthlyAmortization = "Monthly amortization"
    override val accumulatedAmortization = "Accumulated amortization"
    override val netBookValue = "Net book value"
    override val linkedInvoiceOptional = "Linked client invoice (optional)"
    override val noLinkedInvoice = "No linked invoice"
    override val sqliteDatabaseTitle = "SQLite Database"
    override val sqliteSchemaVersion = "SQLite Schema v3"
}

fun stringsForLanguage(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.FR -> StringsFr
    AppLanguage.AR -> StringsAr
    AppLanguage.EN -> StringsEn
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { StringsFr }
