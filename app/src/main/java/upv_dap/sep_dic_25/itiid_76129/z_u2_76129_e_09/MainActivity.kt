package upv_dap.sep_dic_25.itiid_76129.z_u2_76129_e_09

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import upv_dap.sep_dic_25.itiid_76129.z_u2_76129_e_09.ui.theme.Z_U2_76129_E_09Theme

// ============= MODELO DE DATOS =============
sealed class Block {
    abstract val id: String
    abstract fun toPython(indent: Int = 0): String

    data class Print(
        override val id: String = generateId(),
        var text: String = "Hello World"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}print(\"$text\")\n"
    }

    data class Variable(
        override val id: String = generateId(),
        var name: String = "x",
        var value: String = "0"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$name = $value\n"
    }

    data class If(
        override val id: String = generateId(),
        var condition: String = "x > 0",
        var thenBlocks: MutableList<Block> = mutableListOf(),
        var elseBlocks: MutableList<Block> = mutableListOf()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}if $condition:\n")
            if (thenBlocks.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                thenBlocks.forEach { sb.append(it.toPython(indent + 1)) }
            }
            if (elseBlocks.isNotEmpty()) {
                sb.append("${getIndent(indent)}else:\n")
                elseBlocks.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
    }

    data class For(
        override val id: String = generateId(),
        var variable: String = "i",
        var start: String = "0",
        var end: String = "10",
        var body: MutableList<Block> = mutableListOf()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}for $variable in range($start, $end):\n")
            if (body.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                body.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
    }

    data class While(
        override val id: String = generateId(),
        var condition: String = "x < 10",
        var body: MutableList<Block> = mutableListOf()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}while $condition:\n")
            if (body.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                body.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
    }

    data class Comment(
        override val id: String = generateId(),
        var text: String = "Comentario"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}# $text\n"
    }

    companion object {
        private var idCounter = 0
        fun generateId() = "block_${idCounter++}"

        fun getIndent(level: Int) = "    ".repeat(level)
    }
}

// ============= FUNCIONES DE TRADUCCIÓN =============
fun translateToPython(blocks: List<Block>): String {
    return blocks.joinToString("") { it.toPython(0) }
}

// ============= VISTA MODELO =============
@Composable
fun rememberBlockEditorState(): BlockEditorState {
    return remember { BlockEditorState() }
}

class BlockEditorState {
    var canvasBlocks = mutableStateListOf<Block>()
    var draggedBlock by mutableStateOf<Block?>(null)
    var dragOffset by mutableStateOf(Offset.Zero)

    fun addBlock(block: Block) {
        canvasBlocks.add(block)
    }

    fun removeBlock(block: Block) {
        canvasBlocks.remove(block)
    }

    fun getPythonCode(): String {
        return translateToPython(canvasBlocks)
    }
}

// ============= ICONOS PERSONALIZADOS (Simple shapes) =============
object BlockIcons {
    val Print = "📄"
    val Storage = "📦"
    val Code = "💻"
    val CallSplit = "🔀"
    val Loop = "🔁"
    val Refresh = "🔄"
    val Comment = "💬"
    val Delete = "🗑️"
    val Clear = "🧹"
    val KeyboardArrowDown = "▼"
    val KeyboardArrowUp = "▲"
}

// ============= COMPONENTES UI =============
@Composable
fun BlockPalette(onBlockDrag: (Block) -> Unit) {
    val paletteBlocks = remember {
        listOf(
            Block.Print(),
            Block.Variable(),
            Block.If(),
            Block.For(),
            Block.While(),
            Block.Comment()
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(250.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                "Bloques Disponibles",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(paletteBlocks) { block ->
                    PaletteBlockItem(block) {
                        onBlockDrag(createBlockCopy(block))
                    }
                }
            }
        }
    }
}

@Composable
fun PaletteBlockItem(block: Block, onDragStart: () -> Unit) {
    val color = getBlockColor(block)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { onDragStart() },
                    onDrag = { _, _ -> }
                )
            },
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = getBlockIcon(block),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                getBlockName(block),
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun CanvasArea(
    state: BlockEditorState,
    modifier: Modifier = Modifier
) {
    var canvasPosition by remember { mutableStateOf(Offset.Zero) }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                canvasPosition = coordinates.positionInRoot()
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        state.draggedBlock?.let { block ->
                            state.addBlock(block)
                            state.draggedBlock = null
                        }
                    },
                    onDrag = { change, dragAmount ->
                        state.dragOffset += dragAmount
                        change.consume()
                    }
                )
            },
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Área de Programación",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (state.canvasBlocks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .border(
                                2.dp,
                                MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Arrastra bloques aquí",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                state.canvasBlocks.forEach { block ->
                    CanvasBlockItem(
                        block = block,
                        onEdit = { /* Implementar edición */ },
                        onDelete = { state.removeBlock(block) }
                    )
                }
            }

            // Bloque siendo arrastrado
            state.draggedBlock?.let { block ->
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                state.dragOffset.x.roundToInt(),
                                state.dragOffset.y.roundToInt()
                            )
                        }
                ) {
                    BlockPreview(block)
                }
            }
        }
    }
}

