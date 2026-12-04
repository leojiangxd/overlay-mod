package triangled.overlaymod.client.hud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.polyfrost.compose.composables.NodeCanvas
import org.polyfrost.compose.composables.PolyModifier
import org.polyfrost.compose.composables.absoluteAt
import org.polyfrost.compose.composables.size
import org.polyfrost.compose.minecraft.mc.NodeMcItemIcon
import org.polyfrost.compose.render.FilterQuality
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.compose.render.RenderContext
import org.polyfrost.oneconfig.api.config.v1.annotations.Number
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.hud.v1.HudManager
import triangled.overlaymod.client.feature.DurabilityOverlay
import triangled.overlaymod.client.utils.Bounds
import triangled.overlaymod.client.utils.SpriteCache

class ArmorHud : OverlayHud("overlaymod_armor.yml", "Armor", Category.PLAYER) {
    // --------------- CONFIGS ---------------
    @JvmField
    @Switch(title = "Show Empty Slots", description = "Keep a slot for armor pieces you aren't wearing")
    var showEmptyArmor = false

    @JvmField
    @Switch(title = "Reverse Order", description = "List boots first instead")
    var reverseArmorOrder = false

    @JvmField
    @Switch(title = "Vertical", description = "Stack the armor top to bottom instead of left to right")
    var vertical = false

    @JvmField
    @Switch(title = "Render Armor Background", description = "Draw the background texture behind the armor")
    var renderBackground = true

    @JvmField
    @Switch(title = "Move Away From Offhand", description = "Move the HUD sideways while the offhand slot would overlap it")
    var avoidOffhand = true

    @JvmField
    @Number(title = "Offhand X Offset", description = "Extra space beside the offhand slot when the HUD is moved", min = -64f, max = 64f)
    var offhandXOffset = 7f
    // ---------------------------------------

    @Transient
    private var displayedArmor = mutableStateOf(emptyList<ItemStack>())

    private fun equipment(): List<ItemStack> {
        var armor = wornArmor()
        if (armor.all { it.isEmpty } && isEditing) {
            armor = PREVIEW_ARMOR.map { ItemStack(it) }
        }
        return if (reverseArmorOrder) armor.reversed() else armor
    }

    private fun wornArmor(): List<ItemStack> {
        val player = Minecraft.getInstance().cameraEntity as? Player ?: return emptyList()
        return ARMOR_SLOTS.map { player.getItemBySlot(it) }.filter { showEmptyArmor || !it.isEmpty }
    }

    override fun refresh() {
        val currentArmor = equipment()
        val shown = displayedArmor.value
        if (currentArmor.size != shown.size || !currentArmor.indices.all { ItemStack.matches(currentArmor[it], shown[it]) }) {
            displayedArmor.value = currentArmor.map { it.copy() }
        }
        val hudLength = maxOf(1, currentArmor.size) * SLOT_SIZE + 2f
        setSize(if (vertical) HOTBAR_HEIGHT else hudLength, if (vertical) hudLength else HOTBAR_HEIGHT)
        setPush(if (avoidOffhand && !isEditing) offhandPush() else 0f, 0f)
    }

    private fun offhandPush(): Float {
        val player = player
        if (player == null || player.offhandItem.isEmpty) return 0f
        // The offhand slot sits on the side opposite the main arm.
        val slotOnLeft = player.mainArm == HumanoidArm.RIGHT
        val hotbarLeft = HudManager.guiScreenWidth / 2f - HOTBAR_WIDTH / 2f
        val slotX = if (slotOnLeft) hotbarLeft - OFFHAND_WIDTH else hotbarLeft + HOTBAR_WIDTH
        val slot = Bounds.ofSize(slotX, HudManager.guiScreenHeight - OFFHAND_HEIGHT, OFFHAND_WIDTH, OFFHAND_HEIGHT)
        val hud = Bounds.of(this)
        if (!hud.overlaps(slot)) return 0f
        val push = if (slotOnLeft) -(hud.right - slot.left + offhandXOffset) else slot.right + offhandXOffset - hud.left
        return push / maxOf(0.01f, effectiveScale)
    }

