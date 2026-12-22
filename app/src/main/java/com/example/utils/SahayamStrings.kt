package com.example.utils

/**
 * Grouped copy data classes so every constructor stays well below
 * Android ART / DEX's 255-register invoke limit while keeping the
 * full SahayamStrings API unchanged for all UI callers.
 */
data class SahayamStrings(
    private val core: SahayamCoreCopy,
    private val login: SahayamLoginCopy,
    private val home: SahayamHomeCopy,
    private val addReading: SahayamAddReadingCopy,
    private val meds: SahayamMedsCopy,
    private val reports: SahayamReportsCopy,
    private val profile: SahayamProfileCopy,
    private val referral: SahayamReferralCopy,
    private val upgrade: SahayamUpgradeCopy,
    private val mpin: SahayamMpinCopy
) {
    // Common & Bottom Nav
    val appName: String get() = core.appName
    val appSubtitle: String get() = core.appSubtitle
    val navHome: String get() = core.navHome
    val navMeds: String get() = core.navMeds
    val navAdd: String get() = core.navAdd
    val navReports: String get() = core.navReports
    val navProfile: String get() = core.navProfile
    val save: String get() = core.save
    val cancel: String get() = core.cancel
    val delete: String get() = core.delete
    val edit: String get() = core.edit
    val add: String get() = core.add
    val copy: String get() = core.copy
    val share: String get() = core.share
    val ok: String get() = core.ok
    val back: String get() = core.back
    val normal: String get() = core.normal
    val high: String get() = core.high
    val low: String get() = core.low
    val elevated: String get() = core.elevated
    val all: String get() = core.all
    val pending: String get() = core.pending
    val taken: String get() = core.taken
    val markTaken: String get() = core.markTaken
    val morning: String get() = core.morning
    val night: String get() = core.night
    val beforeFood: String get() = core.beforeFood
    val afterFood: String get() = core.afterFood
    val yearsShort: String get() = core.yearsShort
    val view: String get() = core.view

    // Login Screen
    val loginWelcomeTitle: String get() = login.loginWelcomeTitle
    val loginSubtitle: String get() = login.loginSubtitle
    val loginEnterMobile: String get() = login.loginEnterMobile
    val loginSendOtp: String get() = login.loginSendOtp
    val loginOfflineTrust: String get() = login.loginOfflineTrust
    val loginEnterOtp: String get() = login.loginEnterOtp
    val loginDemoOtpHint: String get() = login.loginDemoOtpHint
    val loginResendIn: String get() = login.loginResendIn
    val loginResendOtp: String get() = login.loginResendOtp
    val loginVerifyLogin: String get() = login.loginVerifyLogin
    val loginWrongOtp: String get() = login.loginWrongOtp
    val loginSetupTitle: String get() = login.loginSetupTitle
    val loginAddPhoto: String get() = login.loginAddPhoto
    val loginFullName: String get() = login.loginFullName
    val loginAge: String get() = login.loginAge
    val loginRoleTitle: String get() = login.loginRoleTitle
    val loginRolePatient: String get() = login.loginRolePatient
    val loginRoleFamily: String get() = login.loginRoleFamily
    val loginRoleAsha: String get() = login.loginRoleAsha
    val loginLangTitle: String get() = login.loginLangTitle
    val loginSaveGoHome: String get() = login.loginSaveGoHome
    val loginSuccessPrefix: String get() = login.loginSuccessPrefix

    // Home Screen
    val homeGreetingPrefix: String get() = home.homeGreetingPrefix
    val homeTodayStatus: String get() = home.homeTodayStatus
    val homeAllNormal: String get() = home.homeAllNormal
    val homeConsultDoctor: String get() = home.homeConsultDoctor
    val homeMedsLabel: String get() = home.homeMedsLabel
    val homeWaterLabel: String get() = home.homeWaterLabel
    val homeSugar: String get() = home.homeSugar
    val homeBp: String get() = home.homeBp
    val homeWeekTrend: String get() = home.homeWeekTrend
    val homeReportsLink: String get() = home.homeReportsLink
    val homeQuickActions: String get() = home.homeQuickActions
    val homeAddReading: String get() = home.homeAddReading
    val homeMedicine: String get() = home.homeMedicine
    val homeReports: String get() = home.homeReports
    val homeDoctor: String get() = home.homeDoctor
    val homeWaterTracker: String get() = home.homeWaterTracker
    val homeGlasses: String get() = home.homeGlasses
    val homeAddGlass: String get() = home.homeAddGlass
    val homeHealthTipTitle: String get() = home.homeHealthTipTitle
    val homeTip1: String get() = home.homeTip1
    val homeTip2: String get() = home.homeTip2
    val homeTip3: String get() = home.homeTip3
    val homeMoreTools: String get() = home.homeMoreTools
    val homeToolWalking: String get() = home.homeToolWalking
    val homeToolFood: String get() = home.homeToolFood
    val homeToolTests: String get() = home.homeToolTests
    val homeToolSymptoms: String get() = home.homeToolSymptoms
    val homeToolFirstAid: String get() = home.homeToolFirstAid
    val homeToolClinics: String get() = home.homeToolClinics
    val homeToolFamily: String get() = home.homeToolFamily
    val homeToolReferral: String get() = home.homeToolReferral
    val homeToolUpgrade: String get() = home.homeToolUpgrade
    val homeToolEmergencyCard: String get() = home.homeToolEmergencyCard
    val homeEmergencyCall: String get() = home.homeEmergencyCall
    val homeRemindersTitle: String get() = home.homeRemindersTitle
    val homeAllMedsTaken: String get() = home.homeAllMedsTaken

    // Add Reading Screen
    val addTitle: String get() = addReading.addTitle
    val addTabSugar: String get() = addReading.addTabSugar
    val addTabBp: String get() = addReading.addTabBp
    val addHighSugarWarn: String get() = addReading.addHighSugarWarn
    val addLowSugarWarn: String get() = addReading.addLowSugarWarn
    val addHighBpWarn: String get() = addReading.addHighBpWarn
    val addNormalRange: String get() = addReading.addNormalRange
    val addWhenTaken: String get() = addReading.addWhenTaken
    val addFasting: String get() = addReading.addFasting
    val addPostMeal: String get() = addReading.addPostMeal
    val addRandom: String get() = addReading.addRandom
    val addSystolic: String get() = addReading.addSystolic
    val addDiastolic: String get() = addReading.addDiastolic
    val addPulse: String get() = addReading.addPulse
    val addAlertHighSugar: String get() = addReading.addAlertHighSugar
    val addAlertLowSugar: String get() = addReading.addAlertLowSugar
    val addAlertHighBp: String get() = addReading.addAlertHighBp
    val addSaveReading: String get() = addReading.addSaveReading
    val addRecentSugar: String get() = addReading.addRecentSugar
    val addRecentBp: String get() = addReading.addRecentBp
    val addNoReadings: String get() = addReading.addNoReadings
    val addTypeSugarTitle: String get() = addReading.addTypeSugarTitle
    val addAlertFamilyPrompt: String get() = addReading.addAlertFamilyPrompt
    val addCallFamily: String get() = addReading.addCallFamily
    val addSendWhatsApp: String get() = addReading.addSendWhatsApp
    val addLater: String get() = addReading.addLater

    // Medicine Screen
    val medsTitle: String get() = meds.medsTitle
    val medsProgressAllDone: String get() = meds.medsProgressAllDone
    val medsProgressKeepGoing: String get() = meds.medsProgressKeepGoing
    val medsCompletedOf: String get() = meds.medsCompletedOf
    val medsEmptyTitle: String get() = meds.medsEmptyTitle
    val medsEmptyFiltered: String get() = meds.medsEmptyFiltered
    val medsLowStock: String get() = meds.medsLowStock
    val medsStock: String get() = meds.medsStock
    val medsRefillPlus10: String get() = meds.medsRefillPlus10
    val medsAddDialogTitle: String get() = meds.medsAddDialogTitle
    val medsTabletName: String get() = meds.medsTabletName
    val medsDoseLabel: String get() = meds.medsDoseLabel
    val medsTimeLabel: String get() = meds.medsTimeLabel
    val medsCustom: String get() = meds.medsCustom

    // Reports Screen
    val reportsTitle: String get() = reports.reportsTitle
    val reports7Days: String get() = reports.reports7Days
    val reports30Days: String get() = reports.reports30Days
    val reportsAvgSugar: String get() = reports.reportsAvgSugar
    val reportsAvgBp: String get() = reports.reportsAvgBp
    val reportsWalkTotal: String get() = reports.reportsWalkTotal
    val reportsLatestWeight: String get() = reports.reportsLatestWeight
    val reportsSugarGraph: String get() = reports.reportsSugarGraph
    val reportsBpGraph: String get() = reports.reportsBpGraph
    val reportsRecentEntries: String get() = reports.reportsRecentEntries
    val reportsDownloadPdf: String get() = reports.reportsDownloadPdf
    val reportsShareSummary: String get() = reports.reportsShareSummary
    val reportsLogsSaved: String get() = reports.reportsLogsSaved
    val reportsPdfReady: String get() = reports.reportsPdfReady
    val reportsPdfFailed: String get() = reports.reportsPdfFailed

    // Profile Screen
    val profileTitle: String get() = profile.profileTitle
    val profileAgePrefix: String get() = profile.profileAgePrefix
    val profileHealthMetrics: String get() = profile.profileHealthMetrics
    val profileBlood: String get() = profile.profileBlood
    val profileWeight: String get() = profile.profileWeight
    val profileHeight: String get() = profile.profileHeight
    val profileAppLanguage: String get() = profile.profileAppLanguage
    val profileLangChanged: String get() = profile.profileLangChanged
    val profileFamilyContacts: String get() = profile.profileFamilyContacts
    val profileFamilyEmpty: String get() = profile.profileFamilyEmpty
    val profileEmergencyCard: String get() = profile.profileEmergencyCard
    val profileFamilyCode: String get() = profile.profileFamilyCode
    val profileReferral: String get() = profile.profileReferral
    val profileUpgrade: String get() = profile.profileUpgrade
    val profileSettings: String get() = profile.profileSettings
    val profileHelp: String get() = profile.profileHelp
    val profileLogout: String get() = profile.profileLogout
    val profileHelpBody: String get() = profile.profileHelpBody
    val profileCall108: String get() = profile.profileCall108
    val profileLogoutConfirmTitle: String get() = profile.profileLogoutConfirmTitle
    val profileLogoutConfirmBody: String get() = profile.profileLogoutConfirmBody
    val profileLoggedOut: String get() = profile.profileLoggedOut
    val profileEditTitle: String get() = profile.profileEditTitle
    val profileAddFamilyTitle: String get() = profile.profileAddFamilyTitle
    val profileNameLabel: String get() = profile.profileNameLabel
    val profileRelationLabel: String get() = profile.profileRelationLabel
    val profilePhoneLabel: String get() = profile.profilePhoneLabel

    // Referral & Coin Discount
    val refTitle: String get() = referral.refTitle
    val refHeroTitle: String get() = referral.refHeroTitle
    val refHeroBadge: String get() = referral.refHeroBadge
    val refShares: String get() = referral.refShares
    val refActivity: String get() = referral.refActivity
    val refPoints: String get() = referral.refPoints
    val refMyCodeTitle: String get() = referral.refMyCodeTitle
    val refShareButton: String get() = referral.refShareButton
    val refCopiedToast: String get() = referral.refCopiedToast
    val refHowItWorks: String get() = referral.refHowItWorks
    val refStep1: String get() = referral.refStep1
    val refStep2: String get() = referral.refStep2
    val refStep3: String get() = referral.refStep3
    val refHaveCode: String get() = referral.refHaveCode
    val refAppliedBadge: String get() = referral.refAppliedBadge
    val refAppliedMsg: String get() = referral.refAppliedMsg
    val refInputLabel: String get() = referral.refInputLabel
    val refApplyButton: String get() = referral.refApplyButton
    val refErrAlready: String get() = referral.refErrAlready
    val refErrSelf: String get() = referral.refErrSelf
    val refErrInvalid: String get() = referral.refErrInvalid
    val refSuccessMsg: String get() = referral.refSuccessMsg
    val refEmptyTitle: String get() = referral.refEmptyTitle
    val refEmptySub: String get() = referral.refEmptySub
    val refOfflineNote: String get() = referral.refOfflineNote
    val refSharedMsg: String get() = referral.refSharedMsg
    val refWhatsAppMsg: String get() = referral.refWhatsAppMsg
    val refCoinsValue: String get() = referral.refCoinsValue
    val refUseOnUpgradeBtn: String get() = referral.refUseOnUpgradeBtn
    val refCoinDiscountTitle: String get() = referral.refCoinDiscountTitle
    val refAvailableCoins: String get() = referral.refAvailableCoins
    val refApplyCoinsLabel: String get() = referral.refApplyCoinsLabel
    val refMaxCoins: String get() = referral.refMaxCoins
    val refPlanPriceLabel: String get() = referral.refPlanPriceLabel
    val refCoinDiscountLabel: String get() = referral.refCoinDiscountLabel
    val refFinalPriceLabel: String get() = referral.refFinalPriceLabel
    val refEarnCoinsBtn: String get() = referral.refEarnCoinsBtn
    val refIndiaOnlyNote: String get() = referral.refIndiaOnlyNote
    val refReservedMsg: String get() = referral.refReservedMsg
    val refReleaseCoinsBtn: String get() = referral.refReleaseCoinsBtn
    val refSavedCoinRecord: String get() = referral.refSavedCoinRecord

    // Upgrade / Family Plus
    val upgTitle: String get() = upgrade.upgTitle
    val upgHeroName: String get() = upgrade.upgHeroName
    val upgHeroBadge: String get() = upgrade.upgHeroBadge
    val upgHeroBody: String get() = upgrade.upgHeroBody
    val upgPriceByCountry: String get() = upgrade.upgPriceByCountry
    val upgChoosePlan: String get() = upgrade.upgChoosePlan
    val upgMonthly: String get() = upgrade.upgMonthly
    val upgYearly: String get() = upgrade.upgYearly
    val upgPerMonth: String get() = upgrade.upgPerMonth
    val upgPerYear: String get() = upgrade.upgPerYear
    val upgCancelAnytime: String get() = upgrade.upgCancelAnytime
    val upgBestValue: String get() = upgrade.upgBestValue
    val upgPreviewNote: String get() = upgrade.upgPreviewNote
    val upgPlusFeaturesTitle: String get() = upgrade.upgPlusFeaturesTitle
    val upgFreeFeaturesTitle: String get() = upgrade.upgFreeFeaturesTitle
    val upgSavedTitle: String get() = upgrade.upgSavedTitle
    val upgSavedSub: String get() = upgrade.upgSavedSub
    val upgNotifySaved: String get() = upgrade.upgNotifySaved
    val upgNotifyMe: String get() = upgrade.upgNotifyMe
    val upgSharePlan: String get() = upgrade.upgSharePlan
    val upgToastSaved: String get() = upgrade.upgToastSaved
    val upgPlusFeatures: List<String> get() = upgrade.upgPlusFeatures
    val upgFreeFeatures: List<String> get() = upgrade.upgFreeFeatures

    // MPIN Login, Setup & Forgot Reset
    val mpinTitle: String get() = mpin.mpinTitle
    val mpinEnterPrompt: String get() = mpin.mpinEnterPrompt
    val mpinUnlockButton: String get() = mpin.mpinUnlockButton
    val mpinUseOtpButton: String get() = mpin.mpinUseOtpButton
    val mpinUseMpinButton: String get() = mpin.mpinUseMpinButton
    val mpinSetupTitle: String get() = mpin.mpinSetupTitle
    val mpinSetupSub: String get() = mpin.mpinSetupSub
    val mpinNewLabel: String get() = mpin.mpinNewLabel
    val mpinConfirmLabel: String get() = mpin.mpinConfirmLabel
    val mpinCurrentLabel: String get() = mpin.mpinCurrentLabel
    val mpinSaveButton: String get() = mpin.mpinSaveButton
    val mpinSkipButton: String get() = mpin.mpinSkipButton
    val mpinWrongPrefix: String get() = mpin.mpinWrongPrefix
    val mpinAttemptsLeft: String get() = mpin.mpinAttemptsLeft
    val mpinLockedMsg: String get() = mpin.mpinLockedMsg
    val mpinErrFourDigits: String get() = mpin.mpinErrFourDigits
    val mpinErrMismatch: String get() = mpin.mpinErrMismatch
    val mpinErrWrongCurrent: String get() = mpin.mpinErrWrongCurrent
    val mpinSavedToast: String get() = mpin.mpinSavedToast
    val mpinRemovedToast: String get() = mpin.mpinRemovedToast
    val mpinProfileRow: String get() = mpin.mpinProfileRow
    val mpinStatusOn: String get() = mpin.mpinStatusOn
    val mpinStatusOff: String get() = mpin.mpinStatusOff
    val mpinUpdateButton: String get() = mpin.mpinUpdateButton
    val mpinRemoveButton: String get() = mpin.mpinRemoveButton
    val mpinForgotHint: String get() = mpin.mpinForgotHint
    val mpinSwitchUser: String get() = mpin.mpinSwitchUser
    val mpinForgotButton: String get() = mpin.mpinForgotButton
    val mpinResetOtpTitle: String get() = mpin.mpinResetOtpTitle
    val mpinResetOtpVerifyBtn: String get() = mpin.mpinResetOtpVerifyBtn
    val mpinResetTitle: String get() = mpin.mpinResetTitle
    val mpinResetSub: String get() = mpin.mpinResetSub
    val mpinResetSaveButton: String get() = mpin.mpinResetSaveButton
    val mpinResetSuccessToast: String get() = mpin.mpinResetSuccessToast
    val mpinOtpLockedMsg: String get() = mpin.mpinOtpLockedMsg
    val mpinBackButton: String get() = mpin.mpinBackButton
    val mpinOtpLabel: String get() = mpin.mpinOtpLabel
}

