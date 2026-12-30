/*
 * Wildfire's Female Gender Mod is a female gender mod created for Minecraft.
 * Copyright (C) 2023-present WildfireRomeo
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.wildfire.client.gui.screen;

import com.wildfire.common.WildfireGender;
import com.wildfire.common.WildfireLang;
import com.wildfire.common.config.uvs.BreastTypes;
import com.wildfire.common.config.uvs.UVDirection;
import com.wildfire.common.config.uvs.UVLayout;
import com.wildfire.common.config.uvs.UVQuad;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import org.jetbrains.annotations.UnknownNullability;
import org.joml.Vector2i;

import org.jspecify.annotations.Nullable;

public class WildfireBreastUVEditorScreen extends BaseWildfireScreen {

    private static final Identifier TEXTURE_ADD = WildfireGender.id("widgets/add");
    private static final Identifier TEXTURE_SUBTRACT = WildfireGender.id("widgets/subtract");

    private @Nullable UVLayout selectedUVs = null;
    private BreastTypes selectedBreastIndex = BreastTypes.LEFT;
    private @Nullable UVDirection selectedDirection = null;

    //Positions & Widths
    private @UnknownNullability Vector2i winElementPos, uvWindowPos;

    private static final int sidebarWidth = 180;
    private int textureDrawWidth;
    private static final int textureSourceWidth = 64;
    private int uvWindowScaleFactor;

    public WildfireBreastUVEditorScreen(Screen parent, UUID uuid) {
        super(WildfireLang.UV_EDITOR.translate(), parent, uuid);
    }

    @Override
    public void init() {
        super.init();
        // Keep the texture, its hit boxes and the preview in separate GUI-space columns.
        int available = Math.min(width - sidebarWidth - 54, height - 40);
        uvWindowScaleFactor = Math.max(1, available / textureSourceWidth);
        textureDrawWidth = textureSourceWidth * uvWindowScaleFactor;
        uvWindowPos = new Vector2i(5, (height - textureDrawWidth + 24) / 2);
        winElementPos = new Vector2i(this.width - sidebarWidth + 7, 32);

        int x = this.width - sidebarWidth;
        int y = 0;

        addButton(builder -> builder
                .message(WildfireLang.UV_EDITOR_RESET_ALL::translate)
                .position(x + 5, y + 5)
                .size(this.width - x - 10, 20)
                .onPress(ignoredArg -> {
                    var player = Objects.requireNonNull(getPlayer(), "getPlayer()");
                    if (player.uvs().reset()) {
                        player.save();
                    }
                }));

        addButton(builder -> builder
                .message(WildfireLang.UV_EDITOR_LB::translate)
                .position(winElementPos.x(), winElementPos.y() + 13)
                .size(sidebarWidth / 4 - 5, 15)
                .active(selectedBreastIndex != BreastTypes.LEFT)
                .onPress(ignoredArg -> selectBreastUVMap(BreastTypes.LEFT)));

        addButton(builder -> builder
                .message(WildfireLang.UV_EDITOR_RB::translate)
                .position(winElementPos.x() + sidebarWidth / 4 - 3, winElementPos.y() + 13)
                .size(sidebarWidth / 4 - 6, 15)
                .active(selectedBreastIndex != BreastTypes.RIGHT)
                .onPress(ignoredArg -> selectBreastUVMap(BreastTypes.RIGHT)));

        addButton(builder -> builder
                .message(WildfireLang.UV_EDITOR_LB_OVERLAY::translate)
                .position(winElementPos.x(), winElementPos.y() + 44)
                .size(sidebarWidth / 4 - 5, 15)
                .active(selectedBreastIndex != BreastTypes.LEFT_OVERLAY)
                .onPress(ignoredArg -> selectBreastUVMap(BreastTypes.LEFT_OVERLAY)));

        addButton(builder -> builder
                .message(WildfireLang.UV_EDITOR_RB_OVERLAY::translate)
                .position(winElementPos.x() + sidebarWidth / 4 - 3, winElementPos.y() + 44)
                .size(sidebarWidth / 4 - 6, 15)
                .active(selectedBreastIndex != BreastTypes.RIGHT_OVERLAY)
                .onPress(ignoredArg -> selectBreastUVMap(BreastTypes.RIGHT_OVERLAY)));

        //Position stuff
        if(selectedDirection != null) {
            int uvPositionWindowX = this.width - 130 + 5;

            int buttonArrayY = 52;

            for (int i = 0; i < 8; i++) {
                boolean isAdd = i % 2 == 1;
                int uvIndex = i / 2;
                int delta = isAdd ? 1 : -1;

                int xOffset = isAdd ? 106 : 92;
                int yOffset = (i / 2) * 14;

                addButton(builder -> builder
                        .renderer((button, ctx, mouseIgnoredX, mouseIgnoredY, ignoredArg) -> {
                            int increment = getPositionIncrement();
                            int color = (switch (increment) {

                                case 10 -> TextColor.fromRgb(0x55FFFF);

                                case 20 -> TextColor.fromRgb(0x5555FF);

                                default -> TextColor.fromRgb(0xFFFFFF);
                            }).getValue();
                            ctx.blitSprite(RenderPipelines.GUI_TEXTURED,
                                    isAdd ? TEXTURE_ADD : TEXTURE_SUBTRACT,
                                    button.getX() + button.getWidth() / 2 - 3,
                                    button.getY() + button.getHeight() / 2 - 3,
                                6,6,
                                    ARGB.opaque(color));
                        })
                        .message((isAdd ? WildfireLang.UV_EDITOR_ADD : WildfireLang.UV_EDITOR_REMOVE)::translate)
                        .position(uvPositionWindowX + xOffset, y + buttonArrayY + yOffset)
                        .size(12, 12)
                        .onPress(ignoredArg -> {
                            if(selectedDirection == null || selectedUVs == null) return;
                            final var player = Objects.requireNonNull(getPlayer(), "getPlayer()");

                            UVQuad quad = selectedUVs.getAllSides().get(selectedDirection);
                            assert quad != null; // TODO can this assumption ever be broken without the user meddling with the config?
                            int increment = getPositionIncrement();
                            int toAdd = delta * increment;

                            quad = switch (uvIndex) {
                                case 0 -> quad.addX1(toAdd).addX2(toAdd);
                                case 1 -> quad.addY1(toAdd).addY2(toAdd);
                                case 2 -> quad.addX2(toAdd);
                                default -> quad.addY2(toAdd);
                            };

                            selectedUVs.put(selectedDirection, quad);
                            player.save();
                        })
                );
            }
        }
    }

    private void selectBreastUVMap(BreastTypes breast) {
        selectedBreastIndex = breast;
        selectedDirection = null;
        rebuildWidgets();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        //super.renderBackground(ctx, mouseX, mouseY, delta);
        renderTransparentBackground(graphics);
        //ctx.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, (this.width - 190) / 2, (this.height - 107) / 2, 0, 0, 190, 107, 512, 512);
        int w = this.width - (this.width - sidebarWidth) - 10;

        graphics.fill(this.width - sidebarWidth, 0, this.width, this.height, ARGB.black(0xCC));
        graphics.fill(this.width - sidebarWidth + 5, 30, this.width - w / 2 - 5, 93, ARGB.black(0x66));
        graphics.fill(this.width - w / 2, 30, this.width - 5, 128, ARGB.black(0x66));

        graphics.fill(uvWindowPos.x() - 2, uvWindowPos.y() - 2, uvWindowPos.x() + textureDrawWidth + 2, uvWindowPos.y() + textureDrawWidth + 2, ARGB.black(0xCC));
        graphics.fill(uvWindowPos.x(), uvWindowPos.y(), uvWindowPos.x() + textureDrawWidth, uvWindowPos.y() + textureDrawWidth, CommonColors.WHITE);
    }


    @Override
    public void tick() {
        super.tick();
        var player = getPlayer();
        if(player == null) return;

        selectedUVs = switch (selectedBreastIndex) {
            case RIGHT -> player.uvs().skin().right().get();
            case LEFT_OVERLAY -> player.uvs().overlay().left().get();
            case RIGHT_OVERLAY -> player.uvs().overlay().right().get();
            default -> player.uvs().skin().left().get();
        };
    }

    // TODO this should be broken up into smaller methods
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if(minecraft.level == null || minecraft.player == null) return;
        var player = getPlayer();

        if(player != null && selectedUVs != null) {

            //noinspection SuspiciousNameCombination
            graphics.blit(RenderPipelines.GUI_TEXTURED, minecraft.player.getSkin().body().texturePath(),
                    uvWindowPos.x(), uvWindowPos.y(),
                    0, 0, textureDrawWidth, textureDrawWidth, textureDrawWidth, textureDrawWidth);

            //Other faces
            for(UVLayout eachBreast : player.uvs()) {
                if (eachBreast != selectedUVs) drawFaceBorders(graphics, eachBreast, true);
            }

            drawFaceBorders(graphics, selectedUVs, false);
            drawFaceLabels(graphics, selectedUVs);
            UVDirection hovered = faceAt(mouseX, mouseY);
            if (hovered != null) {
                UVQuad quad = selectedUVs.getAllSides().get(hovered);
                graphics.setTooltipForNextFrame(List.of(
                    WildfireLang.UV_SELECTED_DIRECTION.translateColored(net.minecraft.ChatFormatting.GOLD,
                        hovered.getDirectionText(selectedBreastIndex), hovered.getShortName()).getVisualOrderText(),
                    WildfireLang.UV_QUAD.translateColored(net.minecraft.ChatFormatting.AQUA,
                        quad.x1(), quad.y1(), quad.x2(), quad.y2()).getVisualOrderText()), mouseX, mouseY);
            }
        }

        drawScrollingString(graphics, WildfireLang.UV_EDITOR_BODY_LAYER.translate(), winElementPos.x(), winElementPos.y() + 2, TextAlignment.CENTER, CommonColors.WHITE,
            sidebarWidth / 2 - 9, 0, false);
        drawScrollingString(graphics, WildfireLang.UV_EDITOR_JACKET_LAYER.translate(), winElementPos.x(), winElementPos.y() + 32, TextAlignment.CENTER, CommonColors.WHITE,
            sidebarWidth / 2 - 9, 0, false);

        int positionBoxX = this.width - sidebarWidth / 4;

        //Coordinate selector
        if(selectedDirection == null) {
            drawCenteredTextWrapped(graphics, WildfireLang.UV_EDITOR_NO_FACE.translate(), positionBoxX, 60, 70, 0xFF888888);
        } else {

            drawScrollingString(graphics, selectedDirection.getDirectionText(selectedBreastIndex).withStyle(net.minecraft.ChatFormatting.GOLD), positionBoxX - 40, 37,
                TextAlignment.CENTER, CommonColors.WHITE, 80, 2, false);

            drawScrollingString(graphics, WildfireLang.UV_EDITOR_X_POS.translate(), positionBoxX - 35, 55, TextAlignment.LEFT, CommonColors.WHITE, 45, 0, false);
            drawScrollingString(graphics, WildfireLang.UV_EDITOR_Y_POS.translate(), positionBoxX - 35, 55 + 14, TextAlignment.LEFT, CommonColors.WHITE, 45, 0, false);
            drawScrollingString(graphics, WildfireLang.UV_EDITOR_WIDTH.translate(), positionBoxX - 35, 55 + 2 * 14, TextAlignment.LEFT, CommonColors.WHITE, 45, 0, false);
            drawScrollingString(graphics, WildfireLang.UV_EDITOR_HEIGHT.translate(), positionBoxX - 35, 55 + 3 * 14, TextAlignment.LEFT, CommonColors.WHITE, 45, 0, false);

            drawScaledScrollingString(graphics, WildfireLang.UV_EDITOR_INCREMENT.line(1).withStyle(net.minecraft.ChatFormatting.AQUA), positionBoxX - 40, 109,
                TextAlignment.LEFT, CommonColors.WHITE, 80, 2, false, 0.75F);
            drawScaledScrollingString(graphics, WildfireLang.UV_EDITOR_INCREMENT.line(2).withStyle(net.minecraft.ChatFormatting.BLUE), positionBoxX - 40, 119,
                TextAlignment.LEFT, CommonColors.WHITE, 80, 2, false, 0.75F);

        }

        int modelScale = 120;
        if(Minecraft.getInstance().getWindow().getScreenWidth() < 1920) {
            modelScale = 60;
        } else if(Minecraft.getInstance().getWindow().getScreenWidth() >= 2560) {
            modelScale = 200;
        }

        int previewLeft = uvWindowPos.x() + textureDrawWidth + 4;
        int previewWidth = width - sidebarWidth - previewLeft;
        int center = previewLeft + previewWidth / 2;
        modelScale = Math.min(modelScale, Math.min(height / 2 - 4, previewWidth * 4 / 5));
        var entity = minecraft.player;
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, center - modelScale, this.height / 2 - modelScale, center + modelScale,
            this.height / 2 + modelScale, modelScale, getEntityScale(entity, 0, false), mouseX, mouseY, entity);
        drawScrollingString(graphics, getTitle(), uvWindowPos.x(), uvWindowPos.y() - 16, TextAlignment.CENTER, CommonColors.WHITE, textureDrawWidth, 2, false);

        super.render(graphics, mouseX, mouseY, delta);
    }

    // Same edge coordinates as WildfireModelRenderer. A shared edge belongs to
    // the next pixel, and reversed UVs still select the same area.
    private record Box(int x, int y, int right, int bottom) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < right && my >= y && my < bottom;
        }
        boolean intersects(Box other) {
            return x < other.right && right > other.x && y < other.bottom && bottom > other.y;
        }
    }

    private @Nullable Box bounds(@Nullable UVQuad q) {
        if (q == null) return null;
        int x = uvWindowPos.x(), y = uvWindowPos.y(), scale = uvWindowScaleFactor;
        int left = Math.max(0, Math.min(q.x1(), q.x2()));
        int top = Math.max(0, Math.min(q.y1(), q.y2()));
        int right = Math.min(textureSourceWidth, Math.max(q.x1(), q.x2()));
        int bottom = Math.min(textureSourceWidth, Math.max(q.y1(), q.y2()));
        if (left >= right || top >= bottom) return null;
        return new Box(x + left * scale, y + top * scale, x + right * scale, y + bottom * scale);
    }

    private @Nullable UVDirection faceAt(double x, double y) {
        if (selectedUVs == null) return null;
        UVDirection hit = null;
        for (var entry : selectedUVs.getAllSides().entrySet()) {
            Box box = bounds(entry.getValue());
            // Last drawn face wins where the original skin mappings overlap.
            if (box != null && box.contains(x, y)) hit = entry.getKey();
        }
        return hit;
    }

    private void drawFaceBorders(GuiGraphics graphics, UVLayout layout, boolean faded) {
        for (var entry : layout.getAllSides().entrySet()) {
            Box b = bounds(entry.getValue());
            if (b == null) continue;
            UVDirection direction = entry.getKey();
            int color = !faded && selectedDirection == direction ? CommonColors.WHITE : direction.getFaceColor(faded);
            graphics.fill(b.x, b.y, b.right, b.y + 1, color);
            graphics.fill(b.x, b.bottom - 1, b.right, b.bottom, color);
            graphics.fill(b.x, b.y, b.x + 1, b.bottom, color);
            graphics.fill(b.right - 1, b.y, b.right, b.bottom, color);
        }
    }

    private void drawFaceLabels(GuiGraphics graphics, UVLayout layout) {
        List<Box> occupied = new ArrayList<>();
        for (var entry : layout.getAllSides().entrySet()) {
            Box b = bounds(entry.getValue());
            if (b == null) continue;
            Component name = entry.getKey().getShortName();
            int w = font.width(name), h = font.lineHeight;
            // Very small regions still have the full name in their tooltip.
            if (w + 2 > b.right - b.x || h + 2 > b.bottom - b.y) continue;
            int x = b.x + (b.right - b.x - w) / 2;
            int y = b.y + (b.bottom - b.y - h) / 2;
            Box label = new Box(x - 1, y - 1, x + w + 1, y + h + 1);
            if (occupied.stream().anyMatch(label::intersects)) continue;
            // A shared strip of skin can put another face's edge through this glyph.
            boolean crossesBorder = false;
            for (var other : layout.getAllSides().entrySet()) {
                if (other.getKey() == entry.getKey()) continue;
                Box edge = bounds(other.getValue());
                if (edge != null && label.intersects(edge)
                        && (label.x <= edge.x || label.right >= edge.right
                        || label.y <= edge.y || label.bottom >= edge.bottom)) {
                    crossesBorder = true;
                    break;
                }
            }
            if (crossesBorder) continue;
            occupied.add(label);
            graphics.fill(label.x, label.y, label.right, label.bottom, 0x99000000);
            graphics.drawString(font, name, x, y, CommonColors.WHITE, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        UVDirection hit = faceAt(click.x(), click.y());
        if (hit == null || (click.button() != 0 && click.button() != 1)) {
            return super.mouseClicked(click, doubled);
        }
        UVDirection next = click.button() == 0 ? hit : null;
        if (selectedDirection != next) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            selectedDirection = next;
            rebuildWidgets();
        }
        return true;
    }

    private int getPositionIncrement() {
        // this should only ever be null before #init() is called, and never afterward
        Objects.requireNonNull(minecraft);
        if (minecraft.hasShiftDown() && minecraft.hasControlDown()) return 20;
        if (minecraft.hasShiftDown()) return 10;
        return 1;
    }

}
