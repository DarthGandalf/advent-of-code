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
		println(Day5().apply { parse("[9] [*9] [/2] [1->9] [oct] [bksp]") }.parts())
	}
}
