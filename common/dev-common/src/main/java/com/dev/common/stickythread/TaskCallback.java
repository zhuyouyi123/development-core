package com.dev.common.stickythread;


public interface TaskCallback<T> {

    void success(T result);

    void failure(Throwable e);
}
