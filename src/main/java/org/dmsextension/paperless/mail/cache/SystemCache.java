package org.dmsextension.paperless.mail.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import okhttp3.*;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedList;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public abstract class SystemCache {

    /**
     * Logger
     */
    private static final Logger logger = LoggerFactory.getLogger(SystemCache.class);
    /**
     * Cache that holds all environment variables
     */
    private static LoadingCache<String, String> environemtCache;

    private static final LinkedList<Integer> analyzedCache = new LinkedList<>();
    public SystemCache() {}

    public static void initCaches() {
        logger.info("Initializing system caches...");
        initEnvironmentCache();
        logger.info("System caches initialized");
    }

    public static void addAlreadyAnalyzed(int documentId) {
        analyzedCache.add(documentId);
    }

    public static boolean wasAlreadyAnalyzed(int documentId) {
        return analyzedCache.contains(documentId);
    }

    /**
     * Initializes environment cache {@link SystemCache#environemtCache}.
     */
    private static void initEnvironmentCache() {
        logger.info("Initializing environment cache");
        CacheLoader<String, String> loader = new CacheLoader<>() {
            @NotNull
            @Override
            public String load(@NotNull String key)  {
                logger.debug(String.format("Key %s not in cache, fetching from environment variables", key));
                return System.getenv(key);
            }
        };
        environemtCache = CacheBuilder
                .newBuilder()
                .refreshAfterWrite(10, TimeUnit.MINUTES)
                .build(loader);
        logger.info("Environment cache initialized");
    }


    @NotNull
    public static String getEnvironmentCacheValue(String key) {
        return environemtCache.getUnchecked(key);
    }
}
