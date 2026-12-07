import io.ksmt.KContext
import io.ksmt.solver.z3.KZ3Solver
import io.ksmt.solver.KSolverStatus
import io.ksmt.expr.KRealNumExpr
import io.ksmt.expr.KExpr
import io.ksmt.sort.KRealSort

class Day7 : DaySolver() {
	sealed class Instruction {}
	data class At(val x: Int, val y: Int): Instruction()
	data class From(val dx: Int, val dy: Int, val origin: String): Instruction()
	data class Between(val a: String, val b: String): Instruction()

	val instructions = mutableMapOf<String, Instruction>()
	val instructions2 = mutableListOf<Pair<String, Instruction>>()
	override fun parse(input: String) {
		for (line in input.lineSequence()) {
			val words = line.split(' ')
			val id = words[0]
			val instruction = when (words.size) {
				4 -> {
					// A is at 10606,13707
					val coords = words[3].split(',')
					At(x=coords[0].toInt(), y=coords[1].toInt())
				}
				5 -> {
					// B is +17,-161 from A
					val coords = words[2].split(',')
					From(dx=coords[0].toInt(), dy=coords[1].toInt(), origin=words[4])
				}
				6 -> {
					// D is between E and B
					Between(words[3], words[5])
				}
				else -> error("unknown format")
			}
			instructions[id] = instruction
			instructions2.add(Pair(id, instruction))
		}
	}

	val cache = mutableMapOf<String, Pair<Int, Int>>()
	fun locate(id: String): Pair<Int, Int> {
		return cache.getOrPut(id) {
			when (val instruction = instructions[id]) {
				is At -> Pair(instruction.x, instruction.y)
				is From -> {
					val (x, y) = locate(instruction.origin)
					Pair(x + instruction.dx, y + instruction.dy)
				}
				is Between -> {
					val (ax, ay) = locate(instruction.a)
					val (bx, bY) = locate(instruction.b)
					Pair((ax + bx) / 2, (ay + bY) / 2)
				}
				else -> error("unknown instruction")
			}
		}
	}
	override fun part1(): Any {
		val loc = locate("SHOVEL")
		return "${loc.first},${loc.second}"
	}
	override fun part2(): Any {
		val ctx = KContext()
		KZ3Solver(ctx).use { solver ->
			val xX = ctx.mkConst("xX", ctx.realSort)
			val yX = ctx.mkConst("yX", ctx.realSort)
			for ((id, i) in instructions2) {
				val x = ctx.mkConst("x${id}", ctx.realSort)
				val y = ctx.mkConst("y${id}", ctx.realSort)
				when (i) {
					is At -> with (ctx) {
						solver.assert(x eq mkRealNum(i.x))
						solver.assert(y eq mkRealNum(i.y))
					}
					is From -> with (ctx) {
						val ox = mkConst("x${i.origin}", realSort)
						val oy = mkConst("y${i.origin}", realSort)
						solver.assert(x eq ox + mkRealNum(i.dx))
						solver.assert(y eq oy + mkRealNum(i.dy))
					}
					is Between -> with (ctx) {
						val ax = mkConst("x${i.a}", realSort)
						val bx = mkConst("x${i.b}", realSort)
						val ay = mkConst("y${i.a}", realSort)
						val bY = mkConst("y${i.b}", realSort)
						solver.assert(mkRealNum(2) * x eq ax + bx)
						solver.assert(mkRealNum(2) * y eq ay + bY)
					}
				}
			}
			when (solver.check()) {
				KSolverStatus.SAT -> {
					val model = solver.model()
					val vx = model.eval(xX)
					val vy = model.eval(yX)
					return "$vx,$vy".replace("/1", "")
				}
				KSolverStatus.UNSAT -> error("SAT unSAT")
				else -> error("SAT unknown")
			}
		}
	}
	override fun test() {
		println(Day7().apply { parse("""
			A is at 10606,13707
			B is +17,-161 from A
			C is -91,+60 from D
			E is at 10379,13888
			G is +0,-0 from H
			SHOVEL is between F and C
			F is at 9960,13817
			D is between E and B
		""".trimIndent()) }.part1())
	}
}
