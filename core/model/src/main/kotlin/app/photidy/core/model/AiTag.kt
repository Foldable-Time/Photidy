package app.photidy.core.model

import kotlinx.serialization.Serializable

/** Friendly labels produced by the optional on-device model. */
@Serializable
enum class AiTag {
    FOOD,
    PET,
    DOCUMENT,
    NATURE,
    LANDMARK,
    DRINK,
    DESSERT,
    FRUIT,
    VEGETABLE,
    ANIMAL,
    BIRD,
    INSECT,
    SEA_LIFE,
    REPTILE,
    FLOWER,
    PLANT,
    WATER,
    MOUNTAIN,
    BRIDGE,
    CAR,
    BUS,
    TRUCK,
    TRAIN,
    BOAT,
    AIRPLANE,
    BIKE,
    PEOPLE,
    CLOTHING,
    ACCESSORY,
    ELECTRONICS,
    CAMERA,
    MUSIC,
    SPORT,
    TOY,
    FURNITURE,
    KITCHEN,
}

/** Downloadable model sizes. Larger tiers trade speed for better recognition. */
@Serializable
enum class AiModelTier {
    LIGHT,
    BALANCED,
    ACCURATE,
}

/**
 * Maps ImageNet-style label strings onto friendly categories. Pure and deterministic so the
 * mapping can be unit tested without the model or Android.
 */
object AiTagging {

    /** Bump when the label mapping changes so previously analyzed photos are re-tagged. */
    const val VERSION = 2

