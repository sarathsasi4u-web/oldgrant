package com.tinytots.study3d.data

/** Static lesson content for ages 1-6. Kept as plain in-code data - no network, no external assets. */

data class LetterItem(val letter: Char, val word: String, val emoji: String)

val alphabetItems: List<LetterItem> = listOf(
    LetterItem('A', "Apple", "🍎"),
    LetterItem('B', "Ball", "⚽"),
    LetterItem('C', "Cat", "🐱"),
    LetterItem('D', "Dog", "🐶"),
    LetterItem('E', "Elephant", "🐘"),
    LetterItem('F', "Fish", "🐟"),
    LetterItem('G', "Grapes", "🍇"),
    LetterItem('H', "Hat", "🎩"),
    LetterItem('I', "Ice Cream", "🍦"),
    LetterItem('J', "Juice", "🧃"),
    LetterItem('K', "Kite", "🪁"),
    LetterItem('L', "Lion", "🦁"),
    LetterItem('M', "Moon", "🌙"),
    LetterItem('N', "Nest", "🪺"),
    LetterItem('O', "Orange", "🍊"),
    LetterItem('P', "Pig", "🐷"),
    LetterItem('Q', "Queen", "👸"),
    LetterItem('R', "Rabbit", "🐰"),
    LetterItem('S', "Sun", "☀️"),
    LetterItem('T', "Tiger", "🐯"),
    LetterItem('U', "Umbrella", "☂️"),
    LetterItem('V', "Van", "🚐"),
    LetterItem('W', "Watermelon", "🍉"),
    LetterItem('X', "X-ray", "🩻"),
    LetterItem('Y', "Yo-yo", "🪀"),
    LetterItem('Z', "Zebra", "🦓")
)

data class NumberItem(val value: Int, val word: String)

val numberItems: List<NumberItem> = listOf(
    NumberItem(1, "One"), NumberItem(2, "Two"), NumberItem(3, "Three"),
    NumberItem(4, "Four"), NumberItem(5, "Five"), NumberItem(6, "Six"),
    NumberItem(7, "Seven"), NumberItem(8, "Eight"), NumberItem(9, "Nine"),
    NumberItem(10, "Ten")
)

data class ColorItem(val name: String, val hex: Long, val emoji: String)

val colorItems: List<ColorItem> = listOf(
    ColorItem("Red", 0xFFEF476F, "❤️"),
    ColorItem("Orange", 0xFFFF8500, "🧡"),
    ColorItem("Yellow", 0xFFFFD60A, "💛"),
    ColorItem("Green", 0xFF06D6A0, "💚"),
    ColorItem("Blue", 0xFF118AB2, "💙"),
    ColorItem("Purple", 0xFF9B5DE5, "💜"),
    ColorItem("Pink", 0xFFFF6FB5, "🤍")
)

data class AnimalItem(val name: String, val emoji: String, val sound: String)

val animalItems: List<AnimalItem> = listOf(
    AnimalItem("Dog", "🐶", "Woof Woof"),
    AnimalItem("Cat", "🐱", "Meow Meow"),
    AnimalItem("Cow", "🐄", "Moo Moo"),
    AnimalItem("Lion", "🦁", "Roar"),
    AnimalItem("Duck", "🦆", "Quack Quack"),
    AnimalItem("Sheep", "🐑", "Baa Baa"),
    AnimalItem("Horse", "🐴", "Neigh"),
    AnimalItem("Elephant", "🐘", "Toot Toot"),
    AnimalItem("Frog", "🐸", "Ribbit"),
    AnimalItem("Bird", "🐦", "Tweet Tweet")
)

/** Module identifiers used for star-progress tracking. */
enum class LessonModule(val displayName: String) {
    SHAPES("Shapes"),
    NUMBERS("Numbers"),
    ALPHABET("Alphabet"),
    COLORS("Colors"),
    ANIMALS("Animals")
}