data class SahayamCoreCopy(
    val appName: String,
    val appSubtitle: String,
    val navHome: String,
    val navMeds: String,
    val navAdd: String,
    val navReports: String,
    val navProfile: String,
    val save: String,
    val cancel: String,
    val delete: String,
    val edit: String,
    val add: String,
    val copy: String,
    val share: String,
    val ok: String,
    val back: String,
    val normal: String,
    val high: String,
    val low: String,
    val elevated: String,
    val all: String,
    val pending: String,
    val taken: String,
    val markTaken: String,
    val morning: String,
    val night: String,
    val beforeFood: String,
    val afterFood: String,
    val yearsShort: String,
    val view: String
)

data class SahayamLoginCopy(
    val loginWelcomeTitle: String,
    val loginSubtitle: String,
    val loginEnterMobile: String,
    val loginSendOtp: String,
    val loginOfflineTrust: String,
    val loginEnterOtp: String,
    val loginDemoOtpHint: String,
    val loginResendIn: String,
    val loginResendOtp: String,
    val loginVerifyLogin: String,
    val loginWrongOtp: String,
    val loginSetupTitle: String,
    val loginAddPhoto: String,
    val loginFullName: String,
    val loginAge: String,
    val loginRoleTitle: String,
    val loginRolePatient: String,
    val loginRoleFamily: String,
    val loginRoleAsha: String,
    val loginLangTitle: String,
    val loginSaveGoHome: String,
    val loginSuccessPrefix: String
)

