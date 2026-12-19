package com.yatrasetu.app.ui.i18n

import com.yatrasetu.app.domain.model.AppLanguage

/**
 * Extended multilingual phrase table (Telugu, Hindi, Tamil) covering every service,
 * planner, checkout, cancellation, profile, community, and help-request string.
 */
object AppTranslations {

    fun translate(english: String, lang: AppLanguage): String {
        if (lang == AppLanguage.ENGLISH) return english
        return extendedPhrases[english]?.get(lang) ?: english
    }

    private fun entry(te: String, hi: String, ta: String): Map<AppLanguage, String> = mapOf(
        AppLanguage.TELUGU to te,
        AppLanguage.HINDI to hi,
        AppLanguage.TAMIL to ta
    )

    private val extendedPhrases: Map<String, Map<AppLanguage, String>> = mapOf(
        // General Actions & Navigation
        "Explore" to entry("అన్వేషించు", "खोजें", "ஆராய்"),
        "Services" to entry("సేవలు", "सेवाएं", "சேவைகள்"),
        "Bookings" to entry("బుకింగ్స్", "बुकिंग", "முன்பதிவு"),
        "Planner" to entry("ప్లానర్", "प्लानर", "திட்டம்"),
        "Cart" to entry("కార్ట్", "कार्ट", "கார்ட்"),
        "Next" to entry("తర్వాత", "आगे", "அடுத்து"),
        "Previous" to entry("మునుపటి", "पिछला", "முந்தைய"),
        "Continue" to entry("కొనసాగించు", "जारी रखें", "தொடரவும்"),
        "Submit" to entry("సమర్పించు", "जमा करें", "சமர்ப்பி"),
        "Confirm" to entry("నిర్ధారించు", "पुष्टि करें", "உறுதிப்படுத்து"),
        "Delete" to entry("తొలగించు", "हटाएं", "நீக்கு"),
        "Remove" to entry("తీసివేయి", "हटाएं", "அகற்று"),
        "Search" to entry("వెతకండి", "खोजें", "தேடு"),
        "Reset" to entry("రీసెట్", "रीसेट", "மீட்டமை"),
        "Copy" to entry("కాపీ", "कॉपी", "நகல்"),
        "View" to entry("చూడు", "देखें", "பார்"),
        "Hide" to entry("దాచు", "छुपाएं", "மறை"),
        "Share" to entry("షేర్", "शेयर", "பகிர்"),
        "Share Ticket" to entry("టికెట్ షేర్", "टिकट शेयर करें", "டிக்கெட் பகிர்"),
        "OK" to entry("సరే", "ठीक है", "சரி"),
        "Cancel" to entry("రద్దు చేయి", "रद्द करें", "ரத்து செய்"),
        "Cancel Ticket" to entry("టికెట్ రద్దు చేయి", "टिकट रद्द करें", "டிக்கெட் ரத்து செய்"),
        "Book Darshan" to entry("దర్శనం బుక్ చేయండి", "दर्शन बुक करें", "தரிசனம் முன்பதிவு"),
        "Add to Yatra" to entry("యాత్రలో చేర్చు", "यात्रा में जोड़ें", "யாத்திரையில் சேர்"),
        "Temple details loading..." to entry("ఆలయ వివరాలు లోడ్ అవుతున్నాయి...", "मंदिर विवरण लोड हो रहा है...", "கோயில் விவரங்கள் ஏற்றப்படுகின்றன..."),
        "Back to Explore" to entry("అన్వేషణకు తిరిగి వెళ్ళండి", "खोज पर वापस जाएं", "முகப்புக்குத் திரும்பு"),
        "Safety & Advisories" to entry("భద్రత & సూచనలు", "सुरक्षा और सलाह", "பாதுகாப்பு & அறிவுரைகள்"),
        "Quick dial & share live location" to entry("త్వరిత కాల్ & లైవ్ లొకేషన్ షేర్", "त्वरित कॉल और लाइव लोकेशन शेयर", "விரைவு அழைப்பு & நேரடி இருப்பிடப் பகிர்வு"),
        "Medical Aid" to entry("వైద్య సహాయం", "चिकित्सा सहायता", "மருத்துவ உதவி"),
        "Wheelchair / Elderly" to entry("వీల్‌చైర్ / వృద్ధుల సహాయం", "व्हीलचेयर / बुजुर्ग सहायता", "சக்கர நாற்காலி / முதியோர் உதவி"),
        "Lost Person / Item" to entry("తప్పిపోయిన వ్యక్తి / వస్తువు", "खोया व्यक्ति / सामान", "காணாமல் போன நபர் / பொருள்"),
        "Crowd Bottleneck" to entry("రద్దీ అడ్డంకి", "भीड़ की समस्या", "கூட்ட நெரிசல்"),
        "Assistance Type" to entry("సహాయ రకం", "सहायता प्रकार", "உதவி வகை"),
        "Gate / Queue / Mandapam Location" to entry("గేట్ / క్యూ / మండపం ప్రదేశం", "गेट / कतार / मंडपम स्थान", "வாயில் / வரிசை / மண்டபம் இடம்"),
        "e.g., Queue Complex Gate 2" to entry("ఉదా., క్యూ కాంప్లెక్స్ గేట్ 2", "उदा., कतार कॉम्प्लेक्स गेट 2", "எ.கா., வரிசை வளாகம் வாயில் 2"),
        "Details (optional)" to entry("వివరాలు (ఐచ్ఛికం)", "विवरण (वैकल्पिक)", "விவரங்கள் (விருப்பத்தேர்வு)"),
        "Active" to entry("యాక్టివ్", "सक्रिय", "செயலில்"),
        "Acknowledged" to entry("స్వీకరించబడింది", "स्वीकृत", "ஏற்றுக்கொள்ளப்பட்டது"),
        "Resolved" to entry("పరిష్కరించబడింది", "हल किया गया", "தீர்க்கப்பட்டது"),
        "Service Details" to entry("సేవా వివరాలు", "सेवा विवरण", "சேவை விவரங்கள்"),
        "Passenger / Guest Manifest" to entry("ప్రయాణికులు / అతిథుల జాబితా", "यात्री / अतिथि सूची", "பயணி / விருந்தினர் பட்டியல்"),
        "Pass" to entry("పాస్", "पास", "பாஸ்"),
        "View Pass" to entry("పాస్ చూడండి", "पास देखें", "பாஸ் பார்"),
        "Your Basket" to entry("మీ కార్ట్", "आपकी टोकरी", "உங்கள் கூடை"),
        "Travellers & Contact" to entry("ప్రయాణికులు & సంప్రదింపు", "यात्री और संपर्क", "பயணிகள் & தொடர்பு"),
        "UPI Checkout" to entry("UPI చెల్లింపు", "UPI भुगतान", "UPI கட்டணம்"),
        "Booking Confirmed" to entry("బుకింగ్ నిర్ధారించబడింది", "बुकिंग की पुष्टि हुई", "முன்பதிவு உறுதிசெய்யப்பட்டது"),
        "Review your bookings, edit details, or continue" to entry("మీ బుకింగ్‌లను సమీక్షించి కొనసాగండి", "अपनी बुकिंग जांचें या आगे बढ़ें", "உங்கள் முன்பதிவுகளைச் சரிபார்த்துத் தொடரவும்"),
        "Enter names for e-tickets & boarding passes" to entry("ఇ-టికెట్ల కోసం పేర్లు నమోదు చేయండి", "ई-टिकट के लिए नाम दर्ज करें", "மின்-டிக்கெட்டுகளுக்கு பெயர்களை உள்ளிடவும்"),
        "Pay securely to" to entry("సురక్షితంగా చెల్లించండి", "सुरक्षित भुगतान करें", "பாதுகாப்பாகச் செலுத்தவும்"),
        "All tickets unlocked and synced" to entry("అన్ని టికెట్లు సింక్ చేయబడ్డాయి", "सभी टिकट अनलॉक और सिंक हो गए", "அனைத்து டிக்கெட்டுகளும் ஒத்திசைக்கப்பட்டன"),
        "Next: Travellers" to entry("తర్వాత: ప్రయాణికులు", "आगे: यात्री", "அடுத்து: பயணிகள்"),
        "Confirm Free Pass" to entry("ఉచిత పాస్ నిర్ధారించండి", "मुफ़्त पास की पुष्टि करें", "இலவச பாஸை உறுதிப்படுத்து"),
        "Pay" to entry("చెల్లించండి", "भुगतान करें", "செலுத்து"),

        // Service Booking Forms
        "Select Temple" to entry("ఆలయాన్ని ఎంచుకోండి", "मंदिर चुनें", "கோயிலைத் தேர்ந்தெடுக்கவும்"),
        "Select Date" to entry("తేదీని ఎంచుకోండి", "तारीख चुनें", "தேதியைத் தேர்ந்தெடுக்கவும்"),
        "Travel Date" to entry("ప్రయాణ తేదీ", "यात्रा तिथि", "பயணத் தேதி"),
        "Start Date" to entry("ప్రారంభ తేదీ", "प्रारंभ तिथि", "தொடக்கத் தேதி"),
        "Devotees" to entry("భక్తులు", "श्रद्धालु", "பக்தர்கள்"),
        "Passengers" to entry("ప్రయాణికులు", "यात्री", "பயணிகள்"),
        "Guests" to entry("అతిథులు", "मेहमान", "விருந்தினர்கள்"),
        "Nights" to entry("రాత్రులు", "रातें", "இரவுகள்"),
        "Senior Citizen Priority" to entry("సీనియర్ సిటిజన్ ప్రాధాన్యత", "वरिष्ठ नागरिक प्राथमिकता", "மூத்த குடிமக்கள் முன்னுரிமை"),
        "Live Darshan Slots" to entry("లైవ్ దర్శన స్లాట్లు", "लाइव दर्शन स्लॉट", "நேரடி தரிசன நேரங்கள்"),
        "Book Darshan Pass" to entry("దర్శన పాస్ బుక్ చేయండి", "दर्शन पास बुक करें", "தரிசன பாஸ் முன்பதிவு"),
        "From City" to entry("బయలుదేరే నగరం", "कहाँ से", "புறப்படும் ஊர்"),
        "To City" to entry("చేరుకునే నగరం", "कहाँ तक", "சேரும் ஊர்"),
        "Class" to entry("తరగతి", "श्रेणी", "வகுப்பு"),
        "Vehicle Type" to entry("వాహన రకం", "वाहन प्रकार", "வாகன வகை"),
        "Pickup" to entry("పికప్", "पिकअप", "எடுக்கும் இடம்"),
        "Drop" to entry("డ్రాప్", "ड्रॉप", "இறங்கும் இடம்"),
        "Pure Veg" to entry("స్వచ్ఛమైన శాకాహారం", "शुद्ध शाकाहारी", "சுத்த சைவம்"),
        "Senior Friendly" to entry("వృద్ధులకు అనుకూలం", "वरिष्ठ अनुकूल", "மூத்தோருக்கு ஏற்றது"),
        "Free Entry" to entry("ఉచిత ప్రవేశం", "निःशुल्क प्रवेश", "இலவச அனுமதி"),

        // Trip Planner Wizard & Itinerary
        "1. Origin City & Start Date" to entry("1. బయలుదేరే నగరం & ప్రారంభ తేదీ", "1. प्रारंभिक शहर और तिथि", "1. புறப்படும் ஊர் & தேதி"),
        "Starting city" to entry("బయలుదేరే నగరం", "प्रारंभिक शहर", "புறப்படும் ஊர்"),
        "Start Date (Calendar)" to entry("ప్రారంభ తేదీ (క్యాలెండర్)", "प्रारंभ तिथि (कैलेंडर)", "தொடக்கத் தேதி (நாட்காட்டி)"),
        "Calendar" to entry("క్యాలెండర్", "कैलेंडर", "நாட்காட்டி"),
        "Live Route & Travel Paths" to entry("లైవ్ రూట్ & ప్రయాణ మార్గాలు", "लाइव रूट और यात्रा मार्ग", "நேரடி வழித்தடம் & பாதை"),
        "Complete Live Trip Route" to entry("పూర్తి లైవ్ యాత్రా మార్గం", "संपूर्ण लाइव यात्रा मार्ग", "முழு நேரடி பயண வழித்தடம்"),
        "Fit Route" to entry("రూట్ చూడు", "पूरा रूट देखें", "வழி காட்டு"),
        "Fullscreen" to entry("పూర్తి స్క్రీన్", "फुलस्क्रीन", "முழுத்திரை"),
        "3. Days & Daily Temple Pace" to entry("3. రోజులు & రోజువారీ ఆలయాలు", "3. दिन और प्रतिदिन मंदिर", "3. நாட்கள் & தினசரி கோயில்கள்"),
        "Number of Days" to entry("రోజుల సంఖ్య", "दिनों की संख्या", "நாட்களின் எண்ணிக்கை"),
        "Temples per Day" to entry("రోజుకు ఆలయాలు", "प्रतिदिन मंदिर", "நாளொன்றுக்கு கோயில்கள்"),
        "Journey Pace" to entry("ప్రయాణ వేగం", "यात्रा गति", "பயண வேகம்"),
        "4. Members, Gender & Ages" to entry("4. సభ్యులు, లింగం & వయస్సులు", "4. सदस्य, लिंग और आयु", "4. உறுப்பினர்கள், பாலினம் & வயது"),
        "Total Members" to entry("మొత్తం సభ్యులు", "कुल सदस्य", "மொத்த உறுப்பினர்கள்"),
        "Male" to entry("పురుషులు", "पुरुष", "ஆண்"),
        "Female" to entry("మహిళలు", "महिला", "பெண்"),
        "5. Budget, Transport & Stay Preferences" to entry("5. బడ్జెట్, ప్రయాణం & వసతి ప్రాధాన్యతలు", "5. बजट, परिवहन और आवास", "5. பட்ஜெட், போக்குவரத்து & தங்குமிடம்"),
        "Total Budget" to entry("మొత్తం బడ్జెట్", "कुल बजट", "மொத்த பட்ஜெட்"),
        "Preferred Transport" to entry("ఇష్టమైన ప్రయాణ సాధనం", "पसंदीदा परिवहन", "விரும்பிய போக்குவரத்து"),
        "Stay Tier" to entry("వసతి రకం", "आवास श्रेणी", "தங்குமிட வகை"),
        "Wheelchair / Palki Assistance" to entry("వీల్‌చైర్ / పల్లకీ సహాయం", "व्हीलचेयर / पालकी सहायता", "சக்கர நாற்காலி / பல்லக்கு உதவி"),
        "Pure-Veg Satvik Meals Only" to entry("శాకాహార సాత్విక భోజనం మాత్రమే", "केवल शुद्ध शाकाहारी भोजन", "சுத்த சைவ சாத்விக உணவு மட்டும்"),
        "Include Verified Temple Guide" to entry("ధృవీకరించబడిన ఆలయ గైడ్", "सत्यापित मंदिर गाइड शामिल करें", "அங்கீகரிக்கப்பட்ட கோயில் வழிகாட்டி"),
        "Configure" to entry("మార్చు", "बदलें", "அமை"),
        "AI Optimize" to entry("AI ఆప్టిమైజ్", "AI ऑप्टिमाइज़", "AI மேம்படுத்து"),
        "Recalculate AWS" to entry("AWS రీక్యాలిక్యులేట్", "AWS पुनः गणना", "AWS மறுகணக்கீடு"),

        // Checkout & Payments
        "Booking Summary" to entry("బుకింగ్ సారాంశం", "बुकिंग सारांश", "முன்பதிவு சுருக்கம்"),
        "Traveler Details" to entry("ప్రయాణికుల వివరాలు", "यात्री विवरण", "பயணி விவரங்கள்"),
        "UPI Payment" to entry("UPI చెల్లింపు", "UPI भुगतान", "UPI கட்டணம்"),
        "Confirmation" to entry("నిర్ధారణ", "पुष्टि", "உறுதிப்படுத்தல்"),
        "Amount Paid" to entry("చెల్లించిన మొత్తం", "भुगतान की गई राशि", "செலுத்திய தொகை"),
        "Cancellation Deduction" to entry("రద్దు రుసుము", "रद्दीकरण शुल्क", "ரத்து கட்டணம்"),
        "Refund Calculation" to entry("రిఫండ్ లెక్కింపు", "रिफंड गणना", "பணம் திரும்பப் பெறல் கணக்கு"),
        "Time-Based Cancellation Policy" to entry("సమయ ఆధారిత రద్దు విధానం", "समय-आधारित रद्दीकरण नीति", "நேர அடிப்படையிலான ரத்து கொள்கை"),
        "Reason for Cancellation" to entry("రద్దు చేయడానికి కారణం", "रद्द करने का कारण", "ரத்து செய்வதற்கான காரணம்"),
        "Booking Canceled & Synced" to entry("బుకింగ్ రద్దు & డేటాబేస్ సింక్ అయింది", "बुकिंग रद्द और सिंक हो गई", "முன்பதிவு ரத்து & ஒத்திசைக்கப்பட்டது"),

        // Community & Help Requests
        "Pilgrim Community" to entry("యాత్రికుల సమాజం", "यात्री समुदाय", "யாத்திரீகர் சமூகம்"),
        "Post" to entry("పోస్ట్", "पोस्ट करें", "பதிவிடு"),
        "Share your yatra experience" to entry("మీ యాత్రా అనుభవాన్ని పంచుకోండి", "अपना यात्रा अनुभव साझा करें", "உங்கள் யாத்திரை அனுபவத்தைப் பகிரவும்"),
        "Medical / Ambulance" to entry("వైద్య / అంబులెన్స్", "चिकित्सा / एम्बुलेंस", "மருத்துவம் / ஆம்புலன்ஸ்"),
        "Wheelchair / Elderly Assist" to entry("వీల్‌చైర్ / వృద్ధుల సహాయం", "व्हीलचेयर / वरिष्ठ सहायता", "சக்கர நாற்காலி / முதியோர் உதவி"),
        "Lost Person / Belongings" to entry("తప్పిపోయిన వారు / వస్తువులు", "गुमशुदा व्यक्ति / सामान", "காணாமல் போனவர் / பொருட்கள்"),
        "Crowd / Queue Help" to entry("రద్దీ / క్యూ సహాయం", "भीड़ / कतार सहायता", "கூட்டம் / வரிசை உதவி"),
        "Security Emergency" to entry("భద్రతా అత్యవసర పరిస్థితి", "सुरक्षा आपातकाल", "பாதுகாப்பு அவசரம்")
    )
}
