package upv_dap.sep_dic_25.itiid_76129.z_u2_76129_e_09

import android.content.pm.ActivityInfo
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
    val Control = Color(0xFFFFAB19)
    val Variables = Color(0xFFFF8C1A)
    val MyBlocks = Color(0xFFFF6680)
    val Background = Color(0xFFE9F1FC)
    val PanelBg = Color(0xFFF9F9F9)
    val CanvasBg = Color(0xFFFFFFFF)
    val DropZone = Color(0xFFE3F2FD)
}

// ============= MODELO DE DATOS (INMUTABLE) =============
sealed class Block {
    abstract val id: String
    abstract fun toPython(indent: Int = 0): String
    abstract fun copyWithNewId(): Block

    data class Print(
        override val id: String = generateId(),
        val text: String = "Hola Mundo"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}print(\"$text\")\n"
        override fun copyWithNewId() = copy(id = generateId())
        fun withText(newText: String) = copy(text = newText)
    }

    data class Variable(
        override val id: String = generateId(),
        val name: String = "x",
        val value: String = "0"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$name = $value\n"
        override fun copyWithNewId() = copy(id = generateId())
        fun withName(newName: String) = copy(name = newName)
        fun withValue(newValue: String) = copy(value = newValue)
    }

    data class AddToVariable(
        override val id: String = generateId(),
        val name: String = "x",
        val value: String = "1"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$name += $value\n"
        override fun copyWithNewId() = copy(id = generateId())
        fun withName(newName: String) = copy(name = newName)
        fun withValue(newValue: String) = copy(value = newValue)
    }

    data class SubtractFromVariable(
        override val id: String = generateId(),
        val name: String = "x",
        val value: String = "1"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$name -= $value\n"
        override fun copyWithNewId() = copy(id = generateId())
        fun withName(newName: String) = copy(name = newName)
        fun withValue(newValue: String) = copy(value = newValue)
    }

    data class If(
        override val id: String = generateId(),
        val condition: String = "x > 0",
        val innerBlocks: List<Block> = emptyList()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}if $condition:\n")
            if (innerBlocks.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                innerBlocks.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copyWithNewId() = copy(id = generateId(), innerBlocks = innerBlocks.map { it.copyWithNewId() })
        fun withCondition(newCondition: String) = copy(condition = newCondition)
        fun withInnerBlocks(blocks: List<Block>) = copy(innerBlocks = blocks)
    }

    data class IfElse(
        override val id: String = generateId(),
        val condition: String = "x > 0",
        val thenBlocks: List<Block> = emptyList(),
        val elseBlocks: List<Block> = emptyList()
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
        override fun copyWithNewId() = copy(
            id = generateId(),
            thenBlocks = thenBlocks.map { it.copyWithNewId() },
            elseBlocks = elseBlocks.map { it.copyWithNewId() }
        )
        fun withCondition(newCondition: String) = copy(condition = newCondition)
        fun withThenBlocks(blocks: List<Block>) = copy(thenBlocks = blocks)
        fun withElseBlocks(blocks: List<Block>) = copy(elseBlocks = blocks)
    }

