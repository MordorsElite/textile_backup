/*
 * A simple backup mod for Fabric
 * Copyright (C)  2022   Szum123321
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package net.szum123321.textile_backup.commands;

import com.mojang.brigadier.Command;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permission.HasCommandLevel;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.entity.Entity;
import net.szum123321.textile_backup.config.ConfigHelper;

import javax.annotation.Nullable;

/**
 * Since 26.4 a command node's requirement has to be a serializable vanilla PermissionProviderCheck,
 * which only sees the permission level. Whitelist, blacklist and singleplayer rules need the player,
 * so they are enforced here, when a command is executed or suggestions are requested.
 */
public class PermissionHelper {
    private final static ConfigHelper config = ConfigHelper.INSTANCE;

    public static boolean canUse(@Nullable Entity entity, PermissionSet permissions, MinecraftServer server) {
        if(entity == null) return true; //Command was called from server console.

        String name = entity.getScoreboardName();

        return ((config.get().playerWhitelist.contains(name) ||
                permissions.hasPermission(new HasCommandLevel(PermissionLevel.byId(config.get().permissionLevel)))) &&
                !config.get().playerBlacklist.contains(name)) ||
                (server.isSingleplayer() && config.get().alwaysSingleplayerAllowed);
    }

    public static Command<CommandSourceStack> requirePermission(Command<CommandSourceStack> command) {
        return ctx -> {
            CommandSourceStack source = ctx.getSource();

            if(!canUse(source.getEntity(), source.permissions(), source.getServer()))
                throw CommandExceptions.NO_PERMISSION_COMMAND_EXCEPTION_TYPE.create();

            return command.run(ctx);
        };
    }
}
