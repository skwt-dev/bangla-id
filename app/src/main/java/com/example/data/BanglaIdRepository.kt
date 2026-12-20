package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.*

object BanglaIdRepository {

    val citizenProfile = CitizenProfile(
        nameBn = "তানভীর আহমেদ চৌধুরী",
        nameEn = "Tanvir Ahmed Chowdhury",
        fatherNameBn = "মোঃ রফিকুল ইসলাম চৌধুরী",
        fatherNameEn = "Md. Rafiqul Islam Chowdhury",
        motherNameBn = "সালমা বেগম",
        motherNameEn = "Salma Begum",
        nidNumber = "1992 2694 8510 34721",
        smartIdNumber = "552 841 9034",
        dobBn = "১৪ মার্চ ১৯৯২",
        dobEn = "14 Mar 1992",
        bloodGroup = "B+",
        addressBn = "বাড়ি ১২, রোড ৭, ধানমন্ডি, ঢাকা-১২০৯",
        addressEn = "House 12, Road 7, Dhanmondi, Dhaka-1209",
        voterAreaBn = "ধানমন্ডি-১৫, ঢাকা-১০",
        voterAreaEn = "Dhanmondi-15, Dhaka-10",
        issueDateEn = "29 Nov 2021",
        expiryDateBn = "২৮ নভেম্বর ২০৩১",
        expiryDateEn = "28 Nov 2031",
        daysToExpiry = 1811,
        mobileNumber = "+880 1711-842910",
        verificationHash = "BD-EC-994A-7F2C-109E"
    )

