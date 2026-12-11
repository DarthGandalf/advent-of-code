class Day11 : DaySolver() {
	sealed class SimpleInstruction {}
	data class Plus(val num: Long): SimpleInstruction() {}
	data class Minus(val num: Long): SimpleInstruction() {}
	sealed class Condition {
		abstract fun verify(acc: Long): Boolean
	}
	data class Bigger(val num: Long): Condition() {
		override fun verify(acc: Long) = acc > num
	}
	data class Smaller(val num: Long): Condition() {
		override fun verify(acc: Long) = acc < num
	}
	object Always: Condition() {
		override fun verify(acc: Long) = true
	}
	data class Instruction(
		val simple: SimpleInstruction,
		val condition: Condition) {
			fun execute(acc: Long): Long {
				val truth = condition.verify(acc)
				if (!truth) return acc
				return when (simple) {
					is Plus -> acc + simple.num
					is Minus -> simple.num - acc
				}
			}
		}

	val program = mutableListOf<Instruction>()
	override fun parse(input: String) {
		for (line in input.lines()) {
			val words = line.split(' ')
			val simple = when (words[3]) {
				"+" -> Plus(words[4].toLong())
				"-" -> Minus(words[2].toLong())
				else -> error("unknown op: $line")
			}
			val condition = when {
				words.size == 5 -> Always
				words[7] == "<" -> Smaller(words[8].toLong())
				words[7] == ">" -> Bigger(words[8].toLong())
				else -> error("unknown condition: $line")
			}
			program.add(Instruction(simple, condition))
		}
	}
	override fun part1() = program.fold(2026.toLong()) { acc, ins -> ins.execute(acc) }
	override fun part2(): Any {
		var uf = ArrayList<Pair<Long, Long>>()
		uf.add(Pair(2026.toLong(), 2026.toLong()))
		var i = 0
		for (ins in program.reversed()) {
			i++
			val new = ArrayList<Pair<Long, Long>>()
			for ((x, y) in uf) {
				when (val cond = ins.condition) {
					is Always -> {}
					is Bigger -> {
						if (x <= cond.num) {
							new.add(Pair(x, minOf(y, cond.num)))
						}
					}
					is Smaller -> {
						if (y >= cond.num) {
							new.add(Pair(maxOf(x, cond.num), y))
						}
					}
				}
				val u = when (ins.simple) {
					is Plus -> Pair(x - ins.simple.num, y - ins.simple.num)
					is Minus -> Pair(ins.simple.num - y, ins.simple.num - x)
				}
				when (val cond = ins.condition) {
					is Always -> new.add(u)
					is Bigger -> {
						if (u.second > cond.num) {
							new.add(Pair(maxOf(u.first, cond.num+1), u.second))
						}
					}
					is Smaller -> {
						if (u.first < cond.num) {
							new.add(Pair(u.first, minOf(u.second, cond.num-1)))
						}
					}
				}
			}
			uf.clear()
			for ((a, b) in new.sortedWith(compareBy<Pair<Long, Long>>({ it.first }, { it.second }))) {
				val l = uf.lastOrNull()
				if (l == null || l.second + 1 < a) {
					uf.add(Pair(a, b))
				} else {
					uf.set(uf.lastIndex, Pair(l.first, maxOf(b, l.second)))
				}
			}
		}
		return uf.map { it.second - it.first + 1 }.sum()
	}
	override fun test() {
		println(Day11().apply { parse("""
			acc = acc + 48 if acc < 460
			acc = 1538 - acc
			acc = 2109 - acc if acc > 1055
			acc = acc + 513
			acc = acc + -8 if acc > 1554
			acc = 3937 - acc
			acc = 4773 - acc if acc > 2385
			acc = acc + 1 if acc > 2380
			acc = 4765 - acc if acc < 2382
			acc = acc + -1 if acc < 2384
			acc = 4769 - acc if acc < 2385
			acc = acc + -359
		""".trimIndent()) }.parts())
	}
}
