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