    val walletCards: List<WalletCard> = listOf(
        WalletCard(
            id = "card_family",
            category = CardCategory.FAMILY,
            title = BilingualText("ফ্যামিলি কার্ড", "Family Card"),
            issuer = BilingualText("বাণিজ্য মন্ত্রণালয় • টিসিবি", "Ministry of Commerce • TCB"),
            cardNumber = "TCB-DHK-0492-8814",
            status = CardStatus.ACTIVE,
            statusLabel = BilingualText("সক্রিয়", "Active"),
            balanceOrHighlightLabel = BilingualText("মাসিক কোটা ব্যালেন্স", "Monthly Quota Balance"),
            balanceOrHighlightValue = BilingualText("৳ ২,৪০০", "৳ 2,400"),
            expiryDate = BilingualText("ডিসেম্বর ২০২৭", "Dec 2027"),
            gradientStart = Color(0xFF005B41),
            gradientEnd = Color(0xFF003224),
            accentColor = Color(0xFF10B981),
            details = listOf(
                BilingualText("পরিবারের সদস্য", "Family Members") to BilingualText("৪ জন (নিবন্ধিত)", "4 Registered"),
                BilingualText("ডিলার পয়েন্ট", "Dealer Point") to BilingualText("ধানমন্ডি ওয়ার্ড-১৫ কেন্দ্র", "Dhanmondi Ward-15 Hub"),
                BilingualText("ভর্তুকি শ্রেণি", "Subsidy Tier") to BilingualText("স্মার্ট ফ্যামিলি প্যাকেজ", "Smart Family Package")
            ),
            transactions = listOf(
                CardTransaction(
                    "ft1",
                    BilingualText("মাসিক টিসিবি পণ্য উত্তোলন", "Monthly TCB Ration Pickup"),
                    BilingualText("চাল, মসুর ডাল, সয়াবিন তেল", "Rice, Lentils, Soybean Oil"),
                    BilingualText("০৫ ডিসে ২০২৬", "05 Dec 2026"),
                    "-৳ ৬৭০",
                    false
                ),
                CardTransaction(
                    "ft2",
                    BilingualText("ফ্যামিলি ভাতা ক্রেডিট", "Family Allowance Credited"),
                    BilingualText("সামাজিক সুরক্ষা তহবিল", "Social Safety Net Fund"),
                    BilingualText("০১ ডিসে ২০২৬", "01 Dec 2026"),
                    "+৳ ২,৫০০",
                    true
                )
            )
        ),
        WalletCard(
            id = "card_krishok",
            category = CardCategory.KRISHOK,
            title = BilingualText("কৃষক কার্ড", "Krishok (Farmer) Card"),
            issuer = BilingualText("কৃষি মন্ত্রণালয় • ডিএই", "Ministry of Agriculture • DAE"),
            cardNumber = "KRS-2026-7731-0942",
            status = CardStatus.ACTIVE,
            statusLabel = BilingualText("ভর্তুকি সক্রিয়", "Subsidy Active"),
            balanceOrHighlightLabel = BilingualText("কৃষি ভর্তুকি স্থিতি", "Subsidy Balance"),
            balanceOrHighlightValue = BilingualText("৳ ৮,৫০০", "৳ 8,500"),
            expiryDate = BilingualText("জুন ২০২৮", "Jun 2028"),
            gradientStart = Color(0xFF166534),
            gradientEnd = Color(0xFF0A361B),
            accentColor = Color(0xFF84CC16),
            details = listOf(
                BilingualText("নিবন্ধিত জমি", "Registered Land") to BilingualText("২.৪০ একর (সাভার ব্লক)", "2.40 Acres (Savar Block)"),
                BilingualText("মৌসুমী ফসল", "Seasonal Crop") to BilingualText("বোরো ধান ও শীতকালীন সবজি", "Boro Rice & Winter Veg"),
                BilingualText("কৃষি ব্যাংক সংযোগ", "BKB Linked") to BilingualText("যাচাইকৃত (১০ টাকা হিসাব)", "Verified (10-BDT A/C)")
            ),
            transactions = listOf(
                CardTransaction(
                    "kt1",
                    BilingualText("বোরো বীজ ও সার ভর্তুকি", "Boro Seed & Fertilizer Grant"),
                    BilingualText("বাংলাদেশ কৃষি উন্নয়ন কর্পোরেশন", "BADC Direct Credit"),
                    BilingualText("১০ ডিসে ২০২৬", "10 Dec 2026"),
                    "+৳ ৫,০০০",
                    true
                ),
                CardTransaction(
                    "kt2",
                    BilingualText("ডিজেল সেচ রিবেট", "Diesel Irrigation Rebate"),
                    BilingualText("সাভার উপজেলা কৃষি অফিস", "Savar Upazila Agri Office"),
                    BilingualText("১৮ নভে ২০২৬", "18 Nov 2026"),
                    "+৳ ৩,৫০০",
                    true
                )
            )
        ),
        WalletCard(
            id = "card_health",
            category = CardCategory.HEALTH,
            title = BilingualText("জাতীয় স্বাস্থ্য কার্ড", "National Health Card"),
            issuer = BilingualText("স্বাস্থ্য অধিদপ্তর • DGHS", "Directorate General of Health"),
            cardNumber = "HID-BD-8820-1149",
            status = CardStatus.VERIFIED,
            statusLabel = BilingualText("যাচাইকৃত", "Verified"),
            balanceOrHighlightLabel = BilingualText("রক্তের গ্রুপ ও টিকা", "Blood Group & Vaccines"),
            balanceOrHighlightValue = BilingualText("B+ • ৪ ডোজ সম্পন্ন", "B+ • 4 Doses Complete"),
            expiryDate = BilingualText("আজীবন মেয়াদ", "Lifetime"),
            gradientStart = Color(0xFF0F766E),
            gradientEnd = Color(0xFF083E3A),
            accentColor = Color(0xFF2DD4BF),
            details = listOf(
                BilingualText("জরুরি যোগাযোগ", "Emergency Contact") to BilingualText("সালমা বেগম (+880 1712-901204)", "Salma Begum (+880 1712-901204)"),
                BilingualText("অ্যালার্জি তথ্য", "Allergy Profile") to BilingualText("কোনো পরিচিত অ্যালার্জি নেই", "No Known Allergies"),
                BilingualText("সর্বশেষ স্বাস্থ্য পরীক্ষা", "Last Checkup") to BilingualText("ঢাকা মেডিকেল ডিজিটাল পোর্টাল", "DMCH Digital Health Hub")
            ),
            transactions = listOf(
                CardTransaction(
                    "ht1",
                    BilingualText("টাইফয়েড বুস্টার টিকা", "Typhoid Booster Vaccine"),
                    BilingualText("সুরক্ষা ডিজিটাল রেকর্ড", "Surokkha Digital Record"),
                    BilingualText("২২ অক্টো ২০২৬", "22 Oct 2026"),
                    "বিনামূল্যে",
                    true
                ),
                CardTransaction(
                    "ht2",
                    BilingualText("বার্ষিক রক্ত ও লিপিড টেস্ট", "Annual Blood & Lipid Panel"),
                    BilingualText("স্কয়ার হাসপাতাল (শেয়ারকৃত)", "Square Hospital (Synced)"),
                    BilingualText("১৪ সেপ্ট ২০২৬", "14 Sep 2026"),
                    "রিপোর্ট সংরক্ষিত",
                    true
                )
            )
        ),
        WalletCard(
            id = "card_student",
            category = CardCategory.STUDENT,
            title = BilingualText("শিক্ষার্থী কার্ড", "Student Smart Card"),
            issuer = BilingualText("শিক্ষা মন্ত্রণালয় • ইউআইডি", "Ministry of Education • UID"),
            cardNumber = "UID-EDU-2025-99410",
            status = CardStatus.ACTIVE,
            statusLabel = BilingualText("সক্রিয়", "Active"),
            balanceOrHighlightLabel = BilingualText("উপবৃত্তি ও গবেষণা অনুদান", "Stipend & Research Balance"),
            balanceOrHighlightValue = BilingualText("৳ ৪,২০০", "৳ 4,200"),
            expiryDate = BilingualText("ডিসেম্বর ২০২৭", "Dec 2027"),
            gradientStart = Color(0xFF1D4ED8),
            gradientEnd = Color(0xFF1E3A8A),
            accentColor = Color(0xFF60A5FA),
            details = listOf(
                BilingualText("প্রতিষ্ঠান", "Institution") to BilingualText("ঢাকা বিশ্ববিদ্যালয় (ইভিনিং এমবিএ)", "University of Dhaka (EMBA)"),
                BilingualText("শিক্ষার্থী আইডি", "Unique Student ID") to BilingualText("DU-EMBA-2025-441", "DU-EMBA-2025-441"),
                BilingualText("ডিজিটাল লাইব্রেরি", "Digital Library") to BilingualText("এনএফসি অ্যাক্সেস চালু", "NFC Access Enabled")
            ),
            transactions = listOf(
                CardTransaction(
                    "st1",
                    BilingualText("আইসিটি ফেলোশিপ উপবৃত্তি", "ICT Fellowship Stipend"),
                    BilingualText("আইসিটি বিভাগ", "ICT Division"),
                    BilingualText("০৩ ডিসে ২০২৬", "03 Dec 2026"),
                    "+৳ ৪,২০০",
                    true
                ),
                CardTransaction(
                    "st2",
                    BilingualText("মেট্রোরেল স্টুডেন্ট পাস রিচার্জ", "MRT Student Pass Top-Up"),
                    BilingualText("ডিএমটিসিএল র‍্যাপিড পাস", "DMTCL Rapid Pass"),
                    BilingualText("২৫ নভে ২০২৬", "25 Nov 2026"),
                    "-৳ ৫০০",
                    false
                )
            )
        ),
        WalletCard(
            id = "card_driving",
            category = CardCategory.DRIVING_LICENSE,
            title = BilingualText("ড্রাইভিং লাইসেন্স", "Driving License"),
            issuer = BilingualText("বিআরটিএ • BRTA Smart Card", "Bangladesh Road Transport Authority"),
            cardNumber = "DM0048291CL0004",
            status = CardStatus.EXPIRING_SOON,
            statusLabel = BilingualText("৪২ দিনে মেয়াদ শেষ", "Expires in 42 Days"),
            balanceOrHighlightLabel = BilingualText("যানবাহন শ্রেণি ও পয়েন্ট", "Vehicle Class & Points"),
            balanceOrHighlightValue = BilingualText("হালকা ও মোটরসাইকেল • ০ পেনাল্টি", "Light & Motorcycle • 0 Pts"),
            expiryDate = BilingualText("২৪ জানু ২০২৭", "24 Jan 2027"),
            gradientStart = Color(0xFF334155),
            gradientEnd = Color(0xFF0F172A),
            accentColor = Color(0xFFF59E0B),
            details = listOf(
                BilingualText("লাইসেন্স ধরন", "License Type") to BilingualText("অপেশাদার (Non-Professional)", "Non-Professional"),
                BilingualText("ইস্যু সার্কেল", "Issuing Circle") to BilingualText("মিরপুর বিআরটিএ মেট্রো-১", "Mirpur BRTA Metro-1"),
                BilingualText("ই-ট্রাফিক স্ট্যাটাস", "e-Traffic Status") to BilingualText("কোনো বকেয়া মামলা নেই", "Zero Pending Citations")
            ),
            transactions = listOf(
                CardTransaction(
                    "dt1",
                    BilingualText("নবায়ন প্রাক-অনুমোদন", "Renewal Pre-Verification"),
                    BilingualText("বিআরটিএ সার্ভিস পোর্টাল", "BRTA Service Portal"),
                    BilingualText("০৮ ডিসে ২০২৬", "08 Dec 2026"),
                    "প্রস্তুত",
                    true
                )
            )
        ),
        WalletCard(
            id = "card_passport",
            category = CardCategory.EPASSPORT,
            title = BilingualText("ই-পাসপোর্ট", "Bangladesh e-Passport"),
            issuer = BilingualText("ইমিগ্রেশন ও পাসপোর্ট অধিদপ্তর", "Dept. of Immigration & Passports"),
            cardNumber = "A14892034",
            status = CardStatus.ACTIVE,
            statusLabel = BilingualText("ই-গেট সক্রিয়", "e-Gate Active"),
            balanceOrHighlightLabel = BilingualText("পাসপোর্ট ধরন ও মেয়াদ", "Type & Validity"),
            balanceOrHighlightValue = BilingualText("৬৪ পৃষ্ঠা • ১০ বছর মেয়াদী", "64 Pages • 10-Year Validity"),
            expiryDate = BilingualText("১৫ আগস্ট ২০৩৩", "15 Aug 2033"),
            gradientStart = Color(0xFF064E3B),
            gradientEnd = Color(0xFF022C22),
            accentColor = Color(0xFFD4A33A),
            details = listOf(
                BilingualText("ইস্যু স্থান", "Place of Issue") to BilingualText("আগারগাঁও, ঢাকা", "Agargaon, Dhaka"),
                BilingualText("বায়োমেট্রিক চিপ", "ICAO Chip") to BilingualText("সক্রিয় (NFC সমর্থিত)", "Active (NFC Enabled)"),
                BilingualText("সর্বশেষ ভ্রমণ", "Last Transit") to BilingualText("হযরত শাহজালাল ই-গেট", "HSIA Automated e-Gate")
            ),
            transactions = listOf(
                CardTransaction(
                    "pt1",
                    BilingualText("ই-গেট ইমিগ্রেশন ক্লিয়ারেন্স", "HSIA e-Gate Clearance"),
                    BilingualText("ঢাকা আন্তর্জাতিক বিমানবন্দর", "Dhaka Intl. Airport"),
                    BilingualText("১২ অক্টো ২০২৬", "12 Oct 2026"),
                    "সম্পন্ন",
                    true
                )
            )
        ),
        WalletCard(
            id = "card_birth",
            category = CardCategory.BIRTH_CERTIFICATE,
            title = BilingualText("ডিজিটাল জন্ম নিবন্ধন", "Birth Certificate"),
            issuer = BilingualText("রেজিস্ট্রার জেনারেল • BDRIS", "Office of Registrar General"),
            cardNumber = "19922694851034721",
            status = CardStatus.VERIFIED,
            statusLabel = BilingualText("ডিজিটাল সনদ", "Digitally Verified"),
            balanceOrHighlightLabel = BilingualText("নিবন্ধন কার্যালয়", "Registrar Office"),
            balanceOrHighlightValue = BilingualText("ডিএনসিসি অঞ্চল-১, ঢাকা", "DNCC Zone-1, Dhaka"),
            expiryDate = BilingualText("স্থায়ী সনদ", "Permanent"),
            gradientStart = Color(0xFF047857),
            gradientEnd = Color(0xFF065F46),
            accentColor = Color(0xFF34D399),
            details = listOf(
                BilingualText("জন্মস্থান", "Place of Birth") to BilingualText("ঢাকা, বাংলাদেশ", "Dhaka, Bangladesh"),
                BilingualText("বই ও পৃষ্ঠা নং", "Register Book") to BilingualText("BDRIS-ONLINE-1992", "BDRIS-ONLINE-1992"),
                BilingualText("কিউআর সত্যতা", "QR Authenticity") to BilingualText("কেন্দ্রীয় সার্ভারের সাথে যুক্ত", "Synced with Central Registry")
            ),
            transactions = listOf(
                CardTransaction(
                    "bt1",
                    BilingualText("ই-পাসপোর্ট ক্রস-যাচাই", "e-Passport Cross-Check"),
                    BilingualText("ডিআইপি ভেরিফিকেশন", "DIP Auto Verification"),
                    BilingualText("১৬ আগস্ট ২০২৩", "16 Aug 2023"),
                    "সফল",
                    true
                )
            )
        ),
        WalletCard(
            id = "card_trade",
            category = CardCategory.TRADE_LICENSE,
            title = BilingualText("ট্রেড লাইসেন্স", "Digital Trade License"),
            issuer = BilingualText("ঢাকা উত্তর সিটি কর্পোরেশন", "Dhaka North City Corporation"),
            cardNumber = "TRAD/DNCC/048291/2026",
            status = CardStatus.EXPIRING_SOON,
            statusLabel = BilingualText("১৮ দিনে মেয়াদ শেষ", "Expires in 18 Days"),
            balanceOrHighlightLabel = BilingualText("প্রতিষ্ঠানের নাম", "Business Entity"),
            balanceOrHighlightValue = BilingualText("সবুজ টেকনোলজিস বিডি", "Sobuj Technologies BD"),
            expiryDate = BilingualText("৩১ ডিসে ২০২৬", "31 Dec 2026"),
            gradientStart = Color(0xFF581C87),
            gradientEnd = Color(0xFF3B0764),
            accentColor = Color(0xFFC084FC),
            details = listOf(
                BilingualText("ব্যবসার ধরন", "Business Category") to BilingualText("সফটওয়্যার ও আইটি সেবা", "Software & IT Services"),
                BilingualText("ই-টিআইএন সংযুক্ত", "Linked e-TIN") to BilingualText("5419-8820-3104 (NBR)", "5419-8820-3104 (NBR)"),
                BilingualText("নবায়ন ফি", "Renewal Fee") to BilingualText("৳ ৩,৪৫০ (ভ্যাটসহ)", "৳ 3,450 (incl. VAT)")
            ),
            transactions = listOf(
                CardTransaction(
                    "tt1",
                    BilingualText("অর্থবছর ২০২৫-২৬ নবায়ন", "FY 2025-26 Renewal Paid"),
                    BilingualText("ডিএনসিসি ই-পেমেন্ট", "DNCC e-Payment"),
                    BilingualText("২৮ ডিসে ২০২৫", "28 Dec 2025"),
                    "-৳ ৩,৪৫০",
                    false
                )
            )
        )
    )

