package com.cellular.cellular.essentials;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import javax.annotation.Nullable;

import org.joml.Vector2i;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.AllMenus;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.AttributeGetter;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.attributes.BehaviourAttribute;
import com.cellular.cellular.disease.attributes.NumericAttribute;
import com.cellular.cellular.events.BehaviourAttributeEvent;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.SyringeItem;
import com.cellular.cellular.helpers.ValueTab;
import com.cellular.cellular.helpers.RenderUtils.RenderableComponent;
import com.cellular.cellular.helpers.buttons.IconButton;
import com.cellular.cellular.helpers.slots.GhostSlot;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class AnalyzerGUI {
    private static final UnaryOperator<Style> ADVANCED_COLOR_OP = s -> s.withColor(0x00FFFF);
    private static final UnaryOperator<Style> BASIC_COLOR_OP = s -> s.withColor(0x3F3F3F);

    public static final ResourceLocation ANALYZER_ICONS = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/utils/button_icons.png");

    public static class AttributeDisplayInfo {
        private final MutableComponent nameText;
        private final Component valueText;

        public AttributeDisplayInfo(Component nameText, Component valueText) {
            this.nameText = nameText.copy();
            this.valueText = valueText;
        }

        @Nullable
        public Component getFormattedText(UnaryOperator<Style> baseStyle) {
            if (nameText == null || valueText == null) return null;
            return Component.literal("").withStyle(baseStyle).append(
                    nameText.withStyle(ChatFormatting.BOLD)
            ).append(
                    Component.literal(": ")
            ).append(
                    valueText
            );
        }

        public Component getFormattedText() {
            return getFormattedText(s -> s.withColor(ChatFormatting.RESET));
        }
    }

    public static final BiFunction<BehaviourAttribute<?>, Component, AttributeDisplayInfo> NUMERIC_ATTRIBUTE_DISPLAY_CODE = (a, c) -> {
        NumericAttribute<?> attribute = (NumericAttribute<?>) a;
        return new AttributeDisplayInfo(c, Component.literal(attribute.toString()));
    };

    private static final Map<String, BiFunction<BehaviourAttribute<?>, AttributeGetter, AttributeDisplayInfo>> displayableAttributes = new HashMap<>();

    public static void registerDisplayableAttribute(String attributeName, BiFunction<BehaviourAttribute<?>, AttributeGetter, AttributeDisplayInfo> displayingCode) {
        if (attributeName == null || displayingCode == null)
            throw new NullPointerException("one or all arguments are null, no null arguments allowed");
        if (displayableAttributes.containsKey(attributeName))
            throw new IllegalStateException("cannot add '" + attributeName + "' as it already has a registered entry");

        displayableAttributes.put(attributeName, displayingCode);
    }

    public static enum Tab {
        NONE,
        HOME,
        SYMPTOMS,
        EFFECTS,
        ATTRIBUTES
    }

    public static class AnalyzerTabText extends ValueTab<Component> {

        public AnalyzerTabText(int lineCount, List<List<Component>> pages) {
            super(lineCount, pages);
        }

        public AnalyzerTabText(int lineCount) {
            super(lineCount);
        }

        public void addText(String text) {
            addText(Component.literal(text));
        }
    }

    public static class BasicAnalyzerMenu extends AbstractContainerMenu {

        public static class CompressedDisease {
            public static final BiFunction<Integer, Integer, Integer> MERGE_REMAP_TASK = (a, b) -> a > b ? a : b;

            private final List<DiseaseType> diseaseTypes = new ArrayList<>();
            private final Map<Symptom, Integer> symptoms = new HashMap<>();
            private final Map<DiseaseEffect, Integer> effects = new HashMap<>();
            private final Map<String, BehaviourAttribute<?>> attributes = new HashMap<>();

            private long minTicks = 0L;
            private long maxTicks = 0L;

            private boolean incubated = true;

            public CompressedDisease(ListTag diseases) {
                this(diseases.stream().map(
                        tag -> {
                            if (!(tag instanceof CompoundTag diseaseTag)) return null;
                            return Disease.fromTag(diseaseTag);
                        }
                    ).filter(i -> i != null).toList()
                );
            }

            public CompressedDisease(Collection<Disease> diseases) {
                List.copyOf(diseases).forEach(disease -> {
                    if (disease == null) return;

                    if (incubated && !disease.isIncubated()) incubated = false;

                    long age = disease.getAge();
                    if (minTicks == 0 && maxTicks == 0) {
                        minTicks = age;
                        maxTicks = age;
                    } else if (age < minTicks) minTicks = age;
                    else if (age > maxTicks) maxTicks = age;

                    diseaseTypes.add(disease.getType());

                    DiseaseBehaviour behaviour = disease.getBehaviour();
                    Map<Symptom, Integer> symptoms = behaviour.getSymptoms();
                    for (Symptom symptom : symptoms.keySet())
                        this.symptoms.merge(symptom, symptoms.get(symptom), MERGE_REMAP_TASK);

                    Map<DiseaseEffect, Integer> effects = behaviour.getEffects();
                    for (DiseaseEffect effect : effects.keySet())
                        this.effects.merge(effect, effects.get(effect), MERGE_REMAP_TASK);

                    Map<String, BehaviourAttribute<?>> attributes = behaviour.getAttributes();
                    for (String attributeName : attributes.keySet())
                        this.attributes.merge(attributeName, attributes.get(attributeName), (a, b) -> {
                            try {
                                if (a instanceof NumericAttribute numAttribute) {
                                    int compareResult = numAttribute.compareTo(b.get());
                                    if ((compareResult > 0 && numAttribute.isArrangedInAscendingOrder()) || (compareResult < 0 && !numAttribute.isArrangedInAscendingOrder())) {
                                        return b.copy();
                                    }
                                } else return a.copy();
                            } catch (Exception e) {
                                Cellular.LOGGER.error("hit an error whilst compressing a disease", e);
                            }
                            return a.copy(); //if something goes wrong or the compareTo is false this line will trigger
                        });
                });
            }

            public Map<Symptom, Integer> getSymptoms() {
                return Map.copyOf(symptoms);
            }

            public Map<DiseaseEffect, Integer> getEffects() {
                return Map.copyOf(effects);
            }

            public Map<String, BehaviourAttribute<?>> getAttributes() {
                Map<String, BehaviourAttribute<?>> output = new HashMap<>();
                for (String name : attributes.keySet()) {
                    output.put(name, attributes.get(name).copy());
                }
                return output;
            }

            public List<DiseaseType> getDiseaseTypes() {
                return List.copyOf(diseaseTypes);
            }

            public MutableComponent getAgeTimingString() {
                return Helpers.getTicksFormatted(minTicks).append(" - ").append(Helpers.getTicksFormatted(maxTicks));
            }

            public boolean isFullyIncubated() {
                return incubated;
            }
        }

        private ItemStackHandler inventory = new ItemStackHandler(1);

        //CLIENT SIDE CONSTRUCTOR
        public BasicAnalyzerMenu(int id, Inventory inv) {
            super(AllMenus.BASIC_ANALYZER_MENU.get(), id);

            addSlot(new GhostSlot(inventory, 0, 202, 99));

            Helpers.createPlayerInv(inv, this::addSlot, 23, 41);
        }

        //SERVER SIDE CONSTRUCTOR
        public BasicAnalyzerMenu(int id, Inventory inv, FriendlyByteBuf buf) {
            this(id, inv);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            if(index < 1) {
                ItemStack original = inventory.getStackInSlot(0).copy();
                inventory.setStackInSlot(0, ItemStack.EMPTY);
                return original;
            }

            Slot slot = this.slots.get(index);
            if(!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem().copy(); //the item the player shift-clicked
            
            if((stack.is(AllItems.BLOOD_SAMPLE.get()) || stack.is(AllItems.BACTERIA_PETRI_DISH.get())) && !ItemStack.isSameItemSameTags(inventory.getStackInSlot(0),stack)){
                inventory.setStackInSlot(0, stack.copy());//don't need to set the count to 1 (blood samples don't stack)
            }
            return ItemStack.EMPTY;
        }

        public IItemHandler getInventory() {
            return inventory;
        }

        public ItemStack getSample() {
            ItemStack stack = inventory.getStackInSlot(0);
            if (!stack.is(AllItems.BLOOD_SAMPLE.get()) && !stack.is(AllItems.BACTERIA_PETRI_DISH.get())) return ItemStack.EMPTY;
            return stack;
        }

        public boolean hasSample() {
            return !getSample().isEmpty();
        }

        @Nullable
        public CompressedDisease getDiseaseFromSampleOrNull() {
            ItemStack sample = getSample();
            if (sample.isEmpty()) return null;

            ListTag diseases = SyringeItem.getDiseaseListTagOrNull(sample);
            if (diseases == null) return null;
            if (diseases.isEmpty()) return null;

            return new CompressedDisease(diseases);
        }

        public AnalyzerTabText getEmptyTabText() {
            AnalyzerTabText text = new AnalyzerTabText(9);
            text.addText(Component.translatable("screen.cellular.analyzer.data_not_found").withStyle(BASIC_COLOR_OP));
            return text;
        }

        public AnalyzerTabText getHomeTabText() {
            CompressedDisease disease = getDiseaseFromSampleOrNull();
            if (disease == null) return getEmptyTabText();

            AnalyzerTabText text = new AnalyzerTabText(9);

            text.addText(Component.translatable("screen.cellular.basic_analyzer.home.type").withStyle(BASIC_COLOR_OP));
            for (Component line : getDiseaseTypes(disease, 30)) {
                text.addText(line);
            }

            text.addSpace();

            text.addText(Component.literal("screen.cellular.analyzer.home.age").withStyle(BASIC_COLOR_OP));
            text.addText(disease.getAgeTimingString().withStyle(BASIC_COLOR_OP));

            text.addSpace();

            text.addText(Component.translatable("screen.cellular.basic_analyzer.home.incubated").withStyle(BASIC_COLOR_OP));
            text.addText(disease.isFullyIncubated() ? Component.translatable("screen.cellular.analyzer.true").withStyle(ChatFormatting.GREEN) : Component.translatable("screen.cellular.analyzer.false").withStyle(ChatFormatting.RED));

            return text;
        }

        public AnalyzerTabText getSymptomsTabText() {
            CompressedDisease disease = getDiseaseFromSampleOrNull();
            if (disease == null) return getEmptyTabText();

            AnalyzerTabText text = new AnalyzerTabText(9);

            text.addText(Component.translatable("screen.cellular.analyzer.symptoms").withStyle(BASIC_COLOR_OP));

            Map<Symptom, Integer> symptoms = disease.getSymptoms();
            for (Symptom symptom : symptoms.keySet()) {
                text.addText(
                    Component.literal("").withStyle(BASIC_COLOR_OP).append(
                            symptom.getName().copy().withStyle(ChatFormatting.BOLD)
                    ).append(
                            ": "
                    ).append(
                            symptoms.get(symptom).toString()
                    )
                );
            }

            return text;
        }

        public AnalyzerTabText getEffectsTabText() {
            CompressedDisease disease = getDiseaseFromSampleOrNull();
            if (disease == null) return getEmptyTabText();

            AnalyzerTabText text = new AnalyzerTabText(9);

            text.addText(Component.translatable("screen.cellular.analyzer.effects").withStyle(BASIC_COLOR_OP));

            Map<DiseaseEffect, Integer> effects = disease.getEffects();
            for (DiseaseEffect effect : effects.keySet()) {
                text.addText(
                    Component.literal("").withStyle(BASIC_COLOR_OP).append(
                            effect.getName().copy().withStyle(ChatFormatting.BOLD)
                    ).append(
                            ": "
                    ).append(
                            effects.get(effect).toString()
                    )
                );
            }

            return text;
        }

        public AnalyzerTabText getAttributesTabText() {
            CompressedDisease disease = getDiseaseFromSampleOrNull();
            if (disease == null) return getEmptyTabText();

            AnalyzerTabText text = new AnalyzerTabText(9);

            text.addText(Component.translatable("screen.cellular.analyzer.attributes").withStyle(BASIC_COLOR_OP));

            AttributeGetter getter = new AttributeGetter(disease.getAttributes());

            for (String attributeName : List.copyOf(displayableAttributes.keySet())) {
                if (!BehaviourAttributeEvent.isAttributeRegistered(attributeName)) {
                    Cellular.LOGGER.warn("could not find attribute '{}' in attribute preset when trying to display (might not be registered)", attributeName);
                    displayableAttributes.remove(attributeName); //remove for next iteration (more efficient after 1st iteration)
                    continue;
                }
                AttributeDisplayInfo info = displayableAttributes.get(attributeName)
                        .apply(getter.getAttribute(attributeName), getter);

                text.addText(info.getFormattedText(BASIC_COLOR_OP));
            }

            return text;
        }

        private static List<Component> getDiseaseTypes(CompressedDisease disease, int charsPerRow) {
            List<Component> rows = new ArrayList<>();

            MutableComponent base = Component.literal("").withStyle(BASIC_COLOR_OP);

            for (DiseaseType type : disease.getDiseaseTypes()) {
                Component typeText = type.getName();
                if ((base.getString() + ", " + typeText.getString()).length() > charsPerRow) {
                    rows.add(base.copy());
                    base = Component.literal("").withStyle(ChatFormatting.RESET);
                }
                if (base.getString().length() > 0) base.append(", ").append(typeText);
                else base.append(typeText);
            }
            rows.add(base.copy());

            return rows;
        }
    }

    public static class BasicAnalyzerScreen extends AbstractContainerScreen<BasicAnalyzerMenu> {

        public static final int BUTTON_Y = 91;

        public static final ResourceLocation ANALYZER_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/container/basic_analyzer.png");

        private ItemStack sample = ItemStack.EMPTY;
        private int page = 0;
        private boolean changedScreen = false;
        private AnalyzerTabText toBeDisplayed;

        private IconButton homeButton;
        private IconButton symptomsButton;
        private IconButton effectsButton;
        private IconButton attributesButton;

        private IconButton previousPageButton;
        private IconButton nextPageButton;

        private ImmutableList<IconButton> tabButtons;

        private ImmutableList<IconButton> arrowButtons;

        private final List<RenderableComponent> components;

        private final ImmutableMap<Tab, Supplier<AnalyzerTabText>> tabSups = ImmutableMap.of(
            Tab.HOME, menu::getHomeTabText,
            Tab.SYMPTOMS, menu::getSymptomsTabText,
            Tab.EFFECTS, menu::getEffectsTabText,
            Tab.ATTRIBUTES, menu::getAttributesTabText
        );

        private final Consumer<IconButton> RESET_BUTTONS_TASK = sb -> {
            for (IconButton button : tabButtons) {
                if (button == sb) continue;
                button.resetState();
            }
        };

        private final BiFunction<IconButton, Tab, String> BUTTON_TASK = (b, t) -> {
            RESET_BUTTONS_TASK.accept(b);

            if (menu.hasSample()) {
                toBeDisplayed = tabSups.getOrDefault(t, () -> menu.getEmptyTabText()).get();

                page = 0;
                if (toBeDisplayed.getPageCount() > 1) nextPageButton.setState(IconButton.STATE_ACTIVE);

                changedScreen = true;
            }

            return IconButton.STATE_INACTIVE;
        };

        public BasicAnalyzerScreen(BasicAnalyzerMenu menu, Inventory inv, Component title) {
            super(menu, inv, title);
            this.imageWidth = 226;
            this.imageHeight = 207;

            this.titleLabelY -= 2;

            this.inventoryLabelY += 44;
            this.inventoryLabelX += 24;

            homeButton = new IconButton(150, BUTTON_Y, leftPos, topPos, 23, 23, Component.literal("home"), ANALYZER_ICONS,
                s -> BUTTON_TASK.apply(homeButton, Tab.HOME),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(98, 41),
                    IconButton.STATE_HOVER, new Vector2i(121, 41),
                    IconButton.STATE_INACTIVE, new Vector2i(144, 41)
                )
            );
            symptomsButton = new IconButton(117, BUTTON_Y, leftPos, topPos, 23, 23, Component.literal("symptoms"), ANALYZER_ICONS,
                s -> BUTTON_TASK.apply(symptomsButton, Tab.SYMPTOMS),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(98, 65),
                    IconButton.STATE_HOVER, new Vector2i(121, 65),
                    IconButton.STATE_INACTIVE, new Vector2i(144, 65)
                )
            );
            effectsButton = new IconButton(84, BUTTON_Y, leftPos, topPos, 23, 23, Component.literal("effects"), ANALYZER_ICONS,
                s -> BUTTON_TASK.apply(effectsButton, Tab.EFFECTS),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(98, 89),
                    IconButton.STATE_HOVER, new Vector2i(121, 89),
                    IconButton.STATE_INACTIVE, new Vector2i(144, 89)
                )
            );
            attributesButton = new IconButton(51, BUTTON_Y, leftPos, topPos, 23, 23, Component.literal("attributes"), ANALYZER_ICONS,
                s -> BUTTON_TASK.apply(attributesButton, Tab.ATTRIBUTES),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(98, 113),
                    IconButton.STATE_HOVER, new Vector2i(121, 113),
                    IconButton.STATE_INACTIVE, new Vector2i(144, 113)
                )
            );
            //! DO NOT MODIFY PAGE BUTTONS YOU MORON
            previousPageButton = new IconButton(201, 55, leftPos, topPos, 20, 20, Component.literal("previous page"), ANALYZER_ICONS,
                s -> {
                    if (toBeDisplayed == null) return IconButton.STATE_INACTIVE;
                    if (page > 0) {
                        page--;
                        changedScreen = true;
                    }
                    if (page < toBeDisplayed.getPageCount() - 1) nextPageButton.setState(IconButton.STATE_ACTIVE);
                    return page <= 0 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(98, 0),
                    IconButton.STATE_HOVER, new Vector2i(118, 0),
                    IconButton.STATE_INACTIVE, new Vector2i(138, 0)
                ),
                IconButton.STATE_INACTIVE
            );
            nextPageButton = new IconButton(201, 76, leftPos, topPos, 20, 20, Component.literal("next page"), ANALYZER_ICONS,
                s -> {
                    if (toBeDisplayed == null) return IconButton.STATE_INACTIVE;
                    if (page < toBeDisplayed.getPageCount() - 1) {
                        page++;
                        changedScreen = true;
                    }
                    if (toBeDisplayed.getPageCount() > 1) previousPageButton.setState(IconButton.STATE_ACTIVE);
                    return page >= toBeDisplayed.getPageCount() - 1 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(98, 20),
                    IconButton.STATE_HOVER, new Vector2i(118, 20),
                    IconButton.STATE_INACTIVE, new Vector2i(138, 20)
                ),
                IconButton.STATE_INACTIVE
            );

            tabButtons = ImmutableList.of(
                homeButton,
                symptomsButton,
                effectsButton,
                attributesButton
            );

            arrowButtons = ImmutableList.of(
                previousPageButton,
                nextPageButton
            );

            List<RenderableComponent> components = new ArrayList<>();

            int startY = 14;
            for (int i = 0; i < 9; i++) {
                RenderableComponent component = new RenderableComponent(9, startY + i * 8, null, 31);
                component.drawShadow(false);

                if (i == 0) {
                    component.setText(Component.translatable("screen.cellular.analyzer.insert_sample").withStyle(BASIC_COLOR_OP));
                }

                components.add(component);
            }
            this.components = List.copyOf(components); //copy to make immutable

            homeButton.setState(IconButton.STATE_INACTIVE);
        }

        private void setScreen(AnalyzerTabText text) {
            if (page >= text.getPageCount()) page = text.getPageCount() - 1;
            List<Component> lines = text.getLines(page);
            for (int i = 0; i < lines.size(); i++) {
                components.get(i).setText(lines.get(i));
            }
            changedScreen = false;
        }

        private void resetScreen() {
            if (changedScreen || toBeDisplayed == null) return;
            for (int i = 0; i < components.size(); i++) {
                RenderableComponent component = components.get(i);
                if (i == 0) component.setText(Component.translatable("screen.cellular.analyzer.insert_sample").withStyle(BASIC_COLOR_OP));
                else component.setText((Component) null);
            }

            toBeDisplayed = null;
            changedScreen = true;

            arrowButtons.forEach(b -> b.resetState());
        }

        @Override
        protected void init() {
            super.init();

            for (IconButton button : tabButtons) {
                button.updatePos(leftPos, topPos);
                addRenderableWidget(button);
            }

            for (IconButton button : arrowButtons) {
                button.updatePos(leftPos, topPos);
                addRenderableWidget(button);
            }

            updatePos();
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(ANALYZER_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

            if (sample != menu.getSample()) {
                resetScreen();

                sample = menu.getSample();

                if (sample != ItemStack.EMPTY) {
                    homeButton.onPress();//set to home screen (kinda to distract the user from the screen clearing for 1 frame)
                }

            } else if (changedScreen && toBeDisplayed != null) {
                setScreen(toBeDisplayed);

            } else if (menu.hasSample() && toBeDisplayed == null) {
                toBeDisplayed = menu.getHomeTabText();
                changedScreen = true;
            }
        }

        @Override
        public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(gfx);
            super.render(gfx, mouseX, mouseY, partialTicks);
            this.renderTooltip(gfx, mouseX, mouseY);
        }

        private void updatePos() {
            for (RenderableComponent component : components) {
                component.updatePos(leftPos, topPos);
                addRenderableOnly(component);
            }
        }
    }

    public static class AdvancedAnalyzerMenu extends AbstractContainerMenu {

        private ItemStackHandler inventory = new ItemStackHandler(1);

        //CLIENT SIDE CONSTRUCTOR
        public AdvancedAnalyzerMenu(int id, Inventory inv) {
            super(AllMenus.ADVANCED_ANALYZER_MENU.get(), id);

            addSlot(new GhostSlot(inventory, 0, 202, 99));

            Helpers.createPlayerInv(inv, this::addSlot, 23, 41);
        }

        //SERVER SIDE CONSTRUCTOR
        public AdvancedAnalyzerMenu(int id, Inventory inv, FriendlyByteBuf data) {
            this(id, inv);
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            if(index < 1) {
                ItemStack original = inventory.getStackInSlot(0).copy();
                inventory.setStackInSlot(0, ItemStack.EMPTY);
                return original;
            }

            Slot slot = this.slots.get(index);
            if(!slot.hasItem()) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem().copy(); //the item the player shift-clicked

            if((stack.is(AllItems.BLOOD_SAMPLE.get()) || stack.is(AllItems.BACTERIA_PETRI_DISH.get())) && !ItemStack.isSameItemSameTags(inventory.getStackInSlot(0),stack)){
                inventory.setStackInSlot(0, stack.copy());//don't need to set the count to 1 (blood samples don't stack)
            }
            return ItemStack.EMPTY;
        }

        public IItemHandler getInventory() {
            return inventory;
        }

        public ItemStack getSample() {
            ItemStack stack = inventory.getStackInSlot(0);
            if (!stack.is(AllItems.BLOOD_SAMPLE.get()) && !stack.is(AllItems.BACTERIA_PETRI_DISH.get())) return ItemStack.EMPTY;
            return stack;
        }

        public boolean hasSample() {
            return !getSample().isEmpty();
        }

        public int getDiseaseCount() {
            ItemStack sample = getSample();
            if (sample.isEmpty()) return 0;

            ListTag diseasesTag = SyringeItem.getDiseaseListTagOrNull(sample);
            if (diseasesTag == null) return 0;
            if (diseasesTag.isEmpty()) return 0;

            return diseasesTag.size();
        }

        @Nullable
        public Disease getDiseaseFromSampleOrNull(int index) {
            ItemStack sample = getSample();
            if (sample.isEmpty()) return null;

            ListTag diseasesTag = SyringeItem.getDiseaseListTagOrNull(sample);
            if (diseasesTag == null) return null;
            if (diseasesTag.isEmpty()) return null;

            int line = Math.min(diseasesTag.size() - 1, Math.max(index, 0));
            if (!(diseasesTag.get(line) instanceof CompoundTag diseaseTag)) return null;

            return Disease.fromTag(diseaseTag);
        }

        public AnalyzerTabText getEmptyTabText() {
            AnalyzerTabText text = new AnalyzerTabText(9);
            text.addText(Component.translatable("screen.cellular.analyzer.data_not_found").withStyle(ADVANCED_COLOR_OP));
            return text;
        }

        public AnalyzerTabText getHomeTabText(int index) {
            Disease disease = getDiseaseFromSampleOrNull(index);
            if (disease == null) return getEmptyTabText();

            AnalyzerTabText text = new AnalyzerTabText(9);
            text.addText(Component.translatable("screen.cellular.analyzer.home.type").withStyle(ADVANCED_COLOR_OP));
            text.addText(disease.getType().getName());
            text.addSpace();
            text.addText(Component.translatable("screen.cellular.analyzer.home.age").withStyle(ADVANCED_COLOR_OP));
            text.addText(Helpers.getTicksFormatted(disease.getAge()));
            text.addSpace();
            text.addText(Component.translatable("screen.cellular.analyzer.home.incubated").withStyle(ADVANCED_COLOR_OP));
            text.addText(disease.isIncubated() ? Component.translatable("screen.cellular.analyzer.true").withStyle(ChatFormatting.GREEN) : Component.translatable("screen.cellular.analyzer.false").withStyle(ChatFormatting.RED));

            return text;
        }

        public AnalyzerTabText getSymptomsTabText(int index) {
            Disease disease = getDiseaseFromSampleOrNull(index);
            if (disease == null) return getEmptyTabText();

            AnalyzerTabText text = new AnalyzerTabText(9);
            text.addText(Component.translatable("screen.cellular.analyzer.symptoms").withStyle(ADVANCED_COLOR_OP));
            //text.addSpace();

            Map<Symptom, Integer> symptoms = disease.getBehaviour().getSymptoms();
            for (Symptom symptom : symptoms.keySet()) {
                MutableComponent line = Component.literal("").withStyle(ChatFormatting.RESET).append(
                    symptom.getName().copy().withStyle(ChatFormatting.BOLD)
                ).append(
                    Component.literal(": ")
                ).append(
                    Component.literal("" + symptoms.get(symptom))
                );

                text.addText(line);
            }

            return text;
        }

        public AnalyzerTabText getEffectsTabText(int index) {
            Disease disease = getDiseaseFromSampleOrNull(index);
            if (disease == null) return getEmptyTabText();

            AnalyzerTabText text = new AnalyzerTabText(9);
            text.addText(Component.translatable("screen.cellular.analyzer.effects").withStyle(ADVANCED_COLOR_OP));
            //text.addSpace();

            Map<DiseaseEffect, Integer> effects = disease.getBehaviour().getEffects();
            for (DiseaseEffect effect : effects.keySet()) {
                MutableComponent line = Component.literal("").withStyle(ChatFormatting.RESET).append(
                    effect.getName().copy().withStyle(ChatFormatting.BOLD)
                ).append(
                    Component.literal(": ")
                ).append(
                    Component.literal("" + effects.get(effect))
                );

                text.addText(line);
            }

            return text;
        }

        public AnalyzerTabText getAttributesTabText(int index) {
            Disease disease = getDiseaseFromSampleOrNull(index);
            if (disease == null) return getEmptyTabText();
            AttributeGetter getter = new AttributeGetter(disease.getBehaviour());

            AnalyzerTabText text = new AnalyzerTabText(9);
            text.addText(Component.translatable("screen.cellular.analyzer.attributes").withStyle(ADVANCED_COLOR_OP));

            for (String attributeName : List.copyOf(displayableAttributes.keySet())) {
                if (!BehaviourAttributeEvent.isAttributeRegistered(attributeName)) {
                    Cellular.LOGGER.warn("could not find attribute '{}' in attribute preset when trying to display (might not be registered)", attributeName);
                    displayableAttributes.remove(attributeName); //remove for next iteration (more efficient after 1st iteration)
                    continue;
                }
                AttributeDisplayInfo info = displayableAttributes.get(attributeName)
                    .apply(getter.getAttribute(attributeName), getter);

                text.addText(info.getFormattedText());
            }

            return text;
        }
    }

    public static class HandHeldAnalyzerMenu extends AdvancedAnalyzerMenu {

        private final Integer selectedIndex;

        //CLIENT SIDE CONSTRUCTOR
        public HandHeldAnalyzerMenu(int id, Inventory inv, int selectedIndex) {
            super(id, inv);
            this.selectedIndex = selectedIndex;
        }

        //SERVER SIDE CONSTRUCTOR
        public HandHeldAnalyzerMenu(int id, Inventory inv, FriendlyByteBuf data) {
            super(id, inv, data);
            this.selectedIndex = null;
        }

        @Override
        public boolean stillValid(Player player) {
            return selectedIndex == null ? true : player.getInventory().getItem(selectedIndex).is(AllItems.HANDHELD_ANALYZER.get());
        }
    }

    public static class AdvancedAnalyzerScreen extends AbstractContainerScreen<AdvancedAnalyzerMenu> {

        public static final ResourceLocation ANALYZER_BG = ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "textures/gui/container/advanced_analyzer.png");

        public static final int BUTTON_Y = 91;

        private ItemStack sample = ItemStack.EMPTY;
        private int diseaseIndex = 0;
        private int diseaseCount = 0;
        private Tab currentTab = Tab.NONE;
        private int page = 0;
        private boolean changedScreen = false;
        private AnalyzerTabText toBeDisplayed;

        private IconButton homeButton;
        private IconButton symptomsButton;
        private IconButton effectsButton;
        private IconButton attributesButton;

        private IconButton previousPageButton;
        private IconButton nextPageButton;
        private IconButton previousDiseaseButton;
        private IconButton nextDiseaseButton;

        private ImmutableList<IconButton> tabButtons;

        private ImmutableList<IconButton> arrowButtons;

        private final List<RenderableComponent> components;
        private final RenderableComponent diseaseIndexDisplay = new RenderableComponent(7, 102, null, 3);

        private final ImmutableMap<Tab, Function<Integer, AnalyzerTabText>> tabSups = ImmutableMap.of(
            Tab.HOME, menu::getHomeTabText,
            Tab.SYMPTOMS, menu::getSymptomsTabText,
            Tab.EFFECTS, menu::getEffectsTabText,
            Tab.ATTRIBUTES, menu::getAttributesTabText
        );

        private final Consumer<IconButton> RESET_BUTTONS_TASK = sb -> {
            for (IconButton button : tabButtons) {
                if (button == sb) continue;
                button.resetState();
            }
        };

        private final BiFunction<IconButton, Tab, String> BUTTON_TASK = (b, t) -> {
            RESET_BUTTONS_TASK.accept(b);

            if (menu.hasSample()) {
                toBeDisplayed = tabSups.getOrDefault(t, i -> menu.getEmptyTabText()).apply(diseaseIndex);

                page = 0;
                if (toBeDisplayed.getPageCount() > 1) nextPageButton.setState(IconButton.STATE_ACTIVE);

                changedScreen = true;
                currentTab = t;
            }

            return IconButton.STATE_INACTIVE;
        };

        public AdvancedAnalyzerScreen(AdvancedAnalyzerMenu menu, Inventory inv, Component title) {
            super(menu, inv, title);
            this.imageWidth = 226;
            this.imageHeight = 207;

            this.titleLabelY -= 2;

            this.inventoryLabelY += 44;
            this.inventoryLabelX += 24;

            homeButton = new IconButton(166, BUTTON_Y, leftPos, topPos, 30, 22, Component.literal("home"), ANALYZER_ICONS,
                s -> BUTTON_TASK.apply(homeButton, Tab.HOME),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 33),
                    IconButton.STATE_HOVER, new Vector2i(30, 33),
                    IconButton.STATE_INACTIVE, new Vector2i(60, 33)
                )
            );
            symptomsButton = new IconButton(134, BUTTON_Y, leftPos, topPos, 30, 22, Component.literal("symptoms"), ANALYZER_ICONS,
                s -> BUTTON_TASK.apply(symptomsButton, Tab.SYMPTOMS),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 56),
                    IconButton.STATE_HOVER, new Vector2i(30, 56),
                    IconButton.STATE_INACTIVE, new Vector2i(60, 56)
                )
            );
            effectsButton = new IconButton(102, BUTTON_Y, leftPos, topPos, 30, 22, Component.literal("effects"), ANALYZER_ICONS,
                s -> BUTTON_TASK.apply(effectsButton, Tab.EFFECTS),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 79),
                    IconButton.STATE_HOVER, new Vector2i(30, 79),
                    IconButton.STATE_INACTIVE, new Vector2i(60, 79)
                )
            );
            attributesButton = new IconButton(70, BUTTON_Y, leftPos, topPos, 30, 22, Component.literal("attributes"), ANALYZER_ICONS,
                s -> BUTTON_TASK.apply(attributesButton, Tab.ATTRIBUTES),
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 102),
                    IconButton.STATE_HOVER, new Vector2i(30, 102),
                    IconButton.STATE_INACTIVE, new Vector2i(60, 102)
                )
            );
            //! DO NOT MODIFY PAGE BUTTONS YOU MORON
            previousPageButton = new IconButton(201, 60, leftPos, topPos, 16, 16, Component.literal("previous page"), ANALYZER_ICONS,
                s -> {
                    if (toBeDisplayed == null) return IconButton.STATE_INACTIVE;
                    if (page > 0) {
                        page--;
                        changedScreen = true;
                    }
                    if (page < toBeDisplayed.getPageCount() - 1) nextPageButton.setState(IconButton.STATE_ACTIVE);
                    return page <= 0 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 0),
                    IconButton.STATE_HOVER, new Vector2i(16, 0),
                    IconButton.STATE_INACTIVE, new Vector2i(32, 0)
                ),
                IconButton.STATE_INACTIVE
            );
            nextPageButton = new IconButton(201, 77, leftPos, topPos, 16, 16, Component.literal("next page"), ANALYZER_ICONS,
                s -> {
                    if (toBeDisplayed == null) return IconButton.STATE_INACTIVE;
                    if (page < toBeDisplayed.getPageCount() - 1) {
                        page++;
                        changedScreen = true;
                    }
                    if (toBeDisplayed.getPageCount() > 1) previousPageButton.setState(IconButton.STATE_ACTIVE);
                    return page >= toBeDisplayed.getPageCount() - 1 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(0, 16),
                    IconButton.STATE_HOVER, new Vector2i(16, 16),
                    IconButton.STATE_INACTIVE, new Vector2i(32, 16)
                ),
                IconButton.STATE_INACTIVE
            );
            nextDiseaseButton = new IconButton(52, 97, leftPos, topPos, 16, 16, Component.literal("next disease"), ANALYZER_ICONS,
                s -> {
                    if (toBeDisplayed == null) return IconButton.STATE_INACTIVE;
                    if (diseaseIndex < diseaseCount - 1) {
                        diseaseIndex++;
                        diseaseIndexDisplay.setText(Component.literal((diseaseIndex + 1) + "/" + diseaseCount).withStyle(ADVANCED_COLOR_OP));

                        toBeDisplayed = tabSups.getOrDefault(currentTab, i -> menu.getEmptyTabText()).apply(diseaseIndex);
                        changedScreen = true;
                    }
                    if (diseaseCount > 1) previousDiseaseButton.setState(IconButton.STATE_ACTIVE);
                    return diseaseIndex >= diseaseCount - 1 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(49, 16),
                    IconButton.STATE_HOVER, new Vector2i(65, 16),
                    IconButton.STATE_INACTIVE, new Vector2i(81, 16)
                ),
                IconButton.STATE_INACTIVE
            );
            previousDiseaseButton = new IconButton(34, 97, leftPos, topPos, 16, 16, Component.literal("previous disease"), ANALYZER_ICONS,
                s -> {
                    if (toBeDisplayed == null) return IconButton.STATE_INACTIVE;
                    if (diseaseIndex > 0) {
                        diseaseIndex--;
                        diseaseIndexDisplay.setText(Component.literal((diseaseIndex + 1) + "/" + diseaseCount).withStyle(ADVANCED_COLOR_OP));

                        toBeDisplayed = tabSups.getOrDefault(currentTab, i -> menu.getEmptyTabText()).apply(diseaseIndex);
                        changedScreen = true;
                    }
                    if (diseaseIndex < diseaseCount - 1) nextDiseaseButton.setState(IconButton.STATE_ACTIVE);
                    return diseaseIndex <= 0 ? IconButton.STATE_INACTIVE : IconButton.STATE_ACTIVE;
                },
                Map.of(
                    IconButton.STATE_ACTIVE, new Vector2i(49, 0),
                    IconButton.STATE_HOVER, new Vector2i(65, 0),
                    IconButton.STATE_INACTIVE, new Vector2i(81, 0)
                ),
                IconButton.STATE_INACTIVE
            );

            tabButtons = ImmutableList.of(
                homeButton,
                symptomsButton,
                effectsButton,
                attributesButton
            );

            arrowButtons = ImmutableList.of(
                previousPageButton,
                nextPageButton,
                previousDiseaseButton,
                nextDiseaseButton
            );

            List<RenderableComponent> components = new ArrayList<>();

            int startY = 14;
            for (int i = 0; i < 9; i++) {
                RenderableComponent component = new RenderableComponent(9, startY + i * 8, null, 31);
                component.drawShadow(false);

                if (i == 0) {
                    component.setText(Component.translatable("screen.cellular.analyzer.insert_sample").withStyle(ADVANCED_COLOR_OP));
                }

                components.add(component);
            }
            this.components = List.copyOf(components); //copy to make immutable
            diseaseIndexDisplay.setText((Component) null);

            homeButton.setState(IconButton.STATE_INACTIVE);
        }

        private void setScreen(AnalyzerTabText text) {
            if (page >= text.getPageCount()) page = text.getPageCount() - 1;
            List<Component> lines = text.getLines(page);
            for (int i = 0; i < lines.size(); i++) {
                components.get(i).setText(lines.get(i));
            }
            changedScreen = false;
        }

        private void resetScreen() {
            if (changedScreen || toBeDisplayed == null) return;
            for (int i = 0; i < components.size(); i++) {
                RenderableComponent component = components.get(i);
                if (i == 0) component.setText(Component.translatable("screen.cellular.analyzer.insert_sample").withStyle(ADVANCED_COLOR_OP));
                else component.setText((Component) null);
            }
            diseaseIndexDisplay.setText((Component) null);

            toBeDisplayed = null;
            changedScreen = true;

            arrowButtons.forEach(b -> b.resetState());
        }

        @Override
        protected void init() {
            super.init();

            for (IconButton button : tabButtons) {
                button.updatePos(leftPos, topPos);
                addRenderableWidget(button);
            }

            for (IconButton button : arrowButtons) {
                button.updatePos(leftPos, topPos);
                addRenderableWidget(button);
            }

            updatePos();

            diseaseIndexDisplay.updatePos(leftPos, topPos);
            addRenderableOnly(diseaseIndexDisplay);
        }

        @Override
        protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
            gfx.blit(ANALYZER_BG, leftPos, topPos, 0, 0, imageWidth, imageHeight);

            if (sample != menu.getSample()) {
                resetScreen();

                sample = menu.getSample();
                diseaseCount = menu.getDiseaseCount();
                diseaseIndex = 0;

                if (diseaseCount > 1) nextDiseaseButton.setState(IconButton.STATE_ACTIVE);
                if (sample != ItemStack.EMPTY) {
                    homeButton.onPress();//set to home screen (kinda to distract the user from the screen clearing for 1 frame)
                    diseaseIndexDisplay.setText(Component.literal((diseaseIndex + 1) + "/" + diseaseCount).withStyle(ADVANCED_COLOR_OP));
                }

            } else if (changedScreen && toBeDisplayed != null) {
                setScreen(toBeDisplayed);

            } else if (menu.hasSample() && toBeDisplayed == null) {
                toBeDisplayed = menu.getHomeTabText(0);
                changedScreen = true;
            }
        }

        @Override
        public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(gfx);
            super.render(gfx, mouseX, mouseY, partialTicks);
            this.renderTooltip(gfx, mouseX, mouseY);
        }

        private void updatePos() {
            for (RenderableComponent component : components) {
                component.updatePos(leftPos, topPos);
                addRenderableOnly(component);
            }
        }
    }
}
