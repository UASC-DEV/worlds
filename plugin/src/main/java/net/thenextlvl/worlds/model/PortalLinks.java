package net.thenextlvl.worlds.model;

import net.kyori.adventure.key.Key;
import net.thenextlvl.worlds.WorldsPlugin;
import org.bukkit.PortalType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.NullMarked;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Configurable portal link overrides loaded from {@code portal-links.yml}.
 * <p>
 * The configuration is read from disk at startup and on {@link #reload()};
 * lookups never touch the filesystem.
 */
@NullMarked
public final class PortalLinks {
    private final Path path;
    private final WorldsPlugin plugin;
    private Map<PortalType, Map<Key, Key>> links = Map.of();

    public PortalLinks(final WorldsPlugin plugin) {
        this.plugin = plugin;
        this.path = plugin.getDataPath().resolve("portal-links.yml");
        plugin.saveResource("portal-links.yml", false);
        reload();
    }

    /**
     * Re-reads the configuration from disk, keeping the previous links if the file is invalid.
     */
    public void reload() {
        if (!Files.isRegularFile(path)) {
            links = Map.of();
            return;
        }
        try {
            links = read(YamlConfiguration.loadConfiguration(path.toFile()));
        } catch (final Exception e) {
            plugin.getComponentLogger().warn("Failed to read portal links from {}, keeping previous links", path, e);
        }
    }

    /**
     * Returns the configured target key for a portal in the given source world, if any.
     *
     * @param source the source world key
     * @param type   the portal type
     * @return the configured target key, or empty if no override is set
     */
    public Optional<Key> target(final Key source, final PortalType type) {
        return Optional.ofNullable(links.get(type)).flatMap(linked -> Optional.ofNullable(linked.get(source)));
    }

    private Map<PortalType, Map<Key, Key>> read(final YamlConfiguration config) {
        final var links = new EnumMap<PortalType, Map<Key, Key>>(PortalType.class);
        readSection(config, "nether", PortalType.NETHER, links);
        readSection(config, "end", PortalType.ENDER, links);
        return links;
    }

    private void readSection(final YamlConfiguration config, final String section, final PortalType type,
                             final Map<PortalType, Map<Key, Key>> links) {
        final var sectionConfig = config.getConfigurationSection(section);
        if (sectionConfig == null) return;
        final var entries = new HashMap<Key, Key>();
        for (final var source : sectionConfig.getKeys(false)) {
            final var target = sectionConfig.getString(source);
            if (target == null) continue;
            try {
                entries.put(Key.key(source), Key.key(target));
            } catch (final IllegalArgumentException e) {
                plugin.getComponentLogger().warn("Invalid portal link '{}' -> '{}': {}", source, target, e.getMessage());
            }
        }
        if (!entries.isEmpty()) links.put(type, entries);
    }
}
