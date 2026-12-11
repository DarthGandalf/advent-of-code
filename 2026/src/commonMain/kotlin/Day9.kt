import kotlinx.serialization.*
import kotlinx.serialization.json.*

class Day9 : DaySolver() {
	@Serializable data class DisjointSet(
		val parent: MutableMap<Pair<Int, Int>, Pair<Int, Int>>,
		val rank: MutableMap<Pair<Int, Int>, Int>,
		var size: Int) {
			fun root(z: Pair<Int, Int>): Pair<Int, Int> {
				var a = z
				while (!a.equals(parent[a])) {
					parent[a] = parent[parent[a]] ?: a
					a = parent[a] ?: a
				}
				return a
			}
			fun union(a: Pair<Int, Int>, b: Pair<Int, Int>): Boolean {
				val a = root(a)
				val b = root(b)
				if (a.equals(b)) return true
				val ra = rank[a] ?: 0
				val rb = rank[b] ?: 0
				when {
					ra == rb -> {
						parent[a] = b
						rank[b] = rb + 1
					}
					ra < rb -> parent[a] = b
					rb < ra -> parent[b] = a
				}
				size--
				return false
			}
			override fun toString(): String {
				val roots = mutableSetOf<Pair<Int, Int>>()
				for (x in parent.keys) {
					roots.add(root(x))
				}
				return roots.joinToString()
			}
		}

	enum class Type {
		WALL,
		WIRE,
		UNK,
	}
	@Serializable
	data class AnotherPossibility(val x: Int, val y: Int, val what: Char) {}
	@Serializable
	data class State(
		val grid: ArrayList<ArrayList<Char>>,
		val horWallsYX: ArrayList<ArrayList<Type>>,
		val verWallsXY: ArrayList<ArrayList<Type>>,
		val disjoint: DisjointSet,
		var anotherPossibility: AnotherPossibility?) {}