    val ministries: List<MinistryInfo> = listOf(
        MinistryInfo(MinistryId.ALL, BilingualText("সব মন্ত্রণালয়", "All Ministries"), BilingualText("সব", "All"), Color(0xFF006A4E)),
        MinistryInfo(MinistryId.HEALTH, BilingualText("স্বাস্থ্য ও পরিবার কল্যাণ", "Ministry of Health"), BilingualText("স্বাস্থ্য", "Health"), Color(0xFF0F766E)),
        MinistryInfo(MinistryId.AGRICULTURE, BilingualText("কৃষি মন্ত্রণালয়", "Ministry of Agriculture"), BilingualText("কৃষি", "Agriculture"), Color(0xFF15803D)),
        MinistryInfo(MinistryId.EDUCATION, BilingualText("শিক্ষা মন্ত্রণালয়", "Ministry of Education"), BilingualText("শিক্ষা", "Education"), Color(0xFF1D4ED8)),
        MinistryInfo(MinistryId.HOME_AFFAIRS, BilingualText("স্বরাষ্ট্র মন্ত্রণালয়", "Ministry of Home Affairs"), BilingualText("স্বরাষ্ট্র", "Home Affairs"), Color(0xFF991B1B)),
        MinistryInfo(MinistryId.FINANCE, BilingualText("অর্থ মন্ত্রণালয় ও এনবিআর", "Ministry of Finance & NBR"), BilingualText("অর্থ", "Finance"), Color(0xFFB45309)),
        MinistryInfo(MinistryId.ICT, BilingualText("তথ্য ও যোগাযোগ প্রযুক্তি", "ICT Division"), BilingualText("আইসিটি", "ICT"), Color(0xFF6D28D9)),
        MinistryInfo(MinistryId.LAND, BilingualText("ভূমি মন্ত্রণালয়", "Ministry of Land"), BilingualText("ভূমি", "Land"), Color(0xFF047857)),
        MinistryInfo(MinistryId.TRANSPORT, BilingualText("সড়ক পরিবহন ও বিআরটিএ", "Transport & BRTA"), BilingualText("পরিবহন", "Transport"), Color(0xFF334155))
    )

