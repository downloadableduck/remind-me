package com.jeff.remindme;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.cow.CowSoundVariants;
import net.minecraft.world.entity.animal.feline.CatSoundVariants;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariants;

public class RemindMEClient implements ClientModInitializer {
    double minutes = -1;
    String message = "hello";

	@Override
	public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommands.literal("remindme")
                    .then(ClientCommands.argument("minutes", DoubleArgumentType.doubleArg())
                            .then(ClientCommands.argument("message", StringArgumentType.greedyString())
                                    .executes(context -> {
                                        this.minutes = (DoubleArgumentType.getDouble(context, "minutes") * 60) * 20;
                                        this.message = StringArgumentType.getString(context, "message");
                                        context.getSource().sendFeedback(Component.literal("Reminder set in " + minutes + " for " + message));
                                        return 1;
                                    })
                            )
                    )
            );
        });
        ClientTickEvents.END_CLIENT_TICK.register((client) -> {
            if (minutes > 0) {
                minutes--;
            } if (minutes == 0) {
                client.getToastManager().addToast(SystemToast.multiline(Minecraft.getInstance(), SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.literal("Reminder:"), Component.literal(message)));
                if (client.level != null && client.player != null) {
                    client.level.playLocalSound(client.player, this.playRandomSound(), SoundSource.AMBIENT, 2.5f, 2.5f);
                }
                minutes = -1;
            }
        });
    }
    private SoundEvent playRandomSound() {
         int i = (int) (Math.random() * 10);
        SoundEvent soundEvent;
         if (i == 0) {
             soundEvent = SoundEvents.CAT_SOUNDS.get(CatSoundVariants.SoundSet.CLASSIC).adultSounds().ambientSound().value();
         } else if (i == 1) {
             soundEvent = SoundEvents.WOLF_SOUNDS.get(WolfSoundVariants.SoundSet.CLASSIC).adultSounds().growlSound().value();
         } else if (i == 2) {
             soundEvent = SoundEvents.GENERIC_EXPLODE.value();
         } else if (i == 3) {
             soundEvent = SoundEvents.WITHER_AMBIENT;
         } else if (i == 4) {
             soundEvent = SoundEvents.ENDERMAN_DEATH;
         } else if (i == 5) {
             soundEvent = SoundEvents.VILLAGER_NO;
         } else if (i == 6) {
             soundEvent = SoundEvents.SHEEP_AMBIENT;
         } else if (i == 7) {
             soundEvent = SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).ambientSound().value();
         } else if (i == 8) {
             soundEvent = SoundEvents.EVOKER_AMBIENT;
         } else if (i == 9) {
             soundEvent = SoundEvents.ZOMBIE_AMBIENT;
         } else if (i == 10) {
             soundEvent = SoundEvents.PLAYER_BURP;
         } else if (i == 11) {
             soundEvent = SoundEvents.PLAYER_HURT;
         } else {
             soundEvent = SoundEvents.ANVIL_LAND;
         }
         return soundEvent;
    }
}