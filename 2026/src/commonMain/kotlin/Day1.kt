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
