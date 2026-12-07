class Day2 : DaySolver() {
	var input: String = ""
	override fun parse(input: String) {
		this.input = input
	}
	val map = mapOf('r' to 0, 'o' to 1, 'y' to 2, 'g' to 3, 'b' to 4, 'v' to 5)
	override fun part1(): Any {
		var pos = 0
		for (c in input.trim()) {
			val wanted = this.map.getValue(c)
			do {
				pos++
			} while ((pos - wanted + 6)%6 != 0)
		}
		return pos
	}
	override fun part2(): Any {
		var pos = 0
		val exists = mutableSetOf<Char>()
		for (c in input.trim()) {
			if (c in exists) {
				pos += 6
			} else {
				exists.add(c)
			}
		}
		for (c in listOf('r', 'v', 'b', 'g', 'y', 'o')) {
			val wanted = map.getValue(c)
			if (c in exists) {
				do {
					pos++
				} while ((pos - wanted + 6)%6 != 0)
			}
		}
		return pos
	}
	override fun test() {
		println(Day2().apply { parse("obbvb") }.part1())
		println(Day2().apply { parse("roygbv") }.part1())
		println(Day2().apply { parse("vbgyor") }.part1())
		println(Day2().apply { parse("vvvvvv") }.part1())
		println()
		println(Day2().apply { parse("rybryb") }.part2())
		println(Day2().apply { parse("vrvbvg") }.part2())
		println(Day2().apply { parse("groovyyoyo") }.part2())
		println(Day2().apply { parse("roygbvroygbvroygbv") }.part2())
		println()
	}
}
