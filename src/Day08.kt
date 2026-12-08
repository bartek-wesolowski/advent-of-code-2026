fun main() {
    val seed = "cnksbfmp"
    val start = 1315
    val length = 16
    val password = StringBuilder(seed)
    var step = 0
    while (password.length < start + length) {
        password.append(password.subSequence(step, step + step + 1).reversed())
        step++
    }
    println(password.subSequence(start - 1, start + length - 1))
}
