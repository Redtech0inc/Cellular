package com.cellular.cellular.helpers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.jetbrains.annotations.NotNull;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

public class MachineUtils {

    public static final Item[] HEATING_ITEMS = new Item[]{Items.GLOWSTONE_DUST, Items.SHROOMLIGHT, Items.OCHRE_FROGLIGHT, Items.VERDANT_FROGLIGHT, Items.PEARLESCENT_FROGLIGHT};

    public static boolean isHeatingItem(Item item){
        for(Item heatingItem : HEATING_ITEMS){
            if(item.equals(heatingItem)) return true;
        }
        return false;
    }

    public static boolean isHeatingItem(ItemStack stack){
        return isHeatingItem(stack.getItem());
    }

    public static ItemStack MoveStackFromBEToPlayerInv(Inventory playerInv, IItemHandler beInv, int index){
        ItemStack stack = beInv.getStackInSlot(index).copy();
        if(stack.isEmpty()) return ItemStack.EMPTY;

        ItemStack original = stack.copy();
        int invSize = playerInv.getContainerSize()-5; //subtract 5 cause of armor slots (they are the last 5 slots in the inventory)

        boolean wereItemsMoved = false;

        for(int i=0;i<invSize;i++){ //find a slot with the same item
            ItemStack invStack = playerInv.getItem(i).copy();
            if(!invStack.is(stack.getItem())) continue;
            
            int maxAmount = invStack.getMaxStackSize();
            if(ItemStack.isSameItemSameTags(invStack,stack) && maxAmount > invStack.getCount()){
                int growingAmount = Math.min(maxAmount-invStack.getCount(),stack.getCount());
                invStack.grow(growingAmount);
                playerInv.setItem(i, invStack);
                
                ItemStack extracted = beInv.extractItem(index, growingAmount, false);
                if(extracted.getCount() > 0) wereItemsMoved = true;
                stack.shrink(extracted.getCount());

                if(stack.isEmpty()) return original; //done!
            }
        }

        int freeSlotIndex = playerInv.getFreeSlot();
        if(freeSlotIndex < 0){
            if(wereItemsMoved){ //items were moved in the for loop above
                return original;
            }
            return ItemStack.EMPTY;
        }

        playerInv.setItem(freeSlotIndex, stack);
        beInv.extractItem(index, stack.getCount(), false);

        return original;
    }

    //Need this to create a "unmodifiable" json reference
    public static class JsonContainer <T>{
        private ParsableJsonReader<T> jsonReaderObject = null; //set later

        public void set(@NotNull ParsableJsonReader<T> jsonReaderObject){
            if(this.jsonReaderObject != null) return; //already contains a reference

            this.jsonReaderObject = jsonReaderObject;
        }

        public Optional<ParsableJsonReader<T>> get(){
            return jsonReaderObject == null ? Optional.empty() : Optional.of(jsonReaderObject);
        }

        public ParsableJsonReader<T> getOrThrow(){
            if(jsonReaderObject == null) throw new IllegalStateException("JsonContainer content accessed before content was set");
            return jsonReaderObject;
        }

        public T getEntry(ResourceLocation id){
            return getOrThrow().get(id);
        }
    }

    public static interface ParsableJsonReader<U>{
        public U get(ResourceLocation id);
    }
    
    public static class WeightedMachineOutput {

        public static class WeightedOutput{
            public final Item item;
            public final int count;
            public final int weight;

            public WeightedOutput(Item item, int count, int weight){
                this.item = item;
                this.count = count;
                this.weight = weight;
            }

            public WeightedOutput copy(){
                return new WeightedOutput(item, count, weight);
            }

            @Override
            public boolean equals(Object obj) {
                if(!(obj instanceof WeightedOutput output)) return false;
                return this.item.equals(output.item);
            }

            @Override
            public int hashCode() {
                return item.hashCode();
            }

            @Override
            public String toString() {
                return "{item:"+item+", count:"+count+", weight:"+weight+"}";
            }
        }

        public static class WeightedTable{
            private final List<WeightedOutput> outputs;
            private final int rolls;