	var state = State(
		grid = ArrayList<ArrayList<Char>>(),
		horWallsYX = ArrayList<ArrayList<Type>>(),
		verWallsXY = ArrayList<ArrayList<Type>>(),
		disjoint = DisjointSet(parent=mutableMapOf(), rank=mutableMapOf(), size=0),
		anotherPossibility = null,
	)
	val stack = ArrayList<String>()
	val format = Json { allowStructuredMapKeys = true }
	var dotsAfterPart1: Set<Pair<Int, Int>>? = null
	override fun parse(input: String) {
		for (line in input.lines()) {
			val row = ArrayList<Char>()
			for (char in line) {
				row.add(char)
			}
			state.grid.add(row)
		}
	}
	override fun part1(): Any {
		val grid = state.grid
		val firstRow = ArrayList<Type>()
		val lastRow = ArrayList<Type>()
		for (x in 0..<grid[0].size) {
			firstRow.add(Type.WALL)
			lastRow.add(Type.WALL)
		}
		state.horWallsYX.add(firstRow)
		for (y in 0..<grid.size-1) {
			val row = ArrayList<Type>()
			state.horWallsYX.add(row)
			for (x in 0..<grid[0].size) {
				row.add(Type.UNK)
			}
		}
		state.horWallsYX.add(lastRow)

		val firstCol = ArrayList<Type>()
		val lastCol = ArrayList<Type>()
		for (y in 0..<grid.size) {
			firstCol.add(Type.WALL)
			lastCol.add(Type.WALL)
		}
		state.verWallsXY.add(firstCol)
		for (x in 0..<grid[0].size-1) {
			val col = ArrayList<Type>()
			state.verWallsXY.add(col)
			for (y in 0..<grid.size) {
				col.add(Type.UNK)
			}
		}
		state.verWallsXY.add(lastCol)

		for (y in 0..<grid.size) {
			for (x in 0..<grid[0].size) {
				if (grid[y][x] != '#') {
					state.disjoint.parent.put(Pair(x, y), Pair(x, y))
					state.disjoint.rank.put(Pair(x, y), 1)
					state.disjoint.size++
				}
			}
		}

		for (y in 0..<grid.size) {
			for (x in 0..<grid[0].size) {
				if (grid[y][x] != '.') {
					fillWallsAround(x, y)
				}
			}
		}

		dotsAfterPart1 = fillDeterministically()
		return printTime()
	}
	fun preFillWallsAround(what: Char): List<Type> {
		val WALL = Type.WALL
		val WIRE = Type.WIRE
		// left right top bottom
		return when (what) {
			'|' -> listOf(WALL, WALL, WIRE, WIRE)
			'-' -> listOf(WIRE, WIRE, WALL, WALL)
			'7' -> listOf(WIRE, WALL, WALL, WIRE)
			'L' -> listOf(WALL, WIRE, WIRE, WALL)
			'J' -> listOf(WIRE, WALL, WIRE, WALL)
			'F' -> listOf(WALL, WIRE, WALL, WIRE)
			'#' -> listOf(WALL, WALL, WALL, WALL)
			'.' -> listOf(Type.UNK, Type.UNK, Type.UNK, Type.UNK)
			else -> error("unknown character")
		}
	}
	fun fillWallsAround(x: Int, y: Int): Boolean {
		val grid = state.grid
		val (left, right, top, bottom) = preFillWallsAround(grid[y][x])
		state.verWallsXY[x][y] = left
		state.verWallsXY[x+1][y] = right
		state.horWallsYX[y][x] = top
		state.horWallsYX[y+1][x] = bottom
		val neigh = ArrayList<Pair<Int, Int>>()
		var looped = false
		val WIRE = Type.WIRE
		if (left == WIRE && preFillWallsAround(grid[y][x-1])[1] == WIRE) neigh.add(Pair(x-1, y))
		if (right == WIRE && preFillWallsAround(grid[y][x+1])[0] == WIRE) neigh.add(Pair(x+1, y))
		if (top == WIRE && preFillWallsAround(grid[y-1][x])[3] == WIRE) neigh.add(Pair(x, y-1))
		if (bottom == WIRE && preFillWallsAround(grid[y+1][x])[2] == WIRE) neigh.add(Pair(x, y+1))
		if (neigh.size == 2) {
			looped = state.disjoint.root(neigh[0]).equals(state.disjoint.root(neigh[1]))
		}
		if (left == WIRE && preFillWallsAround(grid[y][x-1])[1] == WIRE) state.disjoint.union(Pair(x, y), Pair(x-1, y))
		if (right == WIRE && preFillWallsAround(grid[y][x+1])[0] == WIRE) state.disjoint.union(Pair(x, y), Pair(x+1, y))
		if (top == WIRE && preFillWallsAround(grid[y-1][x])[3] == WIRE) state.disjoint.union(Pair(x, y), Pair(x, y-1))
		if (bottom == WIRE && preFillWallsAround(grid[y+1][x])[2] == WIRE) state.disjoint.union(Pair(x, y), Pair(x, y+1))
		return looped
	}
	fun fillDeterministically(): Set<Pair<Int, Int>>? {
		val grid = state.grid
		val verWallsXY = state.verWallsXY
		val horWallsYX = state.horWallsYX

		var dotsXY = mutableSetOf<Pair<Int, Int>>()
		for (y in 0..<grid.size) {
			for (x in 0..<grid[0].size) {
				if (grid[y][x] == '.') {
					dotsXY.add(Pair(x, y))
				}
			}
		}

		while (true) {
			val noLongerDotsXY = mutableSetOf<Pair<Int, Int>>()
			for ((x, y) in dotsXY) {
				when {
					(verWallsXY[x][y] == Type.WALL && verWallsXY[x+1][y] == Type.WALL) || (horWallsYX[y][x] == Type.WIRE && horWallsYX[y+1][x] == Type.WIRE) -> grid[y][x] = '|'
					(verWallsXY[x][y] == Type.WIRE && verWallsXY[x+1][y] == Type.WIRE) || (horWallsYX[y][x] == Type.WALL && horWallsYX[y+1][x] == Type.WALL) -> grid[y][x] = '-'
					(verWallsXY[x][y] == Type.WIRE && horWallsYX[y+1][x] == Type.WIRE) || (horWallsYX[y][x] == Type.WALL && verWallsXY[x+1][y] == Type.WALL) -> grid[y][x] = '7'
					(verWallsXY[x][y] == Type.WALL && horWallsYX[y+1][x] == Type.WALL) || (horWallsYX[y][x] == Type.WIRE && verWallsXY[x+1][y] == Type.WIRE) -> grid[y][x] = 'L'
					(verWallsXY[x][y] == Type.WIRE && horWallsYX[y][x] == Type.WIRE) || (horWallsYX[y+1][x] == Type.WALL && verWallsXY[x+1][y] == Type.WALL) -> grid[y][x] = 'J'
					(verWallsXY[x][y] == Type.WALL && horWallsYX[y][x] == Type.WALL) || (horWallsYX[y+1][x] == Type.WIRE && verWallsXY[x+1][y] == Type.WIRE) -> grid[y][x] = 'F'
				}
				if (grid[y][x] != '.') {
					if (!compatibleWithNeighbours(x, y, grid[y][x])) return null
					noLongerDotsXY.add(Pair(x, y))
					val looped = fillWallsAround(x, y)
					if (looped && state.disjoint.size > 1) {
						return null
					}
				}
			}
			if (noLongerDotsXY.size == 0) return dotsXY.toSet()
			dotsXY -= noLongerDotsXY
		}
	}
	fun connectionPossible(a: Pair<Int, Int>, b: Pair<Int, Int>): Boolean {
		val sameComponent =
			state.disjoint.root(a) == state.disjoint.root(b)

		return !sameComponent || state.disjoint.size == 1
	}

