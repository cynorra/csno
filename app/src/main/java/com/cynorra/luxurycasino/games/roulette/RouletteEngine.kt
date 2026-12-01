package com.cynorra.luxurycasino.games.roulette

import java.security.SecureRandom

class RouletteEngine {

    private val random = SecureRandom()

    // Standart Avrupa Ruleti çark sırası (0'dan başlayarak saat yönünde)
    val wheelOrder: List<RoulettePocket> = listOf(
        RoulettePocket(0, RouletteColor.GREEN),
        RoulettePocket(32, RouletteColor.RED),
        RoulettePocket(15, RouletteColor.BLACK),
        RoulettePocket(19, RouletteColor.RED),
        RoulettePocket(4, RouletteColor.BLACK),
        RoulettePocket(21, RouletteColor.RED),
        RoulettePocket(2, RouletteColor.BLACK),
        RoulettePocket(25, RouletteColor.RED),
        RoulettePocket(17, RouletteColor.BLACK),
        RoulettePocket(34, RouletteColor.RED),
        RoulettePocket(6, RouletteColor.BLACK),
        RoulettePocket(27, RouletteColor.RED),
        RoulettePocket(13, RouletteColor.BLACK),
        RoulettePocket(36, RouletteColor.RED),
        RoulettePocket(11, RouletteColor.BLACK),
        RoulettePocket(30, RouletteColor.RED),
        RoulettePocket(8, RouletteColor.BLACK),
        RoulettePocket(23, RouletteColor.RED),
        RoulettePocket(10, RouletteColor.BLACK),
        RoulettePocket(5, RouletteColor.RED),
        RoulettePocket(24, RouletteColor.BLACK),
        RoulettePocket(16, RouletteColor.RED),
        RoulettePocket(33, RouletteColor.BLACK),
        RoulettePocket(1, RouletteColor.RED),
        RoulettePocket(20, RouletteColor.BLACK),
        RoulettePocket(14, RouletteColor.RED),
        RoulettePocket(31, RouletteColor.BLACK),
        RoulettePocket(9, RouletteColor.RED),
        RoulettePocket(22, RouletteColor.BLACK),
        RoulettePocket(18, RouletteColor.RED),
        RoulettePocket(29, RouletteColor.BLACK),
        RoulettePocket(7, RouletteColor.RED),
        RoulettePocket(28, RouletteColor.BLACK),
        RoulettePocket(12, RouletteColor.RED),
        RoulettePocket(35, RouletteColor.BLACK),
        RoulettePocket(3, RouletteColor.RED),
        RoulettePocket(26, RouletteColor.BLACK)
    )

    fun spinWheel(): RoulettePocket {
        val index = random.nextInt(wheelOrder.size)
        return wheelOrder[index]
    }

    fun calculateWinnings(winningPocket: RoulettePocket, bets: List<ActiveBet>): Int {
        var totalReturn = 0
        val n = winningPocket.number
        val color = winningPocket.color

        bets.forEach { bet ->
            val won = when (bet.type) {
                BetType.STRAIGHT -> bet.targetNumber == n
                BetType.RED -> color == RouletteColor.RED
                BetType.BLACK -> color == RouletteColor.BLACK
                BetType.EVEN -> n != 0 && n % 2 == 0
                BetType.ODD -> n != 0 && n % 2 != 0
                BetType.LOW -> n in 1..18
                BetType.HIGH -> n in 19..36
                BetType.DOZEN_1 -> n in 1..12
                BetType.DOZEN_2 -> n in 13..24
                BetType.DOZEN_3 -> n in 25..36
            }

            if (won) {
                // Ana para iadesi + kazanç oranı
                totalReturn += bet.amount + (bet.amount * bet.type.payoutMultiplier)
            }
        }

        return totalReturn
    }
}
