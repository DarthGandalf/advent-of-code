import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.buffered
import kotlinx.io.readString

interface DaySolver {
	fun parse(input: String)
	fun part1(): Any
	fun part2(): Any
}

/*class Day1 : DaySolver {
	val m = mutableMapOf<ULong, Int>()
	override fun parse(input: String) {
		for (line in input.trim().lines()) {
			val num = line.toULong()
			this.m[num] = this.m.getOrPut(num) { 0 } + 1
		}
	}
	override fun part1(): Any {
		val max = this.m.entries.sortedByDescending { it.value }.take(3).map { it.key }
		return max.reduce { x: ULong, y: ULong -> x * y }
	}
	override fun part2(): Any {
		val min = this.m.entries.sorted { it.value }.take(3).map { it.key }
		return min.reduce { x: ULong, y: ULong -> x * y }
	}
}*/

fun day1(input: String) {
	val m = mutableMapOf<ULong, Int>()
	for (line in input.trim().lines()) {
		val num = line.toULong()
		m[num] = m.getOrPut(num) { 0 } + 1
	}
	val max = m.entries.sortedByDescending { it.value }.take(3).map { it.key }
	println(max.reduce { x: ULong, y: ULong -> x * y })
	val min = m.entries.sortedBy { it.value }.take(3).map { it.key }
	println(min.reduce { x: ULong, y: ULong -> x * y })
}

fun solve2(input: String): Pair<Int, Int> {
	val map = mapOf('r' to 0, 'o' to 1, 'y' to 2, 'g' to 3, 'b' to 4, 'v' to 5)
	var pos = 0
	for (c in input.trim()) {
		val wanted = map.getValue(c)
		do {
			pos++
		} while ((pos - wanted + 6)%6 != 0)
	}

	var pos2 = 0
	val exists = mutableSetOf<Char>()
	for (c in input.trim()) {
		if (c in exists) {
			pos2 += 6
		} else {
			exists.add(c)
		}
	}
	for (c in listOf('r', 'v', 'b', 'g', 'y', 'o')) {
		val wanted = map.getValue(c)
		if (c in exists) {
			do {
				pos2++
			} while ((pos2 - wanted + 6)%6 != 0)
		}
	}

	return Pair(pos, pos2)
}

fun day2(input: String) {
	//check(solve2("roygbv") == 2)
	println(solve2("obbvb"))
	println(solve2("roygbv"))
	println(solve2("vbgyor"))
	println(solve2("vvvvvv"))
	println()
	println(solve2("rybryb"))
	println(solve2("vrvbvg"))
	println(solve2("groovyyoyo"))
	println(solve2("roygbvroygbvroygbv"))
	println(solve2(input))
}

fun main(args: Array<String>) {
	val day = args.getOrNull(0)?.toIntOrNull() ?: error("usage: 2026.kexe <day>")

	val path = Path("input/day$day.txt")

	val content = SystemFileSystem
		.source(path)
		.buffered()
		.use { it.readString() }

	when (day) {
		1 -> day1(content)
		2 -> day2(content)
	}
}