data class SahayamHomeCopy(
    val homeGreetingPrefix: String,
    val homeTodayStatus: String,
    val homeAllNormal: String,
    val homeConsultDoctor: String,
    val homeMedsLabel: String,
    val homeWaterLabel: String,
    val homeSugar: String,
    val homeBp: String,
    val homeWeekTrend: String,
    val homeReportsLink: String,
    val homeQuickActions: String,
    val homeAddReading: String,
    val homeMedicine: String,
    val homeReports: String,
    val homeDoctor: String,
    val homeWaterTracker: String,
    val homeGlasses: String,
    val homeAddGlass: String,
    val homeHealthTipTitle: String,
    val homeTip1: String,
    val homeTip2: String,
    val homeTip3: String,
    val homeMoreTools: String,
    val homeToolWalking: String,
    val homeToolFood: String,
    val homeToolTests: String,
    val homeToolSymptoms: String,
    val homeToolFirstAid: String,
    val homeToolClinics: String,
    val homeToolFamily: String,
    val homeToolReferral: String,
    val homeToolUpgrade: String,
    val homeToolEmergencyCard: String,
    val homeEmergencyCall: String,
    val homeRemindersTitle: String,
    val homeAllMedsTaken: String
)

data class SahayamAddReadingCopy(
    val addTitle: String,
    val addTabSugar: String,
    val addTabBp: String,
    val addHighSugarWarn: String,
    val addLowSugarWarn: String,
    val addHighBpWarn: String,
    val addNormalRange: String,
    val addWhenTaken: String,
    val addFasting: String,
    val addPostMeal: String,
    val addRandom: String,
    val addSystolic: String,
    val addDiastolic: String,
    val addPulse: String,
    val addAlertHighSugar: String,
    val addAlertLowSugar: String,
    val addAlertHighBp: String,
    val addSaveReading: String,
    val addRecentSugar: String,
    val addRecentBp: String,
    val addNoReadings: String,
    val addTypeSugarTitle: String,
    val addAlertFamilyPrompt: String,
    val addCallFamily: String,
    val addSendWhatsApp: String,
    val addLater: String
)

