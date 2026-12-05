import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.buffered
import kotlinx.io.readString
import kotlin.time.measureTime
import kotlin.time.measureTimedValue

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
