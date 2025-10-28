package upv_dap.sep_dic_25.itiid_76129.z_u2_76129_e_09

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.math.roundToInt
import upv_dap.sep_dic_25.itiid_76129.z_u2_76129_e_09.ui.theme.Z_U2_76129_E_09Theme

// ============= COLORES ESTILO SCRATCH =============
object ScratchColors {
    val Motion = Color(0xFF4C97FF)
    val Looks = Color(0xFF9966FF)
    val Sound = Color(0xFFCF63CF)
    val Events = Color(0xFFFFBF00)
    val Control = Color(0xFFFFAB19)
    val Sensing = Color(0xFF5CB1D6)
    val Operators = Color(0xFF59C059)
    val Variables = Color(0xFFFF8C1A)
    val MyBlocks = Color(0xFFFF6680)
    val Background = Color(0xFFE9F1FC)
    val PanelBg = Color(0xFFF9F9F9)
    val CanvasBg = Color(0xFFFFFFFF)
}

// ============= MODELO DE DATOS EXPANDIDO =============
sealed class Block {
    abstract val id: String
    abstract fun toPython(indent: Int = 0): String
    abstract fun copy(): Block

    data class Print(
        override val id: String = generateId(),
        var text: String = "Hola Mundo"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}print(\"$text\")\n"
        override fun copy() = Print(generateId(), text)
    }

    data class Variable(
        override val id: String = generateId(),
        var name: String = "x",
        var value: String = "0"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$name = $value\n"
        override fun copy() = Variable(generateId(), name, value)
    }

    data class AddToVariable(
        override val id: String = generateId(),
        var name: String = "x",
        var value: String = "1"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$name += $value\n"
        override fun copy() = AddToVariable(generateId(), name, value)
    }

    data class SubtractFromVariable(
        override val id: String = generateId(),
        var name: String = "x",
        var value: String = "1"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$name -= $value\n"
        override fun copy() = SubtractFromVariable(generateId(), name, value)
    }

    data class If(
        override val id: String = generateId(),
        var condition: String = "x > 0",
        var thenBlocks: MutableList<Block> = mutableListOf()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}if $condition:\n")
            if (thenBlocks.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                thenBlocks.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copy() = If(generateId(), condition, thenBlocks.map { it.copy() }.toMutableList())
    }

    data class IfElse(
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
            sb.append("${getIndent(indent)}else:\n")
            if (elseBlocks.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                elseBlocks.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copy() = IfElse(generateId(), condition,
            thenBlocks.map { it.copy() }.toMutableList(),
            elseBlocks.map { it.copy() }.toMutableList())
    }

    data class ForRange(
        override val id: String = generateId(),
        var variable: String = "i",
        var start: String = "0",
        var end: String = "10",
        var step: String = "1",
        var body: MutableList<Block> = mutableListOf()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            val rangeStr = if (step == "1") "range($start, $end)" else "range($start, $end, $step)"
            sb.append("${getIndent(indent)}for $variable in $rangeStr:\n")
            if (body.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                body.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copy() = ForRange(generateId(), variable, start, end, step,
            body.map { it.copy() }.toMutableList())
    }

    data class ForEach(
        override val id: String = generateId(),
        var variable: String = "item",
        var iterable: String = "lista",
        var body: MutableList<Block> = mutableListOf()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}for $variable in $iterable:\n")
            if (body.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                body.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copy() = ForEach(generateId(), variable, iterable,
            body.map { it.copy() }.toMutableList())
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
        override fun copy() = While(generateId(), condition,
            body.map { it.copy() }.toMutableList())
    }

    data class Break(override val id: String = generateId()) : Block() {
        override fun toPython(indent: Int) = "${getIndent(indent)}break\n"
        override fun copy() = Break(generateId())
    }

    data class Continue(override val id: String = generateId()) : Block() {
        override fun toPython(indent: Int) = "${getIndent(indent)}continue\n"
        override fun copy() = Continue(generateId())
    }

    data class Comment(
        override val id: String = generateId(),
        var text: String = "Comentario"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}# $text\n"
        override fun copy() = Comment(generateId(), text)
    }

    data class DefineFunction(
        override val id: String = generateId(),
        var name: String = "mi_funcion",
        var parameters: String = "",
        var body: MutableList<Block> = mutableListOf()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}def $name($parameters):\n")
            if (body.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                body.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copy() = DefineFunction(generateId(), name, parameters,
            body.map { it.copy() }.toMutableList())
    }

    data class Return(
        override val id: String = generateId(),
        var value: String = "None"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}return $value\n"
        override fun copy() = Return(generateId(), value)
    }