    private val words: Map<AiTag, List<String>> = mapOf(
        AiTag.FOOD to listOf(
            "pizza", "hamburger", "hotdog", "cheeseburger", "hot pot", "carbonara",
            "meat loaf", "potpie", "burrito", "guacamole", "consomme", "trifle",
            "french loaf", "bagel", "pretzel", "mashed potato", "ice cream", "ice lolly",
            "chocolate sauce", "dough", "confectionery", "rotisserie", "bakery",
        ),
        AiTag.PET to listOf(
            "dog", "puppy", "cat", "kitten", "tabby", "tiger cat", "persian cat",
            "siamese cat", "egyptian cat", "hamster", "guinea pig", "rabbit", "wood rabbit",
            "angora", "chihuahua", "papillon", "maltese", "pekinese", "shih-tzu",
            "terrier", "spaniel", "retriever", "hound", "poodle", "shepherd", "collie",
            "mastiff", "schnauzer", "pinscher", "setter", "bulldog", "pug", "samoyed",
            "pomeranian", "malamute", "husky", "dalmatian", "boxer", "beagle",
            "bloodhound", "whippet", "borzoi", "saluki", "kelpie", "lhasa", "cairn",
            "airedale", "dandie", "komondor", "briard", "kuvasz", "vizsla", "weimaraner",
            "clumber", "basset", "bluetick", "redbone", "otterhound", "affenpinscher",
            "basenji", "leonberg", "newfoundland", "pyrenees", "brabancon", "pembroke",
            "cardigan", "keeshond", "schipperke", "groenendael", "malinois", "kelpie",
            "chow", "eskimo", "griffon", "coonhound", "deerhound", "elkhound",
            "ridgeback", "bullterrier", "pointer", "wheaten", "scotch", "tibetan",
            "silky", "west highland", "yorkshire", "norwich", "norfolk", "bedlington",
            "border", "kerry blue", "irish terrier", "soft-coated", "lakeland",
            "sealyham", "australian terrier", "toy terrier", "giant schnauzer",
            "standard schnauzer", "miniature schnauzer", "miniature poodle",
            "toy poodle", "standard poodle", "cocker spaniel", "sussex spaniel",
            "welsh springer", "english springer", "brittany spaniel", "blenheim spaniel",
            "japanese spaniel", "irish water spaniel", "chesapeake bay retriever",
            "flat-coated retriever", "curly-coated retriever", "golden retriever",
            "labrador retriever", "german short-haired pointer", "english setter",
            "irish setter", "gordon setter", "rhodesian ridgeback", "afghan hound",
            "irish wolfhound", "italian greyhound", "ibizan hound", "norwegian elkhound",
            "scottish deerhound", "walker hound", "english foxhound", "black-and-tan coonhound",
            "greater swiss mountain dog", "bernese mountain dog", "old english sheepdog",
            "shetland sheepdog", "border collie", "bouvier des flandres", "tibetan terrier",
            "west highland white terrier", "border terrier", "wire-haired fox terrier",
            "siberian husky", "great dane", "saint bernard", "french bulldog",
            "bull mastiff", "tibetan mastiff", "mexican hairless", "miniature pinscher",
            "german shepherd", "rottweiler", "doberman", "shiba",
        ),
        AiTag.DOCUMENT to listOf(
            "web site", "menu", "envelope", "notebook", "binder", "book jacket",
            "comic book", "crossword puzzle", "crossword", "packet", "street sign",
            "traffic light", "filing cabinet", "document", "paper", "receipt",
        ),
        AiTag.NATURE to listOf(
            "seashore", "lakeside", "lakeshore", "promontory", "sandbar", "cliff",
            "coral reef", "geyser", "volcano", "alp", "valley",
        ),
        AiTag.LANDMARK to listOf(
            "castle", "palace", "monastery", "church", "mosque", "stupa", "bell cote",
            "lighthouse", "suspension bridge", "steel arch bridge", "viaduct", "dock",
            "fountain", "obelisk", "triumphal arch", "boathouse", "greenhouse", "barn",
            "cinema", "bookshop", "grocery store", "library", "restaurant", "prison",
            "shoji", "mobile home", "yurt", "dome", "planetarium", "megalith",
            "totem pole", "stone wall", "apiary", "bakery", "barbershop", "butcher shop",
            "shoe shop", "tobacco shop", "toyshop", "lumbermill", "water tower",
        ),
        AiTag.DRINK to listOf(
            "beer bottle", "beer glass", "red wine", "wine bottle", "espresso",
            "coffee mug", "coffeepot", "cup", "eggnog", "cocktail shaker", "goblet",
            "water jug", "water bottle", "whiskey jug", "pop bottle", "milk can",
            "teapot", "coffee", "wine", "beer", "drink",
        ),
        AiTag.DESSERT to listOf(
            "ice cream", "ice lolly", "trifle", "chocolate sauce", "confectionery",
            "dough", "bagel", "pretzel", "cake", "dessert", "candy", "pastry",
        ),
        AiTag.FRUIT to listOf(
            "granny smith", "strawberry", "orange", "lemon", "fig", "pineapple",
            "banana", "jackfruit", "custard apple", "pomegranate", "apple", "fruit",
            "pear", "grape", "watermelon", "cherry", "peach", "mango",
        ),
        AiTag.VEGETABLE to listOf(
            "head cabbage", "broccoli", "cauliflower", "zucchini", "spaghetti squash",
            "acorn squash", "butternut squash", "cucumber", "artichoke", "bell pepper",
            "cardoon", "mushroom", "corn", "cabbage", "carrot", "tomato", "onion",
            "potato", "vegetable",
        ),
        AiTag.ANIMAL to listOf(
            "lion", "tiger", "leopard", "snow leopard", "jaguar", "cougar", "lynx",
            "cheetah", "brown bear", "american black bear", "ice bear", "sloth bear",
            "indian elephant", "african elephant", "tusker", "lesser panda", "giant panda",
            "zebra", "hippopotamus", "ox", "water buffalo", "bison", "ram", "bighorn",
            "ibex", "hartebeest", "impala", "gazelle", "arabian camel", "llama", "weasel",
            "mink", "polecat", "black-footed ferret", "otter", "skunk", "badger",
            "armadillo", "three-toed sloth", "orangutan", "gorilla", "chimpanzee",
            "gibbon", "siamang", "guenon", "patas", "baboon", "macaque", "langur",
            "colobus", "proboscis monkey", "marmoset", "capuchin", "howler monkey",
            "titi", "spider monkey", "squirrel monkey", "madagascar cat", "indri",
            "wallaby", "koala", "wombat", "echidna", "platypus", "timber wolf",
            "white wolf", "red wolf", "coyote", "dingo", "dhole", "african hunting dog",
            "hyena", "red fox", "kit fox", "arctic fox", "grey fox", "mongoose",
            "meerkat", "porcupine", "fox squirrel", "marmot", "beaver", "sorrel",
            "hog", "wild boar", "warthog", "giraffe", "deer", "kangaroo", "squirrel",
            "hedgehog", "raccoon", "moose", "elk",
        ),
        AiTag.BIRD to listOf(
            "cock", "hen", "ostrich", "brambling", "goldfinch", "house finch", "junco",
            "indigo bunting", "robin", "bulbul", "jay", "magpie", "chickadee",
            "water ouzel", "kite", "bald eagle", "vulture", "great grey owl",
            "black grouse", "ptarmigan", "ruffed grouse", "prairie chicken", "peacock",
            "quail", "partridge", "african grey", "macaw", "cockatoo", "lorikeet",
            "coucal", "bee eater", "hornbill", "hummingbird", "jacamar", "toucan",
            "drake", "merganser", "goose", "black swan", "white stork", "black stork",
            "spoonbill", "flamingo", "heron", "egret", "bittern", "crane", "limpkin",
            "gallinule", "coot", "bustard", "turnstone", "sandpiper", "redshank",
            "dowitcher", "oystercatcher", "pelican", "king penguin", "albatross",
            "parrot", "eagle", "owl", "swan", "penguin", "bird",
        ),
        AiTag.INSECT to listOf(
            "tiger beetle", "ladybug", "ground beetle", "long-horned beetle",
            "leaf beetle", "dung beetle", "rhinoceros beetle", "weevil", "fly", "bee",
            "ant", "grasshopper", "cricket", "walking stick", "cockroach", "mantis",
            "cicada", "leafhopper", "lacewing", "dragonfly", "damselfly", "admiral",
            "ringlet", "monarch", "cabbage butterfly", "sulphur butterfly", "lycaenid",
            "harvestman", "scorpion", "tick", "centipede", "black and gold garden spider",
            "barn spider", "garden spider", "black widow", "tarantula", "wolf spider",
            "butterfly", "beetle", "spider", "insect",
        ),
        AiTag.SEA_LIFE to listOf(
            "tench", "goldfish", "great white shark", "tiger shark", "hammerhead",
            "electric ray", "stingray", "jellyfish", "sea anemone", "brain coral",
            "flatworm", "nematode", "conch", "snail", "slug", "sea slug", "chiton",
            "chambered nautilus", "dungeness crab", "rock crab", "fiddler crab",
            "king crab", "american lobster", "spiny lobster", "crayfish", "hermit crab",
            "isopod", "grey whale", "killer whale", "dugong", "sea lion", "loggerhead",
            "leatherback turtle", "mud turtle", "terrapin", "box turtle", "starfish",
            "sea urchin", "sea cucumber", "barracouta", "eel", "coho", "rock beauty",
            "anemone fish", "sturgeon", "gar", "lionfish", "puffer", "trilobite",
            "fish", "shark", "whale", "dolphin", "crab", "lobster", "coral", "seafood",
        ),
        AiTag.REPTILE to listOf(
            "fire salamander", "common newt", "eft", "spotted salamander", "axolotl",
            "bullfrog", "tree frog", "tailed frog", "banded gecko", "common iguana",
            "american chameleon", "whiptail", "agama", "frilled lizard",
            "alligator lizard", "gila monster", "green lizard", "african chameleon",
            "komodo dragon", "african crocodile", "american alligator", "triceratops",
            "thunder snake", "ringneck snake", "hognose snake", "green snake",
            "king snake", "garter snake", "water snake", "vine snake", "night snake",
            "boa constrictor", "rock python", "indian cobra", "green mamba",
            "sea snake", "horned viper", "diamondback", "sidewinder", "amphibian",
            "frog", "newt", "salamander", "lizard", "gecko", "iguana", "chameleon",
            "snake", "python", "cobra", "crocodile", "alligator", "turtle", "dinosaur",
        ),
        AiTag.FLOWER to listOf(
            "daisy", "rapeseed", "yellow lady's slipper", "hip", "buckeye",
            "sunflower", "flower", "blossom", "rose", "tulip",
        ),
        AiTag.PLANT to listOf(
            "acorn", "coral fungus", "agaric", "gyromitra", "stinkhorn", "earthstar",
            "hen-of-the-woods", "bolete", "mushroom", "hay", "corn", "flower",
            "daisy", "rapeseed", "yellow lady's slipper", "buckeye", "plant", "tree",
        ),
        AiTag.WATER to listOf(
            "seashore", "lakeside", "lakeshore", "coral reef", "sandbar", "promontory",
            "geyser", "fountain", "breakwater", "pier", "dock", "dam", "beach", "sea",
            "ocean", "lake", "river", "waterfall", "water",
        ),
        AiTag.MOUNTAIN to listOf(
            "alp", "cliff", "valley", "volcano", "mountain", "hill", "peak",
        ),
        AiTag.BRIDGE to listOf(
            "suspension bridge", "steel arch bridge", "viaduct", "bridge",
        ),
        AiTag.CAR to listOf(
            "cab", "convertible", "jeep", "limousine", "model t", "passenger car",
            "pickup", "racer", "sports car", "beach wagon", "go-kart", "golfcart",
            "car mirror", "car wheel", "car", "taxi", "sedan", "suv",
        ),
        AiTag.BUS to listOf(
            "school bus", "minibus", "trolleybus", "bus",
        ),
        AiTag.TRUCK to listOf(
            "garbage truck", "moving van", "trailer truck", "tow truck", "forklift",
            "tractor", "snowplow", "harvester", "thresher", "half track", "truck",
            "van", "excavator",
        ),
        AiTag.TRAIN to listOf(
            "bullet train", "electric locomotive", "freight car", "steam locomotive",
            "streetcar", "train", "locomotive", "subway", "railway",
        ),
        AiTag.BOAT to listOf(
            "aircraft carrier", "canoe", "catamaran", "container ship", "fireboat",
            "gondola", "lifeboat", "liner", "schooner", "speedboat", "submarine",
            "trimaran", "yawl", "paddlewheel", "wreck", "boat", "ship", "sailboat",
            "yacht", "ferry",
        ),
        AiTag.AIRPLANE to listOf(
            "airliner", "airship", "plane", "warplane", "space shuttle", "airplane",
            "aircraft", "jet", "helicopter", "airport",
        ),
        AiTag.BIKE to listOf(
            "bicycle-built-for-two", "mountain bike", "moped", "motor scooter",
            "tricycle", "unicycle", "jinrikisha", "bicycle", "bike", "motorcycle",
            "scooter",
        ),
        AiTag.PEOPLE to listOf(
            "ballplayer", "groom", "scuba diver", "pirate", "person", "people", "man",
            "woman", "child", "baby", "portrait", "selfie", "face", "family", "friend",
        ),
        AiTag.CLOTHING to listOf(
            "abaya", "academic gown", "apron", "bathing cap", "bearskin", "bikini",
            "bonnet", "bow tie", "brassiere", "cardigan", "cloak", "clog",
            "cowboy boot", "cowboy hat", "diaper", "fur coat", "gown", "hoopskirt",
            "jean", "jersey", "kimono", "knee pad", "lab coat", "loafer", "maillot",
            "miniskirt", "mitten", "military uniform", "overskirt", "pajama", "poncho",
            "running shoe", "sandal", "sarong", "sweatshirt", "swimming trunks",
            "sock", "sombrero", "suit", "trench coat", "vestment", "wig", "shirt",
            "dress", "shoe", "hat", "clothes", "clothing",
        ),
        AiTag.ACCESSORY to listOf(
            "backpack", "purse", "wallet", "umbrella", "necklace", "sunglass",
            "sunglasses", "digital watch", "face powder", "hair slide", "hair spray",
            "lipstick", "lotion", "perfume", "buckle", "bag", "watch", "jewelry",
        ),
        AiTag.ELECTRONICS to listOf(
            "laptop", "desktop computer", "computer keyboard", "monitor", "screen",
            "mouse", "printer", "photocopier", "cellular telephone", "dial telephone",
            "pay-phone", "ipod", "cassette", "cassette player", "cd player",
            "tape player", "radio", "television", "modem", "remote control",
            "loudspeaker", "microphone", "projector", "oscilloscope", "digital clock",
            "joystick", "hand-held computer", "hard disc", "space bar", "switch",
            "electric fan", "space heater", "vacuum", "washer", "sewing machine",
            "computer", "phone", "television", "tv", "speaker", "headphones",
        ),
        AiTag.CAMERA to listOf(
            "polaroid camera", "reflex camera", "lens cap", "tripod", "binoculars",
            "loupe", "camera", "lens",
        ),
        AiTag.MUSIC to listOf(
            "accordion", "acoustic guitar", "banjo", "bassoon", "brass", "cello",
            "chime", "cornet", "drum", "electric guitar", "flute", "french horn",
            "gong", "grand piano", "harmonica", "harp", "maraca", "marimba", "oboe",
            "ocarina", "organ", "panpipe", "sax", "steel drum", "trombone", "upright",
            "violin", "whistle", "guitar", "piano", "music", "instrument",
        ),
        AiTag.SPORT to listOf(
            "baseball", "basketball", "balance beam", "bobsled", "croquet ball",
            "dumbbell", "golf ball", "horizontal bar", "parallel bars",
            "ping-pong ball", "puck", "racket", "rugby ball", "ski", "soccer ball",
            "tennis ball", "volleyball", "punching bag", "barbell", "sport", "ball",
            "football", "tennis", "golf", "fitness", "gym",
        ),
        AiTag.TOY to listOf(
            "balloon", "carousel", "jack-o'-lantern", "jigsaw puzzle", "pinwheel",
            "teddy", "toyshop", "swing", "toy", "doll", "lego", "puzzle",
        ),
        AiTag.FURNITURE to listOf(
            "bookcase", "china cabinet", "desk", "dining table", "four-poster",
            "folding chair", "rocking chair", "studio couch", "wardrobe", "cradle",
            "crib", "bassinet", "throne", "park bench", "chest", "chiffonier",
            "entertainment center", "sofa", "bed", "chair", "table", "couch",
            "furniture",
        ),
        AiTag.KITCHEN to listOf(
            "plate", "frying pan", "dutch oven", "crock pot", "wok", "mixing bowl",
            "soup bowl", "saltshaker", "stove", "refrigerator", "microwave",
            "dishwasher", "toaster", "teapot", "coffeepot", "espresso maker",
            "caldron", "ladle", "spatula", "wooden spoon", "strainer", "measuring cup",
            "tray", "can opener", "corkscrew", "bottlecap", "dishrag", "pot", "pan",
            "bowl", "kitchen", "utensil",
        ),
    )

    private data class Rule(val tag: AiTag, val regex: Regex)

    private val rules: List<Rule> = words.flatMap { (tag, keywords) ->
        keywords.map { keyword ->
            Rule(tag, Regex("\\b${Regex.escape(keyword)}\\b", RegexOption.IGNORE_CASE))
        }
    }

    /** Returns every category that matches any of [labels], in enum order. */
    fun tagsFor(labels: List<String>): List<AiTag> {
        if (labels.isEmpty()) return emptyList()
        val text = labels.joinToString(" ")
        return rules.asSequence()
            .filter { it.regex.containsMatchIn(text) }
            .map { it.tag }
            .distinct()
            .sortedBy { it.ordinal }
            .toList()
    }
}
