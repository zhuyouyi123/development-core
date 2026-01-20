package com.dev.common.stickythread;

import java.util.concurrent.ExecutorService;

public interface StickyThreadChooser {

    ExecutorService choose(ExecutorService[] executorServices, String key);
}
