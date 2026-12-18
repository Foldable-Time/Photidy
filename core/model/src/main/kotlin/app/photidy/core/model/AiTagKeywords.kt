package app.photidy.core.model

/**
 * Multilingual search aliases for every [AiTag]. Keeping them in the pure model layer lets
 * search understand "猫", "cat" or "Katze" without Android resources, and lets the same
 * mapping be unit tested. Every tag carries English, Simplified/Traditional Chinese,
 * Japanese, Korean, German, Spanish, French and Italian words.
 */
object AiTagKeywords {

    private val keywords: Map<AiTag, List<String>> = mapOf(
        AiTag.FOOD to listOf(
            "food", "meal", "dish", "eat", "食物", "美食", "吃饭", "吃的", "食べ物", "料理",
            "음식", "요리", "essen", "speise", "gericht", "comida", "platillo", "nourriture",
            "repas", "cibo", "piatto", "mangiare",
        ),
        AiTag.PET to listOf(
            "pet", "dog", "puppy", "cat", "kitten", "宠物", "狗", "小狗", "猫", "小猫", "寵物",
            "貓", "ペット", "犬", "猫", "반려동물", "개", "고양이", "haustier", "hund", "katze",
            "welpe", "mascota", "perro", "gato", "cachorro", "gatito", "animal de compagnie",
            "chien", "chat", "chiot", "chat", "cane", "gatto", "cucciolo", "animal domestico",
        ),
        AiTag.DOCUMENT to listOf(
            "document", "paper", "receipt", "screenshot", "text", "文件", "文档", "纸质", "收据",
            "截图", "文字", "文件", "文件", "收據", "截圖", "書類", "文書", "レシート", "スクリーンショット",
            "문서", "서류", "영수증", "스크린샷", "dokument", "papier", "quittung", "screenshot",
            "documento", "papel", "recibo", "captura", "texte", "texto", "testo",
        ),
        AiTag.NATURE to listOf(
            "nature", "landscape", "outdoor", "scenery", "自然", "风景", "户外", "景色", "自然",
            "風景", "戶外", "自然", "風景", "アウトドア", "自然", "풍경", "야외", "자연", "natur",
            "landschaft", "naturaleza", "paisaje", "natura", "paysage", "natura", "paesaggio",
            "natura", "esterno",
        ),
        AiTag.LANDMARK to listOf(
            "landmark", "architecture", "building", "castle", "church", "temple", "建筑", "地标",
            "城堡", "教堂", "寺庙", "建築", "地標", "教堂", "寺廟", "建築", "建造物", "城", "教会",
            "寺院", "건물", "건축", "성", "교회", "사찰", "gebäude", "architektur", "denkmal",
            "kirche", "edificio", "arquitectura", "monumento", "iglesia", "bâtiment",
            "architecture", "château", "église", "edificio", "architettura", "chiesa",
        ),
        AiTag.DRINK to listOf(
            "drink", "coffee", "tea", "wine", "beer", "beverage", "饮品", "饮料", "咖啡", "茶",
            "酒", "啤酒", "红酒", "飲品", "飲料", "咖啡", "茶", "酒", "ビール", "飲み物", "コーヒー",
            "お茶", "酒", "음료", "커피", "차", "맥주", "와인", "getränk", "kaffee", "tee", "wein",
            "bier", "bebida", "café", "té", "vino", "cerveza", "boisson", "café", "thé", "vin",
            "bière", "bevanda", "caffè", "tè", "vino", "birra",
        ),
        AiTag.DESSERT to listOf(
            "dessert", "cake", "ice cream", "candy", "pastry", "sweet", "甜点", "蛋糕", "冰淇淋",
            "糖果", "甜食", "甜點", "冰淇淋", "スイーツ", "デザート", "ケーキ", "アイスクリーム",
            "디저트", "케이크", "아이스크림", "사탕", "dessert", "kuchen", "eis", "süßigkeit",
            "postre", "pastel", "helado", "dulce", "dessert", "gâteau", "glace", "bonbon",
            "dolce", "torta", "gelato", "caramella",
        ),
        AiTag.FRUIT to listOf(
            "fruit", "apple", "banana", "orange", "strawberry", "lemon", "水果", "苹果", "香蕉",
            "橙子", "草莓", "柠檬", "水果", "蘋果", "香蕉", "橘子", "草莓", "檸檬", "果物", "りんご",
            "バナナ", "オレンジ", "いちご", "과일", "사과", "바나나", "오렌지", "딸기", "obst",
            "apfel", "banane", "erdbeere", "fruta", "manzana", "plátano", "naranja", "fresa",
            "fruit", "pomme", "banane", "fraise", "frutta", "mela", "banana", "arancia", "fragola",
        ),
        AiTag.VEGETABLE to listOf(
            "vegetable", "veggie", "broccoli", "carrot", "tomato", "cucumber", "蔬菜", "西兰花",
            "胡萝卜", "番茄", "黄瓜", "蔬菜", "西蘭花", "紅蘿蔔", "番茄", "黃瓜", "野菜", "ブロッコリー",
            "にんじん", "トマト", "きゅうり", "야채", "채소", "브로콜리", "당근", "토마토", "gemüse",
            "brokkoli", "karotte", "tomate", "verdura", "verduras", "brócoli", "zanahoria",
            "tomate", "légume", "légumes", "brocoli", "carotte", "verdura", "broccoli", "carota",
            "pomodoro",
        ),
        AiTag.ANIMAL to listOf(
            "animal", "wildlife", "wild", "lion", "tiger", "elephant", "panda", "zebra", "bear",
            "动物", "野兽", "狮子", "老虎", "大象", "熊猫", "斑马", "熊", "動物", "獅子", "老虎",
            "大象", "熊貓", "斑馬", "動物", "野生動物", "ライオン", "トラ", "象", "パンダ", "クマ",
            "동물", "야생동물", "사자", "호랑이", "코끼리", "판다", "곰", "tier", "wildtier",
            "löwe", "tiger", "elefant", "bär", "animal", "animales", "león", "tigre", "elefante",
            "oso", "animal", "animal sauvage", "lion", "tigre", "éléphant", "ours", "animale",
            "animale selvatico", "leone", "tigre", "elefante", "orso",
        ),
        AiTag.BIRD to listOf(
            "bird", "eagle", "owl", "parrot", "penguin", "swan", "duck", "鸟", "老鹰", "猫头鹰",
            "鹦鹉", "企鹅", "天鹅", "鸟", "鳥", "老鷹", "貓頭鷹", "鸚鵡", "企鵝", "天鵝", "鳥",
            "鳥類", "鷹", "フクロウ", "オウム", "ペンギン", "白鳥", "새", "독수리", "올빼미",
            "앵무새", "펭귄", "vogel", "adler", "eule", "papagei", "pinguin", "pájaro", "ave",
            "águila", "búho", "loro", "pingüino", "oiseau", "aigle", "hibou", "perroquet",
            "manchot", "uccello", "aquila", "gufo", "pappagallo", "pinguino",
        ),
        AiTag.INSECT to listOf(
            "insect", "bug", "butterfly", "bee", "spider", "ant", "dragonfly", "昆虫", "虫子",
            "蝴蝶", "蜜蜂", "蜘蛛", "蚂蚁", "蜻蜓", "昆蟲", "蟲子", "蝴蝶", "蜜蜂", "蜘蛛", "螞蟻",
            "昆虫", "昆虫", "虫", "蝶", "蜂", "蜘蛛", "トンボ", "곤충", "벌레", "나비", "벌",
            "거미", "개미", "insekt", "schmetterling", "biene", "spinne", "ameise", "insecto",
            "bicho", "mariposa", "abeja", "araña", "hormiga", "insecte", "papillon", "abeille",
            "araignée", "fourmi", "insetto", "farfalla", "ape", "ragno", "formica",
        ),
        AiTag.SEA_LIFE to listOf(
            "sea", "fish", "shark", "whale", "dolphin", "crab", "lobster", "coral", "sea life",
            "海洋", "鱼", "鲨鱼", "鲸鱼", "海豚", "螃蟹", "龙虾", "珊瑚", "鱼", "魚", "鯊魚", "鯨魚",
            "海豚", "螃蟹", "龍蝦", "珊瑚", "海の生き物", "魚", "サメ", "クジラ", "イルカ", "カニ",
            "ロブスター", "바다", "물고기", "상어", "고래", "돌고래", "게", "랍스터", "meerestier",
            "fisch", "hai", "wal", "delfin", "krabbe", "hummer", "koralle", "mar", "pescado",
            "pez", "tiburón", "ballena", "delfín", "cangrejo", "langosta", "mer", "poisson",
            "requin", "baleine", "dauphin", "crabe", "homard", "mare", "pesce", "squalo",
            "balena", "delfino", "granchio", "aragosta",
        ),
        AiTag.REPTILE to listOf(
            "reptile", "snake", "lizard", "turtle", "frog", "crocodile", "dinosaur", "爬行动物",
            "蛇", "蜥蜴", "乌龟", "青蛙", "鳄鱼", "恐龙", "爬蟲", "蛇", "蜥蜴", "烏龜", "青蛙",
            "鱷魚", "恐龍", "爬虫類", "ヘビ", "トカゲ", "カメ", "カエル", "ワニ", "恐竜", "파충류",
            "뱀", "도마뱀", "거북이", "개구리", "악어", "공룡", "reptil", "schlange", "eidechse",
            "schildkröte", "frosch", "krokodil", "dinosaurier", "reptil", "serpiente", "lagarto",
            "tortuga", "rana", "cocodrilo", "dinosaurio", "reptile", "serpent", "lézard",
            "tortue", "grenouille", "crocodile", "dinosaure", "rettile", "serpente", "lucertola",
            "tartaruga", "rana", "coccodrillo", "dinosauro",
        ),
        AiTag.FLOWER to listOf(
            "flower", "blossom", "rose", "tulip", "daisy", "sunflower", "花", "花朵", "玫瑰",
            "郁金香", "雏菊", "向日葵", "花", "花朵", "玫瑰", "鬱金香", "雛菊", "花", "花束",
            "バラ", "チューリップ", "ひまわり", "꽃", "장미", "튤립", "해바라기", "blume",
            "blüte", "rose", "tulpe", "sonnenblume", "flor", "rosa", "tulipán", "girasol",
            "fleur", "rose", "tulipe", "tournesol", "fiore", "rosa", "tulipano", "girasole",
        ),
        AiTag.PLANT to listOf(
            "plant", "tree", "mushroom", "forest", "leaf", "plant", "植物", "树", "蘑菇", "森林",
            "叶子", "植物", "樹", "蘑菇", "森林", "葉子", "植物", "木", "キノコ", "森", "葉", "식물",
            "나무", "버섯", "숲", "잎", "pflanze", "baum", "pilz", "wald", "planta", "árbol",
            "hongo", "bosque", "plante", "arbre", "champignon", "forêt", "pianta", "albero",
            "fungo", "foresta",
        ),
        AiTag.WATER to listOf(
            "water", "beach", "sea", "ocean", "lake", "river", "waterfall", "wave", "水", "海滩",
            "大海", "湖", "河流", "瀑布", "海", "水", "海灘", "海", "湖", "河", "瀑布", "水",
            "海", "ビーチ", "海", "湖", "川", "滝", "물", "바다", "해변", "호수", "강", "폭포",
            "wasser", "strand", "meer", "see", "fluss", "wasserfall", "agua", "playa", "mar",
            "lago", "río", "cascada", "eau", "plage", "mer", "lac", "rivière", "cascade",
            "acqua", "spiaggia", "mare", "lago", "fiume", "cascata",
        ),
        AiTag.MOUNTAIN to listOf(
            "mountain", "hill", "peak", "cliff", "valley", "volcano", "山", "山峰", "悬崖", "山谷",
            "火山", "山", "山峰", "懸崖", "山谷", "山", "山頂", "崖", "谷", "火山", "산", "봉우리",
            "절벽", "계곡", "화산", "berg", "gipfel", "klippe", "tal", "vulkan", "montaña", "colina",
            "pico", "acantilado", "valle", "volcán", "montagne", "colline", "sommet", "falaise",
            "vallée", "volcan", "montagna", "collina", "picco", "scogliera", "valle", "vulcano",
        ),
        AiTag.BRIDGE to listOf(
            "bridge", "viaduct", "桥", "桥梁", "天桥", "橋", "橋樑", "橋", "橋", "다리", "교량",
            "brücke", "puente", "pont", "ponte",
        ),
        AiTag.CAR to listOf(
            "car", "vehicle", "auto", "suv", "taxi", "汽车", "车", "轿车", "车辆", "汽車", "車",
            "轎車", "車輛", "車", "自動車", "クルマ", "車", "자동차", "차", "auto", "fahrzeug",
            "wagen", "coche", "carro", "automóvil", "vehículo", "voiture", "véhicule", "auto",
            "macchina", "veicolo", "automobile",
        ),
        AiTag.BUS to listOf(
            "bus", "coach", "公交", "巴士", "公交车", "巴士", "公車", "バス", "버스", "bus",
            "autobús", "autobus",
        ),
        AiTag.TRUCK to listOf(
            "truck", "van", "tractor", "lorry", "卡车", "货车", "拖拉机", "卡車", "貨車", "拖拉機",
            "トラック", "トラクター", "트럭", "트랙터", "lastwagen", "lkw", "traktor", "camión",
            "camioneta", "tractor", "camion", "tracteur", "camion", "trattore",
        ),
        AiTag.TRAIN to listOf(
            "train", "railway", "subway", "metro", "locomotive", "火车", "列车", "地铁", "高铁",
            "火車", "列車", "地鐵", "高鐵", "汽車", "電車", "列車", "地下鉄", "기차", "열차",
            "지하철", "zug", "bahn", "eisenbahn", "ubahn", "tren", "ferrocarril", "metro", "train",
            "métro", "train", "treno", "ferrovia", "metropolitana",
        ),
        AiTag.BOAT to listOf(
            "boat", "ship", "sailboat", "yacht", "ferry", "cruise", "船", "轮船", "帆船", "游艇",
            "邮轮", "船", "輪船", "帆船", "遊艇", "船", "ボート", "船", "ヨット", "フェリー",
            "배", "보트", "선박", "요트", "schiff", "boot", "segelschiff", "yacht", "barco",
            "buque", "yate", "velero", "bateau", "navire", "voilier", "barca", "nave", "veliero",
            "yacht",
        ),
        AiTag.AIRPLANE to listOf(
            "airplane", "plane", "aircraft", "jet", "airport", "飞机", "航班", "机场", "航空",
            "飛機", "機場", "航空", "飛行機", "航空機", "空港", "비행기", "항공기", "공항",
            "flugzeug", "flughafen", "avión", "aeropuerto", "avion", "aéroport", "aereo",
            "aeroplano", "aeroporto",
        ),
        AiTag.BIKE to listOf(
            "bike", "bicycle", "motorcycle", "scooter", "自行车", "单车", "摩托", "电动车",
            "單車", "腳踏車", "摩托車", "自転車", "バイク", "オートバイ", "자전거", "오토바이",
            "바이크", "fahrrad", "motorrad", "roller", "bicicleta", "moto", "monopatín",
            "vélo", "bicyclette", "moto", "scooter", "bicicletta", "motocicletta", "scooter",
        ),
        AiTag.PEOPLE to listOf(
            "people", "person", "man", "woman", "portrait", "selfie", "family", "friend", "face",
            "人", "人物", "朋友", "家人", "自拍", "肖像", "人像", "人", "人物", "自拍", "肖像",
            "人", "人物", "ポートレート", "自撮り", "仲間", "사람", "인물", "셀카", "가족", "친구",
            "mensch", "person", "porträt", "selfie", "persona", "gente", "retrato", "selfi",
            "personne", "gens", "portrait", "selfie", "persona", "persone", "ritratto", "selfie",
        ),
        AiTag.CLOTHING to listOf(
            "clothing", "clothes", "shirt", "dress", "shoes", "hat", "jacket", "衣服", "服装",
            "衬衫", "裙子", "鞋子", "帽子", "外套", "衣服", "服裝", "襯衫", "裙子", "鞋子", "帽子",
            "服", "衣服", "シャツ", "ドレス", "靴", "帽子", "コート", "옷", "의류", "셔츠",
            "원피스", "신발", "모자", "kleidung", "kleid", "hemd", "schuhe", "hut", "jacke",
            "ropa", "camisa", "vestido", "zapatos", "sombrero", "chaqueta", "vêtements",
            "chemise", "robe", "chaussures", "chapeau", "veste", "abbigliamento", "camicia",
            "vestito", "scarpe", "cappello", "giacca",
        ),
        AiTag.ACCESSORY to listOf(
            "accessory", "bag", "handbag", "wallet", "watch", "umbrella", "jewelry", "sunglasses",
            "配饰", "包包", "钱包", "手表", "雨伞", "首饰", "墨镜", "配飾", "袋", "錢包", "手錶",
            "雨傘", "首飾", "太陽眼鏡", "アクセサリー", "バッグ", "財布", "時計", "傘", "ジュエリー",
            "サングラス", "액세서리", "가방", "지갑", "시계", "우산", "보석", "선글라스",
            "accessoire", "tasche", "geldbörse", "uhr", "regenschirm", "schmuck", "sonnenbrille",
            "accesorio", "bolso", "cartera", "reloj", "paraguas", "joyería", "gafas de sol",
            "accessoire", "sac", "portefeuille", "montre", "parapluie", "bijou", "lunettes",
            "accessorio", "borsa", "portafoglio", "orologio", "ombrello", "gioielli", "occhiali",
        ),
        AiTag.ELECTRONICS to listOf(
            "electronics", "computer", "laptop", "phone", "tv", "television", "screen", "camera",
            "电子", "电脑", "笔记本", "手机", "电视", "屏幕", "電子", "電腦", "筆記型電腦", "手機",
            "電視", "螢幕", "電子機器", "パソコン", "ノートパソコン", "スマホ", "電話", "テレビ",
            "전자제품", "컴퓨터", "노트북", "휴대폰", "텔레비전", "화면", "elektronik", "computer",
            "laptop", "handy", "fernseher", "bildschirm", "electrónica", "ordenador", "portátil",
            "teléfono", "televisor", "pantalla", "électronique", "ordinateur", "téléphone",
            "télévision", "écran", "elettronica", "computer", "portatile", "telefono",
            "televisione", "schermo",
        ),
        AiTag.CAMERA to listOf(
            "camera", "lens", "tripod", "photo gear", "相机", "镜头", "摄像机", "相機", "鏡頭",
            "攝影機", "カメラ", "レンズ", "三脚", "카메라", "렌즈", "삼각대", "kamera", "objektiv",
            "stativ", "cámara", "objetivo", "trípode", "appareil photo", "objectif", "trépied",
            "fotocamera", "obiettivo", "treppiede",
        ),
        AiTag.MUSIC to listOf(
            "music", "instrument", "guitar", "piano", "violin", "drum", "音乐", "乐器", "吉他",
            "钢琴", "小提琴", "鼓", "音樂", "樂器", "吉他", "鋼琴", "小提琴", "音楽", "楽器",
            "ギター", "ピアノ", "バイオリン", "ドラム", "음악", "악기", "기타", "피아노", "바이올린",
            "드럼", "musik", "instrument", "gitarre", "klavier", "geige", "trommel", "música",
            "instrumento", "guitarra", "piano", "violín", "tambor", "musique", "instrument",
            "guitare", "violon", "tambour", "musica", "strumento", "chitarra", "violino", "tamburo",
        ),
        AiTag.SPORT to listOf(
            "sport", "sports", "ball", "football", "basketball", "soccer", "tennis", "gym",
            "fitness", "运动", "体育", "球", "足球", "篮球", "网球", "健身", "運動", "體育", "球",
            "足球", "籃球", "網球", "健身", "スポーツ", "ボール", "サッカー", "バスケ", "テニス",
            "ジム", "운동", "스포츠", "축구", "농구", "테니스", "헬스", "sport", "ball",
            "fußball", "basketball", "tennis", "fitnessstudio", "deporte", "balón", "fútbol",
            "baloncesto", "gimnasio", "sport", "ballon", "football", "panier", "gym", "sport",
            "palla", "calcio", "pallacanestro", "palestra",
        ),
        AiTag.TOY to listOf(
            "toy", "doll", "teddy", "puzzle", "balloon", "lego", "玩具", "娃娃", "泰迪熊", "拼图",
            "气球", "积木", "玩具", "娃娃", "泰迪熊", "拼圖", "氣球", "積木", "おもちゃ", "ぬいぐるみ",
            "パズル", "風船", "ブロック", "장난감", "인형", "퍼즐", "풍선", "블록", "spielzeug",
            "puppe", "teddy", "puzzle", "luftballon", "juguete", "muñeca", "peluche", "rompecabezas",
            "globo", "jouet", "poupée", "peluche", "puzzle", "ballon", "giocattolo", "bambola",
            "peluche", "puzzle", "palloncino",
        ),
        AiTag.FURNITURE to listOf(
            "furniture", "sofa", "chair", "table", "bed", "desk", "shelf", "家具", "沙发", "椅子",
            "桌子", "床", "书桌", "家具", "沙發", "椅子", "桌子", "床", "書桌", "家具", "ソファ",
            "椅子", "机", "ベッド", "デスク", "가구", "소파", "의자", "테이블", "침대", "책상",
            "möbel", "sofa", "stuhl", "tisch", "bett", "schreibtisch", "mueble", "sofá", "silla",
            "mesa", "cama", "escritorio", "meuble", "canapé", "chaise", "table", "lit", "bureau",
            "mobile", "divano", "sedia", "tavolo", "letto", "scrivania",
        ),
        AiTag.KITCHEN to listOf(
            "kitchen", "cook", "cooking", "pan", "pot", "bowl", "plate", "厨房", "做饭", "烹饪",
            "锅", "碗", "盘子", "廚房", "煮飯", "烹飪", "鍋", "碗", "盤子", "キッチン", "料理",
            "フライパン", "鍋", "お皿", "주방", "요리", "프라이팬", "냄비", "접시", "küche",
            "kochen", "pfanne", "topf", "schüssel", "teller", "cocina", "cocinar", "sartén",
            "olla", "cuenco", "plato", "cuisine", "cuisiner", "poêle", "marmite", "bol",
            "assiette", "cucina", "cucinare", "padella", "pentola", "ciotola", "piatto",
        ),
    )

    fun keywordsFor(tag: AiTag): List<String> = keywords[tag].orEmpty()

    /**
     * True when [term] names [tag] in any supported language. CJK terms match as substrings
     * (so "猫咪" finds pets); Latin terms match whole words so short queries do not leak.
     */
    fun matches(tag: AiTag, term: String): Boolean {
        val needle = term.trim().lowercase()
        if (needle.isEmpty()) return false
        val cjk = needle.any { it.code >= 0x2E80 }
        return keywordsFor(tag).any { keyword ->
            val words = keyword.lowercase().split(' ')
            if (cjk) {
                words.any { word -> word.contains(needle) || needle.contains(word) }
            } else {
                words.any { word -> latinMatch(word, needle) }
            }
        }
    }

    private fun latinMatch(word: String, term: String): Boolean {
        if (word == term) return true
        val wordSingular = word.removeSuffix("s")
        val termSingular = term.removeSuffix("s")
        return wordSingular == term || word == termSingular || wordSingular == termSingular
    }
}
