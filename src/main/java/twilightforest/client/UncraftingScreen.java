package twilightforest.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import twilightforest.TwilightForestMod;
import twilightforest.config.TFConfig;
import twilightforest.tags.TFItemTags;
import twilightforest.inventory.UncraftingMenu;
import twilightforest.network.UncraftingGuiPacket;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UncraftingScreen extends AbstractRecipeBookScreen<UncraftingMenu> {
	private static final Identifier TEXTURE = TwilightForestMod.getGuiTexture("guigoblintinkering.png");

	private final CraftingRecipeBookComponent recipeBook;

	public UncraftingScreen(UncraftingMenu container, Inventory player, Component name) {
		this(container, new CraftingRecipeBookComponent(container), player, name);
	}

	private UncraftingScreen(UncraftingMenu container, CraftingRecipeBookComponent recipeBook, Inventory player, Component name) {
		super(container, recipeBook, player, name);
		this.recipeBook = recipeBook;
	}

	@Override
	protected void init() {
		super.init();

		this.addRenderableWidget(new CycleButton(this.leftPos + 40, this.topPos + 22, true, _ ->
			ClientPacketDistributor.sendToServer(new UncraftingGuiPacket(0)),
			Component.translatable("container.twilightforest.uncrafting_table.cycle_next_uncraft")));
		this.addRenderableWidget(new CycleButton(this.leftPos + 40, this.topPos + 55, false, _ ->
			ClientPacketDistributor.sendToServer(new UncraftingGuiPacket(1)),
			Component.translatable("container.twilightforest.uncrafting_table.cycle_back_uncraft")));

		if (!TFConfig.disableIngredientSwitching) {
			this.addRenderableWidget(new CycleButtonMini(this.leftPos + 27, this.topPos + 56, true, _ ->
				ClientPacketDistributor.sendToServer(new UncraftingGuiPacket(2)),
				Component.translatable("container.twilightforest.uncrafting_table.cycle_next_ingredient")));
			this.addRenderableWidget(new CycleButtonMini(this.leftPos + 27, this.topPos + 63, false, _ ->
				ClientPacketDistributor.sendToServer(new UncraftingGuiPacket(3)),
				Component.translatable("container.twilightforest.uncrafting_table.cycle_back_ingredient")));
		}

		this.addRenderableWidget(new CycleButton(this.leftPos + 121, this.topPos + 22, true, _ ->
			ClientPacketDistributor.sendToServer(new UncraftingGuiPacket(4)),
			Component.translatable("container.twilightforest.uncrafting_table.cycle_next_recipe")));
		this.addRenderableWidget(new CycleButton(this.leftPos + 121, this.topPos + 55, false, _ ->
			ClientPacketDistributor.sendToServer(new UncraftingGuiPacket(5)),
			Component.translatable("container.twilightforest.uncrafting_table.cycle_back_recipe")));
	}

	@Override
	public boolean mouseScrolled(double x, double y, double vertScroll, double horizScroll) {
		boolean scrolled = super.mouseScrolled(x, y, vertScroll, horizScroll);

		//ingredient buttons
		if (!TFConfig.disableIngredientSwitching) {
			if (x > this.leftPos + 27 && x < this.leftPos + 33 && y > this.topPos + 56 && y < this.topPos + 69) {
				ClientPacketDistributor.sendToServer(new UncraftingGuiPacket(vertScroll > 0 ? 2 : 3));
			}
		}

		//uncrafting recipe buttons
		if (x > this.leftPos + 40 && x < this.leftPos + 54 && y > this.topPos + 22 && y < this.topPos + 64) {
			ClientPacketDistributor.sendToServer(new UncraftingGuiPacket(vertScroll > 0 ? 0 : 1));
		}

		//recrafting recipe buttons
		if (x > this.leftPos + 121 && x < this.leftPos + 135 && y > this.topPos + 22 && y < this.topPos + 64) {
			ClientPacketDistributor.sendToServer(new UncraftingGuiPacket(vertScroll > 0 ? 4 : 5));
		}

		return scrolled;
	}

	@Override
	protected ScreenPosition getRecipeBookButtonPosition() {
		return new ScreenPosition(this.leftPos + 145, this.topPos + 7);
	}

	@Override
	protected void onRecipeBookButtonClick() {
		super.onRecipeBookButtonClick();
		this.repositionElements();
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics) {
		graphics.text(this.font, this.title, 6, 6, 0xFF404040, false);
		if (TFConfig.disableUncraftingOnly) {
			graphics.text(this.font, Component.translatable("container.twilightforest.uncrafting_table.uncrafting_disabled").withStyle(ChatFormatting.DARK_RED), 6, this.imageHeight - 96 + 2, 0xFF404040, false);
		} else {
			graphics.text(this.font, I18n.get("container.inventory"), 7, this.imageHeight - 96 + 2, 0xFF404040, false);
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		int frameX = this.leftPos;
		int frameY = (this.height - this.imageHeight) / 2;
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, frameX, frameY, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

		UncraftingMenu tfContainer = this.menu;

		// show uncrafting ingredients as background
		graphics.pose().pushMatrix();
		graphics.pose().translate(this.leftPos, this.topPos);

		for (int i = 0; i < 9; i++) {
			Slot uncrafting = tfContainer.getSlot(2 + i);
			Slot assembly = tfContainer.getSlot(11 + i);

			if (uncrafting.hasItem()) {
				this.drawSlotAsBackground(graphics, uncrafting, assembly);
			}
		}
		graphics.pose().popMatrix();

		int costVal = tfContainer.getUncraftingCost();
		if (costVal > 0) {
			int color;
			String cost = "" + costVal;
			if (this.minecraft.player.experienceLevel < costVal && !this.minecraft.player.getAbilities().instabuild) {
				color = 0xFFA00000;
			} else {
				color = 0xFF80FF20;
			}
			graphics.text(this.font, cost, frameX + 48 - this.font.width(cost), frameY + 38, color);
		}

		costVal = tfContainer.getRecraftingCost();
		if (costVal > 0) {
			int color;
			String cost = "" + costVal;
			if (this.minecraft.player.experienceLevel < costVal && !this.minecraft.player.getAbilities().instabuild) {
				color = 0xFFA00000;
			} else {
				color = 0xFF80FF20;
			}
			graphics.text(this.font, cost, frameX + 130 - this.font.width(cost), frameY + 38, color);
		}
	}

	private void drawSlotAsBackground(GuiGraphicsExtractor graphics, Slot backgroundSlot, Slot appearSlot) {

		int screenX = appearSlot.x;
		int screenY = appearSlot.y;
		ItemStack itemStackToRender = backgroundSlot.getItem();

		graphics.fakeItem(itemStackToRender, screenX, screenY);

		boolean itemBroken = UncraftingMenu.isMarked(itemStackToRender);

		// draw 50% gray rectangle over the item
//		RenderSystem.disableDepthTest();
		graphics.pose().pushMatrix();
//		graphics.pose().translate(0.0D, 0.0D, 200.0D);
		graphics.fill(appearSlot.x, appearSlot.y, appearSlot.x + 16, appearSlot.y + 16, itemBroken ? 0x80FF8b8b : 0x9f8b8b8b);
		graphics.pose().popMatrix();
//		RenderSystem.enableDepthTest();
	}

	@Override
	protected void updateSlotWidgets() {
		SlotWidget.TooltipProvider tooltips = new SlotWidget.TooltipProvider.WithDefaultFilledSlot(minecraft) {
			@Override
			public Tooltip forFilledSlot(Slot slot, ItemStack contents) {
				//check if we're hovering over a banned uncraftable item
				if (slot.index == 0 && contents.is(TFItemTags.BANNED_UNCRAFTABLES)) {
					return Tooltip.create(Component.translatable("container.twilightforest.uncrafting_table.disabled_item").withStyle(ChatFormatting.RED));
				}
				return super.forFilledSlot(slot, contents);
			}

			@Override
			@Nullable
			public Tooltip forEmptySlot(Slot slot) {
				if (slot.index >= 11 && slot.index < 20 && menu.getCarried().isEmpty()) {
					ItemStack uncrafted = menu.getSlot(slot.index - 9).getItem();
					if (!uncrafted.isEmpty()) {
						return Tooltip.create(uncrafted.getStyledHoverName(), Optional.empty(), uncrafted.get(DataComponents.TOOLTIP_STYLE));
					}
				}
				return recipeBook.getGhostSlotTooltip(slot);
			}
		};

		List<SlotWidget> widgets = new ArrayList<>();
		for (Slot slot : menu.slots) {
			widgets.add(new SlotWidget(slot, minecraft, imageWidth, leftPos, topPos, tooltips));
		}
		setSlotWidgets(widgets);
	}

	private static class CycleButton extends Button {
		private final boolean up;

		CycleButton(int x, int y, boolean up, OnPress onClick, MutableComponent tooltip) {
			super(x, y, 14, 9, Component.empty(), onClick, _ -> Component.empty());
			this.up = up;
			this.setTooltip(Tooltip.create(tooltip));
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor guiGraphicsExtractor) {
			int mouseX = guiGraphicsExtractor.mouseX();
			int mouseY = guiGraphicsExtractor.mouseY();
			if (this.visible) {
				this.isHovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;

				int textureX = 176;
				int textureY = 0;

				if (this.isHovered)
					textureX += this.width;

				// what's up
				if (!this.up)
					textureY += this.height;

				guiGraphicsExtractor.blit(GuiPipeline.TEXTURED, TEXTURE, this.getX(), this.getY(), textureX, textureY, this.width, this.height, 256, 256);
			}
		}
	}

	private static class CycleButtonMini extends Button {
		private final boolean up;

		CycleButtonMini(int x, int y, boolean up, OnPress onClick, MutableComponent tooltip) {
			super(x, y, 8, 6, Component.empty(), onClick, _ -> Component.empty());
			this.up = up;
			this.setTooltip(Tooltip.create(tooltip));
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor guiGraphicsExtractor) {
			int mouseX = guiGraphicsExtractor.mouseX();
			int mouseY = guiGraphicsExtractor.mouseY();
			if (this.visible) {
				this.isHovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;

				int textureX = 176;
				int textureY = 41;

				if (this.isHovered)
					textureX += this.width;

				// what's up
				if (!this.up)
					textureY += this.height;

				guiGraphicsExtractor.blit(GuiPipeline.TEXTURED, TEXTURE, this.getX(), this.getY(), textureX, textureY, this.width, this.height, 256, 256);
			}
		}
	}
}
