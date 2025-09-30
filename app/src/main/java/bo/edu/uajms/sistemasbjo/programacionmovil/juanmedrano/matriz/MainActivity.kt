package bo.edu.uajms.sistemasbjo.programacionmovil.juanmedrano.matriz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bo.edu.uajms.sistemasbjo.programacionmovil.juanmedrano.matriz.ui.theme.MatrizTheme
import kotlin.math.abs
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MatrizTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PuzzleGame()
                }
            }
        }
    }
}
class PuzzleEngine(
    private val rows: Int = 4,
    private val cols: Int = 4,
    goal: IntArray? = null
) {
    val size: Int = rows * cols
    val goalState: IntArray =
        goal?.copyOf() ?: IntArray(size) { if (it == size - 1) 0 else it + 1 }

    private val _board: IntArray = IntArray(size)
    val board: IntArray get() = _board.copyOf()

    var moves: Int = 0
        private set

    var locked: Boolean = false
        private set

    //esto para verificar que los numeros se identificaron correctamente
    init {
        require(goalState.toSet() == (0 until size).toSet()) {
            "El objetivo debe contener exactamente los valores 0..${size - 1} sin repetir."
        }
        resetToGoal()
    }

    fun resetToGoal() {
        System.arraycopy(goalState, 0, _board, 0, size)
        moves = 0
        locked = false
    }

    fun shuffle() {
        do {
            val tmp = (0 until size).shuffled(Random.Default)
            for (i in 0 until size) _board[i] = tmp[i]
        } while (!isSolvable(_board) || _board.contentEquals(goalState))
        moves = 0
        locked = false
    }

    fun move(index: Int): Boolean {
        if (locked) return false
        val zero = indexOf(0)
        if (!areAdjacent(index, zero)) return false
        swap(index, zero)
        moves++
        if (isSolved()) locked = true
        return true
    }

    fun canMove(index: Int): Boolean {
        if (locked) return false
        return areAdjacent(index, indexOf(0))
    }

    fun isSolved(): Boolean = _board.contentEquals(goalState)
    fun valueAt(index: Int): Int = _board[index]
    fun indexOf(value: Int): Int = _board.indexOf(value)
    fun asList(): List<Int> = _board.toList()

    private fun swap(a: Int, b: Int) {
        val t = _board[a]
        _board[a] = _board[b]
        _board[b] = t
    }

    private fun areAdjacent(a: Int, b: Int): Boolean {
        val ra = a / cols
        val ca = a % cols
        val rb = b / cols
        val cb = b % cols
        return (ra == rb && abs(ca - cb) == 1) || (ca == cb && abs(ra - rb) == 1)
    }

    private fun isSolvable(state: IntArray): Boolean {
        val width = cols
        var inversions = 0
        val flat = state.filter { it != 0 }
        for (i in flat.indices) {
            for (j in i + 1 until flat.size) {
                if (flat[i] > flat[j]) inversions++
            }
        }
        return if (width % 2 == 1) {
            inversions % 2 == 0
        } else {
            val zeroRowFromBottom = rows - (state.indexOf(0) / width)
            val inversionsEven = inversions % 2 == 0
            val blankOnEvenRowFromBottom = zeroRowFromBottom % 2 == 0
            if (blankOnEvenRowFromBottom) !inversionsEven else inversionsEven
        }
    }
}

@Composable
fun PuzzleGame() {
    var engine by remember { mutableStateOf(PuzzleEngine(4, 4)) }
    var board by remember { mutableStateOf(engine.asList()) }
    var moves by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Contador de movimientos
        Text(
            text = "Movimientos: $moves",
            fontSize = 20.sp,
            modifier = Modifier.padding(8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Dibujar la grilla 4x4
        for (r in 0 until 4) {
            Row {
                for (c in 0 until 4) {
                    val idx = r * 4 + c
                    val value = board[idx]
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .padding(2.dp)
                            .background(
                                if (value == 0) Color.LightGray else Color.Cyan,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                if (engine.move(idx)) {
                                    board = engine.asList()
                                    moves = engine.moves
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (value != 0) {
                            Text(
                                text = value.toString(),
                                fontSize = 22.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

         Button(onClick = {
            engine.shuffle()
            board = engine.asList()
            moves = 0
        }) {
            Text("Reiniciar")
        }
        if (engine.isSolved()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(" ¡Ganaste en $moves movimientos!", fontSize = 20.sp, color = Color.Green)
        }
    }
}



