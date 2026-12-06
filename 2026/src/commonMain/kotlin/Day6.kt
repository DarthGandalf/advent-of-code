import kotlin.math.sqrt;
import kotlin.math.abs;

class Day6 : DaySolver() {
	val m = mutableMapOf<Int, ArrayList<Int>>()
	val grid = ArrayList<ArrayList<Int>>()
	fun addLine(a: Int, b: Int) {
		m.getOrPut(a, ::ArrayList).add(b)
		m.getOrPut(b, ::ArrayList).add(a)
	}
	override fun parse(input: String) {
		for (line in input.lineSequence()) {
			val minus = line.indexOf('-')
			val start = line.substring(0..minus-1).toInt()
			for (end in line.drop(minus+1).split(',')) {
				addLine(start, end.toInt())
			}
		}
	}
	override fun part1(): Any {
		val corner = m.entries.find { it.value.size == 2 }!!.key
		val freeIds = m.keys.toMutableSet()
		val width = sqrt(m.size.toDouble()).toInt()
		val perimeter = ArrayList<Int>(width * 4)
		var prev = corner
		while (true) {
			perimeter.add(prev)
			freeIds.remove(prev)
			val next = m[prev]!!.find { it in freeIds && m[it]!!.size < 4 }
			if (next == null) break
			prev = next
		}
		check(perimeter.size == width * 4 - 4)
		for (y in 1..width) {
			val line = ArrayList<Int>(width)
			grid.add(line)
			for (x in 1..width) {
				line.add(-1)
			}
		}
		for (i in 0..width-2) {
			grid[0][i] = perimeter[i]
			grid[i][width-1] = perimeter[i+width-1]
			grid[width-1][width-1-i] = perimeter[i+2*(width-1)]
			grid[width-1-i][0] = perimeter[i+3*(width-1)]
		}
		for (y in 1..width-2) {
			for (x in 1..width-2) {
				val neigh = grid[y-1][x]
				val next = m[neigh]!!.filter { it in freeIds }.single()
				grid[y][x] = next
				freeIds.remove(next)
			}
		}
		check(freeIds.isEmpty())
		return grid[width/2][width/2]
	}
	override fun part2(): Any {
		val pos = mutableMapOf<Int, Pair<Int, Int>>()
		for (y in 0..grid.size-1) {
			for (x in 0..grid.size-1) {
				pos[grid[y][x]] = Pair(x, y)
			}
		}
		// Instead of these lambdas I should use linear algebra matrix, but w/e
		val getX1: (Int) -> Int
		val getY1: (Int) -> Int
		if (abs(pos[1]!!.first - pos[3]!!.first) == 5) {
			getX1 = { n: Int -> pos[n]!!.second }
			getY1 = { n: Int -> pos[n]!!.first }
		} else {
			getX1 = { n: Int -> pos[n]!!.first }
			getY1 = { n: Int -> pos[n]!!.second }
		}
		val getY2: (Int) -> Int
		if (getY1(1) < getY1(3)) {
			getY2 = getY1
		} else {
			getY2 = { n: Int -> -getY1(n) }
		}
		val dy = getY2(1) - 30
		val getY = { n: Int -> getY2(n) - dy }
		val getX2: (Int) -> Int
		if (getX1(1) < getX1(3)) {
			getX2 = getX1
		} else {
			getX2 = { n: Int -> -getX1(n) }
		}
		val dx = getX2(1) - 47
		val getX = { n: Int -> getX2(n) - dx }
		return "${getX(2026)},${getY(2026)}"
	}
	override fun test() {
		println(Day6().parseAnd("""
			7-8
			6-9,8
			1-4,6
			5-7,6,2
			9-2,4
			3-1
			8-3
		""".trimIndent()).part1())
	}
}
