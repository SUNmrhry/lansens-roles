package org.agmas.noellesaddon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AddonAbilityStateComponent implements AutoSyncedComponent {
    public static final ComponentKey<AddonAbilityStateComponent> KEY = ComponentRegistry.getOrCreate(
            NoellesAddon.id("ability_state"),
            AddonAbilityStateComponent.class
    );

    private final PlayerEntity player;
    public boolean available;
    public boolean enabled;
    public boolean used;
    public int attendantCooldown;
    public boolean pathogenSelfUsed;
    public int purifyCooldown;
    public int purifyTicks;
    public int holyTicks;
    public boolean holyAbsorbed;
    public boolean prophetMarked;
    public UUID prophetTarget;
    public int prophetSpectateTicks;
    public UUID prophetCorpseTarget;
    public int prophetCorpseTicks;
    public int athleteCooldown;
    public UUID athleteCarried;
    public int agentCooldownReduction;
    public final List<UUID> arsonistOiled = new ArrayList<>();
    public boolean arsonistLighterTriggered;
    public int arsonistLighterChargeTicks;
    public boolean arsonistLighterReady;
    public int auxiliaryCooldown;
    public boolean auxiliaryRevolverGiven;
    public int auxiliaryUses;
    public boolean schrodingerShield;
    public boolean robotShield;
    public int countCooldown;
    public int silencedTicks;
    public int guardCooldown;
    public boolean guardControlling;
    public int guardDroneId = -1;
    public UUID loverPartner;

    public AddonAbilityStateComponent(PlayerEntity player) {
        this.player = player;
    }

    public void set(boolean available, boolean enabled, boolean used) {
        this.available = available;
        this.enabled = enabled;
        this.used = used;
        this.sync();
    }

    public void reset() {
        this.available = false;
        this.enabled = false;
        this.used = false;
        this.attendantCooldown = 0;
        this.pathogenSelfUsed = false;
        this.purifyCooldown = 0;
        this.purifyTicks = 0;
        this.holyTicks = 0;
        this.holyAbsorbed = false;
        this.prophetMarked = false;
        this.prophetTarget = null;
        this.prophetSpectateTicks = 0;
        this.prophetCorpseTarget = null;
        this.prophetCorpseTicks = 0;
        this.athleteCooldown = 0;
        this.athleteCarried = null;
        this.agentCooldownReduction = 0;
        this.arsonistOiled.clear();
        this.arsonistLighterTriggered = false;
        this.arsonistLighterChargeTicks = 0;
        this.arsonistLighterReady = false;
        this.auxiliaryCooldown = 0;
        this.auxiliaryRevolverGiven = false;
        this.auxiliaryUses = 0;
        this.schrodingerShield = false;
        this.robotShield = false;
        this.countCooldown = 0;
        this.silencedTicks = 0;
        this.guardCooldown = 0;
        this.guardControlling = false;
        this.guardDroneId = -1;
        this.loverPartner = null;
        this.sync();
    }

    public void sync() {
        KEY.sync(this.player);
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putBoolean("available", this.available);
        tag.putBoolean("enabled", this.enabled);
        tag.putBoolean("used", this.used);
        tag.putInt("attendantCooldown", this.attendantCooldown);
        tag.putBoolean("pathogenSelfUsed", this.pathogenSelfUsed);
        tag.putInt("purifyCooldown", this.purifyCooldown);
        tag.putInt("purifyTicks", this.purifyTicks);
        tag.putInt("holyTicks", this.holyTicks);
        tag.putBoolean("holyAbsorbed", this.holyAbsorbed);
        tag.putBoolean("prophetMarked", this.prophetMarked);
        tag.putString("prophetTarget", this.prophetTarget == null ? "" : this.prophetTarget.toString());
        tag.putInt("prophetSpectateTicks", this.prophetSpectateTicks);
        tag.putString("prophetCorpseTarget", this.prophetCorpseTarget == null ? "" : this.prophetCorpseTarget.toString());
        tag.putInt("prophetCorpseTicks", this.prophetCorpseTicks);
        tag.putInt("athleteCooldown", this.athleteCooldown);
        tag.putString("athleteCarried", this.athleteCarried == null ? "" : this.athleteCarried.toString());
        tag.putInt("agentCooldownReduction", this.agentCooldownReduction);
        NbtList oiledList = new NbtList();
        for (UUID uuid : this.arsonistOiled) {
            oiledList.add(NbtString.of(uuid.toString()));
        }
        tag.put("arsonistOiled", oiledList);
        tag.putBoolean("arsonistLighterTriggered", this.arsonistLighterTriggered);
        tag.putInt("arsonistLighterChargeTicks", this.arsonistLighterChargeTicks);
        tag.putBoolean("arsonistLighterReady", this.arsonistLighterReady);
        tag.putInt("auxiliaryCooldown", this.auxiliaryCooldown);
        tag.putBoolean("auxiliaryRevolverGiven", this.auxiliaryRevolverGiven);
        tag.putInt("auxiliaryUses", this.auxiliaryUses);
        tag.putBoolean("schrodingerShield", this.schrodingerShield);
        tag.putBoolean("robotShield", this.robotShield);
        tag.putInt("countCooldown", this.countCooldown);
        tag.putInt("silencedTicks", this.silencedTicks);
        tag.putInt("guardCooldown", this.guardCooldown);
        tag.putBoolean("guardControlling", this.guardControlling);
        tag.putInt("guardDroneId", this.guardDroneId);
        tag.putString("loverPartner", this.loverPartner == null ? "" : this.loverPartner.toString());
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.available = tag.getBoolean("available");
        this.enabled = tag.getBoolean("enabled");
        this.used = tag.getBoolean("used");
        this.attendantCooldown = tag.getInt("attendantCooldown");
        this.pathogenSelfUsed = tag.getBoolean("pathogenSelfUsed");
        this.purifyCooldown = tag.getInt("purifyCooldown");
        this.purifyTicks = tag.getInt("purifyTicks");
        this.holyTicks = tag.getInt("holyTicks");
        this.holyAbsorbed = tag.getBoolean("holyAbsorbed");
        this.prophetMarked = tag.getBoolean("prophetMarked");
        String prophetTargetString = tag.getString("prophetTarget");
        this.prophetTarget = prophetTargetString.isEmpty() ? null : UUID.fromString(prophetTargetString);
        this.prophetSpectateTicks = tag.getInt("prophetSpectateTicks");
        String corpseString = tag.getString("prophetCorpseTarget");
        this.prophetCorpseTarget = corpseString.isEmpty() ? null : UUID.fromString(corpseString);
        this.prophetCorpseTicks = tag.getInt("prophetCorpseTicks");
        this.athleteCooldown = tag.getInt("athleteCooldown");
        String carriedString = tag.getString("athleteCarried");
        this.athleteCarried = carriedString.isEmpty() ? null : UUID.fromString(carriedString);
        this.agentCooldownReduction = tag.getInt("agentCooldownReduction");
        this.arsonistOiled.clear();
        NbtList oiledList = tag.getList("arsonistOiled", NbtElement.STRING_TYPE);
        for (int i = 0; i < oiledList.size(); i++) {
            this.arsonistOiled.add(UUID.fromString(oiledList.getString(i)));
        }
        this.arsonistLighterTriggered = tag.getBoolean("arsonistLighterTriggered");
        this.arsonistLighterChargeTicks = tag.getInt("arsonistLighterChargeTicks");
        this.arsonistLighterReady = tag.getBoolean("arsonistLighterReady");
        this.auxiliaryCooldown = tag.getInt("auxiliaryCooldown");
        this.auxiliaryRevolverGiven = tag.getBoolean("auxiliaryRevolverGiven");
        this.auxiliaryUses = tag.getInt("auxiliaryUses");
        this.schrodingerShield = tag.getBoolean("schrodingerShield");
        this.robotShield = tag.getBoolean("robotShield");
        this.countCooldown = tag.getInt("countCooldown");
        this.silencedTicks = tag.getInt("silencedTicks");
        this.guardCooldown = tag.getInt("guardCooldown");
        this.guardControlling = tag.getBoolean("guardControlling");
        this.guardDroneId = tag.contains("guardDroneId") ? tag.getInt("guardDroneId") : -1;
        String loverString = tag.getString("loverPartner");
        this.loverPartner = loverString.isEmpty() ? null : UUID.fromString(loverString);
    }
}
