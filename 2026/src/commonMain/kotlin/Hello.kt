import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.buffered
import kotlinx.io.readString
import kotlin.time.measureTime
import kotlin.time.measureTimedValue

abstract class DaySolver {
	abstract fun parse(input: String)
	abstract fun part1(): Any
	abstract fun part2(): Any
	open fun test() {}
	fun parseAnd(input: String): DaySolver {
		this.parse(input)
		return this
	}
	fun parts(): Pair<Any, Any> {
		val p1 = part1()
		val p2 = part2()
		return Pair(p1, p2)
	}
}

class Day1 : DaySolver() {
	val m = mutableMapOf<ULong, Int>()
	override fun parse(input: String) {
		for (line in input.lines()) {
			val num = line.toULong()
			this.m[num] = this.m.getOrPut(num) { 0 } + 1
		}
	}
	override fun part1(): Any {
		val max = this.m.entries.sortedByDescending { it.value }.take(3).map { it.key }
		return max.reduce { x: ULong, y: ULong -> x * y }
	}
	override fun part2(): Any {
		val min = this.m.entries.sortedBy { it.value }.take(3).map { it.key }
		return min.reduce { x: ULong, y: ULong -> x * y }
	}
}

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
		println(Day2().parseAnd("obbvb").part1())
		println(Day2().parseAnd("roygbv").part1())
		println(Day2().parseAnd("vbgyor").part1())
		println(Day2().parseAnd("vvvvvv").part1())
		println()
		println(Day2().parseAnd("rybryb").part2())
		println(Day2().parseAnd("vrvbvg").part2())
		println(Day2().parseAnd("groovyyoyo").part2())
		println(Day2().parseAnd("roygbvroygbvroygbv").part2())
		println()
	}
}

class Day3 : DaySolver() {
	var L: List<String> = listOf()
	override fun parse(input: String) {
		this.L = input.lines()
	}
	var result1 = 0
	override fun part1(): Any {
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
		result1 = result
		return result
	}
	override fun part2(): Any {
		val N = L.size
		var result2 = result1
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
		return result2
	}
	override fun test() {
		println(Day3().parseAnd("#..#\n....\n....\n#..#").parts())
		println(Day3().parseAnd(".#...\n....#\n.....\n#....\n...#.").parts())
	}
}

class Day4: DaySolver() {
	var input: List<String> = listOf()
	override fun parse(input: String) {
		this.input = input.lines()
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
	override fun part1(): Any {
		var result = 0
		for (line in input) {
			result += solve4line1(line)
		}
		return result
	}
	override fun part2(): Any = solve4line1(input.joinToString(""))
	override fun test() {
		println(solve4line1("rgbrgbrgbr"))
		println(solve4line1("?rv"))
		println(solve4line1("o??v???y"))
		println(solve4line1("??bg?v??"))
		println(solve4line1("??b?????"))
		println(solve4line1("???"))
		println(solve4line1("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r"))
	}
}

class Day5: DaySolver() {
	sealed class Button {}
	data class Append(val x: Int): Button()
	data class Multiply(val x: Int): Button()
	data class Divide(val x: Int): Button()
	data class Replace(val src: Char, val dst: Char): Button()
	data object Octal: Button()
	data object Backspace: Button()

	val buttons = mutableListOf<Button>()
	override fun parse(input: String) {
		for (b in input.split(' ')) {
			val bb = b.removeSurrounding("[", "]")
			when {
				bb[0] == '*' -> buttons.add(Multiply(bb.drop(1).toInt()))
				bb[0] == '/' -> buttons.add(Divide(bb.drop(1).toInt()))
				bb == "oct" -> buttons.add(Octal)
				bb == "bksp" -> buttons.add(Backspace)
				bb.length == 4 && bb[1] == '-' -> buttons.add(Replace(src=bb[0], dst=bb[3]))
				else -> buttons.add(Append(bb.toInt()))
			}
		}
	}
	fun press(state: Int, b: Button): Int {
		val newState = when (b) {
			is Append -> state * 10 + b.x
			is Multiply -> state * b.x
			is Divide -> state / b.x
			is Replace -> "$state".replace(b.src, b.dst).toInt()
			is Octal -> state.toString(8).toInt()
			is Backspace -> state / 10
		}
		if (newState < 10000) {
			return newState
		}
		return state
	}
	fun step(visited: MutableSet<Int>, currentSet: Set<Int>): Set<Int> {
		val newSet = mutableSetOf<Int>()
		for (state in currentSet) {
			for (b in buttons) {
				val newState = press(state, b)
				visited.add(newState)
				newSet.add(newState)
			}
		}
		return newSet.toSet()
	}
	override fun part1(): Any {
		val visited = mutableSetOf(0)
		var currentSet = setOf(0)

		for (n in 1..3) {
			currentSet = step(visited, currentSet)
		}

		return visited.sum()
	}
	override fun part2(): Any {
		val visited = mutableSetOf(0)
		val q = mutableSetOf(0)

		while (!q.isEmpty()) {
			val state = q.first()
			q.remove(state)
			for (b in buttons) {
				val newState = press(state, b)
				if (newState in visited) continue
				visited.add(newState)
				q.add(newState)
			}
		}

		return visited.sum()
	}
	override fun test() {
		println(Day5().parseAnd("[9] [*9] [/2] [1->9] [oct] [bksp]").parts())
	}
}

fun main(args: Array<String>) {
	val day = args.getOrNull(0)?.toIntOrNull() ?: error("usage: 2026.kexe <day>")

	val path = Path("input/day$day.txt")

	val input = SystemFileSystem
		.source(path)
		.buffered()
		.use { it.readString() }
		.trim()

	val solver: DaySolver = when (day) {
		1 -> Day1()
		2 -> Day2()
		3 -> Day3()
		4 -> Day4()
		5 -> Day5()
		else -> {
			println("unknown day")
			return
		}
	}

	println("Day $day")
	solver.test()
	val parse = measureTime {
		solver.parse(input)
	}
	println("Parsed ($parse)")
	val result1 = measureTimedValue {
		solver.part1()
	}
	println("Part 1: ${result1.value} (${result1.duration})")
	val result2 = measureTimedValue {
		solver.part2()
	}
	println("Part 2: ${result2.value} (${result2.duration})")
}
