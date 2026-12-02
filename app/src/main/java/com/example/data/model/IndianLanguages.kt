package com.example.data.model

data class IndianLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val greeting: String,
    val personalizedGreetingTemplate: String,
    val olderSisterOnboardingTitle: String,
    val olderSisterOnboardingNote: String
) {
    fun personalizedGreeting(displayName: String?): String {
        val firstName = displayName
            ?.trim()
            ?.split(Regex("\\s+"))
            ?.firstOrNull()
            ?.takeIf { it.isNotEmpty() }
        return if (firstName != null) {
            personalizedGreetingTemplate.replace("{name}", firstName)
        } else {
            greeting
        }
    }
}

object IndianLanguages {
    val all: List<IndianLanguage> = listOf(
        IndianLanguage(
            code = "hi-IN",
            englishName = "Hindi",
            nativeName = "हिन्दी",
            greeting = "नमस्ते छोटी बहन, मैं सखी दीदी हूँ। आज तुम कैसा महसूस कर रही हो?",
            personalizedGreetingTemplate = "नमस्ते {name}, मैं तुम्हारी सखी दीदी हूँ। तुम यहाँ बिल्कुल सुरक्षित हो—आज तुम कैसा महसूस कर रही हो?",
            olderSisterOnboardingTitle = "दीदी की ओर से पहला कदम (11+ वर्ष)",
            olderSisterOnboardingNote = "घबराओ मत—पीरियड्स बड़े होने का एक बिल्कुल सामान्य और स्वस्थ हिस्सा हैं। हर कार्ड पर स्पीकर दबाकर सुनें।"
        ),
        IndianLanguage(
            code = "bn-IN",
            englishName = "Bengali",
            nativeName = "বাংলা",
            greeting = "নমস্কার বোন, আমি সখী দিদি। আজ তোমার শরীর কেমন আছে?",
            personalizedGreetingTemplate = "নমস্কার {name}, আমি তোমার সখী দিদি। এখানে তুমি সম্পূর্ণ নিরাপদ—আজ তোমার কেমন লাগছে?",
            olderSisterOnboardingTitle = "দিদির ভালোবাসার প্রথম পাঠ (১১+ বছর)",
            olderSisterOnboardingNote = "ভয় পেয়ো না—পিরিয়ড বড় হওয়ার একদম স্বাভাবিক ও সুস্থ অংশ। প্রতিটি কার্ডে স্পিকার টিপে শুনে নাও।"
        ),
        IndianLanguage(
            code = "te-IN",
            englishName = "Telugu",
            nativeName = "తెలుగు",
            greeting = "నమస్కారం చెల్లి, నేను సఖి దీదీని. ఈరోజు నువ్వు ఎలా ఉన్నావు?",
            personalizedGreetingTemplate = "నమస్కారం {name}, నేను నీ సఖి అక్కను. ఇక్కడ నువ్వు పూర్తిగా సురక్షితంగా ఉన్నావు—ఈరోజు నీకు ఎలా అనిపిస్తోంది?",
            olderSisterOnboardingTitle = "అక్క చెప్పే మొదటి పాఠం (11+ ఏళ్లు)",
            olderSisterOnboardingNote = "భయపడకు—పీరియడ్స్ పెరగడంలో ఒక సహజమైన, ఆరోగ్యకరమైన భాగం. వినడానికి ప్రతి కార్డుపై స్పీకర్ నొక్కు."
        ),
        IndianLanguage(
            code = "mr-IN",
            englishName = "Marathi",
            nativeName = "मराठी",
            greeting = "नमस्कार ताई, मी सखी दीदी आहे. आज तुला कसं वाटतंय?",
            personalizedGreetingTemplate = "नमस्कार {name}, मी तुझी सखी दीदी आहे. इथे तू पूर्णपणे सुरक्षित आहेस—आज तुला कसं वाटतंय?",
            olderSisterOnboardingTitle = "ताईची पहिली ओळख (११+ वर्षे)",
            olderSisterOnboardingNote = "घाबरू नकोस—मासिक पाळी ही मोठं होण्याची नैसर्गिक आणि निरोगी खूण आहे. ऐकण्यासाठी प्रत्येक कार्डवरील स्पीकर दाब."
        ),
        IndianLanguage(
            code = "ta-IN",
            englishName = "Tamil",
            nativeName = "தமிழ்",
            greeting = "வணக்கம் தங்கை, நான் சகி அக்கா. இன்று நீ எப்படி இருக்கிறாய்?",
            personalizedGreetingTemplate = "வணக்கம் {name}, நான் உன் சகி அக்கா. இங்கே நீ முழுமையாகப் பாதுகாப்பாக இருக்கிறாய்—இன்று நீ எப்படி உணர்கிறாய்?",
            olderSisterOnboardingTitle = "அக்காவின் முதல் வழிகாட்டி (11+ வயது)",
            olderSisterOnboardingNote = "பயப்படாதே—மாதவிடாய் என்பது வளர்ச்சியின் இயல்பான, ஆரோக்கியமான பகுதி. கேட்க ஒவ்வொரு அட்டையிலும் ஸ்பீக்கரைத் தட்டு."
        ),
        IndianLanguage(
            code = "gu-IN",
            englishName = "Gujarati",
            nativeName = "ગુજરાતી",
            greeting = "નમસ્તે બહેન, હું સખી દીદી છું. આજે તને કેવું લાગે છે?",
            personalizedGreetingTemplate = "નમસ્તે {name}, હું તારી સખી દીદી છું. અહીં તું સંપૂર્ણ સુરક્ષિત છે—આજે તને કેવું લાગે છે?",
            olderSisterOnboardingTitle = "દીદી તરફથી પહેલું માર્ગદર્શન (૧૧+ વર્ષ)",
            olderSisterOnboardingNote = "ગભરાઈશ નહીં—માસિક ધર્મ એ મોટા થવાનો સાવ સામાન્ય અને તંદુરસ્ત ભાગ છે. સાંભળવા દરેક કાર્ડ પર સ્પીકર દબાવો."
        ),
        IndianLanguage(
            code = "kn-IN",
            englishName = "Kannada",
            nativeName = "ಕನ್ನಡ",
            greeting = "ನಮಸ್ಕಾರ ತಂಗಿ, ನಾನು ಸಖಿ ಅಕ್ಕ. ಇಂದು ನಿನಗೆ ಹೇಗೆ ಅನಿಸುತ್ತಿದೆ?",
            personalizedGreetingTemplate = "ನಮಸ್ಕಾರ {name}, ನಾನು ನಿನ್ನ ಸಖಿ ಅಕ್ಕ. ಇಲ್ಲಿ ನೀನು ಸಂಪೂರ್ಣ ಸುರಕ್ಷಿತವಾಗಿದ್ದೀಯ—ಇಂದು ನಿನಗೆ ಹೇಗೆ ಅನಿಸುತ್ತಿದೆ?",
            olderSisterOnboardingTitle = "ಅಕ್ಕನ ಪ್ರೀತಿಯ ಮೊದಲ ಮಾರ್ಗದರ್ಶಿ (11+ ವರ್ಷ)",
            olderSisterOnboardingNote = "ಭಯಪಡಬೇಡ—ಮುಟ್ಟು ಬೆಳವಣಿಗೆಯ ಸಹಜ ಮತ್ತು ಆರೋಗ್ಯಕರ ಭಾಗವಾಗಿದೆ. ಕೇಳಲು ಪ್ರತಿ ಕಾರ್ಡ್‌ನಲ್ಲಿರುವ ಸ್ಪೀಕರ್ ಒತ್ತು."
        ),
        IndianLanguage(
            code = "ml-IN",
            englishName = "Malayalam",
            nativeName = "മലയാളം",
            greeting = "നമസ്കാരം അനിയത്തീ, ഞാൻ സഖി ചേച്ചി. ഇന്ന് നിനക്ക് എങ്ങനെയുണ്ട്?",
            personalizedGreetingTemplate = "നമസ്കാരം {name}, ഞാൻ നിന്റെ സഖി ചേച്ചി. ഇവിടെ നീ പൂർണ്ണമായും സുരക്ഷിതയാണ്—ഇന്ന് നിനക്ക് എങ്ങനെയുണ്ട്?",
            olderSisterOnboardingTitle = "ചേച്ചിയുടെ ആദ്യ കൈപ്പുസ്തകം (11+ വയസ്സ്)",
            olderSisterOnboardingNote = "പേടിക്കേണ്ട—ആർത്തവം വളർച്ചയുടെ സ്വാഭാവികവും ആരോഗ്യകരവുമായ ഭാഗമാണ്. കേൾക്കാൻ ഓരോ കാർഡിലെയും സ്പീക്കർ അമർത്തൂ."
        ),
        IndianLanguage(
            code = "or-IN",
            englishName = "Odia",
            nativeName = "ଓଡ଼ିଆ",
            greeting = "ନମସ୍କାର ଭଉଣୀ, ମୁଁ ସଖୀ ଦିଦି। ଆଜି ତୁମେ କେମିତି ଅନୁଭବ କରୁଛ?",
            personalizedGreetingTemplate = "ନମସ୍କାର {name}, ମୁଁ ତୁମର ସଖୀ ଦିଦି। ଏଠାରେ ତୁମେ ସମ୍ପୂର୍ଣ୍ଣ ସୁରକ୍ଷିତ—ଆଜି ତୁମେ କେମିତି ଅନୁଭବ କରୁଛ?",
            olderSisterOnboardingTitle = "ଦିଦିଙ୍କ ପ୍ରଥମ ପରାମର୍ଶ (୧୧+ ବର୍ଷ)",
            olderSisterOnboardingNote = "ଡର ନାହିଁ—ଋତୁସ୍ରାବ ବଢ଼ିବାର ଏକ ସ୍ୱାଭାବିକ ଓ ସୁସ୍ଥ ଅଂଶ। ଶୁଣିବା ପାଇଁ ପ୍ରତି କାର୍ଡରେ ଥିବା ସ୍ପିକର ଦବାଅ।"
        ),
        IndianLanguage(
            code = "pa-IN",
            englishName = "Punjabi",
            nativeName = "ਪੰਜਾਬੀ",
            greeting = "ਸਤ ਸ੍ਰੀ ਅਕਾਲ ਭੈਣ, ਮੈਂ ਸਖੀ ਦੀਦੀ ਹਾਂ। ਅੱਜ ਤੂੰ ਕਿਵੇਂ ਮਹਿਸੂਸ ਕਰ ਰਹੀ ਹੈਂ?",
            personalizedGreetingTemplate = "ਸਤ ਸ੍ਰੀ ਅਕਾਲ {name}, ਮੈਂ ਤੇਰੀ ਸਖੀ ਦੀਦੀ ਹਾਂ। ਇੱਥੇ ਤੂੰ ਬਿਲਕੁਲ ਸੁਰੱਖਿਅਤ ਹੈਂ—ਅੱਜ ਤੂੰ ਕਿਵੇਂ ਮਹਿਸੂਸ ਕਰ ਰਹੀ ਹੈਂ?",
            olderSisterOnboardingTitle = "ਦੀਦੀ ਵੱਲੋਂ ਪਹਿਲਾ ਕਦਮ (11+ ਸਾਲ)",
            olderSisterOnboardingNote = "ਘਬਰਾ ਨਾ—ਮਾਹਵਾਰੀ ਵੱਡੇ ਹੋਣ ਦਾ ਬਿਲਕੁਲ ਕੁਦਰਤੀ ਅਤੇ ਸਿਹਤਮੰਦ ਹਿੱਸਾ ਹੈ। ਸੁਣਨ ਲਈ ਹਰ ਕਾਰਡ ਉੱਤੇ ਸਪੀਕਰ ਦਬਾਓ।"
        ),
        IndianLanguage(
            code = "as-IN",
            englishName = "Assamese",
            nativeName = "অসমীয়া",
            greeting = "নমস্কাৰ ভন্টি, মই সখী বাইদেউ। আজি তোমাৰ কেনে লাগিছে?",
            personalizedGreetingTemplate = "নমস্কাৰ {name}, মই তোমাৰ সখী বাইদেউ। ইয়াত তুমি সম্পূৰ্ণ সুৰক্ষিত—আজি তোমাৰ কেনে লাগিছে?",
            olderSisterOnboardingTitle = "বাইদেউৰ প্ৰথম পৰামৰ্শ (১১+ বছৰ)",
            olderSisterOnboardingNote = "ভয় নকৰিবা—মাহেকীয়া ডাঙৰ হোৱাৰ এটা স্বাভাৱিক আৰু সুস্থ অংশ। শুনিবলৈ প্ৰতিটো কাৰ্ডত স্পীকাৰ টিপা।"
        ),
        IndianLanguage(
            code = "ur-IN",
            englishName = "Urdu",
            nativeName = "اردو",
            greeting = "آداب بہن، میں سکھی دیدی ہوں۔ آج آپ کیسا محسوس کر رہی ہیں؟",
            personalizedGreetingTemplate = "آداب {name}، میں آپ کی سکھی دیدی ہوں۔ یہاں آپ بالکل محفوظ ہیں—آج آپ کیسا محسوس کر رہی ہیں؟",
            olderSisterOnboardingTitle = "بڑی بہن کی پہلی رہنمائی (11+ سال)",
            olderSisterOnboardingNote = "گھبرائیں نہیں—ماہواری بڑے ہونے کا ایک فطری اور صحت مند حصہ ہے۔ سننے کے لیے ہر کارڈ پر اسپیکر دبائیں۔"
        ),
        IndianLanguage(
            code = "mai-IN",
            englishName = "Maithili",
            nativeName = "मैथिली",
            greeting = "प्रणाम बहिन, हम सखी दीदी छी। आइ अहाँ केहन अनुभव कए रहल छी?",
            personalizedGreetingTemplate = "प्रणाम {name}, हम अहाँक सखी दीदी छी। एतय अहाँ बिल्कुल सुरक्षित छी—आइ केहन अनुभव कए रहल छी?",
            olderSisterOnboardingTitle = "दीदीक पहिल सीख (11+ वर्ष)",
            olderSisterOnboardingNote = "चिंता नहि करू—ई बढ़बाक एकटा सामान्य आ स्वस्थ हिस्सा अछि। सुनबाक लेल प्रत्येक कार्ड पर स्पीकर दबाउ।"
        ),
        IndianLanguage(
            code = "kok-IN",
            englishName = "Konkani",
            nativeName = "कोंकणी",
            greeting = "नमस्कार भयण, हांव सखी दीदी. आयज तुका कशें दिसता?",
            personalizedGreetingTemplate = "नमस्कार {name}, हांव तुजी सखी दीदी. हांगा तूं पुराय सुरक्षीत आसा—आयज तुका कशें दिसता?",
            olderSisterOnboardingTitle = "दीदीचें पयलें मार्गदर्शन (११+ वर्सां)",
            olderSisterOnboardingNote = "भियेव नाका—वाडपाचो हो एक नैसर्गिक आनी भलायकेचो भाग आसा. आयकुपाक दरेक कार्डाचेर स्पीकर दाब."
        ),
        IndianLanguage(
            code = "ne-NP",
            englishName = "Nepali",
            nativeName = "नेपाली",
            greeting = "नमस्ते बहिनी, म सखी दिदी हुँ। आज तिमीलाई कस्तो लागिरहेको छ?",
            personalizedGreetingTemplate = "नमस्ते {name}, म तिम्री सखी दिदी हुँ। यहाँ तिमी पूर्ण रूपमा सुरक्षित छौ—आज तिमीलाई कस्तो लागिरहेको छ?",
            olderSisterOnboardingTitle = "दिदीको पहिलो मार्गदर्शन (११+ वर्ष)",
            olderSisterOnboardingNote = "नडराऊ—महिनावारी हुर्कने क्रमको सामान्य र स्वस्थ भाग हो। सुन्नको लागि प्रत्येक कार्डमा स्पिकर थिच।"
        ),
        IndianLanguage(
            code = "sd-IN",
            englishName = "Sindhi",
            nativeName = "सिन्धी / سنڌي",
            greeting = "नमस्ते ڀيڻ، مان سکي ديدي آهيان. اڄ توهان کي ڪيئن لڳي رهيو آهي؟",
            personalizedGreetingTemplate = "नमस्ते {name}، مان توهان جي سکي ديدي آهيان. هتي توهان محفوظ آهيو—اڄ توهان کي ڪيئن لڳي رهيو آهي؟",
            olderSisterOnboardingTitle = "ديديءَ جي پهرين رهنمائي (11+ سال)",
            olderSisterOnboardingNote = "گهٻرايو نه—اهو وڌڻ جو هڪ عام ۽ صحتمند حصو آهي. ٻڌڻ لاءِ هر ڪارڊ تي اسپيڪر دٻايو."
        ),
        IndianLanguage(
            code = "ks-IN",
            englishName = "Kashmiri",
            nativeName = "कॉशुर / کٲشُر",
            greeting = "आदाब ब्यनि, बॖ छस सखी दीदी। अज़ क्यिथु पॖठ छुव तोह्यि महसूस गछान?",
            personalizedGreetingTemplate = "आदाब {name}, बॖ छस तुहॖंज़ सखी दीदी। यति छिव तॖह्यि सुरक्षित—अज़ क्यिथु पॖठ छुव महसूस गछान?",
            olderSisterOnboardingTitle = "दीदी हॖंज़ ग्वडॖन्यिच राहनुमायी (11+ वरी)",
            olderSisterOnboardingNote = "खोछॖव मॖ—बड़नॖच यह छॖ अक्ह आम तॖ सेहतमंद हिसॖ। बोज़नॖ खऻत्रॖ दबऻविव हर कार्डस प्यठ स्पीकर।"
        ),
        IndianLanguage(
            code = "doi-IN",
            englishName = "Dogri",
            nativeName = "डोगरी",
            greeting = "नमस्ते भैण, मैं सखी दीदी आं। अज्ज तुसेंगी कि'यां लग्गा करदा ऐ?",
            personalizedGreetingTemplate = "नमस्ते {name}, मैं तुंदी सखी दीदी आं। इत्थै तुस सुरक्षित ओ—अज्ज तुसेंगी कि'यां लग्गा करदा ऐ?",
            olderSisterOnboardingTitle = "दीदी दी पैहली सीख (11+ ब'रे)",
            olderSisterOnboardingNote = "डरना नेईं—एह् बद्धने दा इक साधारण ते सेहतमंद हिस्सा ऐ। सुनने आस्तै हर कार्ड उप्पर स्पीकर दबाओ।"
        ),
        IndianLanguage(
            code = "mni-IN",
            englishName = "Manipuri",
            nativeName = "মৈতৈলোন্",
            greeting = "খুরুমজরি ইচল, ঐহাক সখী ইচে নি। ঙসি নঙ কমদৌনা খঙলিবগে?",
            personalizedGreetingTemplate = "খুরুমজরি {name}, ঐহাক নঙগী সখী ইচে নি। মফম অসিদা নঙ শাফনা লৈরি—ঙসি নঙ কমদৌনা খঙলিবগে?",
            olderSisterOnboardingTitle = "ইচেগী অহানবা পাউতাক (চহি ১১+)",
            olderSisterOnboardingNote = "কিদনু—মসি চাউখৎপগী মহৌশাগী অমসুং হকচাং ফবা শরুক অমনি। তানবা কার্ড খুদিংমক্তা স্পিকার নম্বিয়ু।"
        ),
        IndianLanguage(
            code = "brx-IN",
            englishName = "Bodo",
            nativeName = "बड़ो",
            greeting = "खुलुमबाय बिनानाव, आं सखी बायदि। दिनै नों माबोरै मोनदांदों?",
            personalizedGreetingTemplate = "खुलुमबाय {name}, आं नोंनि सखी बायदि। बेयाव नों रैखा दं—दिनै नों माबोरै मोनदांदों?",
            olderSisterOnboardingTitle = "बायदिनि गिबि बोसोन (११+ बोसोर)",
            olderSisterOnboardingNote = "दागि—देरनायनि बेयो मोनसे सरासनस्रा आरो देहा मोजां बाहागो। खोनासंनो मोनफ्रोम कार्डआव स्पिकार थु।"
        ),
        IndianLanguage(
            code = "sat-IN",
            englishName = "Santali",
            nativeName = "ᱥᱟᱱᱛᱟᱲᱤ",
            greeting = "ᱡᱚᱦᱟᱨ ᱵᱚᱭᱦᱟ, ᱤᱧ ᱥᱟᱠᱷᱤ ᱫᱤᱫᱤ ᱠᱟᱱᱟᱹᱧ। ᱛᱮᱦᱮᱧ ᱪᱮᱫ ᱞᱮᱠᱟᱢ ᱟᱹᱭᱠᱟᱹᱣᱮᱫᱟ?",
            personalizedGreetingTemplate = "ᱡᱚᱦᱟᱨ {name}, ᱤᱧ ᱟᱢᱟᱜ ᱥᱟᱠᱷᱤ ᱫᱤᱫᱤ ᱠᱟᱱᱟᱹᱧ। ᱱᱚᱸᱰᱮ ᱟᱢ ᱫᱚ ᱥᱩᱨᱚᱠᱷᱤᱛ ᱜᱮᱭᱟᱢ—ᱛᱮᱦᱮᱧ ᱪᱮᱫ ᱞᱮᱠᱟᱢ ᱟᱹᱭᱠᱟᱹᱣᱮᱫᱟ?",
            olderSisterOnboardingTitle = "ᱫᱤᱫᱤ ᱟᱜ ᱯᱩᱭᱞᱩ ᱩᱫᱩᱜ (᱑᱑+ ᱥᱮᱨᱢᱟ)",
            olderSisterOnboardingNote = "ᱟᱞᱚᱢ ᱵᱚᱛᱚᱨᱚᱜᱼᱟ—ᱱᱚᱣᱟ ᱫᱚ ᱦᱟᱨᱟᱜ ᱨᱮᱱᱟᱜ ᱥᱟᱫᱷᱟᱨᱚᱱ ᱟᱨ ᱵᱷᱟᱹᱞᱟᱹᱭ ᱦᱟᱹᱴᱤᱧ ᱠᱟᱱᱟ। ᱟᱸᱡᱚᱢ ᱞᱟᱹᱜᱤᱫ ᱥᱯᱤᱠᱟᱨ ᱚᱛᱟᱭ ᱢᱮ।"
        ),
        IndianLanguage(
            code = "sa-IN",
            englishName = "Sanskrit",
            nativeName = "संस्कृतम्",
            greeting = "नमस्ते भगिनि, अहं सखी अस्मि। अद्य त्वं कथम् अनुभवसि?",
            personalizedGreetingTemplate = "नमस्ते {name}, अहं तव सखी अस्मि। अत्र त्वं सुरक्षिता असि—अद्य त्वं कथम् अनुभवसि?",
            olderSisterOnboardingTitle = "अग्रजायाः प्रथमः परिचयः (११+ वर्षाणि)",
            olderSisterOnboardingNote = "मा भैषीः—एषः विकासस्य स्वाभाविकः स्वस्थः च भागः अस्ति। श्रोतुं प्रत्येकं पत्रं स्पृश।"
        ),
        IndianLanguage(
            code = "en-IN",
            englishName = "English (India)",
            nativeName = "English",
            greeting = "Hello sister, I am Sakhi Didi. How are you feeling today?",
            personalizedGreetingTemplate = "Hello {name}, I am your Sakhi Didi. You are safe here—how are you feeling today?",
            olderSisterOnboardingTitle = "Didi's First-Period Guide (Age 11+)",
            olderSisterOnboardingNote = "Don't worry—periods are a natural, healthy part of growing up. Tap the speaker on any card to listen."
        )
    )

    fun findByCode(code: String): IndianLanguage =
        all.firstOrNull { it.code == code } ?: all.first()
}
