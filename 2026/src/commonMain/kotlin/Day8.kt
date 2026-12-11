class Day8 : DaySolver() {
	var seed = ""
	var start = 0
	var length = 0
	override fun parse(input: String) {
		val (x, y, z) = input.lines().map { it.substringAfterLast(' ') }
		seed = x
		start = y.toInt()
		length = z.toInt()
	}
	override fun part1(): Any {
		var pass = seed
		var step = 0
		while (pass.length <= start + length) {
			pass += pass.substring(step, step + step + 1).reversed()
			step += 1
		}
		return pass.substring(start - 1, start + length - 1)
	}
	fun getOne(idx: Long): Char {
		if (idx < seed.length) return seed[idx.toInt()]
		val d=1+4*2*(idx - seed.length + 1)
		val x = kotlin.math.ceil((kotlin.math.sqrt(d.toDouble())-1)/2)
		val i = idx - x*(x+1)/2
		return getOne((seed.length+x-2-i).toLong())
	}
	override fun part2(): Any {
		val result = ArrayList<Char>()
		for (c in 0..<length) {
			//result.add(getOne((start + c -1).toLong()))
			result.add(getOne(100000000000000 + start + c - 1))
		}
		return result.joinToString("")
	}
	override fun test() {
		println(Day8().apply {
			seed = "abcde"
			start = 60
			length = 8
		}.parts())
	}
}