    override fun hasContent(): Boolean {
        val player = player
        return player != null && !player.isSpectator && displayedArmor.value.isNotEmpty()
    }

    override fun defaultPosition() =
        Pair(HudManager.guiScreenWidth - scaledWidth, HudManager.guiScreenHeight - scaledHeight)

    private fun slotX(index: Int) = if (vertical) SLOT_PADDING else SLOT_PADDING + index * SLOT_SIZE

    private fun slotY(index: Int) = if (vertical) SLOT_PADDING + index * SLOT_SIZE else SLOT_PADDING

    @Composable
    override fun content(layout: Layout) {
        val armor = displayedArmor.value
        if (renderBackground) {
            NodeCanvas(layout.fullArea, true) { x, y, _, _ ->
                drawBackground(this, x + layout.originX, y + layout.originY, armor.size)
            }
        }
        armor.forEachIndexed { i, stack ->
            // false/null: plain icon with no extra text overlay
            NodeMcItemIcon(stack, ITEM_SIZE,
                PolyModifier.size(ITEM_SIZE, ITEM_SIZE).absoluteAt(layout.originX + slotX(i), layout.originY + slotY(i)),
                false, null)
        }
        NodeCanvas(layout.fullArea, true) { x, y, _, _ ->
            drawDecorations(this, x + layout.originX, y + layout.originY, armor)
        }
    }

    private fun drawDecorations(renderContext: RenderContext, x: Float, y: Float, armor: List<ItemStack>) {
        val font = mcFont
        armor.forEachIndexed { i, stack ->
            if (stack.isEmpty) return@forEachIndexed
            val itemX = x + slotX(i)
            val itemY = y + slotY(i)
            DurabilityOverlay.render(renderContext, font, stack, itemX, itemY)
            if (stack.count > 1) {
                val countText = stack.count.toString()
                renderContext.mcText(countText, itemX + 17 - font.width(countText), itemY + 9, 0xFFFFFFFF.toInt(), true, 1f)
            }
        }
    }

    // Draws the hotbar texture behind the slots by joining its left and right ends,
    // rotated when the HUD is vertical.
    private fun drawBackground(renderContext: RenderContext, x: Float, y: Float, slotCount: Int) {
        val sprite = (if (vertical) SpriteCache.guiSpriteRotated(HOTBAR_SPRITE) else SpriteCache.guiSprite(HOTBAR_SPRITE))
            ?: return
        val halfLength = (slotCount * SLOT_SIZE / 2 + 1).toFloat()
        val textureFraction = halfLength / HOTBAR_WIDTH
        if (vertical) {
            renderContext.image(sprite, x, y, HOTBAR_HEIGHT, halfLength, 0f, 0f, 1f, textureFraction, NO_TINT, FilterQuality.None)
            renderContext.image(sprite, x, y + halfLength, HOTBAR_HEIGHT, halfLength, 0f, 1 - textureFraction, 1f, 1f, NO_TINT, FilterQuality.None)
        } else {
            renderContext.image(sprite, x, y, halfLength, HOTBAR_HEIGHT, 0f, 0f, textureFraction, 1f, NO_TINT, FilterQuality.None)
            renderContext.image(sprite, x + halfLength, y, halfLength, HOTBAR_HEIGHT, 1 - textureFraction, 0f, 1f, 1f, NO_TINT, FilterQuality.None)
        }
    }

    private companion object {
        const val HOTBAR_SPRITE = "hud/hotbar"
        const val ITEM_SIZE = 16f
        val NO_TINT = PolyColor(0xFFFFFFFF.toInt(), false, 1f)
        const val HOTBAR_WIDTH = 182f
        const val HOTBAR_HEIGHT = 22f
        const val OFFHAND_WIDTH = 29f
        const val OFFHAND_HEIGHT = 23f
        const val SLOT_SIZE = 20
        const val SLOT_PADDING = 3
        val ARMOR_SLOTS = listOf(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)
        val PREVIEW_ARMOR = listOf(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS)
    }
}
