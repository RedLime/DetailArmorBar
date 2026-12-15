package com.redlimerl.detailab.mixins;

import java.util.Collection;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AttributeInstance.class)
public interface EntityAttributeInstanceInvoker {
	@Invoker("getModifiersOrEmpty")
	public Collection<AttributeModifier> invokeGetModifiersByOperation(AttributeModifier.Operation operation);
}