	fun compatibleWithNeighbours(x: Int, y: Int, possibility: Char): Boolean {
		val (left, right, top, bottom) = preFillWallsAround(possibility)

		if (x > 0 && state.verWallsXY[x][y] != Type.UNK &&
			state.verWallsXY[x][y] != left) return false

		if (x < state.grid[0].lastIndex &&
			state.verWallsXY[x + 1][y] != Type.UNK &&
			state.verWallsXY[x + 1][y] != right) return false

		if (y > 0 && state.horWallsYX[y][x] != Type.UNK &&
			state.horWallsYX[y][x] != top) return false

		if (y < state.grid.lastIndex &&
			state.horWallsYX[y + 1][x] != Type.UNK &&
			state.horWallsYX[y + 1][x] != bottom) return false

		return true
	}
	fun printTime(): Long {
		//println(state.grid.map { it.joinToString("") }.joinToString("\n"))
		var total: Long = 0
		for (y in 0..<state.grid.size) {
			for (x in 0..<state.grid[0].size) {
				val base = when (state.grid[y][x]) {
					'|' -> 2
					'-' -> 3
					'F' -> 5
					'7' -> 7
					'L' -> 11
					'J' -> 13
					else -> 0
				}
				val posFactor = 1 + y + 1000 * x
				total += base * posFactor
			}
		}

		return total
	}
	
