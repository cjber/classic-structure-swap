package dev.cjber.classicstructures;

import java.util.function.Predicate;
//? if >=26.4.1 {
/*import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
*///?}
//? if >=1.21.11 {
/*import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.Permissions;
*///?}
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;

public final class Compat {
    private Compat() {}

//? if >=1.21 {
    public static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
//?} else {
/*    public static ResourceLocation id(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }
*///?}

//? if >=1.21.11 {
/*    public static boolean hasPermission(CommandSourceStack source, int level) {
        Permission permission = permissionFor(level);
        return permission == null || source.permissions().hasPermission(permission);
    }

    public static Permission permissionFor(int level) {
        return switch (level) {
            case 0 -> null;
            case 1 -> Permissions.COMMANDS_MODERATOR;
            case 2 -> Permissions.COMMANDS_GAMEMASTER;
            case 3 -> Permissions.COMMANDS_ADMIN;
            default -> Permissions.COMMANDS_OWNER;
        };
    }
*///?} else {
    public static boolean hasPermission(CommandSourceStack source, int level) {
        return source.hasPermission(level);
    }
//?}

//? if >=26.4.1 {
/*    public static Predicate<CommandSourceStack> commandRequirement(int level) {
        return Commands.hasPermission(switch (level) {
            case 0 -> CommandPermissionLevels.LEVEL_ALL;
            case 1 -> CommandPermissionLevels.LEVEL_MODERATORS;
            case 2 -> CommandPermissionLevels.LEVEL_GAMEMASTERS;
            case 3 -> CommandPermissionLevels.LEVEL_ADMINS;
            default -> CommandPermissionLevels.LEVEL_OWNERS;
        });
    }
*///?} else {
    public static Predicate<CommandSourceStack> commandRequirement(int level) {
        return source -> hasPermission(source, level);
    }
//?}
}