    data class ForRange(
        override val id: String = generateId(),
        val variable: String = "i",
        val start: String = "0",
        val end: String = "10",
        val step: String = "1",
        val innerBlocks: List<Block> = emptyList()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            val rangeStr = if (step == "1") "range($start, $end)" else "range($start, $end, $step)"
            sb.append("${getIndent(indent)}for $variable in $rangeStr:\n")
            if (innerBlocks.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                innerBlocks.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copyWithNewId() = copy(id = generateId(), innerBlocks = innerBlocks.map { it.copyWithNewId() })
        fun withVariable(v: String) = copy(variable = v)
        fun withStart(s: String) = copy(start = s)
        fun withEnd(e: String) = copy(end = e)
        fun withStep(st: String) = copy(step = st)
        fun withInnerBlocks(blocks: List<Block>) = copy(innerBlocks = blocks)
    }

    data class ForEach(
        override val id: String = generateId(),
        val variable: String = "item",
        val iterable: String = "lista",
        val innerBlocks: List<Block> = emptyList()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}for $variable in $iterable:\n")
            if (innerBlocks.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                innerBlocks.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copyWithNewId() = copy(id = generateId(), innerBlocks = innerBlocks.map { it.copyWithNewId() })
        fun withVariable(v: String) = copy(variable = v)
        fun withIterable(i: String) = copy(iterable = i)
        fun withInnerBlocks(blocks: List<Block>) = copy(innerBlocks = blocks)
    }

    data class While(
        override val id: String = generateId(),
        val condition: String = "x < 10",
        val innerBlocks: List<Block> = emptyList()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}while $condition:\n")
            if (innerBlocks.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                innerBlocks.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copyWithNewId() = copy(id = generateId(), innerBlocks = innerBlocks.map { it.copyWithNewId() })
        fun withCondition(newCondition: String) = copy(condition = newCondition)
        fun withInnerBlocks(blocks: List<Block>) = copy(innerBlocks = blocks)
    }

    data class Break(override val id: String = generateId()) : Block() {
        override fun toPython(indent: Int) = "${getIndent(indent)}break\n"
        override fun copyWithNewId() = copy(id = generateId())
    }

    data class Continue(override val id: String = generateId()) : Block() {
        override fun toPython(indent: Int) = "${getIndent(indent)}continue\n"
        override fun copyWithNewId() = copy(id = generateId())
    }

    data class Comment(
        override val id: String = generateId(),
        val text: String = "Comentario"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}# $text\n"
        override fun copyWithNewId() = copy(id = generateId())
        fun withText(newText: String) = copy(text = newText)
    }

    data class DefineFunction(
        override val id: String = generateId(),
        val name: String = "mi_funcion",
        val parameters: String = "",
        val innerBlocks: List<Block> = emptyList()
    ) : Block() {
        override fun toPython(indent: Int): String {
            val sb = StringBuilder()
            sb.append("${getIndent(indent)}def $name($parameters):\n")
            if (innerBlocks.isEmpty()) {
                sb.append("${getIndent(indent + 1)}pass\n")
            } else {
                innerBlocks.forEach { sb.append(it.toPython(indent + 1)) }
            }
            return sb.toString()
        }
        override fun copyWithNewId() = copy(id = generateId(), innerBlocks = innerBlocks.map { it.copyWithNewId() })
        fun withName(n: String) = copy(name = n)
        fun withParameters(p: String) = copy(parameters = p)
        fun withInnerBlocks(blocks: List<Block>) = copy(innerBlocks = blocks)
    }

    data class Return(
        override val id: String = generateId(),
        val value: String = "None"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}return $value\n"
        override fun copyWithNewId() = copy(id = generateId())
        fun withValue(v: String) = copy(value = v)
    }

    data class CreateList(
        override val id: String = generateId(),
        val name: String = "mi_lista",
        val values: String = ""
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$name = [${values}]\n"
        override fun copyWithNewId() = copy(id = generateId())
        fun withName(n: String) = copy(name = n)
        fun withValues(v: String) = copy(values = v)
    }

    data class AppendToList(
        override val id: String = generateId(),
        val listName: String = "mi_lista",
        val value: String = "elemento"
    ) : Block() {
        override fun toPython(indent: Int) =
            "${getIndent(indent)}$listName.append($value)\n"
        override fun copyWithNewId() = copy(id = generateId())
        fun withListName(n: String) = copy(listName = n)
        fun withValue(v: String) = copy(value = v)
    }

    companion object {
        private var idCounter = 0
        fun generateId() = "block_${idCounter++}"

        fun getIndent(level: Int) = "    ".repeat(level)
    }
}

// ============= VISTA MODELO CON GESTIÓN INMUTABLE =============
class BlockEditorState {
    private val _canvasBlocks = mutableStateListOf<Block>()
    val canvasBlocks: List<Block> get() = _canvasBlocks

    var draggedBlock by mutableStateOf<Block?>(null)
    var dragOffset by mutableStateOf(Offset.Zero)
    var isDragging by mutableStateOf(false)
    var editingBlock by mutableStateOf<Block?>(null)
    var dropTargetBlockId by mutableStateOf<String?>(null)
    var isDroppingInElse by mutableStateOf(false)

    fun addBlock(block: Block) {
        _canvasBlocks.add(block)
    }