    data class CreateList(
        override val id: String = generateId(),
        var name: String = "mi_lista",
        var values: String = ""
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$name = [${values}]\n"
        override fun copy() = CreateList(generateId(), name, values)
    }

    data class AppendToList(
        override val id: String = generateId(),
        var listName: String = "mi_lista",
        var value: String = "elemento"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$listName.append($value)\n"
        override fun copy() = AppendToList(generateId(), listName, value)
    }

    companion object {
        private var idCounter = 0
        fun generateId() = "block_${idCounter++}"

        fun getIndent(level: Int) = "    ".repeat(level)
    }
}

fun hasNestedBlocks(block: Block): Boolean = when (block) {
    is Block.If, is Block.IfElse, is Block.ForRange, is Block.ForEach,
    is Block.While, is Block.DefineFunction -> true
    else -> false
}

fun getNestedBlocks(block: Block): MutableList<Block>? = when (block) {
    is Block.If -> block.thenBlocks
    is Block.ForRange -> block.body
    is Block.ForEach -> block.body
    is Block.While -> block.body
    is Block.DefineFunction -> block.body
    else -> null
}

// ============= VISTA MODELO =============
class BlockEditorState {
    var canvasBlocks = mutableStateListOf<Block>()
    var draggedBlock by mutableStateOf<Block?>(null)
    var dragOffset by mutableStateOf(Offset.Zero)
    var isDragging by mutableStateOf(false)
    var editingBlock by mutableStateOf<Block?>(null)

    fun addBlock(block: Block) {
        canvasBlocks.add(block)
    }

    fun addBlockToNested(parentBlock: Block, block: Block) {
        getNestedBlocks(parentBlock)?.add(block)
    }

    fun removeBlock(block: Block) {
        canvasBlocks.remove(block)
        // Buscar en bloques anidados
        canvasBlocks.forEach { removeFromNested(it, block) }
    }

    private fun removeFromNested(parent: Block, toRemove: Block) {
        getNestedBlocks(parent)?.let { nested ->
            if (nested.remove(toRemove)) return
            nested.forEach { removeFromNested(it, toRemove) }
        }
        if (parent is Block.IfElse) {
            parent.elseBlocks.remove(toRemove)
            parent.elseBlocks.forEach { removeFromNested(it, toRemove) }
        }
    }

    fun getPythonCode(): String {
        return canvasBlocks.joinToString("") { it.toPython(0) }
    }
}

@Composable
fun rememberBlockEditorState() = remember { BlockEditorState() }

// ============= ICONOS EMOJI =============
object BlockIcons {
    val Print = "🖨️"
    val Variable = "📦"
    val Add = "➕"
    val Subtract = "➖"
    val If = "🔀"
    val IfElse = "↔️"
    val ForRange = "🔁"
    val ForEach = "🔄"
    val While = "🔃"
    val Break = "🛑"
    val Continue = "⏭️"
    val Function = "⚙️"
    val Return = "↩️"
    val List = "📋"
    val Append = "➡️"
    val Comment = "💬"
    val Delete = "🗑️"
    val Edit = "✏️"
    val Expand = "▼"
    val Collapse = "▲"
}

