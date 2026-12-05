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