            public WeightedTable(List<WeightedOutput> outputs, int rolls){
                if(outputs.isEmpty()) throw new IllegalStateException("WeightedTable contains no outputs");

                this.outputs = outputs;
                this.rolls = rolls;
            }

            public List<WeightedOutput> getEntries(){
                return List.copyOf(outputs);
            }

            public int getRolls(){return rolls;}

            public List<ItemStack> roll(RandomSource random){
                List<ItemStack> result = new ArrayList<>();

                for(int i = 0; i < rolls; i++){
                    WeightedOutput out = getRandomOutput(random);
                    result.add(new ItemStack(out.item, out.count));
                }

                return result;
            }

            private WeightedOutput getRandomOutput(RandomSource random){
                int totalWeight = 0;
                for(WeightedOutput o : outputs)  totalWeight += o.weight;

                int r = random.nextInt(totalWeight);

                for(WeightedOutput o : outputs){
                    r -= o.weight;
                    if(r < 0) return o.copy();
                }

                return outputs.get(0).copy();
            }

            @Override
            public String toString() {
                return "WeightedOutputs:"+outputs+", rolls:"+rolls;
            }
        }

        public static class WeightedJsonReader extends SimpleJsonResourceReloadListener implements ParsableJsonReader<WeightedTable>{
            private static final Gson GSON = new Gson();
            private final Map<ResourceLocation, WeightedTable> tables = new HashMap<>();

            public WeightedJsonReader(){
                super(GSON, "machine_outputs");
            }

            @Override
            protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager manager, ProfilerFiller profiler) {
                tables.clear();

                for(var entry : jsons.entrySet()) {
                    JsonObject obj = entry.getValue().getAsJsonObject();

                    int rolls = obj.get("rolls").getAsInt();
                    JsonArray arr = obj.getAsJsonArray("outputs");

                    List<WeightedOutput> outputs = new ArrayList<>();

                    for(JsonElement e : arr){
                        JsonObject o = e.getAsJsonObject();

                        ResourceLocation itemId = ResourceLocation.tryParse(o.get("item").getAsString());
                        if(itemId == null) continue;

                        Item item = ForgeRegistries.ITEMS.getValue(itemId);
                        if(item == null) continue;

                        int count = o.get("count").getAsInt();
                        int weight = o.get("weight").getAsInt();

                        outputs.add(new WeightedOutput(item, count, weight));
                    }

                    tables.put(entry.getKey(), new WeightedTable(outputs, rolls));
                }
                mergeOverrides();
            }

            //method used to merge machine_outputs/[file] file and machine_output/merge/[file]
            private void mergeOverrides(){
                Map<ResourceLocation, WeightedTable> tables = new HashMap<>(this.tables);
                this.tables.clear();
                for(ResourceLocation id : tables.keySet()){

                    if(id.getPath().contains("/merge/")) continue;

                    //take path cut it open take the [file path] and insert after "merge/" 
                    String path = id.getPath(); //"random/machine/my_machine"
                    int slash = path.lastIndexOf('/');

                    if(slash == -1){//"random/machine/merge/my_machine"
                        path = "merge/" + path;
                    }else{
                        String subPath = path.substring(slash);
                        path = path.substring(0, slash);
                        path = path + "/merge" + subPath;
                    }

                    Set<WeightedOutput> outputs = new LinkedHashSet<>();

                    outputs.addAll(tables.get(id).getEntries());

                    ResourceLocation overrideID = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), path);
                    WeightedTable overrideTable = tables.get(overrideID);

                    if(overrideTable != null){

                        for(WeightedOutput overrideOutput : overrideTable.getEntries()){
                            outputs.remove(overrideOutput); //take out original
                            outputs.add(overrideOutput);
                        }

                        this.tables.put(id, new WeightedTable(List.copyOf(outputs), overrideTable.getRolls() > 0 ? overrideTable.getRolls() : tables.get(id).getRolls()));
                    }else this.tables.put(id, new WeightedTable(List.copyOf(outputs), tables.get(id).getRolls()));
                }
            }

            @Override
            public WeightedTable get(ResourceLocation id){
                return tables.get(id);
            }
        }
    }
}