@Composable
fun CanvasBlockItem(
    block: Block,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val color = getBlockColor(block)
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = getBlockIcon(block),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Column {
                        Text(
                            getBlockName(block),
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            getBlockDescription(block),
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (block is Block.If || block is Block.For || block is Block.While) {
                        IconButton(onClick = { expanded = !expanded }) {
                            Text(
                                text = if (expanded) BlockIcons.KeyboardArrowUp
                                else BlockIcons.KeyboardArrowDown,
                                color = Color.White,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Text(
                            text = BlockIcons.Delete,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            // Bloques anidados
            AnimatedVisibility(visible = expanded) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 12.dp, bottom = 12.dp),
                    color = Color.Black.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (block) {
                            is Block.If -> {
                                Text(
                                    "THEN:",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                if (block.thenBlocks.isEmpty()) {
                                    Text(
                                        "Vacío",
                                        color = Color.White.copy(alpha = 0.6f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (block.elseBlocks.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "ELSE:",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            is Block.For, is Block.While -> {
                                Text(
                                    "CUERPO:",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            else -> {}
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BlockPreview(block: Block) {
    val color = getBlockColor(block)

    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = getBlockIcon(block),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                getBlockName(block),
                color = Color.White
            )
        }
    }
}

@Composable
fun PythonOutputPanel(state: BlockEditorState) {
    val pythonCode = remember(state.canvasBlocks.size) {
        state.getPythonCode()
    }

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(350.dp),
        color = Color(0xFF1E1E1E),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Código Python",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = BlockIcons.Code,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxSize(),
                color = Color(0xFF2D2D2D),
                shape = RoundedCornerShape(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        text = pythonCode.ifEmpty { "# Tu código aparecerá aquí" },
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            color = if (pythonCode.isEmpty())
                                Color.Gray else Color(0xFF4CAF50)
                        )
                    )
                }
            }
        }
    }
}

// ============= FUNCIONES AUXILIARES =============
fun getBlockColor(block: Block): Color = when (block) {
    is Block.Print -> Color(0xFF9C27B0)
    is Block.Variable -> Color(0xFFFF9800)
    is Block.If -> Color(0xFF2196F3)
    is Block.For -> Color(0xFF4CAF50)
    is Block.While -> Color(0xFF00BCD4)
    is Block.Comment -> Color(0xFF9E9E9E)
}

fun getBlockIcon(block: Block): String = when (block) {
    is Block.Print -> BlockIcons.Print
    is Block.Variable -> BlockIcons.Storage
    is Block.If -> BlockIcons.CallSplit
    is Block.For -> BlockIcons.Loop
    is Block.While -> BlockIcons.Refresh
    is Block.Comment -> BlockIcons.Comment
}

fun getBlockName(block: Block): String = when (block) {
    is Block.Print -> "Print"
    is Block.Variable -> "Variable"
    is Block.If -> "If/Else"
    is Block.For -> "For Loop"
    is Block.While -> "While Loop"
    is Block.Comment -> "Comentario"
}

fun getBlockDescription(block: Block): String = when (block) {
    is Block.Print -> "\"${block.text}\""
    is Block.Variable -> "${block.name} = ${block.value}"
    is Block.If -> block.condition
    is Block.For -> "${block.variable}: ${block.start} → ${block.end}"
    is Block.While -> block.condition
    is Block.Comment -> block.text
}

fun createBlockCopy(block: Block): Block = when (block) {
    is Block.Print -> Block.Print(text = block.text)
    is Block.Variable -> Block.Variable(name = block.name, value = block.value)
    is Block.If -> Block.If(condition = block.condition)
    is Block.For -> Block.For(
        variable = block.variable,
        start = block.start,
        end = block.end
    )
    is Block.While -> Block.While(condition = block.condition)
    is Block.Comment -> Block.Comment(text = block.text)
}

// ============= PANTALLA PRINCIPAL =============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockToPythonApp() {
    val state = rememberBlockEditorState()

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Editor de Bloques → Python") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    actions = {
                        IconButton(onClick = { state.canvasBlocks.clear() }) {
                            Text(
                                text = BlockIcons.Clear,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                )
            }
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                BlockPalette { block ->
                    state.draggedBlock = block
                    state.dragOffset = Offset.Zero
                }

                CanvasArea(
                    state = state,
                    modifier = Modifier.weight(1f)
                )

                PythonOutputPanel(state)
            }
        }
    }
}

// ============= ACTIVITY =============
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BlockToPythonApp()
        }
    }
}