    val govServices: List<GovService> = listOf(
        GovService(
            id = "srv_land_khatian",
            ministryId = MinistryId.LAND,
            title = BilingualText("জমির খতিয়ান ও ই-পর্চা", "Land Khatian & e-Porcha"),
            description = BilingualText("ডিজিটাল আরএস/বিএস খতিয়ান অনুসন্ধান ও সার্টিফাইড কপি আবেদন", "Search digital RS/BS khatian records & request certified copy"),
            fee = BilingualText("৳ ১০০", "৳ 100"),
            processingTime = BilingualText("তাৎক্ষণিক ডিজিটাল কপি", "Instant Digital Copy"),
            isInstant = true
        ),
        GovService(
            id = "srv_tax_return",
            ministryId = MinistryId.FINANCE,
            title = BilingualText("আয়কর ই-রিটার্ন দাখিল", "Tax e-Return & PSR"),
            description = BilingualText("এনবিআর আয়কর রিটার্ন দাখিল ও তাৎক্ষণিক প্রাপ্তিস্বীকার সনদ", "File NBR e-Return and download instant Proof of Submission"),
            fee = BilingualText("বিনামূল্যে", "Free"),
            processingTime = BilingualText("তাৎক্ষণিক", "Instant"),
            isInstant = true
        ),
        GovService(
            id = "srv_passport_renew",
            ministryId = MinistryId.HOME_AFFAIRS,
            title = BilingualText("ই-পাসপোর্ট নবায়ন", "e-Passport Renewal"),
            description = BilingualText("এনআইডি তথ্য স্বয়ংক্রিয়ভাবে যুক্ত করে দ্রুত পাসপোর্ট নবায়ন", "Fast-track renewal auto-filled with verified BanglaID credentials"),
            fee = BilingualText("৳ ৫,৭৫০", "৳ 5,750"),
            processingTime = BilingualText("৭–১৫ কর্মদিবস", "7–15 Working Days")
        ),
        GovService(
            id = "srv_driving_renew",
            ministryId = MinistryId.TRANSPORT,
            title = BilingualText("ড্রাইভিং লাইসেন্স নবায়ন", "Driving License Renewal"),
            description = BilingualText("বিআরটিএ স্মার্ট কার্ড নবায়ন ও ডিজিটাল ই-লাইসেন্স ইস্যু", "BRTA smart card renewal with immediate digital e-License"),
            fee = BilingualText("৳ ৪,১৫২", "৳ 4,152"),
            processingTime = BilingualText("৫ কর্মদিবস", "5 Working Days")
        ),
        GovService(
            id = "srv_birth_reg",
            ministryId = MinistryId.HOME_AFFAIRS,
            title = BilingualText("জন্ম নিবন্ধন সংশোধন ও যাচাই", "Birth Registration & Verify"),
            description = BilingualText("বিডিআরআইএস অনলাইন জন্ম নিবন্ধন সনদ যাচাই ও প্রতিলিপি", "Verify BDRIS birth registration and request bilingual copy"),
            fee = BilingualText("৳ ৫০", "৳ 50"),
            processingTime = BilingualText("২ কর্মদিবস", "2 Working Days")
        ),
        GovService(
            id = "srv_voter_info",
            ministryId = MinistryId.ICT,
            title = BilingualText("ভোটার এলাকা ও কেন্দ্র তথ্য", "Voter Info & Polling Center"),
            description = BilingualText("নির্বাচন কমিশনের হালনাগাদ ভোটার তালিকা ও কেন্দ্রের অবস্থান", "Election Commission verified voter constituency & center lookup"),
            fee = BilingualText("বিনামূল্যে", "Free"),
            processingTime = BilingualText("তাৎক্ষণিক", "Instant"),
            isInstant = true
        ),
        GovService(
            id = "srv_vaccine",
            ministryId = MinistryId.HEALTH,
            title = BilingualText("টিকা সনদ ও স্বাস্থ্য রেকর্ড", "Vaccine Records & Surokkha"),
            description = BilingualText("আন্তর্জাতিক ভ্রমণ ও চিকিৎসার জন্য কিউআর-যুক্ত টিকা সনদ", "QR-verified immunization certificates & health history"),
            fee = BilingualText("বিনামূল্যে", "Free"),
            processingTime = BilingualText("তাৎক্ষণিক", "Instant"),
            isInstant = true
        ),
        GovService(
            id = "srv_agri_subsidy",
            ministryId = MinistryId.AGRICULTURE,
            title = BilingualText("কৃষি ভর্তুকি ও বীজ সহায়তা", "Agriculture Subsidy Portal"),
            description = BilingualText("বোরো ও আমন মৌসুমের সার, বীজ এবং যন্ত্রপাতি ভর্তুকি আবেদন", "Apply for Boro/Aman seed, fertilizer & machinery subsidy"),
            fee = BilingualText("বিনামূল্যে", "Free"),
            processingTime = BilingualText("৩ কর্মদিবস", "3 Working Days")
        ),
        GovService(
            id = "srv_cert_verify",
            ministryId = MinistryId.EDUCATION,
            title = BilingualText("একাডেমিক সনদ যাচাই", "Certificate Verification"),
            description = BilingualText("এসএসসি, এইচএসসি ও বিশ্ববিদ্যালয় সনদের ডিজিটাল সত্যায়ন", "Instant digital attestation for SSC, HSC & university degrees"),
            fee = BilingualText("৳ ২০০", "৳ 200"),
            processingTime = BilingualText("তাৎক্ষণিক", "Instant"),
            isInstant = true
        ),
        GovService(
            id = "srv_police_clearance",
            ministryId = MinistryId.HOME_AFFAIRS,
            title = BilingualText("পুলিশ ক্লিয়ারেন্স সনদ", "Police Clearance Certificate"),
            description = BilingualText("বিদেশ গমন ও চাকরির জন্য অনলাইন পুলিশ ক্লিয়ারেন্স", "Online police clearance synced with e-Passport & NID"),
            fee = BilingualText("৳ ৫০০", "৳ 500"),
            processingTime = BilingualText("৭ কর্মদিবস", "7 Working Days")
        )
    )

    val initialApplications: List<ServiceApplication> = listOf(
        ServiceApplication(
            id = "app_1",
            trackingNumber = "LND-2026-88412",
            serviceTitle = BilingualText("জমির খতিয়ান সার্টিফাইড কপি", "Certified Land Khatian Copy"),
            ministryName = BilingualText("ভূমি মন্ত্রণালয়", "Ministry of Land"),
            submittedDate = BilingualText("১০ ডিসে ২০২৬", "10 Dec 2026"),
            stage = ApplicationStage.READY_FOR_DOWNLOAD,
            stageLabel = BilingualText("ডাউনলোডের জন্য প্রস্তুত", "Ready for Download"),
            progress = 1.0f
        ),
        ServiceApplication(
            id = "app_2",
            trackingNumber = "BRTA-2026-51904",
            serviceTitle = BilingualText("ড্রাইভিং লাইসেন্স নবায়ন", "Driving License Renewal"),
            ministryName = BilingualText("সড়ক পরিবহন ও বিআরটিএ", "Transport & BRTA"),
            submittedDate = BilingualText("০৮ ডিসে ২০২৬", "08 Dec 2026"),
            stage = ApplicationStage.UNDER_REVIEW,
            stageLabel = BilingualText("বায়োমেট্রিক যাচাই চলছে", "Biometric Review"),
            progress = 0.65f
        ),
        ServiceApplication(
            id = "app_3",
            trackingNumber = "NBR-2026-10934",
            serviceTitle = BilingualText("আয়কর ই-রিটার্ন ২০২৬-২৭", "Tax e-Return FY 2026-27"),
            ministryName = BilingualText("অর্থ মন্ত্রণালয় ও এনবিআর", "Finance & NBR"),
            submittedDate = BilingualText("২৯ নভে ২০২৬", "29 Nov 2026"),
            stage = ApplicationStage.APPROVED,
            stageLabel = BilingualText("অনুমোদিত • সনদ যুক্ত", "Approved • PSR Issued"),
            progress = 1.0f
        )
    )

