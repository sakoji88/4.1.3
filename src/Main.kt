import kotlin.random.Random

val ALPHABET = listOf('А','Б','В','Г','Д','Е','Ё','Ж','З','И','Й','К','Л','М','Н','О','П','Р','С','Т','У','Ф','Х','Ц','Ч','Ш','Щ','Ъ','Ы','Ь','Э','Ю','Я')
val N = ALPHABET.size

fun generateTable(randomize: Boolean = false, randomShift: Boolean = false): List<List<Char>> {
    val firstRow = if (randomize) ALPHABET.shuffled() else ALPHABET
    val table = mutableListOf<List<Char>>()
    val usedShifts = mutableSetOf<Int>()

    for (i in 0 until N) {
        val shift = if (randomShift) {
            (0 until N).filter { it !in usedShifts }.random().also { usedShifts.add(it) }
        } else {
            i
        }
        val row = firstRow.drop(shift) + firstRow.take(shift)
        table.add(row)
    }
    return table
}

fun printTable(table: List<List<Char>>) {
    for (row in table) {
        println(row.joinToString(" "))
    }
}

fun extendKey(text: String, key: String): String {
    val times = (text.length / key.length) + 1
    return (key.repeat(times)).take(text.length)
}

fun encrypt(text: String, key: String, table: List<List<Char>>): String {
    val cipher = StringBuilder()
    for (i in text.indices) {
        val mChar = text[i]
        val kChar = key[i]
        if (mChar in ALPHABET && kChar in ALPHABET) {
            val row = ALPHABET.indexOf(kChar)
            val col = ALPHABET.indexOf(mChar)
            cipher.append(table[row][col])
        } else {
            cipher.append(mChar)
        }
    }
    return cipher.toString()
}

fun decrypt(cipher: String, key: String, table: List<List<Char>>): String {
    val text = StringBuilder()
    for (i in cipher.indices) {
        val cChar = cipher[i]
        val kChar = key[i]
        if (cChar in ALPHABET && kChar in ALPHABET) {
            val row = ALPHABET.indexOf(kChar)
            val col = table[row].indexOf(cChar)
            text.append(ALPHABET[col])
        } else {
            text.append(cChar)
        }
    }
    return text.toString()
}

fun main() {
    println("Введите исходное сообщение (ЗАГЛАВНЫМИ):")
    val text = readLine()?.trim()?.uppercase() ?: ""
    println("Введите ключ (ЗАГЛАВНЫМИ):")
    val key = readLine()?.trim()?.uppercase() ?: ""

    println("Выберите тип таблицы: T - типовая, S - случайная, R - случайная с разными сдвигами")
    when (readLine()?.trim()?.uppercase()) {
        "S" -> println("Используется случайная таблица")
        "R" -> println("Используется случайная таблица с различными сдвигами")
        else -> println("Используется типовая таблица")
    }
    val table = when (readLine()?.trim()?.uppercase()) {
        "S" -> generateTable(randomize = true)
        "R" -> generateTable(randomize = true, randomShift = true)
        else -> generateTable()
    }

    val extendedKey = extendKey(text, key)
    val cipher = encrypt(text, extendedKey, table)
    val decrypted = decrypt(cipher, extendedKey, table)

    println("\nИсходное сообщение:")
    println(text)
    println("Ключ:")
    for(i in text.indices) {
        print(extendedKey[i])
    }
    println("\nЗашифрованное сообщение:")
    for(i in text.indices) {
        print(cipher[i])
    }
    println("\n\nШифровальная таблица:")
    printTable(table)

    println("\nРасшифрованное сообщение:")
    println(decrypted)
}