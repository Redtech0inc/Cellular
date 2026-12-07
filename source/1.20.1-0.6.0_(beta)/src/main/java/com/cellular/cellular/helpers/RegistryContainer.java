package com.cellular.cellular.helpers;

import java.util.Optional;
import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;

import net.minecraftforge.registries.IForgeRegistry;

//Need this to create a "unmodifiable" object reference
public class RegistryContainer<T>{
    private Supplier<IForgeRegistry<T>> supplier = null; //set later

    public void set(@NotNull Supplier<IForgeRegistry<T>> supplier){
        if(this.supplier != null) throw new IllegalStateException("RegistryContainer already initialized"); //already contains a reference
        if(supplier == null) throw new IllegalArgumentException("parsed object is null!");

        this.supplier = supplier;
    }

    public Optional<IForgeRegistry<T>> get(){
        if(supplier == null) return Optional.empty();
        IForgeRegistry<T> registry = supplier.get();
        return registry == null ? Optional.empty() : Optional.of(registry);
    }

    public IForgeRegistry<T> getOrThrow(){
        if(supplier == null) throw new IllegalStateException("Container content accessed before content was set");
        if(supplier.get() == null) throw new IllegalStateException("Registry is not present");
        return supplier.get();
    }
}