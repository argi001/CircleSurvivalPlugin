package de.pano.circlesurvivalplugin.store;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import de.pano.circlesurvivalplugin.model.TwitchUser;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.bukkit.Bukkit.getLogger;

public class TwitchUserCache {
    private final TwitchUserRepository repository;
    private final LoadingCache<UUID, Optional<TwitchUser>> cache;

    public TwitchUserCache(TwitchUserRepository repository) {
        this.repository = repository;
        this.cache = Caffeine.newBuilder()
                .maximumSize(7000)
                .expireAfterAccess(60, TimeUnit.MINUTES)
                .refreshAfterWrite(60, TimeUnit.MINUTES)
                .build(this::loadFromDb);
    }

    /**
     * Lädt den TwitchUser aus der DB (kann Optional.empty() sein).
     * Wird genau einmal pro UUID aufgerufen, bis der Eintrag abläuft.
     */
    private Optional<TwitchUser> loadFromDb(UUID uuid) {
        try {
            return Optional.of(repository
                    .findUserById(uuid)); // Repository liefert Optional<TwitchUser>
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Gibt den User zurück, oder null, wenn er nicht existiert.
     * Die Abfrage wird nur einmal (pro TTL) an die DB geschickt.
     */
    public TwitchUser get(UUID uuid) {
        return cache.get(uuid).orElse(null);
    }

    public Optional<TwitchUser> updateUser(UUID uuid) {
        try {
            return cache.refresh(uuid).get();
        } catch (ExecutionException ignored) {

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return Optional.empty();
    }

    /**
     * Optional: Preload aller existierenden Spieler (mappt sie in den Cache).
     */
    public void preloadAll() {
        try {
            repository.findAllUsers().stream()
                    .map(user -> Map.entry(
                            UUID.fromString(user.getMinecraftUuid()),
                            Optional.of(user)
                    ))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
                    .forEach(cache::put);
        } catch (Exception e) {
            getLogger().warning("Could not preload to cace");
        }
    }

    /**
     * Optional: Vollständig invalidieren, z.B. beim Plugin-Disable.
     */
    public void invalidateAll() {
        cache.invalidateAll();
    }
}