    val initialApprovalRequests: List<ApprovalRequest> = listOf(
        ApprovalRequest(
            id = "req_brac",
            organizationBn = "ব্র্যাক ব্যাংক পিএলসি",
            organizationEn = "BRAC Bank PLC",
            categoryTag = BilingualText("ব্যাংকিং • বাংলাদেশ ব্যাংক অনুমোদিত", "Banking • BB Licensed"),
            purpose = BilingualText(
                "ব্র্যাক ব্যাংক ডিজিটাল সঞ্চয়ী হিসাব খোলার জন্য আপনার যাচাইকৃত পরিচয় তথ্য চায়",
                "BRAC Bank wants your verified identity to open a digital savings account"
            ),
            requestedAt = BilingualText("২ মিনিট আগে", "2 mins ago"),
            expiresIn = BilingualText("১৪ মি. বাকি", "14m left"),
            verifiedEntityCode = "BB-FIN-0041",
            accentColor = Color(0xFF005DAA),
            fields = listOf(
                SharedDataField(BilingualText("পূর্ণ নাম (বাংলা ও ইংরেজি)", "Full Name (BN & EN)"), "Tanvir Ahmed Chowdhury"),
                SharedDataField(BilingualText("জাতীয় পরিচয়পত্র নম্বর", "NID Number"), "1992 2694 **** 34721", isSensitive = true),
                SharedDataField(BilingualText("যাচাইকৃত ছবি", "Verified Portrait Photo"), "Smart ID Biometric Photo"),
                SharedDataField(BilingualText("জন্ম তারিখ", "Date of Birth"), "14 Mar 1992"),
                SharedDataField(BilingualText("বর্তমান ঠিকানা", "Present Address"), "Dhanmondi, Dhaka-1209")
            )
        ),
        ApprovalRequest(
            id = "req_gp",
            organizationBn = "গ্রামীণফোন লিমিটেড",
            organizationEn = "Grameenphone Ltd.",
            categoryTag = BilingualText("টেলিকম • বিটিআরসি যাচাইকৃত", "Telecom • BTRC Verified"),
            purpose = BilingualText(
                "নতুন বায়োমেট্রিক সিম ক্রয় ও নিবন্ধনের জন্য এনআইডি টোকেন অনুরোধ",
                "Grameenphone SIM purchase & BTRC biometric registration verification"
            ),
            requestedAt = BilingualText("১৮ মিনিট আগে", "18 mins ago"),
            expiresIn = BilingualText("৪২ মি. বাকি", "42m left"),
            verifiedEntityCode = "BTRC-TEL-017",
            accentColor = Color(0xFF0078CF),
            fields = listOf(
                SharedDataField(BilingualText("পূর্ণ নাম", "Full Name"), "Tanvir Ahmed Chowdhury"),
                SharedDataField(BilingualText("এনআইডি নম্বর", "NID Number"), "1992 2694 **** 34721", isSensitive = true),
                SharedDataField(BilingualText("বায়োমেট্রিক ম্যাচ টোকেন", "Biometric Match Token"), "Zero-Knowledge Verified Hash"),
                SharedDataField(BilingualText("নিবন্ধিত সিম সংখ্যা যাচাই", "Active SIM Quota Check"), "Eligible (3 / 15 SIMs)")
            )
        ),
        ApprovalRequest(
            id = "req_square",
            organizationBn = "স্কয়ার হাসপাতাল ঢাকা",
            organizationEn = "Square Hospital Dhaka",
            categoryTag = BilingualText("স্বাস্থ্যসেবা • DGHS নিবন্ধিত", "Healthcare • DGHS Registered"),
            purpose = BilingualText(
                "হাসপাতালে ভর্তি ও জরুরি স্বাস্থ্য প্রোফাইল সংযুক্তির জন্য পরিচয় যাচাই",
                "Square Hospital admission & emergency medical profile verification"
            ),
            requestedAt = BilingualText("১ ঘণ্টা আগে", "1 hour ago"),
            expiresIn = BilingualText("২ ঘণ্টা বাকি", "2h left"),
            verifiedEntityCode = "DGHS-HSP-209",
            accentColor = Color(0xFF0F766E),
            fields = listOf(
                SharedDataField(BilingualText("পূর্ণ নাম ও জন্ম তারিখ", "Full Name & DOB"), "Tanvir Ahmed Chowdhury • 14 Mar 1992"),
                SharedDataField(BilingualText("জাতীয় স্বাস্থ্য আইডি", "National Health ID"), "HID-BD-8820-1149"),
                SharedDataField(BilingualText("রক্তের গ্রুপ", "Blood Group"), "B+"),
                SharedDataField(BilingualText("জরুরি যোগাযোগ নম্বর", "Emergency Contact"), "Salma Begum (+880 1712-901204)"),
                SharedDataField(BilingualText("টিকা ও অ্যালার্জি সারসংক্ষেপ", "Vaccine & Allergy Summary"), "4 Doses • No Allergies")
            )
        )
    )

    val extraDemoRequests: List<ApprovalRequest> = listOf(
        ApprovalRequest(
            id = "req_bkash",
            organizationBn = "বিকাশ লিমিটেড",
            organizationEn = "bKash Limited",
            categoryTag = BilingualText("এমএফএস • বাংলাদেশ ব্যাংক", "MFS • Bangladesh Bank"),
            purpose = BilingualText(
                "মাসিক ওয়ালেট লিমিট বৃদ্ধির জন্য তাৎক্ষণিক ই-কেওয়াইসি যাচাই",
                "Instant e-KYC verification for monthly wallet limit upgrade"
            ),
            requestedAt = BilingualText("এইমাত্র", "Just now"),
            expiresIn = BilingualText("১৫ মি. বাকি", "15m left"),
            verifiedEntityCode = "BB-MFS-001",
            accentColor = Color(0xFFE2136E),
            fields = listOf(
                SharedDataField(BilingualText("পূর্ণ নাম", "Full Name"), "Tanvir Ahmed Chowdhury"),
                SharedDataField(BilingualText("এনআইডি নম্বর", "NID Number"), "1992 2694 **** 34721", isSensitive = true),
                SharedDataField(BilingualText("যাচাইকৃত ছবি", "Verified Photo"), "Smart ID Biometric Photo")
            )
        ),
        ApprovalRequest(
            id = "req_sonali",
            organizationBn = "সোনালী ব্যাংক পিএলসি",
            organizationEn = "Sonali Bank PLC",
            categoryTag = BilingualText("রাষ্ট্রায়ত্ত ব্যাংক", "State Commercial Bank"),
            purpose = BilingualText(
                "সঞ্চয়পত্র ক্রয় ও সরকারি ট্রেজারি লিংকের জন্য পরিচয় যাচাই",
                "Verified identity for National Savings Certificate (Sanchaypatra)"
            ),
            requestedAt = BilingualText("এইমাত্র", "Just now"),
            expiresIn = BilingualText("৩০ মি. বাকি", "30m left"),
            verifiedEntityCode = "BB-GOV-002",
            accentColor = Color(0xFF006A4E),
            fields = listOf(
                SharedDataField(BilingualText("পূর্ণ নাম ও এনআইডি", "Full Name & NID"), "Tanvir Ahmed Chowdhury • 1992...34721", isSensitive = true),
                SharedDataField(BilingualText("ই-টিআইএন নম্বর", "e-TIN Number"), "5419-8820-3104"),
                SharedDataField(BilingualText("স্থায়ী ঠিকানা", "Permanent Address"), "Dhanmondi, Dhaka-1209")
            )
        )
    )