// ============= COMPONENTES UI =============
@Composable
fun BlockPalette(onBlockDrag: (Block) -> Unit) {
    val blockCategories = remember {
        mapOf(
            "Movimiento" to listOf(
                Block.Print(),
                Block.Comment()
            ),
            "Variables" to listOf(
                Block.Variable(),
                Block.AddToVariable(),
                Block.SubtractFromVariable()
            ),
            "Control" to listOf(
                Block.If(),
                Block.IfElse(),
                Block.ForRange(),
                Block.ForEach(),
                Block.While(),
                Block.Break(),
                Block.Continue()
            ),
            "Funciones" to listOf(
                Block.DefineFunction(),
                Block.Return()
            ),
            "Listas" to listOf(
                Block.CreateList(),
                Block.AppendToList()
            )
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp),
        color = ScratchColors.PanelBg
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Bloques",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF575E75)
                )
            }

            blockCategories.forEach { (category, blocks) ->
                item {
                    Text(
                        category,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF575E75),
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }

                items(blocks) { block ->
                    PaletteBlockItem(block, onBlockDrag)
                }
            }
        }
    }
}

@Composable
fun PythonOutputPanel(state: BlockEditorState) {
    val pythonCode = remember(state.canvasBlocks.toList()) {
        derivedStateOf { state.getPythonCode() }
    }

    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(380.dp),
        color = Color(0xFF1E1E1E)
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
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "🐍",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxSize(),
                color = Color(0xFF2D2D2D),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    val code = pythonCode.value
                    if (code.isEmpty()) {
                        Text(
                            text = "# Tu código Python aparecerá aquí\n# Arrastra bloques al área central",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = Color(0xFF6A9955),
                                lineHeight = 20.sp
                            )
                        )
                    } else {
                        // Colorear el código
                        code.lines().forEach { line ->
                            val color = when {
                                line.trimStart().startsWith("#") -> Color(0xFF6A9955) // Comentarios
                                line.contains("def ") || line.contains("for ") ||
                                        line.contains("while ") || line.contains("if ") ||
                                        line.contains("else:") || line.contains("return ") ||
                                        line.contains("break") || line.contains("continue") ->
                                    Color(0xFFC586C0) // Palabras clave
                                line.contains("print(") -> Color(0xFFDCDCAA) // Funciones
                                else -> Color(0xFF4EC9B0) // Variables y otros
                            }

                            Text(
                                text = line,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    color = color,
                                    lineHeight = 20.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============= FUNCIONES AUXILIARES =============
fun getBlockColor(block: Block): Color = when (block) {
    is Block.Print -> ScratchColors.Looks
    is Block.Variable, is Block.AddToVariable, is Block.SubtractFromVariable -> ScratchColors.Variables
    is Block.If, is Block.IfElse, is Block.ForRange, is Block.ForEach,
    is Block.While, is Block.Break, is Block.Continue -> ScratchColors.Control
    is Block.DefineFunction, is Block.Return -> ScratchColors.MyBlocks
    is Block.CreateList, is Block.AppendToList -> ScratchColors.Variables
    is Block.Comment -> ScratchColors.Sensing
}

fun getBlockIcon(block: Block): String = when (block) {
    is Block.Print -> BlockIcons.Print
    is Block.Variable -> BlockIcons.Variable
    is Block.AddToVariable -> BlockIcons.Add
    is Block.SubtractFromVariable -> BlockIcons.Subtract
    is Block.If -> BlockIcons.If
    is Block.IfElse -> BlockIcons.IfElse
    is Block.ForRange -> BlockIcons.ForRange
    is Block.ForEach -> BlockIcons.ForEach
    is Block.While -> BlockIcons.While
    is Block.Break -> BlockIcons.Break
    is Block.Continue -> BlockIcons.Continue
    is Block.DefineFunction -> BlockIcons.Function
    is Block.Return -> BlockIcons.Return
    is Block.CreateList -> BlockIcons.List
    is Block.AppendToList -> BlockIcons.Append
    is Block.Comment -> BlockIcons.Comment
}

fun getBlockDisplayName(block: Block): String = when (block) {
    is Block.Print -> "imprimir"
    is Block.Variable -> "establecer variable"
    is Block.AddToVariable -> "sumar a variable"
    is Block.SubtractFromVariable -> "restar de variable"
    is Block.If -> "si entonces"
    is Block.IfElse -> "si entonces sino"
    is Block.ForRange -> "repetir rango"
    is Block.ForEach -> "para cada"
    is Block.While -> "mientras"
    is Block.Break -> "detener bucle"
    is Block.Continue -> "continuar bucle"
    is Block.DefineFunction -> "definir función"
    is Block.Return -> "retornar"
    is Block.CreateList -> "crear lista"
    is Block.AppendToList -> "añadir a lista"
    is Block.Comment -> "comentario"
}

fun getBlockDescription(block: Block): String = when (block) {
    is Block.Print -> "\"${block.text}\""
    is Block.Variable -> "${block.name} = ${block.value}"
    is Block.AddToVariable -> "${block.name} += ${block.value}"
    is Block.SubtractFromVariable -> "${block.name} -= ${block.value}"
    is Block.If -> block.condition
    is Block.IfElse -> block.condition
    is Block.ForRange -> "${block.variable} desde ${block.start} hasta ${block.end}"
    is Block.ForEach -> "${block.variable} en ${block.iterable}"
    is Block.While -> block.condition
    is Block.Break -> "detener"
    is Block.Continue -> "continuar"
    is Block.DefineFunction -> "${block.name}(${block.parameters})"
    is Block.Return -> block.value
    is Block.CreateList -> "${block.name} = [${block.values}]"
    is Block.AppendToList -> "${block.listName}.append(${block.value})"
    is Block.Comment -> block.text
}

// ============= PANTALLA PRINCIPAL =============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockToPythonApp() {
    val state = rememberBlockEditorState()

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF4C97FF),
            surface = ScratchColors.Background
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Scratch",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "→",
                                color = Color.White
                            )
                            Text(
                                "Python",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF4C97FF)
                    ),
                    actions = {
                        Button(
                            onClick = {
                                state.canvasBlocks.clear()
                                state.draggedBlock = null
                                state.isDragging = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.2f)
                            )
                        ) {
                            Text("🧹 Limpiar", color = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                )
            }
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(ScratchColors.Background)
            ) {
                // Panel Izquierdo - Paleta de Bloques
                BlockPalette { block ->
                    state.draggedBlock = block
                    state.isDragging = true
                    state.dragOffset = Offset(100f, 100f)
                }

                // Panel Central - Área de Programación
                CanvasArea(
                    state = state,
                    modifier = Modifier.weight(1f)
                )

                // Panel Derecho - Código Python
                PythonOutputPanel(state)
            }
        }
    }
}