	fun isValidSolution(): Boolean {
		val grid = state.grid
		val roots = mutableSetOf<Pair<Int, Int>>()
		var vertices = 0
		var edges = 0

		for (y in grid.indices) {
			for (x in grid[y].indices) {
				if (grid[y][x] == '#') continue

				vertices++
				roots.add(state.disjoint.root(Pair(x, y)))

				val (left, right, top, bottom) =
					preFillWallsAround(grid[y][x])

				// Left
				if (x == 0) {
					check(left == Type.WALL)
				} else {
					val neighbor = preFillWallsAround(grid[y][x-1])
					check(left == neighbor[1]) {
						"Mismatch at ($x,$y), left"
					}
					if (left == Type.WIRE) edges++
				}

				// Top
				if (y == 0) {
					check(top == Type.WALL)
				} else {
					val neighbor = preFillWallsAround(grid[y-1][x])
					check(top == neighbor[3]) {
						"Mismatch at ($x,$y), top: here:${grid[y][x]}, top:${grid[y-1][x]}"
					}
					if (top == Type.WIRE) edges++
				}

				// Right boundary
				if (x == grid[y].lastIndex) {
					check(right == Type.WALL)
				}

				// Bottom boundary
				if (y == grid.lastIndex) {
					check(bottom == Type.WALL)
				}
			}
		}

		check(roots.size == 1)
		check(edges == vertices) {
			"edges=$edges vertices=$vertices"
		}

		return true
	}

	override fun part2(): Any {
		var dotsXY: Set<Pair<Int, Int>>? = dotsAfterPart1
		val pop = {
			state = format.decodeFromString(stack.removeLast())
			val alternative = state.anotherPossibility!!
			state.anotherPossibility = null

			val x = alternative.x
			val y = alternative.y
			state.grid[y][x] = alternative.what
			fillWallsAround(x, y)
			dotsXY = fillDeterministically()
		}
		while (true) {
			if (dotsXY == null) {
				pop()
				continue
			}
			if (dotsXY!!.isEmpty()) {
				if (state.disjoint.size == 1) {
					check(state.grid.all { row -> row.none { it == '.' } })
					check(isValidSolution())
					return printTime()
				} else {
					pop()
					continue
				}
			}
			val xy = dotsXY!!.minWith(compareBy<Pair<Int, Int>>({ it.first }, { it.second }))
			val x = xy.first
			val y = xy.second
			val possibilities: MutableList<Char> = mutableListOf()
			for (possibility in "|-LF7J") {
				val (left, right, top, bottom) = preFillWallsAround(possibility)
				if (state.verWallsXY[x][y] in listOf(Type.UNK, left) &&
					state.verWallsXY[x+1][y] in listOf(Type.UNK, right) &&
					state.horWallsYX[y][x] in listOf(Type.UNK, top) &&
					state.horWallsYX[y+1][x] in listOf(Type.UNK, bottom)) {
					val neigh = ArrayList<Pair<Int, Int>>()
					if (left == Type.WIRE) neigh.add(Pair(x-1, y))
					if (right == Type.WIRE) neigh.add(Pair(x+1, y))
					if (top == Type.WIRE) neigh.add(Pair(x, y-1))
					if (bottom == Type.WIRE) neigh.add(Pair(x, y+1))
					if (neigh.size == 2 &&
						connectionPossible(neigh[0], neigh[1]) &&
						compatibleWithNeighbours(x, y, possibility) &&
						neigh.all { (nx, ny) ->
							nx in state.grid[0].indices &&
							ny in state.grid.indices
						}) {
						possibilities.add(possibility)
					}
				}
			}
			when (possibilities.size) {
				2 -> {
					state.anotherPossibility = AnotherPossibility(x, y, possibilities[0])
					stack.add(format.encodeToString(state))
					state.grid[y][x] = possibilities[1]
					fillWallsAround(x, y)
					dotsXY = fillDeterministically()
				}
				0 -> pop()
				else -> error("Unexpected ${possibilities.size} possibilities at ($x,$y)")
			}
		}

		return 0
	}
	override fun test() {
		println(Day9().apply { parse("""
			...#..
			......
			F...F.
			L..7..
			......
			...#..
		""".trimIndent()) }.parts())
		println(Day9().apply { parse("""
			..........
			.|.F..|...
			..|....-..
			...L.F-..J
			L...#...-.
			.....-...|
			..7#L..|..
			|.........
			..||..-.-.
			..........
		""".trimIndent()) }.parts())
	}
}

// 8723706570
