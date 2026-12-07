package net.revon.revonmc.mines;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.revon.revonmc.kits.RevonKits;
import net.revon.revonmc.mines.api.rewards.RewardManager;
import net.revon.revonmc.mines.api.rewards.parser.RewardParser;
import net.revon.revonmc.mines.command.MinesCommand;
import net.revon.revonmc.mines.listeners.BlockListeners;
import net.revon.revonmc.mines.managers.MineManager;
import net.revon.revonmc.mines.utils.helper.CompatibilityProvider;
import net.revon.revonmc.mines.utils.message.LocaleBootstrap;
import net.revon.revonmc.mines.utils.message.Messages;
import net.revon.revonmc.mines.utils.placeholders.RevonMinePlaceHolders;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.PluginManager;

import java.io.File;

/**
 * Mines module of RevonMC (RevonMines, based on CataMines by CatalysmRL, GPL-3.0).
 * RevonMC extends this class, so the whole plugin stays a single jar / a single JavaPlugin.
 * Everything of this module lives in plugins/RevonMC/mines-system/.
 */
public abstract class RevonMines extends RevonKits {

    /** Resource folder inside the jar (and folder name inside the plugin data folder). */
    public static final String RESOURCE_DIR = "mines-system";

    private static RevonMines INSTANCE;

    public static RevonMines getInstance() {
        return INSTANCE;
    }

    private MineManager mineManager;
    private MinesCommand minesCommand;
    private RewardManager rewardManager;
    private RewardParser rewardParser;
    private YamlConfiguration minesConfig;
    private boolean minesEnabled;

    @Override
    public void onLoad() {
        INSTANCE = this;
    }

    /** Folder where the mines module keeps its files (plugins/RevonMC/mines-system). */
    public File getMinesFolder() {
        return new File(getDataFolder(), RESOURCE_DIR);
    }

    /** Settings of the mines module (mines-system/config.yml). */
    public YamlConfiguration getMinesConfig() {
        if (minesConfig == null) {
            loadMinesConfig();
        }
        return minesConfig;
    }

    private void loadMinesConfig() {
        File file = new File(getMinesFolder(), "config.yml");
        if (!file.exists()) {
            saveResource(RESOURCE_DIR + "/config.yml", false);
        }
        minesConfig = YamlConfiguration.loadConfiguration(file);
        Messages.PREFIX = minesConfig.getString("prefix", Messages.PREFIX);
    }

    public boolean isMinesEnabled() {
        return minesEnabled;
    }

    /** Starts the mines module. Needs WorldEdit or FastAsyncWorldEdit; without it the module stays off. */
    protected void enableMines() {
        INSTANCE = this;
        PluginManager pm = Bukkit.getPluginManager();
        if (!pm.isPluginEnabled("WorldEdit") && !pm.isPluginEnabled("FastAsyncWorldEdit")) {
            getLogger().warning("RevonMines is OFF: install WorldEdit or FastAsyncWorldEdit to use /rm.");
            return;
        }
        CompatibilityProvider.checkCompatibility();
        loadMinesConfig();

        new LocaleBootstrap(this).init();

        mineManager = new MineManager(this);

        rewardManager = new RewardManager();
        rewardParser = new RewardParser(rewardManager);

        rewardManager.registerAction("actionbar", new net.revon.revonmc.mines.mine.rewards.actions.ActionBarAction());
        rewardManager.registerAction("command", new net.revon.revonmc.mines.mine.rewards.actions.CommandAction());
        rewardManager.registerAction("giveitem", new net.revon.revonmc.mines.mine.rewards.actions.GiveItemAction());

        rewardManager.registerTargeter("trigger", new net.revon.revonmc.mines.mine.rewards.targeters.TriggerTargeter());
        rewardManager.registerTargeter("playersinradius", new net.revon.revonmc.mines.mine.rewards.targeters.PlayersInRadiusTargeter());

        rewardManager.registerCondition("haspermission", new net.revon.revonmc.mines.mine.rewards.conditions.PermissionCondition());

        minesCommand = new MinesCommand(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                event -> minesCommand.register(event.registrar()));

        pm.registerEvents(new BlockListeners(mineManager), this);
        pm.registerEvents(new net.revon.revonmc.mines.mine.rewards.listeners.RewardListener(this), this);

        if (CompatibilityProvider.isPapiEnabled()) {
            new RevonMinePlaceHolders(this).register();
        }
        minesEnabled = true;
        getLogger().info("RevonMines enabled (/rm, /revonmines).");
    }

    protected void disableMines() {
        if (mineManager != null) {
            try {
                mineManager.shutDown();
            } catch (RuntimeException ex) {
                getLogger().warning("RevonMines did not shut down cleanly: " + ex);
            }
            mineManager = null;
        }
        minesEnabled = false;
    }

    /** Reloads the settings and the language files of the mines module (mines themselves: /rm sync). */
    public void reloadMines() {
        if (!minesEnabled) {
            return;
        }
        loadMinesConfig();
        new LocaleBootstrap(this).reload();
    }

    public MineManager getMineManager() {
        return mineManager;
    }

    public MinesCommand getMinesCommand() {
        return minesCommand;
    }

    public RewardManager getRewardManager() {
        return rewardManager;
    }

    public RewardParser getRewardParser() {
        return rewardParser;
    }
}
