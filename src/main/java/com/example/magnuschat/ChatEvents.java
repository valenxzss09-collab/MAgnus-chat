package com.example.magnuschat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = MagnusChat.MODID)
public final class ChatEvents {

    private ChatEvents() {}

    // ------------------------------------------------------------------ chat normal
    @SubscribeEvent
    public static void onChat(ServerChatEvent event) {
        ServerPlayer sender = event.getPlayer();
        String text = event.getRawText();
        event.setCanceled(true); // nós mesmos entregamos a mensagem

        if (PlayerData.isGlobal(sender)) {
            sendGlobal(sender, text);
        } else {
            sendLocal(sender, text);
        }
    }

    private static MutableComponent name(ServerPlayer p) {
        return Component.literal(p.getGameProfile().getName());
    }

    private static void sendLocal(ServerPlayer sender, String text) {
        MutableComponent msg = Component.literal("<").append(name(sender)).append("> ")
                .append(ChatColors.paint(text, PlayerData.getColor(sender)));

        double r2 = MagnusChat.RADIUS * MagnusChat.RADIUS;
        int heard = 0;
        for (ServerPlayer p : sender.server.getPlayerList().getPlayers()) {
            if (p == sender) continue;
            if (p.level() == sender.level() && p.distanceToSqr(sender) <= r2) {
                p.sendSystemMessage(msg);
                heard++;
            }
        }

        sender.sendSystemMessage(msg);
        sender.server.sendSystemMessage(msg); // aparece no console/log do servidor

        if (heard == 0) {
            sender.sendSystemMessage(Component.literal("Ninguém está por perto para te ouvir.")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }

    private static void sendGlobal(ServerPlayer sender, String text) {
        MutableComponent msg = ChatColors.paintRgb("[Global] <" + sender.getGameProfile().getName() + "> " + text,
                ChatColors.GLOBAL_RED);
        for (ServerPlayer p : sender.server.getPlayerList().getPlayers()) { // todas as dimensões
            p.sendSystemMessage(msg);
        }
        sender.server.sendSystemMessage(msg);
    }

    // ------------------------------------------------------------------ manter dados ao morrer
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CompoundTag old = event.getOriginal().getPersistentData();
        if (old.contains(PlayerData.KEY, 10)) {
            event.getEntity().getPersistentData().put(PlayerData.KEY, old.getCompound(PlayerData.KEY).copy());
        }
    }

    // ------------------------------------------------------------------ comandos
    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();

        // /global           -> liga/desliga o modo global
        // /global <texto>   -> manda uma unica mensagem global
        d.register(Commands.literal("global")
                .executes(ChatEvents::toggleGlobal)
                .then(Commands.argument("mensagem", StringArgumentType.greedyString())
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            sendGlobal(p, StringArgumentType.getString(ctx, "mensagem"));
                            return 1;
                        })));

        // /cor chat <cor>
        d.register(Commands.literal("cor")
                .then(Commands.literal("chat")
                        .executes(ChatEvents::listColors)
                        .then(Commands.argument("cor", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(ChatColors.names(), builder))
                                .executes(ChatEvents::setColor))));
    }

    private static int toggleGlobal(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer p = ctx.getSource().getPlayerOrException();
        boolean on = !PlayerData.isGlobal(p);
        PlayerData.setGlobal(p, on);
        if (on) {
            p.sendSystemMessage(ChatColors.paintRgb(
                    "Modo global ATIVADO: seu chat fica vermelho e todos no servidor te ouvem. Use /global de novo para voltar ao normal.",
                    ChatColors.GLOBAL_RED));
        } else {
            p.sendSystemMessage(Component.literal("Modo global desativado: só quem está a "
                    + (int) MagnusChat.RADIUS + " blocos te ouve.").withStyle(ChatFormatting.GREEN));
        }
        return 1;
    }

    private static int listColors(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer p = ctx.getSource().getPlayerOrException();
        MutableComponent out = Component.literal("Cores: ").withStyle(ChatFormatting.GRAY);
        boolean first = true;
        for (String n : ChatColors.names()) {
            if (!first) out.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
            first = false;
            out.append(ChatColors.paint(n, n));
        }
        out.append(Component.literal("\nUse: /cor chat <cor>   (sua cor atual: " + PlayerData.getColor(p) + ")")
                .withStyle(ChatFormatting.GRAY));
        p.sendSystemMessage(out);
        return 1;
    }

    private static int setColor(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer p = ctx.getSource().getPlayerOrException();
        String color = ChatColors.normalize(StringArgumentType.getString(ctx, "cor"));
        if (!ChatColors.exists(color)) {
            p.sendSystemMessage(Component.literal("Cor desconhecida. Use /cor chat para ver a lista.")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        PlayerData.setColor(p, color);
        p.sendSystemMessage(Component.literal("Cor do chat alterada para ").withStyle(ChatFormatting.GRAY)
                .append(ChatColors.paint(color, color)));
        return 1;
    }
}