    fun addBlockToInner(parentId: String, block: Block, toElse: Boolean = false) {
        _canvasBlocks.replaceAll {
            updateBlockRecursively(it, parentId, block, toElse)
        }
    }

    private fun updateBlockRecursively(current: Block, parentId: String, newBlock: Block, toElse: Boolean): Block {
        if (current.id == parentId) {
            return when (current) {
                is Block.If -> current.withInnerBlocks(current.innerBlocks + newBlock)
                is Block.IfElse -> if (toElse) {
                    current.withElseBlocks(current.elseBlocks + newBlock)
                } else {
                    current.withThenBlocks(current.thenBlocks + newBlock)
                }
                is Block.While -> current.withInnerBlocks(current.innerBlocks + newBlock)
                is Block.ForRange -> current.withInnerBlocks(current.innerBlocks + newBlock)
                is Block.ForEach -> current.withInnerBlocks(current.innerBlocks + newBlock)
                is Block.DefineFunction -> current.withInnerBlocks(current.innerBlocks + newBlock)
                else -> current
            }
        }

        return when (current) {
            is Block.If -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockRecursively(it, parentId, newBlock, toElse) }
            )
            is Block.IfElse -> current.copy(
                thenBlocks = current.thenBlocks.map { updateBlockRecursively(it, parentId, newBlock, toElse) },
                elseBlocks = current.elseBlocks.map { updateBlockRecursively(it, parentId, newBlock, toElse) }
            )
            is Block.While -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockRecursively(it, parentId, newBlock, toElse) }
            )
            is Block.ForRange -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockRecursively(it, parentId, newBlock, toElse) }
            )
            is Block.ForEach -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockRecursively(it, parentId, newBlock, toElse) }
            )
            is Block.DefineFunction -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockRecursively(it, parentId, newBlock, toElse) }
            )
            else -> current
        }
    }

    fun removeBlock(blockId: String) {
        _canvasBlocks.removeAll { it.id == blockId }
        _canvasBlocks.replaceAll { removeBlockRecursively(it, blockId) }
    }

    private fun removeBlockRecursively(current: Block, idToRemove: String): Block {
        return when (current) {
            is Block.If -> current.withInnerBlocks(
                current.innerBlocks.filter { it.id != idToRemove }
                    .map { removeBlockRecursively(it, idToRemove) }
            )
            is Block.IfElse -> current.copy(
                thenBlocks = current.thenBlocks.filter { it.id != idToRemove }
                    .map { removeBlockRecursively(it, idToRemove) },
                elseBlocks = current.elseBlocks.filter { it.id != idToRemove }
                    .map { removeBlockRecursively(it, idToRemove) }
            )
            is Block.While -> current.withInnerBlocks(
                current.innerBlocks.filter { it.id != idToRemove }
                    .map { removeBlockRecursively(it, idToRemove) }
            )
            is Block.ForRange -> current.withInnerBlocks(
                current.innerBlocks.filter { it.id != idToRemove }
                    .map { removeBlockRecursively(it, idToRemove) }
            )
            is Block.ForEach -> current.withInnerBlocks(
                current.innerBlocks.filter { it.id != idToRemove }
                    .map { removeBlockRecursively(it, idToRemove) }
            )
            is Block.DefineFunction -> current.withInnerBlocks(
                current.innerBlocks.filter { it.id != idToRemove }
                    .map { removeBlockRecursively(it, idToRemove) }
            )
            else -> current
        }
    }

    fun updateBlock(block: Block) {
        _canvasBlocks.replaceAll {
            if (it.id == block.id) block else updateBlockInNested(it, block)
        }
    }

    private fun updateBlockInNested(current: Block, updated: Block): Block {
        if (current.id == updated.id) return updated

        return when (current) {
            is Block.If -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockInNested(it, updated) }
            )
            is Block.IfElse -> current.copy(
                thenBlocks = current.thenBlocks.map { updateBlockInNested(it, updated) },
                elseBlocks = current.elseBlocks.map { updateBlockInNested(it, updated) }
            )
            is Block.While -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockInNested(it, updated) }
            )
            is Block.ForRange -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockInNested(it, updated) }
            )
            is Block.ForEach -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockInNested(it, updated) }
            )
            is Block.DefineFunction -> current.withInnerBlocks(
                current.innerBlocks.map { updateBlockInNested(it, updated) }
            )
            else -> current
        }
    }

    fun clearAll() {
        _canvasBlocks.clear()
    }

    fun getPythonCode(): String {
        return _canvasBlocks.joinToString("") { it.toPython(0) }
    }
}

