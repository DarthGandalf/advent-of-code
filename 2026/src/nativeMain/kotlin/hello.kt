import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.buffered
import kotlinx.io.readString

fun main() {
	val path = Path("input/day1.txt")

	val content = SystemFileSystem
		.source(path)
		.buffered()
		.use { it.readString() }

	var m = mutableMapOf<ULong, Int>()
	for (line in content.lines().filter {!it.isEmpty()}) {
		val num = line.toULong()
		m[num] = m.getOrPut(num) { 0 } + 1
	}
	val max = m.entries.sortedByDescending { it.value }.take(3).map { it.key }
	println(max.reduce { x: ULong, y: ULong -> x * y })
	val min = m.entries.sortedBy { it.value }.take(3).map { it.key }
	println(min.reduce { x: ULong, y: ULong -> x * y })
}