// ============= ACTIVITY =============
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Forzar orientación horizontal
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        setContent {
            BlockToPythonApp()
        }
    }
}

@Composable
fun PaletteBlockItem(block: Block, onDragStart: (Block) -> Unit) {
    val color = getBlockColor(block)
    var isDragging by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        isDragging = true
                        onDragStart(block.copy())
                    },
                    onDragEnd = {
                        isDragging = false
                    },
                    onDrag = { _, _ -> }
                )
            }
    ) {
        ScratchBlockShape(
            color = color,
            hasNotch = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = getBlockIcon(block),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    getBlockDisplayName(block),
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun ScratchBlockShape(
    color: Color,
    hasNotch: Boolean = false,
    hasBottom: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp)),
        color = color
    ) {
        Column {
            if (hasNotch) {
                // Simulación de muesca superior
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(20.dp, 4.dp)
                        .background(color.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
                )
            }
            content()
            if (hasBottom) {
                // Muesca inferior
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp, bottom = 2.dp)
                        .size(20.dp, 4.dp)
                        .background(color.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Composable
fun CanvasArea(
    state: BlockEditorState,
    modifier: Modifier = Modifier
) {
    var canvasOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ScratchColors.CanvasBg)
            .onGloballyPositioned { coordinates ->
                canvasOffset = coordinates.positionInRoot()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Área de Código",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF575E75)
            )

            if (state.canvasBlocks.isEmpty() && !state.isDragging) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .border(
                            3.dp,
                            Color(0xFFD9E3F2),
                            RoundedCornerShape(8.dp)
                        )
                        .background(
                            Color(0xFFF9F9F9),
                            RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Arrastra bloques aquí para programar",
                        color = Color(0xFF575E75),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            state.canvasBlocks.forEachIndexed { index, block ->
                CanvasBlockItem(
                    block = block,
                    state = state,
                    onEdit = { state.editingBlock = block },
                    onDelete = { state.removeBlock(block) },
                    onDropInside = { droppedBlock ->
                        if (hasNestedBlocks(block)) {
                            state.addBlockToNested(block, droppedBlock)
                        }
                    }
                )
            }
        }

        // Bloque siendo arrastrado
        if (state.isDragging && state.draggedBlock != null) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            state.dragOffset.x.roundToInt(),
                            state.dragOffset.y.roundToInt()
                        )
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                state.draggedBlock?.let { block ->
                                    state.addBlock(block)
                                }
                                state.draggedBlock = null
                                state.isDragging = false
                                state.dragOffset = Offset.Zero
                            },
                            onDrag = { change, dragAmount ->
                                state.dragOffset += dragAmount
                                change.consume()
                            }
                        )
                    }
            ) {
                BlockPreview(state.draggedBlock!!)
            }
        }
    }

    // Diálogo de edición
    if (state.editingBlock != null) {
        EditBlockDialog(
            block = state.editingBlock!!,
            onDismiss = { state.editingBlock = null },
            onSave = { state.editingBlock = null }
        )
    }
}

