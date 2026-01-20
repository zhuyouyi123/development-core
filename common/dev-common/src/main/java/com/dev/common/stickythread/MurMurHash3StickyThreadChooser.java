package com.dev.common.stickythread;

import com.google.common.hash.Hashing;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;

/**
 * 基于Murmurhash3，散列更均匀
 */
public class MurMurHash3StickyThreadChooser implements StickyThreadChooser{
    @Override
    public ExecutorService choose(ExecutorService[] executorServices, String key) {
        int i = Math.abs(Hashing.murmur3_128().hashString(key, StandardCharsets.UTF_8).asInt()) % executorServices.length;
        return executorServices[i];
    }
}
