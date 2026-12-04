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

fun solve3(input: String): Pair<Int, Int> {
	val L = input.trim().lines()
	val N = L.size
	var result = 0
	for (s in 1..N-1) {
		for (y in 0..N-s-1) {
			val top = L[y]
			val bottom = L[y+s]
			for (x in 0..N-s-1) {
				if (top[x] == '#' && top[x+s] == '#' && bottom[x] == '#' && bottom[x+s] == '#') {
					result++
				}
			}
		}
	}

	var result2 = result
	for (y1 in 0..N-2) {
		for (x1 in 1..N-1) {
			if (L[y1][x1] != '#') continue
			for (y2 in y1+1..N-1) {
				for (x2 in 0..x1-1) {
					if (L[y2][x2] != '#') continue
					val dy = y2 - y1
					val dx = x1 - x2
					if (L.elementAtOrNull(y1+dx)?.elementAtOrNull(x1+dy) != '#') continue
					if (L.elementAtOrNull(y2+dx)?.elementAtOrNull(x2+dy) != '#') continue
					result2++
				}
			}
		}
	}
	return Pair(result, result2)
}

fun day3(input: String) {
	println(solve3("#..#\n....\n....\n#..#\n"))
	println(solve3(".#...\n....#\n.....\n#....\n...#.\n"))
	println(solve3(input))
}

fun solve4line1(input: String): Int {
	for (size in 1..input.length) {
		var eligible = true
		for (i in 0..size-1) {
			var instruction = '?'
			var j = i
			while (j < input.length) {
				if (input[j] == '?') {
				} else if (instruction == '?') {
					instruction = input[j]
				} else if (instruction != input[j]) {
					eligible = false
					break
				}
				j += size
			}
			if (!eligible) break
		}
		if (eligible) {
			return size
		}
	}
	return input.length
}

fun day4(input: String) {
	println(solve4line1("rgbrgbrgbr"))
	println(solve4line1("?rv"))
	println(solve4line1("o??v???y"))
	println(solve4line1("??bg?v??"))
	println(solve4line1("??b?????"))
	println(solve4line1("???"))

	val list = input.trim().lines()
	var result = 0
	for (line in list) {
		result += solve4line1(line)
	}
	println(result)
	println("===")

	println(solve4line1("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r"))
	println(solve4line1(list.joinToString("")))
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
		3 -> day3(content)
		4 -> day4(content)
		else -> println("unknown day")
	}
}