@Composable
fun rememberBlockEditorState() = remember { BlockEditorState() }

// ============= ICONOS =============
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
}

// ============= COMPONENTES UI =============
@Composable
fun BlockPalette(onBlockDrag: (Block) -> Unit, modifier: Modifier = Modifier) {
    val blockCategories = remember {
        mapOf(
            "Apariencia" to listOf(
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
        modifier = modifier.fillMaxHeight(),
        color = ScratchColors.PanelBg
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Bloques",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF575E75),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            blockCategories.forEach { (category, blocks) ->
                item {
                    Text(
                        category,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF575E75),
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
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
fun PaletteBlockItem(block: Block, onDragStart: (Block) -> Unit) {
    val color = getBlockColor(block)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        onDragStart(block.copyWithNewId())
                    },
                    onDrag = { _, _ -> }
                )
            }
    ) {
        ScratchBlockShape(color = color) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = getBlockIcon(block),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    getBlockDisplayName(block),
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun ScratchBlockShape(
    color: Color,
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
            Box(
                modifier = Modifier
                    .padding(start = 6.dp, top = 2.dp)
                    .size(16.dp, 3.dp)
                    .background(color.copy(alpha = 0.7f), RoundedCornerShape(1.dp))
            )
            content()
            Box(
                modifier = Modifier
                    .padding(start = 6.dp, bottom = 2.dp)
                    .size(16.dp, 3.dp)
                    .background(color.copy(alpha = 0.5f), RoundedCornerShape(1.dp))
            )
        }
    }
}

@Composable
fun CanvasArea(
    state: BlockEditorState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ScratchColors.CanvasBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Área de Código",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF575E75)
            )

            if (state.canvasBlocks.isEmpty() && !state.isDragging) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .border(2.dp, Color(0xFFD9E3F2), RoundedCornerShape(8.dp))
                        .background(Color(0xFFF9F9F9), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Arrastra bloques aquí",
                        color = Color(0xFF575E75),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            state.canvasBlocks.forEach { block ->
                CanvasBlockItem(
                    block = block,
                    state = state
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
                                    if (state.dropTargetBlockId != null) {
                                        state.addBlockToInner(
                                            state.dropTargetBlockId!!,
                                            block,
                                            state.isDroppingInElse
                                        )
                                    } else {
                                        state.addBlock(block)
                                    }
                                }
                                state.draggedBlock = null
                                state.isDragging = false
                                state.dropTargetBlockId = null
                                state.isDroppingInElse = false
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
            onSave = { updatedBlock ->
                state.updateBlock(updatedBlock)
                state.editingBlock = null
            }
        )
    }
}

