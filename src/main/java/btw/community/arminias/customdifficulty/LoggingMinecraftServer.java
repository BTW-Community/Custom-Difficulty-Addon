package btw.community.arminias.customdifficulty;

import net.minecraft.server.MinecraftServer;
import net.minecraft.src.EnumGameType;
import net.minecraft.src.ILogAgent;
import net.minecraft.src.Minecraft;
import net.minecraft.src.NetworkListenThread;

import java.io.File;
import java.io.IOException;

public class LoggingMinecraftServer extends MinecraftServer {
    public LoggingMinecraftServer() {
        super(new File(Minecraft.getMinecraft().mcDataDir, "saves"));
    }

    @Override
    protected boolean startServer() throws IOException {
        return false;
    }

    @Override
    public boolean canStructuresSpawn() {
        return false;
    }

    @Override
    public EnumGameType getGameType() {
        return null;
    }

    @Override
    public int getDifficulty() {
        return 0;
    }

    @Override
    public boolean isHardcore() {
        return false;
    }

    @Override
    public int func_110455_j() {
        return 0;
    }

    @Override
    public boolean isDedicatedServer() {
        return false;
    }

    @Override
    public boolean isCommandBlockEnabled() {
        return false;
    }

    @Override
    public NetworkListenThread getNetworkThread() {
        return null;
    }

    @Override
    public String shareToLAN(EnumGameType var1, boolean var2) {
        return "";
    }

    @Override
    public ILogAgent getLogAgent() {
        return Minecraft.getMinecraft().getLogAgent();
    }
}