data class SahayamMedsCopy(
    val medsTitle: String,
    val medsProgressAllDone: String,
    val medsProgressKeepGoing: String,
    val medsCompletedOf: String,
    val medsEmptyTitle: String,
    val medsEmptyFiltered: String,
    val medsLowStock: String,
    val medsStock: String,
    val medsRefillPlus10: String,
    val medsAddDialogTitle: String,
    val medsTabletName: String,
    val medsDoseLabel: String,
    val medsTimeLabel: String,
    val medsCustom: String
)

data class SahayamReportsCopy(
    val reportsTitle: String,
    val reports7Days: String,
    val reports30Days: String,
    val reportsAvgSugar: String,
    val reportsAvgBp: String,
    val reportsWalkTotal: String,
    val reportsLatestWeight: String,
    val reportsSugarGraph: String,
    val reportsBpGraph: String,
    val reportsRecentEntries: String,
    val reportsDownloadPdf: String,
    val reportsShareSummary: String,
    val reportsLogsSaved: String,
    val reportsPdfReady: String,
    val reportsPdfFailed: String
)

data class SahayamProfileCopy(
    val profileTitle: String,
    val profileAgePrefix: String,
    val profileHealthMetrics: String,
    val profileBlood: String,
    val profileWeight: String,
    val profileHeight: String,
    val profileAppLanguage: String,
    val profileLangChanged: String,
    val profileFamilyContacts: String,
    val profileFamilyEmpty: String,
    val profileEmergencyCard: String,
    val profileFamilyCode: String,
    val profileReferral: String,
    val profileUpgrade: String,
    val profileSettings: String,
    val profileHelp: String,
    val profileLogout: String,
    val profileHelpBody: String,
    val profileCall108: String,
    val profileLogoutConfirmTitle: String,
    val profileLogoutConfirmBody: String,
    val profileLoggedOut: String,
    val profileEditTitle: String,
    val profileAddFamilyTitle: String,
    val profileNameLabel: String,
    val profileRelationLabel: String,
    val profilePhoneLabel: String
)

