package com.example.data

enum class FoodTrafficLight(val emoji: String, val labelTe: String, val labelEn: String) {
    LOW("🟢", "తక్కువ", "Low"),
    MEDIUM("🟡", "మధ్యమం", "Medium"),
    HIGH("🔴", "ఎక్కువ", "High")
}

data class FoodItem(
    val emoji: String,
    val nameTe: String,
    val nameEn: String,
    val servingTe: String,
    val carbsGrams: String,
    val level: FoodTrafficLight,
    val tipTe: String,
    val tipEn: String
) {
    fun matches(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return nameTe.lowercase().contains(q) || nameEn.lowercase().contains(q)
    }
}

object IndianFoodCatalog {
    val ALL_FOODS: List<FoodItem> = listOf(
        FoodItem("🍚", "అన్నం", "Rice (White)", "1 కప్పు / 1 cup", "~45g carbs", FoodTrafficLight.HIGH, "అన్నం 1 చిన్న కప్పు మాత్రమే, కూర ఎక్కువ తినండి", "Keep to 1 small cup, pair with more curry & dal"),
        FoodItem("🟤", "బ్రౌన్ రైస్", "Brown Rice", "1 కప్పు / 1 cup", "~40g carbs", FoodTrafficLight.MEDIUM, "తెల్ల అన్నం కంటే కొంచెం మంచిది, మితంగా తినండి", "Slightly more fiber than white rice; eat in moderation"),
        FoodItem("🫓", "చపాతీ", "Chapati", "1 చిన్నది / 1 medium", "~18g carbs", FoodTrafficLight.MEDIUM, "1 లేదా 2 చపాతీలు కూర, పప్పుతో తినండి", "1–2 chapatis with vegetables and dal is a balanced choice"),
        FoodItem("🥣", "రాగి సంగటి", "Ragi Sangati", "1 చిన్న ముద్ద / 1 serving", "~30g carbs", FoodTrafficLight.MEDIUM, "ఫైబర్ ఎక్కువ; 1 చిన్న భాగం కూరతో తీసుకోండి", "High fiber millet; keep portion moderate"),
        FoodItem("🫓", "జొన్న రొట్టె", "Jowar Roti", "1 రొట్టె / 1 roti", "~22g carbs", FoodTrafficLight.MEDIUM, "పప్పు లేదా ఆకుకూరతో తినండి", "Pair with leafy greens or dal"),
        FoodItem("⚪", "ఇడ్లీ", "Idli", "2 చిన్నవి / 2 small", "~30g carbs", FoodTrafficLight.MEDIUM, "2 ఇడ్లీలు ఎక్కువ సాంబార్‌తో తినండి", "Have 2 small idlis with plenty of sambar"),
        FoodItem("🥞", "దోస", "Dosa", "1 మధ్యమం / 1 medium", "~28g carbs", FoodTrafficLight.MEDIUM, "నూనె తక్కువగా వేసి, చట్నీ కొద్దిగా తినండి", "Use less oil and pair with sambar"),
        FoodItem("🍲", "ఉప్మా", "Upma", "1 కప్పు / 1 cup", "~32g carbs", FoodTrafficLight.MEDIUM, "కూరగాయలు ఎక్కువ వేసుకుని మితంగా తినండి", "Add extra vegetables and keep portion to 1 cup"),
        FoodItem("🍛", "పొంగల్", "Pongal", "1 కప్పు / 1 cup", "~38g carbs", FoodTrafficLight.HIGH, "నెయ్యి, బియ్యం ఎక్కువ; తక్కువ భాగం తీసుకోండి", "Carb-dense; limit portion size"),
        FoodItem("🍗", "బిర్యానీ", "Biryani", "1 ప్లేటు / 1 plate", "~65g carbs", FoodTrafficLight.HIGH, "చాలా తక్కువ భాగం మరియు రాయితాతో తీసుకోండి", "Very high carbs; keep portion small with raita"),
        FoodItem("🍋", "పులిహోర", "Pulihora", "1 కప్పు / 1 cup", "~42g carbs", FoodTrafficLight.HIGH, "పండగలప్పుడే కొద్దిగా తీసుకోండి", "High in refined rice; keep to small occasional portion"),
        FoodItem("🥘", "సాంబార్", "Sambar", "1 కప్పు / 1 cup", "~14g carbs", FoodTrafficLight.LOW, "కూరగాయలు, పప్పు ఉంటాయి — మంచి తోడు", "Good source of veggies and lentils"),
        FoodItem("🍲", "పప్పు", "Dal", "1 కప్పు / 1 cup", "~18g carbs", FoodTrafficLight.LOW, "ప్రొటీన్, ఫైబర్ మంచివి; రోజూ తినవచ్చు", "Healthy protein & fiber accompaniment"),
        FoodItem("🥛", "పెరుగు", "Curd / Yogurt", "1 కప్పు / 1 cup", "~8g carbs", FoodTrafficLight.LOW, "చక్కెర లేకుండా సాదా పెరుగు మంచిది", "Unsweetened plain curd is a great option"),
        FoodItem("🥛", "పాలు", "Milk", "1 గ్లాసు / 1 glass", "~12g carbs", FoodTrafficLight.LOW, "చక్కెర కలపకుండా, తక్కువ కొవ్వు పాలు తీసుకోండి", "Skip added sugar; low-fat milk preferred"),
        FoodItem("🍵", "టీ", "Tea", "1 కప్పు / 1 cup", "~2g (చక్కెర లేకుండా)", FoodTrafficLight.LOW, "చక్కెర లేకుండా తాగండి", "Drink without added sugar"),
        FoodItem("☕", "కాఫీ", "Coffee", "1 కప్పు / 1 cup", "~2g (చక్కెర లేకుండా)", FoodTrafficLight.LOW, "చక్కెర లేని ఫిల్టర్ కాఫీ మితంగా తీసుకోండి", "Enjoy unsweetened in moderation"),
        FoodItem("🍌", "అరటిపండు", "Banana", "1 చిన్నది / 1 small", "~23g carbs", FoodTrafficLight.HIGH, "మరీ పండినవి కాకుండా సగం లేదా చిన్నది తీసుకోండి", "Choose a small or half portion"),
        FoodItem("🥭", "మామిడి", "Mango", "1 కప్పు ముక్కలు / 1 cup", "~25g carbs", FoodTrafficLight.HIGH, "చాలా తీపి; 2-3 చిన్న ముక్కలే తినండి", "Sweet fruit; limit to a few small slices"),
        FoodItem("🍎", "ఆపిల్", "Apple", "1 చిన్నది / 1 small", "~18g carbs", FoodTrafficLight.MEDIUM, "తొక్కతో కలిపి తినండి, జ్యూస్ కాదు", "Eat whole with skin, avoid juice"),
        FoodItem("🍊", "నారింజ", "Orange", "1 మధ్యమం / 1 medium", "~15g carbs", FoodTrafficLight.MEDIUM, "జ్యూస్ కంటే పండుగా తినండి", "Eat whole fruit instead of orange juice"),
        FoodItem("🍇", "ద్రాక్ష", "Grapes", "1 చిన్న కప్పు / 1 small cup", "~20g carbs", FoodTrafficLight.HIGH, "గుప్పెడు కంటే ఎక్కువ తినకండి", "Limit to a small handful"),
        FoodItem("🍉", "పుచ్చకాయ", "Watermelon", "1 కప్పు / 1 cup", "~11g carbs", FoodTrafficLight.MEDIUM, "నీరు ఎక్కువ, అయినా 1 చిన్న కప్పు మాత్రమే", "Keep portion to 1 cup despite high water"),
        FoodItem("🍈", "బొప్పాయి", "Papaya", "1 కప్పు / 1 cup", "~13g carbs", FoodTrafficLight.LOW, "1 చిన్న కప్పు తినవచ్చు, ఫైబర్ ఉంటుంది", "Good fiber; 1 small cup is generally light"),
        FoodItem("🍐", "జామ", "Guava", "1 మధ్యమం / 1 medium", "~14g carbs", FoodTrafficLight.LOW, "మంచి ఫైబర్ ఉంటుంది; స్నాక్‌గా తినవచ్చు", "High-fiber fruit snack"),
        FoodItem("🥥", "కొబ్బరి", "Coconut", "1 చిన్న ముక్క / 1 small piece", "~5g carbs", FoodTrafficLight.LOW, "కొవ్వు ఎక్కువ; చిన్న పరిమాణంలో తినండి", "Low carbs, high fat — eat in small amounts"),
        FoodItem("🥜", "వేరుశనగ", "Peanut", "1 గుప్పెడు / 1 handful", "~6g carbs", FoodTrafficLight.LOW, "ఉప్పు తక్కువగా ఉన్నవి స్నాక్‌గా తీసుకోండి", "Choose unsalted roasted peanuts"),
        FoodItem("🌰", "బాదం", "Almond", "6-8 బాదం / 6-8 nuts", "~3g carbs", FoodTrafficLight.LOW, "నానబెట్టిన 5-8 బాదం ఆరోగ్యకరమైన స్నాక్", "Great low-carb snack (5–8 soaked almonds)"),
        FoodItem("🥚", "గుడ్డు", "Egg", "1 గుడ్డు / 1 egg", "~1g carbs", FoodTrafficLight.LOW, "ప్రొటీన్ ఎక్కువ; ఉడికించిన గుడ్డు మంచిది", "Boiled egg is a strong low-carb protein"),
        FoodItem("🍗", "చికెన్", "Chicken", "1 సర్వింగ్ / 1 serving", "~0g carbs", FoodTrafficLight.LOW, "వేయించకుండా, నూనె తక్కువ కూరగా తినండి", "Prefer grilled or light-oil curry over fried"),
        FoodItem("🐟", "చేప", "Fish", "1 సర్వింగ్ / 1 serving", "~0g carbs", FoodTrafficLight.LOW, "ఆవిరి లేదా తక్కువ నూనెతో వండుకున్నది మంచిది", "Steamed or light curry is great protein"),
        FoodItem("🥩", "మటన్", "Mutton", "1 చిన్న సర్వింగ్ / 1 small", "~0g carbs", FoodTrafficLight.MEDIUM, "కొవ్వు ఎక్కువ; అప్పుడప్పుడు చిన్న భాగం", "Zero carbs but high saturated fat; occasional"),
        FoodItem("🧀", "పనీర్", "Paneer", "1 చిన్న కప్పు / 1 small cup", "~3g carbs", FoodTrafficLight.LOW, "మంచి ప్రొటీన్; నూనె తక్కువ కూరగా తినండి", "Low-carb vegetarian protein"),
        FoodItem("🥔", "బంగాళాదుంప", "Potato", "1 కప్పు / 1 cup", "~30g carbs", FoodTrafficLight.HIGH, "చాలా తక్కువగా తీసుకోండి, వేపుడు వద్దు", "Starchy vegetable; avoid fried potato"),
        FoodItem("🍠", "చిలగడదుంప", "Sweet Potato", "1 చిన్నది / 1 small", "~24g carbs", FoodTrafficLight.MEDIUM, "ఫైబర్ ఉన్నా పిండి పదార్థం ఎక్కువ; కొద్దిగానే తినండి", "Eat in small boiled portions"),
        FoodItem("🥕", "క్యారెట్", "Carrot", "1 కప్పు / 1 cup", "~10g carbs", FoodTrafficLight.LOW, "సలాడ్ లేదా కూరగా బాగా తీసుకోవచ్చు", "Good crunchy veggie in salads or curries"),
        FoodItem("🫛", "బీన్స్", "Beans", "1 కప్పు / 1 cup", "~7g carbs", FoodTrafficLight.LOW, "ఫైబర్ ఎక్కువ — రోజూ తినడానికి మంచివి", "Fiber-rich, diabetes-friendly side dish"),
        FoodItem("🥬", "బెండకాయ", "Okra / Ladyfinger", "1 కప్పు / 1 cup", "~7g carbs", FoodTrafficLight.LOW, "తక్కువ కార్బ్స్, చాలా మంచి కూరగాయ", "Low-carb everyday vegetable"),
        FoodItem("🍆", "వంకాయ", "Brinjal / Eggplant", "1 కప్పు / 1 cup", "~8g carbs", FoodTrafficLight.LOW, "తక్కువ నూనెతో వండుకుంటే మంచిది", "Great low-carb curry with light oil"),
        FoodItem("🍅", "టమాటా", "Tomato", "1 మధ్యమం / 1 medium", "~5g carbs", FoodTrafficLight.LOW, "సలాడ్, రసం, కూరలలో వాడవచ్చు", "Very low-carb everyday staple"),
        FoodItem("🧅", "ఉల్లిపాయ", "Onion", "1 చిన్నది / 1 small", "~6g carbs", FoodTrafficLight.LOW, "మితంగా కూరలలో, సలాడ్‌లో వాడండి", "Flavorful low-carb addition"),
        FoodItem("🍬", "స్వీట్", "Sweet / Mithai", "1 ముక్క / 1 piece", "~35g+ carbs", FoodTrafficLight.HIGH, "చక్కెర చాలా ఎక్కువ; వీలైనంత దూరంగా ఉండండి", "Very high sugar; best avoided or tiny taste"),
        FoodItem("🧂", "చక్కెర", "Sugar", "1 టీస్పూన్ / 1 tsp", "~5g carbs", FoodTrafficLight.HIGH, "నేరుగా చక్కెర తినడం, కలపడం తగ్గించండి", "Avoid adding to tea, coffee, or milk"),
        FoodItem("🟫", "బెల్లం", "Jaggery", "1 టీస్పూన్ / 1 tsp", "~5g carbs", FoodTrafficLight.HIGH, "బెల్లంలోనూ చక్కెర లాగే షుగర్ పెరుగుతుంది", "Raises blood sugar similarly to white sugar"),
        FoodItem("🍯", "తేనె", "Honey", "1 టీస్పూన్ / 1 tsp", "~6g carbs", FoodTrafficLight.HIGH, "తేనె కూడా సహజ చక్కెరే — జాగ్రత్తగా ఉండండి", "Still a concentrated sugar; avoid excess"),
        FoodItem("🥤", "కూల్ డ్రింక్", "Cool Drink / Soda", "1 గ్లాసు / 1 glass", "~30g+ carbs", FoodTrafficLight.HIGH, "నీరు లేదా మజ్జిగ తీసుకోవడం మంచిది", "Prefer plain water or buttermilk"),
        FoodItem("🍪", "బిస్కెట్", "Biscuit", "2 బిస్కెట్లు / 2 biscuits", "~16g carbs", FoodTrafficLight.HIGH, "మైదా, చక్కెర ఉంటాయి; వేరుశనగ/జామ మంచివి", "Refined flour & sugar; try nuts instead"),
        FoodItem("🥟", "సమోసా", "Samosa", "1 పెద్దది / 1 piece", "~25g carbs", FoodTrafficLight.HIGH, "మైదా, బంగాళాదుంప, నూనె ఎక్కువ — అప్పుడప్పుడే", "Deep-fried refined carb snack")
    )
}