    val initialAuditLogs: List<AuditLogEntry> = listOf(
        AuditLogEntry(
            id = "aud_1",
            referenceId = "BID-LOG-90412",
            organizationBn = "জাতীয় রাজস্ব বোর্ড (NBR)",
            organizationEn = "National Board of Revenue (NBR)",
            purpose = BilingualText("আয়কর ই-রিটার্ন স্বয়ংক্রিয় লগইন", "Tax e-Return SSO Login"),
            actionStatus = ApprovalStatus.APPROVED,
            timestamp = BilingualText("০৯ ডিসে ২০২৬ • ১১:২৪ AM", "09 Dec 2026 • 11:24 AM"),
            sharedFieldsSummary = BilingualText("নাম, এনআইডি, ই-টিআইএন", "Name, NID, e-TIN")
        ),
        AuditLogEntry(
            id = "aud_2",
            referenceId = "BID-LOG-89941",
            organizationBn = "বিমান বাংলাদেশ এয়ারলাইন্স",
            organizationEn = "Biman Bangladesh Airlines",
            purpose = BilingualText("ই-পাসপোর্ট ডিজিটাল চেক-ইন", "e-Passport Digital Check-In"),
            actionStatus = ApprovalStatus.APPROVED,
            timestamp = BilingualText("০৪ ডিসে ২০২৬ • ০৬:৪৫ PM", "04 Dec 2026 • 06:45 PM"),
            sharedFieldsSummary = BilingualText("নাম, পাসপোর্ট নম্বর, জন্ম তারিখ", "Name, Passport No, DOB")
        ),
        AuditLogEntry(
            id = "aud_3",
            referenceId = "BID-LOG-88210",
            organizationBn = "অজানা তৃতীয়-পক্ষ বিজ্ঞাপন সংস্থা",
            organizationEn = "Unverified Marketing Portal",
            purpose = BilingualText("প্রোফাইল ও ঠিকানা অ্যাক্সেস অনুরোধ", "Profile & Address Access Request"),
            actionStatus = ApprovalStatus.DENIED,
            timestamp = BilingualText("২৭ নভে ২০২৬ • ০৩:১২ PM", "27 Nov 2026 • 03:12 PM"),
            sharedFieldsSummary = BilingualText("কোনো তথ্য শেয়ার করা হয়নি", "No data shared")
        )
    )

    val initialNotifications: List<AppNotification> = listOf(
        AppNotification(
            id = "not_1",
            type = NotificationType.ALLOWANCE_CREDITED,
            title = BilingualText("কৃষি ভর্তুকি ভাতা জমা হয়েছে", "Agriculture Allowance Credited"),
            body = BilingualText(
                "বোরো মৌসুমের ৳ ৫,০০০ সরকারি ভর্তুকি আপনার কৃষক কার্ডে সফলভাবে জমা হয়েছে।",
                "৳ 5,000 Boro seasonal subsidy has been credited to your Krishok Smart Card."
            ),
            timeAgo = BilingualText("১ ঘণ্টা আগে", "1h ago"),
            isRead = false,
            badgeText = BilingualText("+৳ ৫,০০০ ভাতা", "+৳ 5,000 Credited")
        ),
        AppNotification(
            id = "not_2",
            type = NotificationType.EXPIRY_ALERT,
            title = BilingualText("ট্রেড লাইসেন্সের মেয়াদ ১৮ দিনে শেষ", "Trade License Expires in 18 Days"),
            body = BilingualText(
                "সবুজ টেকনোলজিস বিডি-এর ডিএনসিসি ট্রেড লাইসেন্স ৩১ ডিসেম্বর ২০২৬ তারিখে মেয়াদোত্তীর্ণ হবে।",
                "DNCC Trade License for Sobuj Technologies BD expires on 31 Dec 2026."
            ),
            timeAgo = BilingualText("৩ ঘণ্টা আগে", "3h ago"),
            isRead = false,
            badgeText = BilingualText("জরুরি নবায়ন", "Urgent Renewal")
        ),
        AppNotification(
            id = "not_3",
            type = NotificationType.APPROVAL_SECURITY,
            title = BilingualText("নতুন পরিচয় অনুমোদন অনুরোধ", "New Identity Approval Request"),
            body = BilingualText(
                "ব্র্যাক ব্যাংক পিএলসি আপনার যাচাইকৃত পরিচয় তথ্য ব্যবহারের অনুমতি চেয়েছে।",
                "BRAC Bank PLC requested permission to access your verified identity."
            ),
            timeAgo = BilingualText("২ মিনিট আগে", "2m ago"),
            isRead = false,
            badgeText = BilingualText("অনুমোদন অপেক্ষমাণ", "Action Needed")
        ),
        AppNotification(
            id = "not_4",
            type = NotificationType.EXPIRY_ALERT,
            title = BilingualText("ড্রাইভিং লাইসেন্স নবায়ন স্মারক", "Driving License Renewal Reminder"),
            body = BilingualText(
                "আপনার বিআরটিএ ড্রাইভিং লাইসেন্সের মেয়াদ ৪২ দিন বাকি। অনলাইন নবায়ন চালু আছে।",
                "Your BRTA Driving License expires in 42 days. Online renewal is available."
            ),
            timeAgo = BilingualText("১ দিন আগে", "1d ago"),
            isRead = true,
            badgeText = BilingualText("৪২ দিন বাকি", "42 Days Left")
        ),
        AppNotification(
            id = "not_5",
            type = NotificationType.SERVICE_UPDATE,
            title = BilingualText("জমির খতিয়ান ডাউনলোডের জন্য প্রস্তুত", "Land Khatian Ready to Download"),
            body = BilingualText(
                "আবেদন নং LND-2026-88412 এর ডিজিটাল সার্টিফাইড কপি প্রস্তুত হয়েছে।",
                "Digital certified copy for application LND-2026-88412 is now ready."
            ),
            timeAgo = BilingualText("২ দিন আগে", "2d ago"),
            isRead = true
        )
    )

