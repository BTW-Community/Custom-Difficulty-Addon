package btw.community.arminias.customdifficulty;

import btw.BTWAddon;
import btw.community.arminias.customdifficulty.gui.GuiCustomDifficulty;
import btw.world.util.data.DataEntry;
import btw.world.util.data.DataProvider;
import btw.world.util.difficulty.Difficulty;
import btw.world.util.difficulty.DifficultyParam;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomDifficultyAddon extends BTWAddon {
    public DataEntry.WorldDataEntry<HashMap> CUSTOM_DIFFICULTY_PROPERTIES;

    private static CustomDifficultyAddon instance;
    private HashMap<String, Object> properties;
    private Difficulty customDifficulty;

    public CustomDifficultyAddon() {
        super();
        instance = this;
    }

    @Override
    public void initialize() {
    }

    @Override
    public void postInitialize() {
        System.out.println("Custom Difficulty Addon Version " + this.getVersionString() + " Initializing...");
        properties = DifficultyGenerator.generateBaseProperties(new HashMap<>());
        properties.put(DifficultyParam.CanDifficultyBeChanged.class.getSimpleName(), false);
        customDifficulty = DifficultyGenerator.generateDifficulty(properties);
        CUSTOM_DIFFICULTY_PROPERTIES = DataProvider.getBuilder(HashMap.class)
                .name("CDA|custom_difficulty_properties2")
                .defaultSupplier(
                        () -> null
                )
                .readNBT(nbtTagCompound -> {
                    HashMap<String, Object> properties = new HashMap<>();
                    if (!nbtTagCompound.hasKey("CDA|custom_difficulty_properties2")) {
                        return null;
                    }
                    NBTTagCompound nbtTagCompoundCDA = nbtTagCompound.getCompoundTag("CDA|custom_difficulty_properties2");
                    nbtTagCompoundCDA.getTags().forEach(tag -> {
                        NBTTagCompound innerNBT = (NBTTagCompound) tag;
                        String key = innerNBT.getName();
                        String type = innerNBT.getString("type");
                        switch (type) {
                            case "String":
                                properties.put(key, innerNBT.getString("value"));
                                break;
                            case "Integer":
                                properties.put(key, innerNBT.getInteger("value"));
                                break;
                            case "Boolean":
                                properties.put(key, innerNBT.getBoolean("value"));
                                break;
                            case "Float":
                                properties.put(key, innerNBT.getFloat("value"));
                                break;
                            case "Double":
                                properties.put(key, innerNBT.getDouble("value"));
                                break;
                            case "Long":
                                properties.put(key, innerNBT.getLong("value"));
                                break;
                            case "Short":
                                properties.put(key, innerNBT.getShort("value"));
                                break;
                            case "Byte":
                                properties.put(key, innerNBT.getByte("value"));
                                break;
                            case "Character":
                                properties.put(key, (char) innerNBT.getShort("value"));
                                break;
                            default:
                                throw new IllegalArgumentException("Unknown data type: " + type);
                        }
                    });
                    instance.activateCustomDifficulty(properties, false);
                    return properties;
                })
                .writeNBT((nbtTagCompound, value) -> {
                    if (value == null) {
                        return;
                    }
                    Map<String, Object> properties = (Map<String, Object>) value;
                    NBTTagCompound nbtTagCompoundCDA = new NBTTagCompound();
                    nbtTagCompound.setCompoundTag("CDA|custom_difficulty_properties2", nbtTagCompoundCDA);
                    properties.forEach((key, value1) -> {
                        NBTTagCompound innerNBT = new NBTTagCompound();
                        nbtTagCompoundCDA.setTag(key, innerNBT);
                        innerNBT.setString("type", value1.getClass().getSimpleName());
                        switch (value1.getClass().getSimpleName()) {
                            case "String":
                                innerNBT.setString("value", (String) value1);
                                break;
                            case "Integer":
                                innerNBT.setInteger("value", (Integer) value1);
                                break;
                            case "Boolean":
                                innerNBT.setBoolean("value", (Boolean) value1);
                                break;
                            case "Float":
                                innerNBT.setFloat("value", (Float) value1);
                                break;
                            case "Double":
                                innerNBT.setDouble("value", (Double) value1);
                                break;
                            case "Long":
                                innerNBT.setLong("value", (Long) value1);
                                break;
                            case "Short":
                                innerNBT.setShort("value", (Short) value1);
                                break;
                            case "Byte":
                                innerNBT.setByte("value", (Byte) value1);
                                break;
                            case "Character":
                                innerNBT.setShort("value", (short) ((Character) value1).charValue());
                                break;
                            default:
                                throw new IllegalArgumentException("Unknown data type: " + value1.getClass().getSimpleName());
                        }
                    });
                }).global().build();
        CUSTOM_DIFFICULTY_PROPERTIES.register();
        registerAddonCommand(new CommandBase() {
            @Override
            public String getCommandName() {
                return "customdifficulty";
            }

            @Override
            public String getCommandUsage(ICommandSender iCommandSender) {
                return "/customdifficulty";
            }

            @Override
            public void processCommand(ICommandSender iCommandSender, String[] strings) {
                if (iCommandSender instanceof EntityPlayerMP) {
                    EntityPlayerMP player = (EntityPlayerMP) iCommandSender;
                    player.playerNetServerHandler.sendPacket(new Packet250CustomPayload("customdiff|CDGui", new byte[0]));
                }
            }

            @Override
            public int getRequiredPermissionLevel() {
                return 2;
            }

            @Override
            public List addTabCompletionOptions(ICommandSender iCommandSender, String[] strings) {
                return List.of();
            }
        });
    }

    public Difficulty getCustomDifficulty() {
        return customDifficulty;
    }

    public static CustomDifficultyAddon getInstance() {
        return instance;
    }

    @Environment(EnvType.CLIENT)
    public void openCustomDifficultyScreen(GuiScreen originalGui) {
        Minecraft.getMinecraft().displayGuiScreen(new GuiCustomDifficulty(originalGui, this.properties));
    }

    @Environment(EnvType.CLIENT)
    public void openCustomDifficultyScreen(GuiScreen originalGui, Runnable onCloseCallback) {
        Minecraft.getMinecraft().displayGuiScreen(new GuiCustomDifficulty(originalGui, this.properties, onCloseCallback));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean interceptCustomClientPacket(Minecraft mc, Packet250CustomPayload packet) {
        if (packet.channel.equals("customdiff|CDS")) {
            parseCustomDifficultyPacketClient(mc, packet);
            return true;
        } else if (packet.channel.equals("customdiff|CDGui")) {
            openCustomDifficultyScreen(mc.currentScreen, () -> {
                mc.thePlayer.sendQueue.addToSendQueue(createCustomDifficultyPacket(getProperties()));
            });
            return true;
        }
        return false;
    }

    @Override
    public boolean serverCustomPacketReceived(NetServerHandler handler, Packet250CustomPayload packet) {
        if (packet.channel.equals("customdiff|CDS")) {
            parseCustomDifficultyPacketServer(handler, packet);
            for (EntityPlayerMP player : (List<EntityPlayerMP>) handler.playerEntity.worldObj.playerEntities) {
                player.playerNetServerHandler.sendPacket(createCustomDifficultyPacket(handler.mcServer));
            }
            return true;
        }
        return false;
    }

    public static Packet createCustomDifficultyPacket(MinecraftServer server) {
        HashMap<String, Object> properties = server.worldServers[0].getData(instance.CUSTOM_DIFFICULTY_PROPERTIES);
        if (properties == null) {
            properties = new HashMap<>(instance.properties);
            server.worldServers[0].setData(instance.CUSTOM_DIFFICULTY_PROPERTIES, properties);
        }

        return createCustomDifficultyPacket(properties);
    }

    private static Packet250CustomPayload createCustomDifficultyPacket(HashMap<String, Object> properties) {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        properties.forEach((key, value) -> {
            try {
                dataStream.writeUTF((String) key);
                switch (value.getClass().getSimpleName()) {
                    case "String":
                        dataStream.writeUTF("S");
                        dataStream.writeUTF((String) value);
                        break;
                    case "Integer":
                        dataStream.writeUTF("I");
                        dataStream.writeInt((Integer) value);
                        break;
                    case "Boolean":
                        dataStream.writeUTF("Z");
                        dataStream.writeBoolean((Boolean) value);
                        break;
                    case "Float":
                        dataStream.writeUTF("F");
                        dataStream.writeFloat((Float) value);
                        break;
                    case "Double":
                        dataStream.writeUTF("D");
                        dataStream.writeDouble((Double) value);
                        break;
                    case "Long":
                        dataStream.writeUTF("L");
                        dataStream.writeLong((Long) value);
                        break;
                    case "Short":
                        dataStream.writeUTF("s");
                        dataStream.writeShort((Short) value);
                        break;
                    case "Byte":
                        dataStream.writeUTF("B");
                        dataStream.writeByte((Byte) value);
                        break;
                    case "Character":
                        dataStream.writeUTF("C");
                        dataStream.writeChar((Character) value);
                        break;
                    default:
                        throw new Exception("Unknown data type: " + value.getClass().getSimpleName());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        return new Packet250CustomPayload("customdiff|CDS", byteStream.toByteArray());
    }

    @Environment(EnvType.CLIENT)
    public void parseCustomDifficultyPacketClient(Minecraft mc, Packet250CustomPayload packet) {
        HashMap<String, Object> properties = mc.theWorld.getData(CUSTOM_DIFFICULTY_PROPERTIES);
        if (properties == null) {
            properties = new HashMap<>();
            mc.theWorld.setData(CUSTOM_DIFFICULTY_PROPERTIES, properties);
        }
        parseCustomDifficultyPacket(packet, properties);
    }

    private void parseCustomDifficultyPacketServer(NetServerHandler handler, Packet250CustomPayload packet) {
        HashMap<String, Object> properties = handler.playerEntity.worldObj.getData(CUSTOM_DIFFICULTY_PROPERTIES);
        if (properties == null) {
            properties = new HashMap<>();
            handler.playerEntity.worldObj.setData(CUSTOM_DIFFICULTY_PROPERTIES, properties);
        }
        parseCustomDifficultyPacket(packet, properties);
    }

    private void parseCustomDifficultyPacket(Packet250CustomPayload packet, HashMap<String, Object> properties) {
        try {
            DataInputStream dataStream = new DataInputStream(new ByteArrayInputStream(packet.data));
            while (dataStream.available() > 0) {
                String key = dataStream.readUTF();
                switch (dataStream.readUTF()) {
                    case "S":
                        properties.put(key, dataStream.readUTF());
                        break;
                    case "I":
                        properties.put(key, dataStream.readInt());
                        break;
                    case "Z":
                        properties.put(key, dataStream.readBoolean());
                        break;
                    case "F":
                        properties.put(key, dataStream.readFloat());
                        break;
                    case "D":
                        properties.put(key, dataStream.readDouble());
                        break;
                    case "L":
                        properties.put(key, dataStream.readLong());
                        break;
                    case "s":
                        properties.put(key, dataStream.readShort());
                        break;
                    case "B":
                        properties.put(key, dataStream.readByte());
                        break;
                    case "C":
                        properties.put(key, dataStream.readChar());
                        break;
                    default:
                        throw new Exception("Unknown data type of: " + dataStream.readUTF());
                }
            }
            activateCustomDifficulty(properties, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void activateCustomDifficulty(HashMap<String, Object> newProperties, boolean applyLocally) {
        DifficultyGenerator.applyParams(newProperties, customDifficulty);
        if (applyLocally) {
            for (Map.Entry<String, Object> entry : newProperties.entrySet()) {
                properties.put(entry.getKey(), entry.getValue());
            }
        }
    }

    public HashMap<String, Object> getProperties() {
        return properties;
    }
}