@Composable
fun CanvasBlockItem(
    block: Block,
    state: BlockEditorState,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDropInside: (Block) -> Unit,
    level: Int = 0
) {
    var expanded by remember { mutableStateOf(true) }
    val color = getBlockColor(block)
    val hasNested = hasNestedBlocks(block)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (level * 24).dp)
    ) {
        ScratchBlockShape(
            color = color,
            hasNotch = true,
            hasBottom = !hasNested || !expanded
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = getBlockIcon(block),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Column {
                        Text(
                            getBlockDisplayName(block),
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            getBlockDescription(block),
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (hasNested) {
                        IconButton(
                            onClick = { expanded = !expanded },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text(
                                text = if (expanded) BlockIcons.Collapse else BlockIcons.Expand,
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text(
                            text = BlockIcons.Edit,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Text(
                            text = BlockIcons.Delete,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Bloques anidados
        if (hasNested && expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                    .background(
                        color.copy(alpha = 0.1f),
                        RoundedCornerShape(4.dp)
                    )
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val nestedBlocks = getNestedBlocks(block)

                if (nestedBlocks.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .border(2.dp, color.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragEnd = {
                                        state.draggedBlock?.let { droppedBlock ->
                                            onDropInside(droppedBlock)
                                            state.draggedBlock = null
                                            state.isDragging = false
                                        }
                                    },
                                    onDrag = { _, _ -> }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Arrastra bloques aquí",
                            color = color.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    nestedBlocks.forEach { nestedBlock ->
                        CanvasBlockItem(
                            block = nestedBlock,
                            state = state,
                            onEdit = { state.editingBlock = nestedBlock },
                            onDelete = {
                                nestedBlocks.remove(nestedBlock)
                            },
                            onDropInside = { droppedBlock ->
                                if (hasNestedBlocks(nestedBlock)) {
                                    state.addBlockToNested(nestedBlock, droppedBlock)
                                }
                            },
                            level = level + 1
                        )
                    }
                }

                // ELSE para IfElse
                if (block is Block.IfElse) {
                    Text(
                        "sino",
                        color = color,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    if (block.elseBlocks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .border(2.dp, color.copy(alpha = 0.3f), RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Arrastra bloques aquí",
                                color = color.copy(alpha = 0.6f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        block.elseBlocks.forEach { elseBlock ->
                            CanvasBlockItem(
                                block = elseBlock,
                                state = state,
                                onEdit = { state.editingBlock = elseBlock },
                                onDelete = { block.elseBlocks.remove(elseBlock) },
                                onDropInside = {},
                                level = level + 1
                            )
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

    ScratchBlockShape(
        color = color.copy(alpha = 0.9f),
        hasNotch = true,
        modifier = Modifier.widthIn(max = 200.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = getBlockIcon(block),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                getBlockDisplayName(block),
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun EditBlockDialog(
    block: Block,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.widthIn(max = 400.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Editar Bloque",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF575E75)
                )

                when (block) {
                    is Block.Print -> {
                        OutlinedTextField(
                            value = block.text,
                            onValueChange = { block.text = it },
                            label = { Text("Texto a imprimir") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.Variable -> {
                        OutlinedTextField(
                            value = block.name,
                            onValueChange = { block.name = it },
                            label = { Text("Nombre de variable") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = block.value,
                            onValueChange = { block.value = it },
                            label = { Text("Valor") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.AddToVariable -> {
                        OutlinedTextField(
                            value = block.name,
                            onValueChange = { block.name = it },
                            label = { Text("Variable") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = block.value,
                            onValueChange = { block.value = it },
                            label = { Text("Valor a sumar") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.SubtractFromVariable -> {
                        OutlinedTextField(
                            value = block.name,
                            onValueChange = { block.name = it },
                            label = { Text("Variable") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = block.value,
                            onValueChange = { block.value = it },
                            label = { Text("Valor a restar") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.If -> {
                        OutlinedTextField(
                            value = block.condition,
                            onValueChange = { block.condition = it },
                            label = { Text("Condición") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.IfElse -> {
                        OutlinedTextField(
                            value = block.condition,
                            onValueChange = { block.condition = it },
                            label = { Text("Condición") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.ForRange -> {
                        OutlinedTextField(
                            value = block.variable,
                            onValueChange = { block.variable = it },
                            label = { Text("Variable") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = block.start,
                                onValueChange = { block.start = it },
                                label = { Text("Inicio") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = block.end,
                                onValueChange = { block.end = it },
                                label = { Text("Fin") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = block.step,
                                onValueChange = { block.step = it },
                                label = { Text("Paso") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is Block.ForEach -> {
                        OutlinedTextField(
                            value = block.variable,
                            onValueChange = { block.variable = it },
                            label = { Text("Variable") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = block.iterable,
                            onValueChange = { block.iterable = it },
                            label = { Text("Lista/Iterable") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.While -> {
                        OutlinedTextField(
                            value = block.condition,
                            onValueChange = { block.condition = it },
                            label = { Text("Condición") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.Comment -> {
                        OutlinedTextField(
                            value = block.text,
                            onValueChange = { block.text = it },
                            label = { Text("Comentario") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.DefineFunction -> {
                        OutlinedTextField(
                            value = block.name,
                            onValueChange = { block.name = it },
                            label = { Text("Nombre de función") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = block.parameters,
                            onValueChange = { block.parameters = it },
                            label = { Text("Parámetros (separados por coma)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.Return -> {
                        OutlinedTextField(
                            value = block.value,
                            onValueChange = { block.value = it },
                            label = { Text("Valor a retornar") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.CreateList -> {
                        OutlinedTextField(
                            value = block.name,
                            onValueChange = { block.name = it },
                            label = { Text("Nombre de lista") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = block.values,
                            onValueChange = { block.values = it },
                            label = { Text("Valores iniciales (separados por coma)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is Block.AppendToList -> {
                        OutlinedTextField(
                            value = block.listName,
                            onValueChange = { block.listName = it },
                            label = { Text("Nombre de lista") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = block.value,
                            onValueChange = { block.value = it },
                            label = { Text("Valor a añadir") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    else -> {
                        Text("Este bloque no tiene opciones editables")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = onSave) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}