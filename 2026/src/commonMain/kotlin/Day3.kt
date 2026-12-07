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
		println(Day3().apply { parse("""
			#..#
			....
			....
			#..#
		""".trimIndent()) }.parts())
		println(Day3().apply { parse("""
			.#...
			....#
			.....
			#....
			...#.
		""".trimIndent()) }.parts())
	}
}