@Composable
fun CanvasBlockItem(
    block: Block,
    state: BlockEditorState,
    level: Int = 0
) {
    var expanded by remember { mutableStateOf(true) }
    val color = getBlockColor(block)
    val hasInner = hasInnerBlocks(block)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (level * 20).dp)
    ) {
        ScratchBlockShape(color = color) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = getBlockIcon(block),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Column {
                        Text(
                            getBlockDisplayName(block),
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            getBlockDescription(block),
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (hasInner) {
                        IconButton(
                            onClick = { expanded = !expanded },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Text(
                                text = if (expanded) "▲" else "▼",
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    IconButton(
                        onClick = { state.editingBlock = block },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text(
                            text = "✏️",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    IconButton(
                        onClick = { state.removeBlock(block.id) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text(
                            text = "🗑️",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // ÁREA DE DROP PARA BLOQUES ANIDADOS
        if (hasInner && expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, top = 4.dp, bottom = 4.dp)
            ) {
                // THEN blocks (para If, IfElse) o body (para loops)
                val innerBlocks = getInnerBlocks(block, false)

                DropZoneArea(
                    blockId = block.id,
                    isEmpty = innerBlocks.isEmpty(),
                    color = color,
                    state = state,
                    isElse = false,
                    label = when (block) {
                        is Block.IfElse -> "entonces"
                        else -> null
                    }
                ) {
                    innerBlocks.forEach { innerBlock ->
                        CanvasBlockItem(
                            block = innerBlock,
                            state = state,
                            level = level + 1
                        )
                    }
                }

                // ELSE blocks (solo para IfElse)
                if (block is Block.IfElse) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "sino",
                        color = color,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 2.dp)
                    )

                    DropZoneArea(
                        blockId = block.id,
                        isEmpty = block.elseBlocks.isEmpty(),
                        color = color,
                        state = state,
                        isElse = true,
                        label = null
                    ) {
                        block.elseBlocks.forEach { elseBlock ->
                            CanvasBlockItem(
                                block = elseBlock,
                                state = state,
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
fun DropZoneArea(
    blockId: String,
    isEmpty: Boolean,
    color: Color,
    state: BlockEditorState,
    isElse: Boolean,
    label: String?,
    content: @Composable () -> Unit
) {
    val isHovered = state.isDragging && state.dropTargetBlockId == blockId && state.isDroppingInElse == isElse

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isHovered) ScratchColors.DropZone else color.copy(alpha = 0.1f),
                RoundedCornerShape(4.dp)
            )
            .border(
                width = if (isHovered) 2.dp else 1.dp,
                color = if (isHovered) color else color.copy(alpha = 0.3f),
                shape = RoundedCornerShape(4.dp)
            )
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        state.dropTargetBlockId = blockId
                        state.isDroppingInElse = isElse
                    },
                    onDrag = { _, _ ->
                        state.dropTargetBlockId = blockId
                        state.isDroppingInElse = isElse
                    },
                    onDragEnd = {
                        // El drop se maneja en el bloque arrastrado
                    }
                )
            }
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (label != null) {
            Text(
                label,
                color = color,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }

        if (isEmpty) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(35.dp)
                    .background(
                        if (isHovered) Color.White.copy(alpha = 0.3f) else Color.Transparent,
                        RoundedCornerShape(4.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Arrastra aquí",
                    color = color.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp
                )
            }
        } else {
            content()
        }
    }
}

@Composable
fun BlockPreview(block: Block) {
    val color = getBlockColor(block)

    ScratchBlockShape(color = color.copy(alpha = 0.9f)) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = getBlockIcon(block),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                getBlockDisplayName(block),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun EditBlockDialog(
    block: Block,
    onDismiss: () -> Unit,
    onSave: (Block) -> Unit
) {
    // Estados locales para edición
    var editedBlock by remember { mutableStateOf(block) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.widthIn(max = 400.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Editar Bloque",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF575E75)
                )

                when (editedBlock) {
                    is Block.Print -> {
                        val current = editedBlock as Block.Print
                        OutlinedTextField(
                            value = current.text,
                            onValueChange = { editedBlock = current.withText(it) },
                            label = { Text("Texto", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.Variable -> {
                        val current = editedBlock as Block.Variable
                        OutlinedTextField(
                            value = current.name,
                            onValueChange = { editedBlock = current.withName(it) },
                            label = { Text("Variable", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = current.value,
                            onValueChange = { editedBlock = current.withValue(it) },
                            label = { Text("Valor", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.AddToVariable -> {
                        val current = editedBlock as Block.AddToVariable
                        OutlinedTextField(
                            value = current.name,
                            onValueChange = { editedBlock = current.withName(it) },
                            label = { Text("Variable", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = current.value,
                            onValueChange = { editedBlock = current.withValue(it) },
                            label = { Text("Sumar", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.SubtractFromVariable -> {
                        val current = editedBlock as Block.SubtractFromVariable
                        OutlinedTextField(
                            value = current.name,
                            onValueChange = { editedBlock = current.withName(it) },
                            label = { Text("Variable", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = current.value,
                            onValueChange = { editedBlock = current.withValue(it) },
                            label = { Text("Restar", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.If -> {
                        val current = editedBlock as Block.If
                        OutlinedTextField(
                            value = current.condition,
                            onValueChange = { editedBlock = current.withCondition(it) },
                            label = { Text("Condición", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.IfElse -> {
                        val current = editedBlock as Block.IfElse
                        OutlinedTextField(
                            value = current.condition,
                            onValueChange = { editedBlock = current.withCondition(it) },
                            label = { Text("Condición", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.ForRange -> {
                        val current = editedBlock as Block.ForRange
                        OutlinedTextField(
                            value = current.variable,
                            onValueChange = { editedBlock = current.withVariable(it) },
                            label = { Text("Variable", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = current.start,
                                onValueChange = { editedBlock = current.withStart(it) },
                                label = { Text("Inicio", style = MaterialTheme.typography.bodySmall) },
                                modifier = Modifier.weight(1f),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedTextField(
                                value = current.end,
                                onValueChange = { editedBlock = current.withEnd(it) },
                                label = { Text("Fin", style = MaterialTheme.typography.bodySmall) },
                                modifier = Modifier.weight(1f),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedTextField(
                                value = current.step,
                                onValueChange = { editedBlock = current.withStep(it) },
                                label = { Text("Paso", style = MaterialTheme.typography.bodySmall) },
                                modifier = Modifier.weight(1f),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    is Block.ForEach -> {
                        val current = editedBlock as Block.ForEach
                        OutlinedTextField(
                            value = current.variable,
                            onValueChange = { editedBlock = current.withVariable(it) },
                            label = { Text("Variable", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = current.iterable,
                            onValueChange = { editedBlock = current.withIterable(it) },
                            label = { Text("Lista", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.While -> {
                        val current = editedBlock as Block.While
                        OutlinedTextField(
                            value = current.condition,
                            onValueChange = { editedBlock = current.withCondition(it) },
                            label = { Text("Condición", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.Comment -> {
                        val current = editedBlock as Block.Comment
                        OutlinedTextField(
                            value = current.text,
                            onValueChange = { editedBlock = current.withText(it) },
                            label = { Text("Comentario", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.DefineFunction -> {
                        val current = editedBlock as Block.DefineFunction
                        OutlinedTextField(
                            value = current.name,
                            onValueChange = { editedBlock = current.withName(it) },
                            label = { Text("Nombre", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = current.parameters,
                            onValueChange = { editedBlock = current.withParameters(it) },
                            label = { Text("Parámetros", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.Return -> {
                        val current = editedBlock as Block.Return
                        OutlinedTextField(
                            value = current.value,
                            onValueChange = { editedBlock = current.withValue(it) },
                            label = { Text("Valor", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.CreateList -> {
                        val current = editedBlock as Block.CreateList
                        OutlinedTextField(
                            value = current.name,
                            onValueChange = { editedBlock = current.withName(it) },
                            label = { Text("Nombre", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = current.values,
                            onValueChange = { editedBlock = current.withValues(it) },
                            label = { Text("Valores", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    is Block.AppendToList -> {
                        val current = editedBlock as Block.AppendToList
                        OutlinedTextField(
                            value = current.listName,
                            onValueChange = { editedBlock = current.withListName(it) },
                            label = { Text("Lista", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = current.value,
                            onValueChange = { editedBlock = current.withValue(it) },
                            label = { Text("Valor", style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium
                        )
                    }
                    else -> {
                        Text(
                            "Sin opciones editables",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(editedBlock) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4C97FF)
                        )
                    ) {
                        Text("Guardar", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun PythonOutputPanel(state: BlockEditorState, modifier: Modifier = Modifier) {
    val pythonCode by remember {
        derivedStateOf { state.getPythonCode() }
    }

    Surface(
        modifier = modifier.fillMaxHeight(),
        color = Color(0xFF1E1E1E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Python",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "🐍",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF2D2D2D),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    if (pythonCode.isEmpty()) {
                        Text(
                            text = "# Código aquí\n# Arrastra bloques",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFF6A9955),
                                lineHeight = 16.sp
                            )
                        )
                    } else {
                        pythonCode.lines().forEach { line ->
                            val color = when {
                                line.trimStart().startsWith("#") -> Color(0xFF6A9955)
                                line.contains("def ") || line.contains("for ") ||
                                        line.contains("while ") || line.contains("if ") ||
                                        line.contains("else:") || line.contains("return ") ||
                                        line.contains("break") || line.contains("continue") ||
                                        line.contains("pass") -> Color(0xFFC586C0)
                                line.contains("print(") || line.contains("append(") -> Color(0xFFDCDCAA)
                                else -> Color(0xFF4EC9B0)
                            }

                            Text(
                                text = line,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = color,
                                    lineHeight = 16.sp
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
fun hasInnerBlocks(block: Block): Boolean = when (block) {
    is Block.If, is Block.IfElse, is Block.ForRange,
    is Block.ForEach, is Block.While, is Block.DefineFunction -> true
    else -> false
}

fun getInnerBlocks(block: Block, isElse: Boolean): List<Block> = when {
    isElse && block is Block.IfElse -> block.elseBlocks
    block is Block.If -> block.innerBlocks
    block is Block.IfElse -> block.thenBlocks
    block is Block.ForRange -> block.innerBlocks
    block is Block.ForEach -> block.innerBlocks
    block is Block.While -> block.innerBlocks
    block is Block.DefineFunction -> block.innerBlocks
    else -> emptyList()
}

fun getBlockColor(block: Block): Color = when (block) {
    is Block.Print -> ScratchColors.Looks
    is Block.Variable, is Block.AddToVariable,
    is Block.SubtractFromVariable, is Block.CreateList,
    is Block.AppendToList -> ScratchColors.Variables
    is Block.If, is Block.IfElse, is Block.ForRange,
    is Block.ForEach, is Block.While, is Block.Break,
    is Block.Continue -> ScratchColors.Control
    is Block.DefineFunction, is Block.Return -> ScratchColors.MyBlocks
    is Block.Comment -> Color(0xFF9E9E9E)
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
    is Block.Variable -> "variable"
    is Block.AddToVariable -> "sumar"
    is Block.SubtractFromVariable -> "restar"
    is Block.If -> "si"
    is Block.IfElse -> "si-sino"
    is Block.ForRange -> "repetir"
    is Block.ForEach -> "cada"
    is Block.While -> "mientras"
    is Block.Break -> "detener"
    is Block.Continue -> "continuar"
    is Block.DefineFunction -> "función"
    is Block.Return -> "retornar"
    is Block.CreateList -> "lista"
    is Block.AppendToList -> "añadir"
    is Block.Comment -> "nota"
}

fun getBlockDescription(block: Block): String = when (block) {
    is Block.Print -> "\"${block.text}\""
    is Block.Variable -> "${block.name}=${block.value}"
    is Block.AddToVariable -> "${block.name}+=${block.value}"
    is Block.SubtractFromVariable -> "${block.name}-=${block.value}"
    is Block.If -> block.condition
    is Block.IfElse -> block.condition
    is Block.ForRange -> "${block.variable}:${block.start}→${block.end}"
    is Block.ForEach -> "${block.variable} en ${block.iterable}"
    is Block.While -> block.condition
    is Block.Break -> "salir"
    is Block.Continue -> "siguiente"
    is Block.DefineFunction -> "${block.name}(${block.parameters})"
    is Block.Return -> block.value
    is Block.CreateList -> "${block.name}=[${block.values}]"
    is Block.AppendToList -> "${block.listName}+${block.value}"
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Scratch",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                            Text("→", color = Color.White, fontSize = 16.sp)
                            Text(
                                "Python",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF4C97FF)
                    ),
                    actions = {
                        Button(
                            onClick = {
                                state.clearAll()
                                state.draggedBlock = null
                                state.isDragging = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("🧹 Limpiar", color = Color.White, fontSize = 12.sp)
                        }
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
                // Panel Izquierdo (20%) - Paleta
                BlockPalette(
                    onBlockDrag = { block ->
                        state.draggedBlock = block
                        state.isDragging = true
                        state.dragOffset = Offset(100f, 100f)
                    },
                    modifier = Modifier.weight(0.2f)
                )

                // Panel Central (55%) - Canvas
                CanvasArea(
                    state = state,
                    modifier = Modifier.weight(0.55f)
                )

                // Panel Derecho (25%) - Python
                PythonOutputPanel(
                    state = state,
                    modifier = Modifier.weight(0.25f)
                )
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