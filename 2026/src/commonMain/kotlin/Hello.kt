import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.buffered
import kotlinx.io.readString
import kotlin.time.measureTime
import kotlin.time.measureTimedValue

expect fun createPlatformSolver(day: Int): DaySolver?

fun main(args: Array<String>) {
	val day = args.getOrNull(0)?.toIntOrNull() ?: error("usage: 2026.kexe <day>")

	val path = Path("input/day$day.txt")

	val input = SystemFileSystem
		.source(path)
		.buffered()
		.use { it.readString() }
		.trim()

	val solvers = listOf(
		::Day1,
		::Day2,
		::Day3,
		::Day4,
		::Day5,
		::Day6,
		null, // Day7 is jvm only
		::Day8,
		::Day9,
		null, // Day10 is jvm only
		::Day11,
	)

	val solver = solvers.getOrNull(day - 1)?.invoke()
		?: createPlatformSolver(day)
		?: error("unknown day $day")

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