data class SahayamReferralCopy(
    val refTitle: String,
    val refHeroTitle: String,
    val refHeroBadge: String,
    val refShares: String,
    val refActivity: String,
    val refPoints: String,
    val refMyCodeTitle: String,
    val refShareButton: String,
    val refCopiedToast: String,
    val refHowItWorks: String,
    val refStep1: String,
    val refStep2: String,
    val refStep3: String,
    val refHaveCode: String,
    val refAppliedBadge: String,
    val refAppliedMsg: String,
    val refInputLabel: String,
    val refApplyButton: String,
    val refErrAlready: String,
    val refErrSelf: String,
    val refErrInvalid: String,
    val refSuccessMsg: String,
    val refEmptyTitle: String,
    val refEmptySub: String,
    val refOfflineNote: String,
    val refSharedMsg: String,
    val refWhatsAppMsg: String,
    val refCoinsValue: String,
    val refUseOnUpgradeBtn: String,
    val refCoinDiscountTitle: String,
    val refAvailableCoins: String,
    val refApplyCoinsLabel: String,
    val refMaxCoins: String,
    val refPlanPriceLabel: String,
    val refCoinDiscountLabel: String,
    val refFinalPriceLabel: String,
    val refEarnCoinsBtn: String,
    val refIndiaOnlyNote: String,
    val refReservedMsg: String,
    val refReleaseCoinsBtn: String,
    val refSavedCoinRecord: String
)