    val initialPendingBills: List<PendingBill> = listOf(
        PendingBill(
            id = "bill_desco",
            category = PaymentCategory.UTILITY_BILL,
            title = BilingualText("ডেসকো বিদ্যুৎ বিল", "DESCO Electricity Bill"),
            provider = BilingualText("ঢাকা ইলেকট্রিক সাপ্লাই কো.", "Dhaka Electric Supply Co."),
            referenceNo = "DESCO-49021844",
            amountBdt = 2840,
            dueDate = BilingualText("২০ ডিসে ২০২৬", "20 Dec 2026")
        ),
        PendingBill(
            id = "bill_titas",
            category = PaymentCategory.UTILITY_BILL,
            title = BilingualText("তিতাস গ্যাস মাসিক বিল", "Titas Gas Monthly Bill"),
            provider = BilingualText("তিতাস গ্যাস টি অ্যান্ড ডি", "Titas Gas T&D PLC"),
            referenceNo = "TGTD-1120984",
            amountBdt = 1080,
            dueDate = BilingualText("২৫ ডিসে ২০২৬", "25 Dec 2026")
        ),
        PendingBill(
            id = "bill_trade",
            category = PaymentCategory.GOVT_FEE,
            title = BilingualText("ডিএনসিসি ট্রেড লাইসেন্স নবায়ন ফি", "DNCC Trade License Renewal Fee"),
            provider = BilingualText("ঢাকা উত্তর সিটি কর্পোরেশন", "Dhaka North City Corp."),
            referenceNo = "DNCC-TRD-2026-4829",
            amountBdt = 3450,
            dueDate = BilingualText("৩১ ডিসে ২০২৬", "31 Dec 2026")
        ),
        PendingBill(
            id = "bill_land_tax",
            category = PaymentCategory.GOVT_FEE,
            title = BilingualText("ভূমি উন্নয়ন কর (ই-খাজনা)", "Land Development Tax (e-Khajna)"),
            provider = BilingualText("ভূমি মন্ত্রণালয় • ই-নামজারি", "Ministry of Land"),
            referenceNo = "LDT-DHK-993102",
            amountBdt = 650,
            dueDate = BilingualText("৩০ জানু ২০২৭", "30 Jan 2027")
        )
    )

    val initialPaymentTransactions: List<PaymentTransaction> = listOf(
        PaymentTransaction(
            id = "pay_1",
            category = PaymentCategory.ALLOWANCE,
            title = BilingualText("কৃষি ভর্তুকি ভাতা জমা", "Agriculture Subsidy Allowance"),
            subtitle = BilingualText("কৃষি মন্ত্রণালয় • সরাসরি ক্রেডিট", "Ministry of Agriculture • Direct"),
            date = BilingualText("১০ ডিসে ২০২৬", "10 Dec 2026"),
            amountBdt = 5000,
            isCredit = true,
            receiptNo = "E-CHALLAN-992014"
        ),
        PaymentTransaction(
            id = "pay_2",
            category = PaymentCategory.ALLOWANCE,
            title = BilingualText("আইসিটি ফেলোশিপ উপবৃত্তি", "ICT Fellowship Stipend"),
            subtitle = BilingualText("তথ্য ও যোগাযোগ প্রযুক্তি বিভাগ", "ICT Division Disbursement"),
            date = BilingualText("০৩ ডিসে ২০২৬", "03 Dec 2026"),
            amountBdt = 4200,
            isCredit = true,
            receiptNo = "E-CHALLAN-987110"
        ),
        PaymentTransaction(
            id = "pay_3",
            category = PaymentCategory.UTILITY_BILL,
            title = BilingualText("ঢাকা ওয়াসা পানির বিল", "Dhaka WASA Water Bill"),
            subtitle = BilingualText("নভেম্বর ২০২৬ • পরিশোধিত", "November 2026 • Paid"),
            date = BilingualText("২৪ নভে ২০২৬", "24 Nov 2026"),
            amountBdt = 920,
            isCredit = false,
            receiptNo = "EKPAY-771204"
        ),
        PaymentTransaction(
            id = "pay_4",
            category = PaymentCategory.GOVT_FEE,
            title = BilingualText("জমির খতিয়ান সার্টিফাইড কপি ফি", "Land Khatian Certified Copy Fee"),
            subtitle = BilingualText("ই-পর্চা সরকারি চালান", "e-Porcha Govt e-Challan"),
            date = BilingualText("১০ ডিসে ২০২৬", "10 Dec 2026"),
            amountBdt = 100,
            isCredit = false,
            receiptNo = "EKPAY-792411"
        )
    )

    val initialDevices: List<ConnectedDevice> = listOf(
        ConnectedDevice(
            id = "dev_1",
            name = "Google Pixel 8 Pro",
            location = BilingualText("ঢাকা, বাংলাদেশ • বর্তমান ডিভাইস", "Dhaka, Bangladesh • This device"),
            lastActive = BilingualText("এখন সক্রিয়", "Active now"),
            isCurrentDevice = true
        ),
        ConnectedDevice(
            id = "dev_2",
            name = "Samsung Galaxy Tab S9",
            location = BilingualText("ধানমন্ডি, ঢাকা", "Dhanmondi, Dhaka"),
            lastActive = BilingualText("২ দিন আগে", "2 days ago"),
            isCurrentDevice = false
        ),
        ConnectedDevice(
            id = "dev_3",
            name = "myGov Web Portal (Chrome)",
            location = BilingualText("মতিঝিল, ঢাকা", "Motijheel, Dhaka"),
            lastActive = BilingualText("৫ দিন আগে", "5 days ago"),
            isCurrentDevice = false
        )
    )

    // ---- v1.2 demo data: family members + QR verify directory ----
    val defaultFamilyMembers: List<FamilyMember> = listOf(
        FamilyMember(
            id = "fam_mother",
            nameBn = "সালমা বেগম",
            nameEn = "Salma Begum",
            relation = FamilyRelation.MOTHER,
            idNumber = "1965 2694 8510 11223",
            dobEn = "02 Jan 1965",
            bloodGroup = "B+"
        ),
        FamilyMember(
            id = "fam_father",
            nameBn = "মোঃ রফিকুল ইসলাম চৌধুরী",
            nameEn = "Md. Rafiqul Islam Chowdhury",
            relation = FamilyRelation.FATHER,
            idNumber = "1958 2694 8510 44556",
            dobEn = "19 Aug 1958",
            bloodGroup = "O+"
        ),
        FamilyMember(
            id = "fam_sister",
            nameBn = "নুসরাত জাহান চৌধুরী",
            nameEn = "Nusrat Jahan Chowdhury",
            relation = FamilyRelation.SISTER,
            idNumber = "2001 2694 8510 77889",
            dobEn = "07 May 2001",
            bloodGroup = "B-"
        )
    )

    /** Demo directory a scanned BanglaID QR code is checked against. */
    val demoVerifyDirectory: List<VerifiedPerson> = listOf(
        VerifiedPerson(
            nameBn = citizenProfile.nameBn,
            nameEn = citizenProfile.nameEn,
            nidMasked = "1992 •••• •••• 34721",
            dobEn = citizenProfile.dobEn,
            bloodGroup = citizenProfile.bloodGroup,
            addressBn = citizenProfile.addressBn,
            addressEn = citizenProfile.addressEn,
            verificationCode = citizenProfile.verificationHash,
            sourceLabel = BilingualText("আপনার নিজের ডিজিটাল আইডি", "Your own Digital ID")
        ),
        VerifiedPerson(
            nameBn = "আরিফুল ইসলাম",
            nameEn = "Ariful Islam",
            nidMasked = "1988 •••• •••• 90210",
            dobEn = "23 Oct 1988",
            bloodGroup = "A+",
            addressBn = "মিরপুর-১০, ঢাকা-১২১৬",
            addressEn = "Mirpur-10, Dhaka-1216",
            verificationCode = "BID-DEMO-ARIF-90210",
            sourceLabel = BilingualText("ডেমো নাগরিক রেকর্ড", "Demo citizen record")
        ),
        VerifiedPerson(
            nameBn = "ফারহানা আক্তার",
            nameEn = "Farhana Akter",
            nidMasked = "1996 •••• •••• 33445",
            dobEn = "11 Feb 1996",
            bloodGroup = "AB+",
            addressBn = "উত্তরা সেক্টর-৭, ঢাকা-১২৩০",
            addressEn = "Uttara Sector-7, Dhaka-1230",
            verificationCode = "BID-DEMO-FARHANA-33445",
            sourceLabel = BilingualText("ডেমো নাগরিক রেকর্ড", "Demo citizen record")
        )
    )

