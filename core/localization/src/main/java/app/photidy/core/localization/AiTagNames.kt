package app.photidy.core.localization

import app.photidy.core.model.AiTag

/** Localized display names for every on-device AI label. */
object AiTagNames {
    fun labelRes(tag: AiTag): Int = when (tag) {
        AiTag.FOOD -> R.string.filters_ai_food
        AiTag.PET -> R.string.filters_ai_pet
        AiTag.DOCUMENT -> R.string.filters_ai_document
        AiTag.NATURE -> R.string.filters_ai_nature
        AiTag.LANDMARK -> R.string.filters_ai_landmark
        AiTag.DRINK -> R.string.filters_ai_drink
        AiTag.DESSERT -> R.string.filters_ai_dessert
        AiTag.FRUIT -> R.string.filters_ai_fruit
        AiTag.VEGETABLE -> R.string.filters_ai_vegetable
        AiTag.ANIMAL -> R.string.filters_ai_animal
        AiTag.BIRD -> R.string.filters_ai_bird
        AiTag.INSECT -> R.string.filters_ai_insect
        AiTag.SEA_LIFE -> R.string.filters_ai_sea_life
        AiTag.REPTILE -> R.string.filters_ai_reptile
        AiTag.FLOWER -> R.string.filters_ai_flower
        AiTag.PLANT -> R.string.filters_ai_plant
        AiTag.WATER -> R.string.filters_ai_water
        AiTag.MOUNTAIN -> R.string.filters_ai_mountain
        AiTag.BRIDGE -> R.string.filters_ai_bridge
        AiTag.CAR -> R.string.filters_ai_car
        AiTag.BUS -> R.string.filters_ai_bus
        AiTag.TRUCK -> R.string.filters_ai_truck
        AiTag.TRAIN -> R.string.filters_ai_train
        AiTag.BOAT -> R.string.filters_ai_boat
        AiTag.AIRPLANE -> R.string.filters_ai_airplane
        AiTag.BIKE -> R.string.filters_ai_bike
        AiTag.PEOPLE -> R.string.filters_ai_people
        AiTag.CLOTHING -> R.string.filters_ai_clothing
        AiTag.ACCESSORY -> R.string.filters_ai_accessory
        AiTag.ELECTRONICS -> R.string.filters_ai_electronics
        AiTag.CAMERA -> R.string.filters_ai_camera
        AiTag.MUSIC -> R.string.filters_ai_music
        AiTag.SPORT -> R.string.filters_ai_sport
        AiTag.TOY -> R.string.filters_ai_toy
        AiTag.FURNITURE -> R.string.filters_ai_furniture
        AiTag.KITCHEN -> R.string.filters_ai_kitchen
    }
}