data class SahayamUpgradeCopy(
    val upgTitle: String,
    val upgHeroName: String,
    val upgHeroBadge: String,
    val upgHeroBody: String,
    val upgPriceByCountry: String,
    val upgChoosePlan: String,
    val upgMonthly: String,
    val upgYearly: String,
    val upgPerMonth: String,
    val upgPerYear: String,
    val upgCancelAnytime: String,
    val upgBestValue: String,
    val upgPreviewNote: String,
    val upgPlusFeaturesTitle: String,
    val upgFreeFeaturesTitle: String,
    val upgSavedTitle: String,
    val upgSavedSub: String,
    val upgNotifySaved: String,
    val upgNotifyMe: String,
    val upgSharePlan: String,
    val upgToastSaved: String,
    val upgPlusFeatures: List<String>,
    val upgFreeFeatures: List<String>
)

data class SahayamMpinCopy(
    val mpinTitle: String,
    val mpinEnterPrompt: String,
    val mpinUnlockButton: String,
    val mpinUseOtpButton: String,
    val mpinUseMpinButton: String,
    val mpinSetupTitle: String,
    val mpinSetupSub: String,
    val mpinNewLabel: String,
    val mpinConfirmLabel: String,
    val mpinCurrentLabel: String,
    val mpinSaveButton: String,
    val mpinSkipButton: String,
    val mpinWrongPrefix: String,
    val mpinAttemptsLeft: String,
    val mpinLockedMsg: String,
    val mpinErrFourDigits: String,
    val mpinErrMismatch: String,
    val mpinErrWrongCurrent: String,
    val mpinSavedToast: String,
    val mpinRemovedToast: String,
    val mpinProfileRow: String,
    val mpinStatusOn: String,
    val mpinStatusOff: String,
    val mpinUpdateButton: String,
    val mpinRemoveButton: String,
    val mpinForgotHint: String,
    val mpinSwitchUser: String,
    val mpinForgotButton: String,
    val mpinResetOtpTitle: String,
    val mpinResetOtpVerifyBtn: String,
    val mpinResetTitle: String,
    val mpinResetSub: String,
    val mpinResetSaveButton: String,
    val mpinResetSuccessToast: String,
    val mpinOtpLockedMsg: String,
    val mpinBackButton: String,
    val mpinOtpLabel: String
)