    // ---- v1.4: expiry / pending work / renew (demo data only) ----

    /** Days from first launch until each card expires; null = lifetime/permanent. */
    val cardExpirySeedDays: Map<String, Int?> = mapOf(
        "card_trade" to 18,
        "card_driving" to 42,
        "card_family" to 365,
        "card_student" to 365,
        "card_krishok" to 540,
        "card_passport" to 2400,
        "card_health" to null,
        "card_birth" to null
    )

    val renewalOptions: Map<String, RenewalOption> = mapOf(
        "card_driving" to RenewalOption("card_driving", 2542, 5, BilingualText("বিআরটিএ", "BRTA")),
        "card_trade" to RenewalOption("card_trade", 3450, 1, BilingualText("ডিএনসিসি", "DNCC")),
        "card_family" to RenewalOption("card_family", 0, 1, BilingualText("টিসিবি", "TCB")),
        "card_student" to RenewalOption("card_student", 200, 1, BilingualText("শিক্ষা মন্ত্রণালয়", "Ministry of Education")),
        "card_krishok" to RenewalOption("card_krishok", 0, 2, BilingualText("কৃষি অধিদপ্তর", "DAE")),
        "card_passport" to RenewalOption("card_passport", 8050, 10, BilingualText("পাসপোর্ট অধিদপ্তর", "DIP"))
    )

    val defaultPendingWork: List<PendingWorkItem> = listOf(
        PendingWorkItem(
            id = "work_brta_renew",
            office = BilingualText("বিআরটিএ (BRTA)", "BRTA"),
            title = BilingualText("ড্রাইভিং লাইসেন্স নবায়ন", "Driving licence renewal"),
            trackingNumber = "BRTA-2026-884120",
            relatedCardId = "card_driving",
            status = PendingWorkStatus.IN_PROGRESS,
            statusLabel = BilingualText("যাচাই চলছে", "Under verification"),
            progress = 0.45f,
            submittedLabel = BilingualText("জমা: ৩ দিন আগে", "Submitted: 3 days ago"),
            lastUpdateLabel = BilingualText("শেষ আপডেট: আজ সকালে", "Last update: this morning"),
            nextStep = BilingualText("মেডিকেল ও পয়েন্ট যাচাই শেষ হলে ফি দিয়ে রিনিউ সম্পন্ন হবে", "After medical & points check, pay the fee to finish renewal"),
            updates = listOf(
                PendingWorkUpdate("wu_brta_2", BilingualText("পয়েন্ট যাচাই সম্পন্ন", "Penalty points checked"), BilingualText("কোনো বকেয়া মামলা পাওয়া যায়নি", "No pending citations found"), BilingualText("আজ সকালে", "This morning")),
                PendingWorkUpdate("wu_brta_1", BilingualText("আবেদন গৃহীত হয়েছে", "Application received"), BilingualText("NID দিয়ে পরিচয় যাচাইকৃত", "Identity verified via NID"), BilingualText("৩ দিন আগে", "3 days ago"))
            )
        ),
        PendingWorkItem(
            id = "work_passport",
            office = BilingualText("পাসপোর্ট অফিস (DIP)", "Passport Office (DIP)"),
            title = BilingualText("ই-পাসপোর্ট ছাপা ও বিতরণ", "e-Passport printing & delivery"),
            trackingNumber = "DIP-2026-551209",
            relatedCardId = "card_passport",
            status = PendingWorkStatus.PRINTING,
            statusLabel = BilingualText("ছাপা চলছে", "Printing"),
            progress = 0.75f,
            submittedLabel = BilingualText("জমা: ১২ দিন আগে", "Submitted: 12 days ago"),
            lastUpdateLabel = BilingualText("শেষ আপডেট: গতকাল", "Last update: yesterday"),
            nextStep = BilingualText("ছাপা শেষ হলে বিতরণের তারিখ SMS ও অ্যাপে জানানো হবে", "Delivery date will be sent by SMS and in-app when printing finishes"),
            updates = listOf(
                PendingWorkUpdate("wu_pp_2", BilingualText("ই-পাসপোর্ট ছাপা শুরু", "e-Passport printing started"), BilingualText("বায়োমেট্রিক চিপে তথ্য লেখা হচ্ছে", "Data being written to biometric chip"), BilingualText("গতকাল", "Yesterday")),
                PendingWorkUpdate("wu_pp_1", BilingualText("পুলিশ ভেরিফিকেশন সম্পন্ন", "Police verification complete"), BilingualText("ঠিকানা যাচাই সফল", "Address verified successfully"), BilingualText("৫ দিন আগে", "5 days ago"))
            )
        ),
        PendingWorkItem(
            id = "work_land_namjari",
            office = BilingualText("ভূমি অফিস", "Land Office"),
            title = BilingualText("নামজারি (মিউটেশন) আবেদন", "Namjari (mutation) application"),
            trackingNumber = "LAND-2026-309811",
            relatedCardId = null,
            status = PendingWorkStatus.WAITING,
            statusLabel = BilingualText("শুনানির অপেক্ষায়", "Waiting for hearing"),
            progress = 0.3f,
            submittedLabel = BilingualText("জমা: ২০ দিন আগে", "Submitted: 20 days ago"),
            lastUpdateLabel = BilingualText("শেষ আপডেট: ২ দিন আগে", "Last update: 2 days ago"),
            nextStep = BilingualText("সহকারী কমিশনারের শুনানির তারিখ জানানো হবে", "Hearing date with Assistant Commissioner will be notified"),
            updates = listOf(
                PendingWorkUpdate("wu_land_1", BilingualText("খতিয়ান যাচাই সম্পন্ন", "Khatian verified"), BilingualText("দলিল ও খতিয়ান মিলেছে", "Deed and khatian matched"), BilingualText("২ দিন আগে", "2 days ago"))
            )
        ),
        PendingWorkItem(
            id = "work_tcb_family",
            office = BilingualText("টিসিবি (TCB)", "TCB"),
            title = BilingualText("ফ্যামিলি কার্ড তথ্য হালনাগাদ", "Family card information update"),
            trackingNumber = "TCB-2026-771204",
            relatedCardId = "card_family",
            status = PendingWorkStatus.IN_PROGRESS,
            statusLabel = BilingualText("তথ্য যাচাই চলছে", "Information being verified"),
            progress = 0.6f,
            submittedLabel = BilingualText("জমা: ৭ দিন আগে", "Submitted: 7 days ago"),
            lastUpdateLabel = BilingualText("শেষ আপডেট: আজ", "Last update: today"),
            nextStep = BilingualText("ডিলার পয়েন্ট নিশ্চিত হলে কার্ডে আপডেট দেখা যাবে", "Card will update once dealer point is confirmed"),
            updates = listOf(
                PendingWorkUpdate("wu_tcb_1", BilingualText("পরিবারের সদস্য যাচাই", "Family members verified"), BilingualText("৪ জন সদস্যের NID মিলেছে", "All 4 members' NID matched"), BilingualText("আজ", "Today"))
            )
        )
    )
}
